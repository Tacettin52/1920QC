package com.adnanturkyilmaz.myapplication.FotografCek

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.databinding.ActivityGalleryBinding
import java.io.File

class GalleryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGalleryBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGalleryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val glnPath = intent.getStringExtra("Yol2")
        if (glnPath.isNullOrEmpty()) {
            finish()
            return
        }
        val files = File(glnPath).listFiles() ?: emptyArray()
        binding.viewPager.adapter = GalleryAdapter(files.reversedArray())
    }
    // Önceki onBackPressed, Kamera'yı klasör yolu olmadan açtığı için fotoğraflar "null/..." yoluna
    // kaydediliyordu. Varsayılan geri davranışı (açan ekrana dönmek) yeterli.
}
