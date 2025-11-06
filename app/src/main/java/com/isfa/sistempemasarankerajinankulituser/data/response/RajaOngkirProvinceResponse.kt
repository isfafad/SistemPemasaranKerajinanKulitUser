package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class RajaOngkirProvinceResponse(

	@field:SerializedName("data")
	val data: List<DataItemProvinsi?>? = null,

	@field:SerializedName("meta")
	val meta: MetaProvinsi? = null
)

data class DataItemProvinsi(

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("id")
	val id: Int? = null
)

data class MetaProvinsi(

	@field:SerializedName("code")
	val code: Int? = null,

	@field:SerializedName("message")
	val message: String? = null,

	@field:SerializedName("status")
	val status: String? = null
)
