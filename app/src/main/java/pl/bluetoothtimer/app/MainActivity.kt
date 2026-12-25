package pl.bluetoothtimer.app

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private val requestCode = 501
    private lateinit var status: TextView
    private lateinit var minutes: EditText
    private val prefs by lazy { getSharedPreferences("timer", Context.MODE_PRIVATE) }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { code, result ->
        if (code == requestCode) updateStatus(if (result == PackageManagerCompat.GRANTED) "Shizuku дозволено. Можна запускати таймер." else "Немає дозволу Shizuku. Дозволь доступ у вікні Shizuku.")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(permissionListener)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 32)
            setBackgroundColor(0xFFF8FAFC.toInt())
        }
        root.addView(TextView(this).apply { text = "Bluetooth Timer"; textSize = 28f; setTextColor(0xFF111827.toInt()) })
        root.addView(TextView(this).apply { text = "Вимкнути Bluetooth через заданий час"; textSize = 15f; setPadding(0, 12, 0, 28); setTextColor(0xFF475569.toInt()) })
        root.addView(TextView(this).apply { text = "Тривалість у хвилинах"; textSize = 14f })
        minutes = EditText(this).apply {
            inputType = 2
            hint = "Наприклад, 30"
            setText(prefs.getInt("last_minutes", 30).toString())
        }
        root.addView(minutes)

        val start = Button(this).apply {
            text = "Запустити таймер"
            setOnClickListener { startTimer() }
        }
        root.addView(start)
        root.addView(Button(this).apply { text = "Скасувати таймер"; setOnClickListener { cancelTimer() } })
        root.addView(Button(this).apply { text = "Перевірити Shizuku"; setOnClickListener { checkShizuku() } })
        status = TextView(this).apply { textSize = 14f; setTextColor(0xFF334155.toInt()); setPadding(0, 24, 0, 0) }
        root.addView(status)
        setContentView(root)
        refreshStatus()
    }

    private fun checkShizuku() {
        if (Shizuku.pingBinder()) {
            if (Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                updateStatus("Shizuku підключено. Дозвіл надано.")
            } else Shizuku.requestPermission(requestCode)
        } else updateStatus("Shizuku не запущено. Відкрий Shizuku та запусти службу через Wireless debugging.")
    }

    private fun startTimer() {
        val mins = minutes.text.toString().toIntOrNull()
        if (mins == null || mins !in 1..1440) { minutes.error = "Введи число від 1 до 1440"; return }
        if (!Shizuku.pingBinder()) { updateStatus("Спочатку запусти Shizuku через Wireless debugging."); return }
        if (Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) { Shizuku.requestPermission(requestCode); updateStatus("Надай дозвіл Shizuku та натисни запуск ще раз."); return }
        val trigger = System.currentTimeMillis() + mins * 60_000L
        prefs.edit().putInt("last_minutes", mins).putLong("trigger_at", trigger).apply()
        schedule(trigger)
        updateStatus("Таймер запущено: Bluetooth буде вимкнено приблизно через $mins хв.")
    }

    private fun schedule(trigger: Long) {
        val alarm = getSystemService(ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(this, 77, Intent(this, TimerReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (android.os.Build.VERSION.SDK_INT >= 31 && alarm.canScheduleExactAlarms()) {
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
        } else {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
        }
    }

    private fun cancelTimer() {
        val alarm = getSystemService(ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(this, 77, Intent(this, TimerReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarm.cancel(pi)
        prefs.edit().remove("trigger_at").apply()
        updateStatus("Таймер скасовано.")
    }

    private fun refreshStatus() {
        val at = prefs.getLong("trigger_at", 0L)
        updateStatus(if (at > System.currentTimeMillis()) "Активний таймер до ${java.text.DateFormat.getTimeInstance().format(java.util.Date(at))}" else "Таймер не активний.")
    }

    private fun updateStatus(value: String) { status.text = value }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }
}

private object PackageManagerCompat { const val GRANTED = android.content.pm.PackageManager.PERMISSION_GRANTED }
