package com.example.expensetracker

/** What a launch intent asks the app to do. */
sealed class LaunchAction {
    data class Categorize(val expenseId: Long) : LaunchAction()

    /** The (action, expenseId) pair [from] reads, so a pending action can go into saved state. */
    fun toExtras(): Pair<String?, Long> = when (this) {
        is Categorize -> null to expenseId
    }

    companion object {
        const val EXTRA_ACTION = "launch_action"

        /** Pure so it can be unit-tested: pass intent extras as plain values. */
        fun from(action: String?, expenseId: Long): LaunchAction? = when {
            expenseId != -1L -> Categorize(expenseId)
            else -> null
        }

        /**
         * For Activity.onCreate. A recreated activity (rotation, or Android restoring it) gets its
         * original intent again; acting on it twice would reopen Categorize. What
         * counts then is [stillPending]: an action saved because it hadn't been handled yet (it
         * arrived during onboarding, say), which must still run. Reopening from Recents
         * ([fromHistory], FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) re-delivers the task's first intent
         * too, which was handled back then.
         */
        fun onCreate(recreated: Boolean, action: String?, expenseId: Long, stillPending: LaunchAction? = null, fromHistory: Boolean = false): LaunchAction? = when {
            recreated -> stillPending
            fromHistory -> null
            else -> from(action, expenseId)
        }

        /**
         * A tap arriving while the app is open. One with nothing to do (the launcher icon) must not
         * drop an action still waiting, such as a notification tap held behind App Lock.
         */
        fun onNewIntent(waiting: LaunchAction?, incoming: LaunchAction?): LaunchAction? = incoming ?: waiting
    }
}
