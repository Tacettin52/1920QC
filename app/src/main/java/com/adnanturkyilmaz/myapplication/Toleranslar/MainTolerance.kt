package com.adnanturkyilmaz.myapplication.Toleranslar

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.R
import com.adnanturkyilmaz.myapplication.Toleranslar.en13920.Tolerans13920a
import com.google.android.material.snackbar.Snackbar

class MainTolerance : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_tolerance)

        findViewById<ImageView>(R.id.imageView9).setOnClickListener {
            startActivity(Intent(this, Tolerans13920a::class.java))
        }
        findViewById<ImageView>(R.id.imageView11).setOnClickListener {
            Snackbar.make(it, "Bu buton henüz aktif değildir.", Snackbar.LENGTH_SHORT).show()
        }
        findViewById<ImageView>(R.id.imageView12).setOnClickListener {
            Snackbar.make(it, "Bu buton henüz aktif değildir.", Snackbar.LENGTH_SHORT).show()
        }
    }
}
