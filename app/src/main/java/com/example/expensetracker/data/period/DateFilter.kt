package com.example.expensetracker.data.period

import java.util.Calendar

enum class DatePreset(val label: String) {
    THIS_MONTH("This month"), LAST_MONTH("Last month"), THIS_YEAR("This year"), ALL("All time"), CUSTOM("Choose dates");

    /**
     * (start, endInclusive), or null for all time. "This month" and "Last month" are budget months,
     * which follow the user's month start day like the Overview (see BudgetPeriod). Ends are 23:59:59.999.
     */
    fun range(now: Long, custom: Pair<Long, Long>? = null, monthStartDay: Int = 1): Pair<Long, Long>? = when (this) {
        THIS_MONTH -> BudgetPeriod.current(now, monthStartDay).let { it.start to it.endInclusive }
        LAST_MONTH -> BudgetPeriod.forOffset(now, monthStartDay, -1).let { it.start to it.endInclusive }
        THIS_YEAR -> {
            val start = Calendar.getInstance().apply { timeInMillis = BudgetPeriod.startOfDay(now); set(Calendar.DAY_OF_YEAR, 1) }
            val end = (start.clone() as Calendar).apply { add(Calendar.YEAR, 1); add(Calendar.MILLISECOND, -1) }
            start.timeInMillis to end.timeInMillis
        }
        ALL -> null
        CUSTOM -> custom
    }
}

/**
 * A date filter that keeps its meaning as time passes: "This month" is always the current budget
 * month. [custom] is only for [DatePreset.CUSTOM]. Serializable so it can be saved with screen state.
 */
data class DateFilter(val preset: DatePreset, val custom: Pair<Long, Long>? = null) : java.io.Serializable {
    fun range(now: Long, monthStartDay: Int): Pair<Long, Long>? = preset.range(now, custom, monthStartDay)
}
