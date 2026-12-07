package com.adnanturkyilmaz.myapplication.FotografCek

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.adnanturkyilmaz.myapplication.R
import com.bumptech.glide.Glide

class ImageFullActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_full)

        val imagePath=intent.getStringExtra("path")
        val imageName=intent.getStringExtra("name")
        val imagePathliste=intent.getStringExtra("pathlistesi")
        val imageNameliste=intent.getStringExtra("namelistesi")


        supportActionBar?.setTitle(imageName)

        Glide.with(this)
            .load(imagePath)
            .into(findViewById(R.id.imageView))

    }
}