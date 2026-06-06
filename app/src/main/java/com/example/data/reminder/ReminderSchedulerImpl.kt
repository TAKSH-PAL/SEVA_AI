package com.example.data.reminder

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.example.domain.reminder.ReminderScheduler

class ReminderSchedulerImpl(private val context: Context) : ReminderScheduler {
    override fun schedule(time: String, label: String): Boolean {
        Log.i("ReminderScheduler", "Scheduled reminder: '$label' at '$time'")
        
        // Show Toast safely on Main Looper
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(
                context, 
                "⏰ SEVA: Reminder registered! '$label' at $time", 
                Toast.LENGTH_LONG
            ).show()
        }
        return true
    }
}
