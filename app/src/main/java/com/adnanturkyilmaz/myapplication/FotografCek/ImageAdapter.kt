package com.adnanturkyilmaz.myapplication.FotografCek

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.adnanturkyilmaz.myapplication.R
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import java.io.File

class ImageAdapter(
    private val context: Context,
    private val dosyalar: List<File>,
    private val klasorYolu: String
) : RecyclerView.Adapter<ImageAdapter.ImageViewHolder>() {

    class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val image: ImageView = itemView.findViewById(R.id.row_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.row_custom_recycler_item, parent, false)
        return ImageViewHolder(view)
    }

    override fun getItemCount(): Int = dosyalar.size

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val dosya = dosyalar[position]
        Glide.with(context)
            .load(dosya)
            .apply(RequestOptions().centerCrop())
            .into(holder.image)

        holder.image.setOnClickListener {
            // Tıklanan fotoğrafın sırası da gönderiliyor; önceden tam ekran hep ilk fotoğrafla açılıyordu.
            val intent = Intent(context, ImageFullActivitySingle::class.java)
            intent.putExtra("yol", klasorYolu)
            intent.putExtra("path", dosya.path)
            intent.putExtra("index", position)
            context.startActivity(intent)
        }
    }
}
