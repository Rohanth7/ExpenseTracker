package com.example.expensetracker.sms

/**
 * A message rule the user taught: "messages like this one are a payment of <amount> to <payee>",
 * or "messages like this one aren't payments". The free app doesn't apply them; it keeps the
 * store and carries them in backups so the rules come back with message rules in Pro.
 */
data class ParsingRule(
    val id: String,
    val kind: Kind,
    val pattern: String,
    /** Regex group numbers; 0 when not used. */
    val amountGroup: Int = 0,
    val payeeGroup: Int = 0,
    /** The example with digits hidden and the marked parts named, for the rules list. */
    val label: String,
    val createdAt: Long
) {
    enum class Kind { PAYMENT, IGNORE }
}
