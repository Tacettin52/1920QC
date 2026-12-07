package com.adnanturkyilmaz.myapplication.FotografCek

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.adnanturkyilmaz.myapplication.databinding.ActivityImageFullSingleBinding
import java.io.File

class ImageFullActivitySingle : AppCompatActivity() {
    private lateinit var binding: ActivityImageFullSingleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageFullSingleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val klasor = intent.getStringExtra("yol")
        if (klasor.isNullOrEmpty()) {
            finish()
            return
        }

        // Galeri ile aynı sıralı liste.
        val dosyalar = Galeri.dosyalariTopla(File(klasor))
        binding.viewPager.adapter = ImageFullAdapter(ArrayList(dosyalar))

        // Tıklanan fotoğrafı bul: önce yoluna göre, bulunamazsa gelen sıraya göre.
        val secilenYol = intent.getStringExtra("path")
        val index = dosyalar.indexOfFirst { it.path == secilenYol }
            .takeIf { it >= 0 } ?: intent.getIntExtra("index", 0)
        if (savedInstanceState == null && index in dosyalar.indices) {
            binding.viewPager.setCurrentItem(index, false)
        }
    }
}
