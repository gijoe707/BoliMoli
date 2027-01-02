package com.openpaperlabs.bolimoli.feature.premium

import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Row
import com.openpaperlabs.bolimoli.ui.theme.KidsLockIcon
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.premium.Entitlement
import com.openpaperlabs.bolimoli.core.premium.PlayBilling
import com.openpaperlabs.bolimoli.core.premium.PlusOffer
import com.openpaperlabs.bolimoli.core.premium.Premium
import com.openpaperlabs.bolimoli.feature.parent.GrownUpCheck
import com.openpaperlabs.bolimoli.ui.theme.BoliCard
import com.openpaperlabs.bolimoli.ui.theme.BoliDialog
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight

/** Prices and buy buttons are only ever reached through a grown-up sum, as Play asks of apps for children. */
@Composable
fun PlusGate(onDismiss: () -> Unit) {
    var passed by remember { mutableStateOf(false) }
    if (passed || Premium.isPlus) PlusDialog(onDismiss) else GrownUpCheck(onPassed = { passed = true }, onDismiss = onDismiss)
}

/** The parent page's one place for Plus. */
@Composable
fun PlusCard() {
    var asking by remember { mutableStateOf(false) }
    BoliCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!Premium.isPlus) KidsLockIcon()
                Text(stringResource(R.string.ui_plus_name), style = BoliText.heading, color = BoliTextPrimaryLight)
            }
            Text(
                stringResource(if (Premium.isPlus) R.string.ui_plus_active else R.string.ui_plus_what),
                style = BoliText.caption,
                color = BoliTextSecondaryLight
            )
            OutlinedButton(onClick = { asking = true }) {
                Text(stringResource(if (Premium.isPlus) R.string.ui_plus_manage else R.string.ui_plus_see))
            }
        }
    }
    if (asking) PlusGate { asking = false }
}

@Composable
private fun PlusDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { PlayBilling.refresh(context) }
    BoliDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ui_plus_name), style = BoliText.heading) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (Premium.isPlus) {
                    Text(stringResource(R.string.ui_plus_active))
                } else {
                    Text(stringResource(R.string.ui_plus_what))
                    if (PlayBilling.pending) Text(stringResource(R.string.ui_plus_pending))
                    if (PlayBilling.offers.isEmpty()) Text(stringResource(R.string.ui_plus_unavailable))
                    PlayBilling.offers.forEach { offer ->
                        OutlinedButton(
                            onClick = { context.activity()?.let { PlayBilling.buy(it, offer) } },
                            enabled = !PlayBilling.pending,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(label(offer)) }
                    }
                    Text(stringResource(R.string.ui_plus_renews), style = BoliText.caption)
                    TextButton(onClick = { PlayBilling.refresh(context) }) {
                        Text(stringResource(R.string.ui_plus_restore))
                    }
                }
                TextButton(onClick = { manageSubscription(context) }) {
                    Text(stringResource(R.string.ui_plus_manage))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ui_close)) } }
    )
}

@Composable
private fun label(offer: PlusOffer): String {
    val price = stringResource(
        when (offer.period) {
            PlusOffer.Period.MONTH -> R.string.ui_plus_monthly
            PlusOffer.Period.YEAR -> R.string.ui_plus_yearly
            PlusOffer.Period.ONCE -> R.string.ui_plus_once
        },
        offer.price
    )
    return offer.trialDays?.let { stringResource(R.string.ui_plus_trial, it, price) } ?: price
}

private fun manageSubscription(context: Context) {
    val page = "https://play.google.com/store/account/subscriptions" +
        "?sku=${Entitlement.SUBSCRIPTION}&package=${context.packageName}"
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(page))) }
}

private fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}
