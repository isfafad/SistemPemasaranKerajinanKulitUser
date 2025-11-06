package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class GetShippingResponse(

	@field:SerializedName("meta")
	val meta: MetaGetShipping? = null,

	@field:SerializedName("results")
	val results: ResultsGetShipping? = null
)

data class ResultsGetShipping(

	@field:SerializedName("subtotal")
	val subtotal: Int? = null,

	@field:SerializedName("jumlah_berat")
	val jumlahBerat: Int? = null
)

data class MetaGetShipping(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
