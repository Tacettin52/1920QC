package com.adnanturkyilmaz.myapplication.KaynakMuhendisligi.IsiGirdisiHesapla

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.KaynakMuhendisligi.Kronometre.kronometre
import com.adnanturkyilmaz.myapplication.R

class kayMuhUyg : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kay_muh_uyg)

        findViewById<ImageView>(R.id.imageView4).setOnClickListener {
            startActivity(Intent(this, isiGirdisiHesapla::class.java))
        }
        findViewById<ImageView>(R.id.imageView5).setOnClickListener {
            startActivity(Intent(this, kronometre::class.java))
        }
    }
}
