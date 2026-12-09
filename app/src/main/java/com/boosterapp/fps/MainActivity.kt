package com.boosterapp.fps

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.os.Build
import android.widget.Toast
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.boosterapp.fps.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: AppListAdapter
    private var gameModeOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val apps = BoosterUtils.getInstalledApps(this).toMutableList()
        adapter = AppListAdapter(apps)
        binding.recyclerApps.layoutManager = LinearLayoutManager(this)
        binding.recyclerApps.adapter = adapter

        updateRamDisplay()

        binding.buttonFloatingPanel.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                val permissionIntent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivity(permissionIntent)
                Toast.makeText(this, "Allow display over other apps, then tap Floating Panel again", Toast.LENGTH_LONG).show()
            } else {
                startService(Intent(this, FloatingPanelService::class.java))
                Toast.makeText(this, "Floating Game Panel enabled", Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonBoost.setOnClickListener {
            runBoost(apps)
        }

        binding.switchGameMode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && !BoosterUtils.isDndPermissionGranted(this)) {
                Toast.makeText(
                    this,
                    "Game Mode ke liye 'Do Not Disturb' permission allow karein",
                    Toast.LENGTH_LONG
                ).show()
                BoosterUtils.requestDndPermission(this)
                binding.switchGameMode.isChecked = false
                return@setOnCheckedChangeListener
            }
            gameModeOn = isChecked
            BoosterUtils.setGameMode(this, isChecked)
            Toast.makeText(
                this,
                if (isChecked) "Game Mode ON — notifications silent" else "Game Mode OFF",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.switchPerformanceMode.setOnCheckedChangeListener { _, enabled ->
            if (enabled) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                val params = window.attributes
                params.screenBrightness = 1.0f
                window.attributes = params
                Toast.makeText(this, "Performance Mode ON — screen awake, brightness high", Toast.LENGTH_LONG).show()
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                val params = window.attributes
                params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                window.attributes = params
                Toast.makeText(this, "Performance Mode OFF", Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonShortcutDisplay.setOnClickListener {
            if (!BoosterUtils.openDisplaySettings(this)) {
                Toast.makeText(this, getString(R.string.shortcut_open_failed), Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonShortcutBattery.setOnClickListener {
            if (!BoosterUtils.openBatterySettings(this)) {
                Toast.makeText(this, getString(R.string.shortcut_open_failed), Toast.LENGTH_SHORT).show()
            }
        }

        binding.buttonShortcutDeveloper.setOnClickListener {
            if (!BoosterUtils.openDeveloperOptions(this)) {
                Toast.makeText(this, getString(R.string.developer_options_hidden), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun runBoost(apps: List<AppInfo>) {
        val before = BoosterUtils.getMemoryInfo(this).availMem
        val killedCount = BoosterUtils.boostNow(this, apps)

        binding.recyclerApps.postDelayed({
            val after = BoosterUtils.getMemoryInfo(this).availMem
            val freed = (after - before).coerceAtLeast(0)
            updateRamDisplay()
            Toast.makeText(
                this,
                "Boost complete: $killedCount apps band kiye, ~${BoosterUtils.formatBytes(freed)} RAM free hui",
                Toast.LENGTH_LONG
            ).show()
        }, 600)
    }

    private fun updateRamDisplay() {
        val info = BoosterUtils.getMemoryInfo(this)
        val avail = BoosterUtils.formatBytes(info.availMem)
        val total = BoosterUtils.formatBytes(info.totalMem)
        binding.textRamStatus.text = "RAM free: $avail / $total"
        val usedPercent = (100 - (info.availMem * 100 / info.totalMem)).toInt()
        binding.progressRam.progress = usedPercent
    }
}
