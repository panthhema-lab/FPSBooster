package com.boosterapp.fps

import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.boosterapp.fps.databinding.ActivityMainBinding
import java.net.InetAddress
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var apps: List<AppInfo>
    private lateinit var batteryInfo: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = object : Runnable {
        override fun run() {
            updateBatteryInfo()
            handler.postDelayed(this, 15000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        apps = BoosterUtils.getInstalledApps(this)
        binding.recyclerApps.layoutManager = LinearLayoutManager(this)
        binding.recyclerApps.adapter = AppListAdapter(apps.toMutableList())
        updateRamDisplay()
        addV2Controls()

        binding.buttonBoost.setOnClickListener { runBoost() }
        binding.switchGameMode.setOnCheckedChangeListener { _, enabled ->
            if (enabled && !BoosterUtils.isDndPermissionGranted(this)) {
                Toast.makeText(this, "Game Mode ke liye Do Not Disturb permission allow karein", Toast.LENGTH_LONG).show()
                BoosterUtils.requestDndPermission(this)
                binding.switchGameMode.isChecked = false
                return@setOnCheckedChangeListener
            }
            BoosterUtils.setGameMode(this, enabled)
            Toast.makeText(this, if (enabled) "Game Mode ON" else "Game Mode OFF", Toast.LENGTH_SHORT).show()
        }
        binding.buttonShortcutDisplay.setOnClickListener { BoosterUtils.openDisplaySettings(this) }
        binding.buttonShortcutBattery.setOnClickListener { BoosterUtils.openBatterySettings(this) }
        binding.buttonShortcutDeveloper.setOnClickListener {
            if (!BoosterUtils.openDeveloperOptions(this)) Toast.makeText(this, getString(R.string.developer_options_hidden), Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        updateRamDisplay()
        updateBatteryInfo()
        handler.removeCallbacks(refresh)
        handler.postDelayed(refresh, 15000L)
    }

    override fun onPause() {
        handler.removeCallbacks(refresh)
        super.onPause()
    }

    private fun addV2Controls() {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 8, 0, 8)
        }
        val gameHeader = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = android.view.Gravity.CENTER_VERTICAL }
        val gameIcon = ImageView(this)
        val iconDrawable = try {
            packageManager.getApplicationIcon("com.dts.freefireth")
        } catch (_: Exception) {
            resources.getDrawable(R.drawable.ic_launcher)
        }
        gameIcon.setImageDrawable(iconDrawable)
        gameHeader.addView(gameIcon, LinearLayout.LayoutParams(48, 48))
        gameHeader.addView(TextView(this).apply {
            text = "  NIKHIL GAME BOOSTER  •  GAME ASSISTANT"
            textSize = 15f
            setTextColor(resources.getColor(R.color.textWhite))
        }, LinearLayout.LayoutParams(-1, -2))
        panel.addView(gameHeader)
        batteryInfo = TextView(this).apply {
            textSize = 13f
            setTextColor(resources.getColor(R.color.textGray))
        }
        panel.addView(batteryInfo, LinearLayout.LayoutParams(-1, -2))
        val profiles = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        profiles.addView(makeButton("Power Saver") { BoosterUtils.openBatterySettings(this) }, weightParams())
        profiles.addView(makeButton("Balanced") {
            Toast.makeText(this, "Balanced: Android default performance settings", Toast.LENGTH_SHORT).show()
        }, weightParams())
        profiles.addView(makeButton("Pro Gamer") {
            runBoost()
            if (BoosterUtils.isDndPermissionGranted(this)) {
                binding.switchGameMode.isChecked = true
                BoosterUtils.setGameMode(this, true)
            } else {
                BoosterUtils.requestDndPermission(this)
                Toast.makeText(this, "DND permission allow karein, phir Game Mode enable karein", Toast.LENGTH_LONG).show()
            }
        }, weightParams())
        panel.addView(profiles)

        val games = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        games.addView(makeButton("Launch Free Fire") { launchFreeFire() }, weightParams())
        games.addView(makeButton("Ping Test") { pingTest() }, weightParams())
        panel.addView(games)

        val tools = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tools.addView(makeButton("Display / Touch") { BoosterUtils.openDisplaySettings(this) }, weightParams())
        tools.addView(makeButton("Screenshot / Record") {
            Toast.makeText(this, "Quick Settings panel se Screenshot ya Screen Record use karein.", Toast.LENGTH_LONG).show()
        }, weightParams())
        panel.addView(tools)

        val systemRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        systemRow.addView(makeButton("Wi-Fi Settings") { openSystemSettings(Settings.ACTION_WIFI_SETTINGS) }, weightParams())
        systemRow.addView(makeButton("Notifications") { openSystemSettings("android.settings.NOTIFICATION_SETTINGS") }, weightParams())
        panel.addView(systemRow)

        val gameAssistRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        gameAssistRow.addView(makeButton("Auto-Rotate") {
            Toast.makeText(this, "Quick Settings mein Auto-rotate toggle karein (orientation lock).", Toast.LENGTH_LONG).show()
        }, weightParams())
        gameAssistRow.addView(makeButton("Graphics / Touch") {
            Toast.makeText(this, "Game ke Settings mein Graphics/FPS aur Controls adjust karein; Android app touch sampling change nahi kar sakta.", Toast.LENGTH_LONG).show()
            BoosterUtils.openDisplaySettings(this)
        }, weightParams())
        panel.addView(gameAssistRow)
        panel.addView(makeButton("Start Floating Game Panel") { startFloatingPanel() }, LinearLayout.LayoutParams(-1, 50))
        val root = binding.root
        val position = root.indexOfChild(binding.buttonBoost)
        root.addView(panel, if (position >= 0) position + 1 else 2)
    }

    private fun startFloatingPanel() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Floating panel ke liye Display over other apps permission allow karein", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        val serviceIntent = Intent(this, FloatingGamePanelService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(serviceIntent) else startService(serviceIntent)
        Toast.makeText(this, "Floating Game Panel started — game open karke panel drag karein", Toast.LENGTH_LONG).show()
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun weightParams() = LinearLayout.LayoutParams(0, 46, 1f).apply {
        setMargins(2, 2, 2, 2)
    }

    private fun openSystemSettings(action: String) {
        try {
            startActivity(Intent(action))
        } catch (_: Exception) {
            Toast.makeText(this, "Settings screen unavailable on this Android version.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateBatteryInfo() {
        val status = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = status?.getIntExtra("level", -1) ?: -1
        val scale = status?.getIntExtra("scale", 100) ?: 100
        val rawTemp = status?.getIntExtra("temperature", -1) ?: -1
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else -1
        val temp = if (rawTemp >= 0) String.format("%.1f°C", rawTemp / 10f) else "N/A"
        if (::batteryInfo.isInitialized) {
            batteryInfo.text = "Battery: " + percent + "%  •  Temp: " + temp + "  •  Free RAM: " +
                BoosterUtils.formatBytes(BoosterUtils.getMemoryInfo(this).availMem)
        }
    }

    private fun launchFreeFire() {
        val packageNames = listOf("com.dts.freefireth", "com.dts.freefiremax")
        for (name in packageNames) {
            val launch = packageManager.getLaunchIntentForPackage(name)
            if (launch != null) {
                startActivity(launch)
                return
            }
        }
        Toast.makeText(this, "Free Fire installed nahi mila.", Toast.LENGTH_LONG).show()
    }

    private fun pingTest() {
        Toast.makeText(this, "Ping test running…", Toast.LENGTH_SHORT).show()
        thread {
            val start = System.currentTimeMillis()
            val message = try {
                if (InetAddress.getByName("1.1.1.1").isReachable(1200))
                    "Approx ping: " + (System.currentTimeMillis() - start) + " ms"
                else "Ping response nahi mila; Android/network ICMP block kar sakta hai."
            } catch (_: Exception) {
                "Ping test unavailable; network restriction ho sakti hai."
            }
            runOnUiThread { Toast.makeText(this, message, Toast.LENGTH_LONG).show() }
        }
    }

    private fun runBoost() {
        val before = BoosterUtils.getMemoryInfo(this).availMem
        val count = BoosterUtils.boostNow(this, apps)
        binding.recyclerApps.postDelayed({
            val after = BoosterUtils.getMemoryInfo(this).availMem
            updateRamDisplay()
            updateBatteryInfo()
            Toast.makeText(this, "Boost request: " + count + " background apps; RAM change approx. " +
                BoosterUtils.formatBytes((after - before).coerceAtLeast(0)), Toast.LENGTH_LONG).show()
        }, 600)
    }

    private fun updateRamDisplay() {
        val info = BoosterUtils.getMemoryInfo(this)
        binding.textRamStatus.text = "RAM free: " + BoosterUtils.formatBytes(info.availMem) +
            " / " + BoosterUtils.formatBytes(info.totalMem)
        binding.progressRam.progress = (100 - info.availMem * 100 / info.totalMem).toInt()
    }
}
