package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class GetReceiptShippingResponse(

	@field:SerializedName("meta")
	val meta: MetaGetReceiptShipping? = null,

	@field:SerializedName("results")
	val results: ResultsGetReceiptShipping? = null
)

data class MetaGetReceiptShipping(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)

data class ResultsGetReceiptShipping(

	@field:SerializedName("no_resi")
	val noResi: String? = null,

	@field:SerializedName("foto_resi")
	val fotoResi: String? = null,

	@field:SerializedName("tanggal")
	val tanggal: String? = null,

	@field:SerializedName("fullname")
	val fullname: String? = null,

	@field:SerializedName("total_bayar")
	val totalBayar: Int? = null
)
