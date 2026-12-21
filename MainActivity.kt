package com.xsettings.optimizer

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : Activity() {
    private val requestCode = 4102
    private lateinit var status: TextView
    private lateinit var output: TextView
    private lateinit var dpiInput: EditText
    private lateinit var widthInput: EditText
    private lateinit var heightInput: EditText
    private lateinit var hzSpinner: Spinner
    private lateinit var pointerSeek: SeekBar

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { code, grantResult ->
        if (code == requestCode) updateStatus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        buildUi()
        updateStatus()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }

    private fun buildUi() {
        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 30)
            setBackgroundColor(Color.rgb(13, 13, 17))
        }
        scroll.addView(page)
        setContentView(scroll)

        page.addView(label("X-SETINGS", 30, Color.rgb(255, 55, 70)))
        page.addView(label("NO ROOT  •  SHIZUKU  •  WIRELESS ADB", 12, Color.LTGRAY))
        status = label("Memeriksa Shizuku…", 14, Color.WHITE)
        status.setPadding(0, 18, 0, 18)
        page.addView(status)
        page.addView(actionButton("IZINKAN SHIZUKU", Color.rgb(190, 35, 48)) { requestShizuku() })

        page.addView(section("CUSTOM RESOLUTION / DPI"))
        dpiInput = edit("DPI (contoh 420)")
        widthInput = edit("Lebar resolusi (kosongkan jika tidak diubah)")
        heightInput = edit("Tinggi resolusi (kosongkan jika tidak diubah)")
        page.addView(dpiInput)
        page.addView(widthInput)
        page.addView(heightInput)
        page.addView(actionButton("APPLY DISPLAY", Color.rgb(190, 35, 48)) { applyDisplay() })
        page.addView(actionButton("RESET DISPLAY DEFAULT", Color.DKGRAY) {
            runShizuku("wm size reset; wm density reset")
        })

        page.addView(section("REFRESH RATE"))
        val rates = listOf("Auto / sistem", "60 Hz", "90 Hz", "120 Hz", "144 Hz")
        hzSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, rates)
        }
        page.addView(hzSpinner)
        page.addView(actionButton("APPLY REFRESH RATE", Color.rgb(190, 35, 48)) { applyRefreshRate() })
        page.addView(actionButton("RESET REFRESH RATE", Color.DKGRAY) {
            runShizuku("settings delete system peak_refresh_rate; settings delete system min_refresh_rate")
        })

        page.addView(section("POINTER SPEED"))
        page.addView(label("Rentang Android: -7 sampai 7", 12, Color.LTGRAY))
        pointerSeek = SeekBar(this).apply {
            max = 14
            progress = 12
        }
        page.addView(pointerSeek)
        page.addView(actionButton("APPLY POINTER SPEED", Color.rgb(190, 35, 48)) {
            val value = pointerSeek.progress - 7
            runShizuku("settings put system pointer_speed $value")
        })

        page.addView(section("RAM MONITOR"))
        page.addView(actionButton("LIHAT INFO RAM", Color.rgb(45, 75, 110)) {
            runShizuku("cat /proc/meminfo | head -n 8")
        })
        page.addView(label("Catatan: Android mengelola RAM otomatis. Aplikasi tidak memaksa menghentikan proses sistem.", 12, Color.LTGRAY))

        page.addView(section("BACKGROUND APK"))
        page.addView(actionButton("HITAM", Color.DKGRAY) { page.setBackgroundColor(Color.rgb(13, 13, 17)) })
        page.addView(actionButton("MERAH GELAP", Color.rgb(100, 20, 30)) { page.setBackgroundColor(Color.rgb(35, 8, 12)) })
        page.addView(actionButton("BIRU GELAP", Color.rgb(25, 55, 100)) { page.setBackgroundColor(Color.rgb(8, 16, 35)) })
        page.addView(actionButton("UNGU GELAP", Color.rgb(75, 35, 100)) { page.setBackgroundColor(Color.rgb(22, 10, 35)) })

        page.addView(section("HASIL PERINTAH"))
        output = label("Belum ada perintah dijalankan.", 12, Color.LTGRAY)
        output.setPadding(0, 8, 0, 20)
        page.addView(output)
    }

    private fun label(text: String, size: Float, color: Int) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
    }

    private fun section(text: String) = TextView(this).apply {
        this.text = text
        textSize = 16f
        setTextColor(Color.rgb(255, 75, 85))
        setPadding(0, 24, 0, 8)
    }

    private fun edit(hintText: String) = EditText(this).apply {
        hint = hintText
        setHintTextColor(Color.GRAY)
        setTextColor(Color.WHITE)
        textSize = 14f
        setSingleLine(true)
        setPadding(12, 10, 12, 10)
        setBackgroundColor(Color.rgb(35, 35, 42))
    }

    private fun actionButton(text: String, color: Int, action: () -> Unit) = Button(this).apply {
        this.text = text
        setTextColor(Color.WHITE)
        setBackgroundColor(color)
        isAllCaps = false
        gravity = Gravity.CENTER
        setOnClickListener { action() }
    }

    private fun updateStatus() {
        val ready = try { Shizuku.pingBinder() } catch (_: Exception) { false }
        status.text = if (!ready) {
            "Shizuku belum aktif. Aktifkan Wireless Debugging dan mulai Shizuku."
        } else if (Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            "Shizuku aktif • izin sudah diberikan"
        } else {
            "Shizuku aktif • izin aplikasi belum diberikan"
        }
    }

    private fun requestShizuku() {
        if (!Shizuku.pingBinder()) {
            status.text = "Shizuku belum berjalan. Buka aplikasi Shizuku, pasangkan Wireless Debugging, lalu Start."
            return
        }
        if (Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            updateStatus()
        } else {
            Shizuku.requestPermission(requestCode)
        }
    }

    private fun applyDisplay() {
        val commands = mutableListOf<String>()
        val dpi = dpiInput.text.toString().trim()
        val w = widthInput.text.toString().trim()
        val h = heightInput.text.toString().trim()

        if (dpi.isNotEmpty()) {
            val value = dpi.toIntOrNull()
            if (value == null || value !in 100..1000) {
                output.text = "DPI harus berupa angka 100–1000."
                return
            }
            commands.add("wm density $value")
        }
        if (w.isNotEmpty() || h.isNotEmpty()) {
            val width = w.toIntOrNull()
            val height = h.toIntOrNull()
            if (width == null || height == null || width !in 320..10000 || height !in 320..10000) {
                output.text = "Isi lebar dan tinggi dengan angka valid, atau kosongkan keduanya."
                return
            }
            commands.add("wm size ${width}x${height}")
        }
        if (commands.isEmpty()) {
            output.text = "Masukkan DPI atau lebar dan tinggi resolusi."
            return
        }
        runShizuku(commands.joinToString(" && "))
    }

    private fun applyRefreshRate() {
        val selected = hzSpinner.selectedItem.toString()
        if (selected.startsWith("Auto")) {
            runShizuku("settings delete system peak_refresh_rate; settings delete system min_refresh_rate")
            return
        }
        val hz = selected.substringBefore(" ").toIntOrNull() ?: return
        runShizuku("settings put system peak_refresh_rate $hz; settings put system min_refresh_rate $hz")
    }

    private fun runShizuku(command: String) {
        if (!Shizuku.pingBinder()) {
            output.text = "Shizuku tidak aktif. Jalankan Shizuku melalui Wireless Debugging."
            return
        }
        if (Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            output.text = "Berikan izin Shizuku terlebih dahulu."
            requestShizuku()
            return
        }
        Thread {
            val result = try {
                @Suppress("DEPRECATION")
                val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
                val stdout = BufferedReader(InputStreamReader(process.inputStream)).readText()
                val stderr = BufferedReader(InputStreamReader(process.errorStream)).readText()
                val code = process.waitFor()
                "Exit code: $code\n${stdout}\n${stderr}".trim()
            } catch (e: Exception) {
                "Gagal menjalankan perintah: ${e.message}"
            }
            runOnUiThread { output.text = result.ifBlank { "Perintah selesai." } }
        }.start()
    }
}
