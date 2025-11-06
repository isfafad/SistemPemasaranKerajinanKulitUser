package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsItemAllOrder
import com.isfa.sistempemasarankerajinankulituser.databinding.ItemStatusPesananBinding
import java.text.NumberFormat
import java.util.Locale
import androidx.recyclerview.widget.LinearLayoutManager

class ListOrderStatusAdapter : ListAdapter<ResultsItemAllOrder, ListOrderStatusAdapter.MyViewHolder>(DIFF_CALLBACK){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemStatusPesananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)
    }

    class MyViewHolder(private val binding: ItemStatusPesananBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ResultsItemAllOrder) {

            binding.ivPesananMasukId.text = binding.root.context.getString(R.string.id_order_default, item.id.toString())
            binding.ivContentPesananMasukTanggal.text = item.date
            binding.ivContentPesananMasukNamaUser.text = item.name
            binding.ivContentPesananMasukNoTelpUser.text = item.noHp
            binding.ivContentPesananMasukMetodePemb.text = item.metodePembayaran
            binding.ivContentOngkosKirim.text = if (item.totalOngkir == 0) "-" else item.totalOngkir.toString()

            if (item.metodePembayaran == "cod"){
                binding.tvPesananMasukAlamat.text = binding.root.context.getString(R.string.status_pesanan_isi_alamat)
            } else {
                binding.tvPesananMasukAlamat.text = "Alamat Netnot"
            }

            val formattedPrice = binding.root.context.getString(
                R.string.status_pesanan_string_format_total_harga,
                item.totalBayar?.let { formatRupiah(it) }
            )
            binding.tvPesananMasukTotalHarga.text = formattedPrice

            val idOrder = item.id

            val detailItems = item.itemPesanan ?: emptyList()
            val innerAdapter = ListDetailPesananAdapter(detailItems)
            binding.rvDetailPesanan.apply {
                layoutManager = LinearLayoutManager(binding.root.context, LinearLayoutManager.VERTICAL, false)
                adapter = innerAdapter
                setHasFixedSize(true)
            }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ResultsItemAllOrder>(){
            override fun areItemsTheSame(oldItem: ResultsItemAllOrder, newItem: ResultsItemAllOrder): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: ResultsItemAllOrder, newItem: ResultsItemAllOrder): Boolean {
                return oldItem == newItem
            }
        }
    }
}

private fun formatRupiah(harga: Int): String {
    val formatter = NumberFormat.getInstance(Locale("id", "ID"))
    return formatter.format(harga)
}