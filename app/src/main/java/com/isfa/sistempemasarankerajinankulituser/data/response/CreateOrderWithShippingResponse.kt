package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class CreateOrderWithShippingResponse(

    @field:SerializedName("meta")
    val meta: MetaOrderWithShipping? = null,

    @field:SerializedName("results")
    val results: ResultsOrderWithShipping? = null
)

data class MetaOrderWithShipping(

    @field:SerializedName("success")
    val success: Boolean? = null,

    @field:SerializedName("message")
    val message: String? = null
)

data class ResultsOrderWithShipping(

    @field:SerializedName("order_id")
    val orderId: Int? = null,
)