package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.response.ResultsItemAllOrder
import com.isfa.sistempemasarankerajinankulituser.databinding.ItemStatusPesananBinding
import java.text.NumberFormat
import java.util.Locale
import androidx.recyclerview.widget.LinearLayoutManager
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus.viewpager.OrderListFragment

class ListOrderStatusAdapter(
    private val onResiClick: (ResultsItemAllOrder) -> Unit,
    private val onChatClick: (ResultsItemAllOrder) -> Unit,
    private val onBuktiTransferClick: (ResultsItemAllOrder) -> Unit
) : ListAdapter<ResultsItemAllOrder, ListOrderStatusAdapter.MyViewHolder>(DIFF_CALLBACK){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemStatusPesananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val user = getItem(position)
        holder.bind(user)

        holder.btnResi.setOnClickListener{
            onResiClick(user)
        }

        holder.btnChat.setOnClickListener {
            onChatClick(user)
        }

        holder.btnBuktiTransfer.setOnClickListener {
            onBuktiTransferClick(user)
        }
    }

    class MyViewHolder(private val binding: ItemStatusPesananBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ResultsItemAllOrder) {

            binding.ivPesananMasukId.text = binding.root.context.getString(R.string.id_order_default, item.id.toString())
            binding.ivContentPesananMasukTanggal.text = item.date
            binding.ivContentPesananMasukNamaUser.text = item.name
            binding.ivContentPesananMasukNoTelpUser.text = item.noHp
            binding.ivContentPesananMasukMetodePemb.text = item.metodePembayaran
            val formattedOngkirPrice = binding.root.context.getString(
                R.string.status_pesanan_ongkir,
                item.totalOngkir?.let { formatRupiah(it) }
            )
            binding.ivContentOngkosKirim.text = if (item.totalOngkir == 0) "-" else formattedOngkirPrice

            binding.statusPesanan.text = item.status

            if (item.metodePembayaran == "cod"){
                binding.tvPesananMasukAlamat.text = binding.root.context.getString(R.string.status_pesanan_isi_alamat)
            } else {
                binding.tvPesananMasukAlamat.text = item.alamat
            }

            val formattedPrice = binding.root.context.getString(
                R.string.status_pesanan_string_format_total_harga,
                item.totalBayar?.let { formatRupiah(it) }
            )
            binding.tvPesananMasukTotalHarga.text = formattedPrice

            binding.btnChat

            val idOrder = item.id

            binding.tvTindakanYangDilakukan.text = actionTaken(item.status)

            val detailItems = item.itemPesanan ?: emptyList()
            val innerAdapter = ListDetailPesananAdapter(detailItems)
            binding.rvDetailPesanan.apply {
                layoutManager = LinearLayoutManager(binding.root.context, LinearLayoutManager.VERTICAL, false)
                adapter = innerAdapter
                setHasFixedSize(true)
            }
        }

        val btnResi: Button = binding.btnResi
        val btnChat: Button = binding.btnChat
        val btnBuktiTransfer: Button = binding.btnBuktiTransfer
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

private fun actionTaken(status : String?) : String {
    return when (status) {
        "Menunggu Pertemuan Janji" -> "Silakan chat Admin terlebih dahulu untuk menyusun janji pertemuan"
        "Menunggu Pembayaran" -> "Silakan lakukan pembayaran via transfer, lalu upload bukti tersebut melalui tombol bukti transfer pada pesanan ini"
        "Menunggu Verifikasi Admin" -> "Mohon menunggu Admin memverifikasi pembayaran anda"
        "Sedang Dikemas" -> "Pesanan Anda sedang dikemas oleh Admin"
        "Pembayaran Gagal" -> "Pembayaran Anda Gagal, Silakan pesan lagi dengan melampirkan bukti yang valid"
        "Pengiriman" -> "Pesanan Anda sedang dikirim, silakan cek resi"
        "Gagal" -> "Pesanan Anda Gagal"
        "Diterima" -> "Pesanan Anda Diterima"
        else -> throw IllegalArgumentException("Status Tidak Diketahui")
    }
}
