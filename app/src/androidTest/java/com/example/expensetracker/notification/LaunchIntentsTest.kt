package com.example.expensetracker.notification

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * PendingIntents that Android considers the same (same target, action, data and request code) share
 * one set of extras: FLAG_UPDATE_CURRENT makes the last one built overwrite the other.
 */
@RunWith(AndroidJUnit4::class)
class LaunchIntentsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    /** BUG-12: request code expense × 100 + category made expense 1's "category 101" button expense 2's "category 1". */
    @Test fun categoryButtonsOfDifferentExpensesAreDifferentIntents() {
        assertNotEquals(NotificationHelper.categoryActionIntent(context, 1, 101), NotificationHelper.categoryActionIntent(context, 2, 1))
        assertNotEquals(NotificationHelper.categoryActionIntent(context, 1, 5), NotificationHelper.categoryActionIntent(context, 1, 6))
        assertEquals(NotificationHelper.categoryActionIntent(context, 1, 5), NotificationHelper.categoryActionIntent(context, 1, 5))
    }
}
