package com.example.expensetracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LaunchActionTest {
    @Test fun `a notification opens Categorize`() = assertEquals(LaunchAction.Categorize(7), LaunchAction.from(null, 7))
    @Test fun `plain launch does nothing`() = assertNull(LaunchAction.from(null, -1))
    @Test fun `a recreated activity doesn't handle its launch intent again`() {
        // Rotation re-runs onCreate with the same intent; acting on it again reopened Categorize.
        assertNull(LaunchAction.onCreate(recreated = true, action = null, expenseId = 7))
        assertEquals(LaunchAction.Categorize(7), LaunchAction.onCreate(recreated = false, action = null, expenseId = 7))
    }
    @Test fun `reopening from Recents doesn't replay the launch`() =
        assertNull(LaunchAction.onCreate(recreated = false, action = null, expenseId = 7, fromHistory = true))
    @Test fun `an action not handled yet survives recreation`() =
        // A tap that arrived during onboarding, then a rotation: it must still run once the app is up.
        assertEquals(LaunchAction.Categorize(7), LaunchAction.onCreate(recreated = true, action = null, expenseId = 7, stillPending = LaunchAction.Categorize(7)))
    @Test fun `a pending action round-trips through saved state`() {
        val (action, id) = LaunchAction.Categorize(42).toExtras()
        assertEquals(LaunchAction.Categorize(42), LaunchAction.from(action, id))
    }
    @Test fun `a plain tap doesn't drop an action still waiting`() {
        // A notification tap held behind App Lock, then a tap on the launcher icon (no action).
        assertEquals(LaunchAction.Categorize(7), LaunchAction.onNewIntent(waiting = LaunchAction.Categorize(7), incoming = null))
        assertEquals(LaunchAction.Categorize(8), LaunchAction.onNewIntent(waiting = LaunchAction.Categorize(7), incoming = LaunchAction.Categorize(8)))
        assertNull(LaunchAction.onNewIntent(waiting = null, incoming = null))
    }
}
