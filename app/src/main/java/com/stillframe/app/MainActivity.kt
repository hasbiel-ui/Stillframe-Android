package com.stillframe.app

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private val preferences by lazy {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
    }
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var protectionSwitch: Switch
    private lateinit var statusText: TextView
    private lateinit var accessibilityButton: Button
    private lateinit var cancelButton: Button
    private var updatingSwitch = false
    private var disableCountdown: Runnable? = null
    private var secondsLeft = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(245, 245, 245)
        window.navigationBarColor = Color.rgb(245, 245, 245)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        setContentView(createContent())
        refreshUi()
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
    }

    override fun onDestroy() {
        disableCountdown?.let(handler::removeCallbacks)
        disableCountdown = null
        super.onDestroy()
    }

    private fun createContent(): View {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(245, 245, 245))
            isFillViewport = true
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(32))
        }
        scroll.addView(content)

        content.addView(TextView(this).apply {
            text = "Stillframe"
            textSize = 32f
            setTextColor(Color.rgb(25, 25, 25))
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        })
        content.addView(TextView(this).apply {
            text = "Pause the scroll. Keep the good stuff."
            textSize = 14f
            setTextColor(Color.rgb(95, 95, 95))
            setPadding(0, dp(6), 0, dp(28))
        })

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(Color.WHITE)
        }
        content.addView(card)

        card.addView(TextView(this).apply {
            text = "Perlindungan"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(30, 30, 30))
        })

        protectionSwitch = Switch(this).apply {
            text = "Aktifkan Stillframe"
            textSize = 16f
            setTextColor(Color.rgb(35, 35, 35))
            setPadding(0, dp(18), 0, dp(12))
            setOnCheckedChangeListener { _, checked ->
                if (updatingSwitch) return@setOnCheckedChangeListener
                if (checked) {
                    if (!isAccessibilityServiceEnabled()) {
                        preferences.edit().putBoolean(KEY_ENABLED, false).apply()
                        setSwitchChecked(false)
                        showAccessibilityDialog()
                    } else {
                        preferences.edit().putBoolean(KEY_ENABLED, true).apply()
                        refreshUi()
                    }
                } else if (disableCountdown != null) {
                    cancelDisableCountdown()
                } else if (preferences.getBoolean(KEY_ENABLED, false)) {
                    setSwitchChecked(true)
                    startDisableCountdown()
                }
            }
        }
        card.addView(protectionSwitch)

        statusText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.rgb(90, 90, 90))
            setPadding(0, dp(4), 0, dp(14))
        }
        card.addView(statusText)

        cancelButton = Button(this).apply {
            text = "Batalkan penonaktifan"
            visibility = View.GONE
            setOnClickListener { cancelDisableCountdown() }
        }
        card.addView(cancelButton)

        accessibilityButton = Button(this).apply {
            text = "Buka pengaturan Accessibility"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        content.addView(accessibilityButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(18) })

        content.addView(TextView(this).apply {
            text = "Cara kerja"
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(35, 35, 35))
            setPadding(0, dp(30), 0, dp(8))
        })
        content.addView(TextView(this).apply {
            text = "Saat perlindungan aktif, Stillframe mendeteksi TikTok dan mencoba mengenali layar Reels serta Shorts. Jika layar video pendek terdeteksi, ponsel akan kembali ke layar utama. TikTok diblokir pada tingkat aplikasi di versi awal ini."
            textSize = 14f
            setTextColor(Color.rgb(90, 90, 90))
        })
        content.addView(TextView(this).apply {
            text = "Privasi: pemeriksaan dilakukan langsung di perangkat. Stillframe tidak mengirim isi layar atau riwayat penggunaan ke server."
            textSize = 13f
            setTextColor(Color.rgb(110, 110, 110))
            setPadding(0, dp(18), 0, 0)
        })
        return scroll
    }

    private fun refreshUi() {
        if (!::protectionSwitch.isInitialized) return
        val enabled = preferences.getBoolean(KEY_ENABLED, false)
        val accessibilityEnabled = isAccessibilityServiceEnabled()
        if (disableCountdown == null) setSwitchChecked(enabled)
        accessibilityButton.visibility = if (accessibilityEnabled) View.GONE else View.VISIBLE
        if (disableCountdown == null) {
            statusText.text = when {
                !accessibilityEnabled -> "Layanan Accessibility belum aktif. Aktifkan melalui tombol pengaturan."
                enabled -> "Perlindungan aktif. TikTok diblokir; Reels dan Shorts menggunakan deteksi layar."
                else -> "Perlindungan nonaktif. Aktifkan sakelar untuk mulai."
            }
        }
    }

    private fun startDisableCountdown() {
        secondsLeft = 10
        cancelButton.visibility = View.VISIBLE
        updateCountdownText()
        val ticker = object : Runnable {
            override fun run() {
                secondsLeft -= 1
                if (secondsLeft <= 0) {
                    disableCountdown = null
                    preferences.edit().putBoolean(KEY_ENABLED, false).apply()
                    setSwitchChecked(false)
                    cancelButton.visibility = View.GONE
                    statusText.text = "Perlindungan nonaktif."
                } else {
                    updateCountdownText()
                    handler.postDelayed(this, 1_000L)
                }
            }
        }
        disableCountdown = ticker
        handler.postDelayed(ticker, 1_000L)
    }

    private fun updateCountdownText() {
        statusText.text = "Perlindungan tetap aktif. Penonaktifan dalam $secondsLeft detik. Ketuk sakelar lagi untuk membatalkan."
    }

    private fun cancelDisableCountdown() {
        disableCountdown?.let(handler::removeCallbacks)
        disableCountdown = null
        cancelButton.visibility = View.GONE
        setSwitchChecked(true)
        statusText.text = "Penonaktifan dibatalkan. Perlindungan tetap aktif."
    }

    private fun setSwitchChecked(checked: Boolean) {
        updatingSwitch = true
        protectionSwitch.isChecked = checked
        updatingSwitch = false
    }

    private fun showAccessibilityDialog() {
        AlertDialog.Builder(this)
            .setTitle("Aktifkan Accessibility")
            .setMessage("Agar Stillframe dapat mengenali aplikasi dan layar video pendek, aktifkan layanan Stillframe di pengaturan Accessibility Android. Pemeriksaan dilakukan secara lokal.")
            .setNegativeButton("Nanti", null)
            .setPositiveButton("Buka pengaturan") { _, _ ->
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
            .show()
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val expected = ComponentName(this, StillframeAccessibilityService::class.java)
            .flattenToString()
        return enabledServices.split(':').any {
            it.equals(expected, ignoreCase = true)
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val PREFS_NAME = "stillframe_prefs"
        private const val KEY_ENABLED = "protection_enabled"
    }
}
