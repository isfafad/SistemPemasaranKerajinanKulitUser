package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class SaveDeviceToken(

    @field:SerializedName("meta")
    val meta: MetaSaveDeviceToken? = null,
)

data class MetaSaveDeviceToken(

    @field:SerializedName("success")
    val success: Boolean? = null,

    @field:SerializedName("message")
    val message: String? = null
)
