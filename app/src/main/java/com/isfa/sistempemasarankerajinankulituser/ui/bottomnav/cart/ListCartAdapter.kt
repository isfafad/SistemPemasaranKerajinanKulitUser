package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig.Companion.BASE_URL
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.response.ItemsItemCart
import com.isfa.sistempemasarankerajinankulituser.databinding.ItemKeranjangBinding
import java.text.NumberFormat
import java.util.Locale

class ListCartAdapter : ListAdapter<ItemsItemCart, ListCartAdapter.MyViewHolder>(DIFF_CALLBACK){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemKeranjangBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)
    }

    class MyViewHolder(private val binding: ItemKeranjangBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ItemsItemCart) {
            binding.ivKeranjangProdukGambar.load(BASE_URL + "images/" + item.produk?.gambar) {
                placeholder(R.drawable.default_foto)
                error(R.drawable.error_image)
            }
            binding.ivKeranjangProdukNama.text = item.produk?.nama

            val formattedPrice = binding.root.context.getString(
                R.string.keranjang_string_format_harga_produk,
                item.produk?.harga?.let { formatRupiah(it) }
            )
            binding.ivKeranjangProdukHarga.text = formattedPrice

//            binding.btnHapusKeranjang.setOnClickListener{
//
//            }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ItemsItemCart>(){
            override fun areItemsTheSame(oldItem: ItemsItemCart, newItem: ItemsItemCart): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: ItemsItemCart, newItem: ItemsItemCart): Boolean {
                return oldItem == newItem
            }
        }
    }
}

private fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getInstance(Locale("id", "ID"))
    return formatter.format(harga)
}