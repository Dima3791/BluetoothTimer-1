package pl.bluetoothtimer.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import rikka.shizuku.Shizuku

class TimerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("timer", Context.MODE_PRIVATE)
        val due = prefs.getLong("trigger_at", 0L)
        if (due == 0L || System.currentTimeMillis() + 2_000L < due) return
        if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            prefs.edit().putBoolean("needs_action", true).apply()
            return
        }
        try {
            val process = Shizuku.newProcess(arrayOf("sh", "-c", "svc bluetooth disable"), null, null)
            val exit = process.waitFor()
            prefs.edit().remove("trigger_at").putBoolean("needs_action", exit != 0).apply()
        } catch (_: Exception) {
            prefs.edit().putBoolean("needs_action", true).apply()
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("timer", Context.MODE_PRIVATE)
        val due = prefs.getLong("trigger_at", 0L)
        if (due <= 0L) return
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val pi = android.app.PendingIntent.getBroadcast(context, 77, Intent(context, TimerReceiver::class.java), android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE)
        if (due <= System.currentTimeMillis()) alarm.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + 5_000L, pi)
        else alarm.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP, due, pi)
    }
}
