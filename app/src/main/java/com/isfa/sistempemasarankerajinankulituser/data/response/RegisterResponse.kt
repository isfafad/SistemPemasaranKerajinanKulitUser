package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class RegisterResponse(

	@field:SerializedName("meta")
	val meta: MetaRegister? = null,

	@field:SerializedName("results")
	val results: ResultsRegister? = null
)

data class ResultsRegister(

	@field:SerializedName("email")
	val email: String? = null,

	@field:SerializedName("username")
	val username: String? = null
)

data class MetaRegister(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
