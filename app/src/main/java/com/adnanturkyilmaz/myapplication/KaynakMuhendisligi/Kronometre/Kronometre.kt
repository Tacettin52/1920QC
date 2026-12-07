package com.adnanturkyilmaz.myapplication.KaynakMuhendisligi.Kronometre

import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.Button
import android.widget.Chronometer
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.adnanturkyilmaz.myapplication.R

class kronometre : AppCompatActivity() {

    private lateinit var kronometre: Chronometer
    private lateinit var btnStart: Button
    private lateinit var btnPause: Button
    private lateinit var imageView: ImageView

    /** Duraklatıldığında geçen süre (ms). Ekran döndürülünce kaybolmasın diye kaydediliyor. */
    private var durdurulanSure = 0L
    private var calisiyor = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kronometre)

        kronometre = findViewById(R.id.kronemetre)
        btnStart = findViewById(R.id.btnStart)
        btnPause = findViewById(R.id.btnPause)
        imageView = findViewById(R.id.imageView)

        btnStart.setOnClickListener { baslat() }
        btnPause.setOnClickListener { duraklat() }
        findViewById<Button>(R.id.btnReset).setOnClickListener { sifirla() }

        savedInstanceState?.let {
            durdurulanSure = it.getLong("sure")
            kronometre.base = SystemClock.elapsedRealtime() - durdurulanSure
            if (it.getBoolean("calisiyor")) baslat()
        }
    }

    private fun baslat() {
        kronometre.base = SystemClock.elapsedRealtime() - durdurulanSure
        kronometre.start()
        calisiyor = true
        btnStart.visibility = View.GONE
        btnPause.visibility = View.VISIBLE
        imageView.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.pause))
    }

    private fun duraklat() {
        durdurulanSure = SystemClock.elapsedRealtime() - kronometre.base
        kronometre.stop()
        calisiyor = false
        btnPause.visibility = View.GONE
        btnStart.visibility = View.VISIBLE
        imageView.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.start))
    }

    private fun sifirla() {
        // Önceki sürümde base'e atama yapılmadığı için sıfırlama satırı etkisizdi.
        kronometre.stop()
        durdurulanSure = 0L
        calisiyor = false
        kronometre.base = SystemClock.elapsedRealtime()
        btnPause.visibility = View.GONE
        btnStart.visibility = View.VISIBLE
        imageView.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.start))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val sure = if (calisiyor) SystemClock.elapsedRealtime() - kronometre.base else durdurulanSure
        outState.putLong("sure", sure)
        outState.putBoolean("calisiyor", calisiyor)
    }

    //Tam ekran görünüm
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            WindowInsetsControllerCompat(window, window.decorView).apply {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
    }
}
