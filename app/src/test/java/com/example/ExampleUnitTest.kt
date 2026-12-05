package com.example

import com.example.device.DeviceActionHandler
import com.example.model.AssistantLanguage
import com.example.model.DeviceTarget
import com.example.model.PendingDeviceAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `detects Telugu and Hindi scripts and falls back to preferred language`() {
        assertEquals(
            AssistantLanguage.TELUGU,
            AssistantLanguage.detectFromText("నమస్కారం జార్విస్, ఈరోజు ఎలా ఉంది?", AssistantLanguage.ENGLISH)
        )
        assertEquals(
            AssistantLanguage.HINDI,
            AssistantLanguage.detectFromText("नमस्ते जार्विस, मेरी मदद करो", AssistantLanguage.ENGLISH)
        )
        assertEquals(
            AssistantLanguage.ENGLISH,
            AssistantLanguage.detectFromText("Explain photosynthesis simply", AssistantLanguage.ENGLISH)
        )
        assertEquals(
            AssistantLanguage.TELUGU,
            AssistantLanguage.detectFromText("Hello", AssistantLanguage.TELUGU)
        )
    }

    @Test
    fun `parses phone assistance commands for calculator settings and reminders`() {
        val calcAction = DeviceActionHandler.detectCommand("Open calculator")
        assertTrue(calcAction is PendingDeviceAction.LaunchIntentAction)
        assertEquals(
            DeviceTarget.CALCULATOR,
            (calcAction as PendingDeviceAction.LaunchIntentAction).actionType
        )

        val wifiAction = DeviceActionHandler.detectCommand("open wifi settings")
        assertTrue(wifiAction is PendingDeviceAction.LaunchIntentAction)
        assertEquals(
            DeviceTarget.WIFI_SETTINGS,
            (wifiAction as PendingDeviceAction.LaunchIntentAction).actionType
        )

        val reminderAction = DeviceActionHandler.detectCommand("Remind me to call John in 30 minutes")
        assertTrue(reminderAction is PendingDeviceAction.CreateReminderAction)
        val rem = reminderAction as PendingDeviceAction.CreateReminderAction
        assertEquals("call John", rem.reminderTitle)
        assertEquals(30, rem.delayMinutes)

        val normalQuery = DeviceActionHandler.detectCommand("What is the distance to Mars?")
        assertNull(normalQuery)
    }

    @Test
    fun `safe language lookup defaults to English for unknown codes`() {
        assertEquals(AssistantLanguage.ENGLISH, AssistantLanguage.fromCode("unknown"))
        assertEquals(AssistantLanguage.TELUGU, AssistantLanguage.fromCode("te"))
        assertEquals(AssistantLanguage.HINDI, AssistantLanguage.fromCode("HI"))
        assertNotNull(AssistantLanguage.TELUGU.locale)
    }
}
