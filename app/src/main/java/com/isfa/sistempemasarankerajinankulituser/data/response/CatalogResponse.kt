package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class CatalogResponse(

	@field:SerializedName("meta")
	val meta: MetaCatalog? = null,

	@field:SerializedName("results")
	val results: List<ResultsItemCatalog?>? = null
)

data class MetaCatalog(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ResultsItemCatalog(

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("nama")
	val nama: String? = null,

	@field:SerializedName("harga")
	val harga: Int? = null,

	@field:SerializedName("gambar")
	val gambar: String? = null,

	@field:SerializedName("kategori_id")
	val categoryId: Int? = null,
)
