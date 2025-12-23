package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class GetAllOrderResponse(

	@field:SerializedName("meta")
	val meta: MetaAllOrder? = null,

	@field:SerializedName("results")
	val results: List<ResultsItemAllOrder?>? = null
)

data class ResultsItemAllOrder(

	@field:SerializedName("date")
	val date: String? = null,

	@field:SerializedName("metode_pembayaran")
	val metodePembayaran: String? = null,

	@field:SerializedName("total_ongkir")
	val totalOngkir: Int? = null,

	@field:SerializedName("no_hp")
	val noHp: String? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("item_pesanan")
	val itemPesanan: List<ItemPesananItem?>? = null,

	@field:SerializedName("total_bayar")
	val totalBayar: Int? = null,

	@field:SerializedName("status")
	val status: String? = null,

	@field:SerializedName("alamat")
	val alamat: String? = null
)

data class ItemPesananItem(

	@field:SerializedName("jumlah")
	val jumlah: Int? = null,

	@field:SerializedName("harga_satuan")
	val hargaSatuan: Int? = null,

	@field:SerializedName("name")
	val name: String? = null
)

data class MetaAllOrder(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
