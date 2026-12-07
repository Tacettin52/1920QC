package com.adnanturkyilmaz.myapplication.FotografCek


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.adnanturkyilmaz.myapplication.R
import com.adnanturkyilmaz.myapplication.databinding.ActivityImageFullBinding
import com.bumptech.glide.Glide

import java.io.File


class ImageFullAdapter(private val fileArray: ArrayList<File>):
    RecyclerView.Adapter<ImageFullAdapter.ViewHolder>() {



    class ViewHolder(private val binding:ActivityImageFullBinding ) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(file: File) {
            Glide.with(binding.root).load(file).into(binding.imageView)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        return ViewHolder(ActivityImageFullBinding.inflate(layoutInflater, parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(fileArray[position])
    }

    override fun getItemCount(): Int {
        return fileArray.size
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }


}