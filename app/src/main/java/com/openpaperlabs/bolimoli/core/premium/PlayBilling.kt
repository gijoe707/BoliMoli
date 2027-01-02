package com.openpaperlabs.bolimoli.core.premium

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams

/** One way to pay, as Google Play describes it. */
data class PlusOffer(
    val period: Period,
    val price: String,
    val trialDays: Int?,
    val details: ProductDetails,
    val token: String?
) {
    enum class Period { MONTH, YEAR, ONCE }
}

/** Talks to the Play Store app on the phone. BoliMoli itself sends nothing over the network. */
object PlayBilling {
    private const val TAG = "PlayBilling"

    private var client: BillingClient? = null
    private var connecting = false

    var offers by mutableStateOf<List<PlusOffer>>(emptyList())
        private set

    /** A payment made in cash or otherwise not finished yet. */
    var pending by mutableStateOf(false)
        private set

    private val ok = BillingClient.BillingResponseCode.OK

    /** Connects when needed, then asks what is owned and what is for sale. */
    fun refresh(context: Context) {
        val current = client ?: BillingClient.newBuilder(context.applicationContext)
            .setListener { result, purchases ->
                if (result.responseCode == ok) purchases?.let(::received)
                // The purchase screen has closed: ask again, whatever it ended with
                queryOwned()
            }
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .enableAutoServiceReconnection()
            .build()
            .also { client = it }
        if (current.isReady) {
            queryOwned()
            queryOffers()
        } else if (!connecting) {
            connecting = true
            current.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    connecting = false
                    if (result.responseCode != ok) {
                        Log.w(TAG, "Play Billing is not available: ${result.responseCode}")
                        return
                    }
                    queryOwned()
                    queryOffers()
                }

                override fun onBillingServiceDisconnected() {
                    connecting = false
                }
            })
        }
    }

    fun buy(activity: Activity, offer: PlusOffer) {
        val product = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(offer.details)
        offer.token?.let(product::setOfferToken)
        client?.launchBillingFlow(
            activity,
            BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(product.build())).build()
        )
    }

    private fun queryOwned() {
        val current = client ?: return
        val found = mutableListOf<Purchase>()
        fun query(type: String, then: (Boolean) -> Unit) {
            current.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(type).build()) { result, list ->
                if (result.responseCode == ok) found += list
                then(result.responseCode == ok)
            }
        }
        query(BillingClient.ProductType.SUBS) { subscriptions ->
            query(BillingClient.ProductType.INAPP) { once ->
                received(found)
                val paid = found.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                val owned = Entitlement.owned(paid.flatMap { it.products })
                // "Nothing" is believed only when both questions were answered
                if (owned != Entitlement.Owned.NOTHING || (subscriptions && once)) Premium.confirm(owned)
            }
        }
    }

    private fun received(purchases: List<Purchase>) {
        pending = purchases.any { it.purchaseState == Purchase.PurchaseState.PENDING }
        purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }.forEach { purchase ->
            val owned = Entitlement.owned(purchase.products)
            if (owned != Entitlement.Owned.NOTHING) Premium.confirm(owned)
            // Play refunds a purchase that is not acknowledged within three days
            if (!purchase.isAcknowledged) {
                client?.acknowledgePurchase(
                    AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
                ) { result ->
                    if (result.responseCode != ok) Log.w(TAG, "Not acknowledged: ${result.responseCode}")
                }
            }
        }
    }

    private fun queryOffers() {
        val found = mutableListOf<PlusOffer>()
        fun query(id: String, type: String, then: () -> Unit) {
            val product = QueryProductDetailsParams.Product.newBuilder().setProductId(id).setProductType(type).build()
            val params = QueryProductDetailsParams.newBuilder().setProductList(listOf(product)).build()
            client?.queryProductDetailsAsync(params) { result, response ->
                if (result.responseCode == ok) response.productDetailsList.forEach { found += offersOf(it) }
                then()
            }
        }
        query(Entitlement.SUBSCRIPTION, BillingClient.ProductType.SUBS) {
            query(Entitlement.LIFETIME, BillingClient.ProductType.INAPP) {
                offers = found.sortedBy { it.period }
            }
        }
    }

    private fun offersOf(details: ProductDetails): List<PlusOffer> {
        details.oneTimePurchaseOfferDetails?.let {
            return listOf(PlusOffer(PlusOffer.Period.ONCE, it.formattedPrice, null, details, null))
        }
        // Each base plan once; Play lists a free trial only for someone who can still have it
        return details.subscriptionOfferDetails.orEmpty().groupBy { it.basePlanId }.values.mapNotNull { plan ->
            val offer = plan.firstOrNull { o -> o.pricingPhases.pricingPhaseList.any { it.priceAmountMicros == 0L } }
                ?: plan.firstOrNull { it.offerId == null }
                ?: return@mapNotNull null
            val phases = offer.pricingPhases.pricingPhaseList
            val paid = phases.last()
            val period = when (paid.billingPeriod) {
                "P1M" -> PlusOffer.Period.MONTH
                "P1Y" -> PlusOffer.Period.YEAR
                else -> return@mapNotNull null
            }
            val trial = phases.firstOrNull { it.priceAmountMicros == 0L }?.let { Entitlement.days(it.billingPeriod) }
            PlusOffer(period, paid.formattedPrice, trial, details, offer.offerToken)
        }
    }
}
