package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class EditProfileResponse(

	@field:SerializedName("meta")
	val meta: MetaEditProfile? = null
)

data class MetaEditProfile(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
