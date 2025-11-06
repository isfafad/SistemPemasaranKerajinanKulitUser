package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class CreateOrderWithCodResponse(

    @field:SerializedName("meta")
    val meta: MetaOrderWithCod? = null,

    @field:SerializedName("results")
    val results: ResultsOrderWithCod? = null
)

data class MetaOrderWithCod(

    @field:SerializedName("success")
    val success: Boolean? = null,

    @field:SerializedName("message")
    val message: String? = null
)

data class ResultsOrderWithCod(

    @field:SerializedName("order_id")
    val orderId: Int? = null,
)