package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class RajaOngkirCityResponse(

	@field:SerializedName("data")
	val data: List<DataItemCity?>? = null,

	@field:SerializedName("meta")
	val meta: MetaCity? = null
)

data class DataItemCity(

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("id")
	val id: Int? = null,

	@field:SerializedName("zip_code")
	val zipCode: String? = null
)

data class MetaCity(

	@field:SerializedName("code")
	val code: Int? = null,

	@field:SerializedName("message")
	val message: String? = null,

	@field:SerializedName("status")
	val status: String? = null
)
