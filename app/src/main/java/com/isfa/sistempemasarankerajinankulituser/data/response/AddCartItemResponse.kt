package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class AddCartItemResponse(

	@field:SerializedName("meta")
	val meta: MetaAddCartItem? = null,

	@field:SerializedName("results")
	val results: ResultsAddCartItem? = null
)

data class ItemsItem(

	@field:SerializedName("keranjang_id")
	val keranjangId: Int? = null,

	@field:SerializedName("jumlah_item")
	val jumlahItem: Int? = null,

	@field:SerializedName("produk")
	val produk: Produk? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("produk_id")
	val produkId: Int? = null
)

data class MetaAddCartItem(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class Produk(

	@field:SerializedName("nama")
	val nama: String? = null,

	@field:SerializedName("harga")
	val harga: Int? = null,

	@field:SerializedName("berat_gram")
	val beratGram: Int? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("gambar")
	val gambar: String? = null
)

data class ResultsAddCartItem(

	@field:SerializedName("user_id")
	val userId: Int? = null,

	@field:SerializedName("jumlah_berat")
	val jumlahBerat: Int? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("items")
	val items: List<ItemsItem?>? = null,

	@field:SerializedName("total_sementara")
	val totalSementara: Int? = null
)
