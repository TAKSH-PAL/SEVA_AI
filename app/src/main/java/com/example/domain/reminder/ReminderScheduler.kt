package com.example.domain.reminder

interface ReminderScheduler {
    /**
     * Schedules a system notification or alarm reminder.
     * @param time The time string (e.g., "22:00" or "at 10:00 PM")
     * @param label The label of the reminder
     * @return true if successfully scheduled
     */
    fun schedule(time: String, label: String): Boolean
}
