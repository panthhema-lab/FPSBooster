package com.boosterapp.fps

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class FloatingGamePanelService : Service() {
    private lateinit var windowManager: WindowManager
    private lateinit var panel: LinearLayout
    private lateinit var stats: TextView
    private lateinit var layoutParams: WindowManager.LayoutParams
    private val handler = Handler(Looper.getMainLooper())
    private val updateStats = object : Runnable {
        override fun run() {
            if (::stats.isInitialized) stats.text = readStats()
            handler.postDelayed(this, 3000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(77, createNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        buildPanel()
        try {
            windowManager.addView(panel, layoutParams)
            handler.post(updateStats)
        } catch (_: Exception) {
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    private fun buildPanel() {
        panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(12))
            background = rounded(0xE9161922.toInt(), 0xFFFF3048.toInt(), 2, 16)
        }
        panel.layoutParams = LinearLayout.LayoutParams(dp(230), -2)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(7))
        }
        val title = TextView(this).apply {
            text = "GAME SPACE  •  V2"
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(makeButton("×") { stopSelf() }, LinearLayout.LayoutParams(dp(34), dp(32)))
        panel.addView(header)
        stats = TextView(this).apply {
            textSize = 12f
            setTextColor(0xFFE4E7EF.toInt())
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = rounded(0xFF242833.toInt(), 0xFF363B48.toInt(), 1, 10)
        }
        panel.addView(stats, LinearLayout.LayoutParams(-1, -2))
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, 0)
        }
        actions.addView(makeButton("BOOST") {
            val count = BoosterUtils.boostNow(this, BoosterUtils.getInstalledApps(this))
            Toast.makeText(this, "Boost request sent for $count background apps", Toast.LENGTH_SHORT).show()
            stats.text = readStats()
        }, LinearLayout.LayoutParams(0, dp(38), 1f))
        actions.addView(makeButton("DISPLAY") {
            try {
                startActivity(Intent(android.provider.Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
                Toast.makeText(this, "Display settings unavailable", Toast.LENGTH_SHORT).show()
            }
        }, LinearLayout.LayoutParams(0, dp(38), 1f))
        panel.addView(actions)

        header.setOnTouchListener(object : View.OnTouchListener {
            private var startX = 0
            private var startY = 0
            private var touchX = 0f
            private var touchY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = layoutParams.x
                        startY = layoutParams.y
                        touchX = event.rawX
                        touchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        layoutParams.x = startX + (event.rawX - touchX).toInt()
                        layoutParams.y = startY + (event.rawY - touchY).toInt()
                        try { windowManager.updateViewLayout(panel, layoutParams) } catch (_: Exception) {}
                        return true
                    }
                }
                return false
            }
        })

        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                   else WindowManager.LayoutParams.TYPE_PHONE
        layoutParams = WindowManager.LayoutParams(
            dp(250), WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(8)
            y = dp(140)
        }
    }

    private fun makeButton(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label
        textSize = 10f
        isAllCaps = false
        setTextColor(0xFFFFFFFF.toInt())
        background = rounded(0xFFB90D2B.toInt(), 0xFFFF4058.toInt(), 1, 9)
        setPadding(dp(4), 0, dp(4), 0)
        setOnClickListener { action() }
    }

    private fun readStats(): String {
        val battery = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra("level", -1) ?: -1
        val scale = battery?.getIntExtra("scale", 100) ?: 100
        val temp = battery?.getIntExtra("temperature", -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) level * 100 / scale else -1
        val temperature = if (temp >= 0) String.format("%.1f°C", temp / 10f) else "N/A"
        val memory = ActivityManager.MemoryInfo()
        (getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(memory)
        val freeRam = BoosterUtils.formatBytes(memory.availMem)
        val hz = try { windowManager.defaultDisplay.refreshRate.toInt() } catch (_: Exception) { 0 }
        return "BATTERY   $batteryPct%   •   TEMP   $temperature\nFREE RAM   $freeRam\nDISPLAY   $hz Hz\nFPS / CPU / GPU: not exposed by Android"
    }

    private fun createNotification(): Notification {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel("game_overlay", "Game overlay", NotificationManager.IMPORTANCE_LOW))
        }
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0))
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "game_overlay") else Notification.Builder(this)
        return builder.setSmallIcon(R.drawable.ic_launcher).setContentTitle("FPSBooster Game Panel")
            .setContentText("Floating gaming controls are active").setContentIntent(open).build()
    }

    private fun rounded(color: Int, stroke: Int, strokeWidth: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        setCornerRadius(dp(radius).toFloat())
        setStroke(dp(strokeWidth), stroke)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        handler.removeCallbacks(updateStats)
        if (::panel.isInitialized) try { windowManager.removeView(panel) } catch (_: Exception) {}
        stopForeground(true)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
