package com.openpaperlabs.bolimoli.core.premium

/** What has been bought, and for how long that answer can be trusted without Google Play. */
object Entitlement {
    /** One subscription in Play Console, with a monthly and a yearly base plan. */
    const val SUBSCRIPTION = "plus"

    /** One-time product: Plus for good. */
    const val LIFETIME = "plus_lifetime"

    /** How long a subscription stays open when Play cannot be asked, as on a long journey. */
    const val OFFLINE_MILLIS = 14L * 24 * 60 * 60 * 1000

    enum class Owned { NOTHING, SUBSCRIPTION, LIFETIME }

    /** [products] of the purchases that are paid for, not pending ones. */
    fun owned(products: Collection<String>): Owned = when {
        LIFETIME in products -> Owned.LIFETIME
        SUBSCRIPTION in products -> Owned.SUBSCRIPTION
        else -> Owned.NOTHING
    }

    fun unlocked(owned: Owned, checkedAt: Long, now: Long): Boolean = when (owned) {
        Owned.LIFETIME -> true
        Owned.SUBSCRIPTION -> now - checkedAt <= OFFLINE_MILLIS
        Owned.NOTHING -> false
    }

    /** Days in a Play period such as P7D, P1W or P1M, or null when it is not one. */
    fun days(period: String): Int? {
        val match = Regex("P(?:(\\d+)Y)?(?:(\\d+)M)?(?:(\\d+)W)?(?:(\\d+)D)?").matchEntire(period) ?: return null
        val (years, months, weeks, days) = match.destructured
        fun count(text: String) = text.toIntOrNull() ?: 0
        return (count(years) * 365 + count(months) * 30 + count(weeks) * 7 + count(days)).takeIf { it > 0 }
    }
}
