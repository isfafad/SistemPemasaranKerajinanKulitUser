package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageButton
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

class ListCartAdapter(
    private val onPlusClick: (ItemsItemCart) -> Unit,
    private val onMinusClick: (ItemsItemCart) -> Unit,
    private val onDeleteClick : (ItemsItemCart) -> Unit,
) : ListAdapter<ItemsItemCart, ListCartAdapter.MyViewHolder>(DIFF_CALLBACK){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemKeranjangBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)

        holder.btnPlus.setOnClickListener{
            onPlusClick(user)
        }

        holder.btnMinus.setOnClickListener {
            onMinusClick(user)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(user)
        }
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

            binding.tvJumlah.text = item.jumlahItem.toString()
        }

        val btnPlus: ImageButton = binding.btnPlus
        val btnMinus: ImageButton = binding.btnMinus
        val btnDelete: ImageButton = binding.btnHapusKeranjang
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ItemsItemCart>(){
            override fun areItemsTheSame(oldItem: ItemsItemCart, newItem: ItemsItemCart): Boolean {
                // Gunakan ID unik untuk membandingkan item yang sama
                return oldItem.id == newItem.id // atau field ID yang sesuai
            }

            override fun areContentsTheSame(oldItem: ItemsItemCart, newItem: ItemsItemCart): Boolean {
                // Hanya bandingkan field yang bisa berubah
                return oldItem.jumlahItem == newItem.jumlahItem &&
                       oldItem.produk?.nama == newItem.produk?.nama &&
                       oldItem.produk?.harga == newItem.produk?.harga
            }
        }
    }
}

private fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getInstance(Locale("id", "ID"))
    return formatter.format(harga)
}