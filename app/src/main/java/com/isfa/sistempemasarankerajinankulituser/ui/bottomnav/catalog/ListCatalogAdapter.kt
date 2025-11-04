package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.catalog

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig.Companion.BASE_URL
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsItemCatalog
import com.isfa.sistempemasarankerajinankulituser.databinding.ItemCatalogBinding
import coil.load
import com.isfa.sistempemasarankerajinankulituser.R
import java.text.NumberFormat
import java.util.Locale

class ListCatalogAdapter : ListAdapter<ResultsItemCatalog, ListCatalogAdapter.MyViewHolder>(DIFF_CALLBACK){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemCatalogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)
    }

    class MyViewHolder(private val binding: ItemCatalogBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ResultsItemCatalog) {
            binding.ivItemImgProduct.load(BASE_URL + "images/" + item.gambar) {
                placeholder(R.drawable.default_foto)
                error(R.drawable.error_image)
            }
            binding.tvItemNameProduct.text = item.nama
            val formattedPrice = binding.root.context.getString(
                R.string.catalog_string_format_harga_produk,
                item.harga?.let { formatRupiah(it) }
            )
            binding.tvItemPriceProduct.text = formattedPrice

            Log.d("ListCatalogAdapter", "Gambar URL: ${BASE_URL + "images/" + item.gambar}")
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ResultsItemCatalog>(){
            override fun areItemsTheSame(oldItem: ResultsItemCatalog, newItem: ResultsItemCatalog): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: ResultsItemCatalog, newItem: ResultsItemCatalog): Boolean {
                return oldItem == newItem
            }
        }
    }
}

private fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getInstance(Locale("id", "ID"))
    return formatter.format(harga)
}