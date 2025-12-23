package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class DeleteCartItemResponse(

	@field:SerializedName("meta")
	val meta: MetaAddCartItem? = null,
)

data class MetaDeleteCartItem(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)


