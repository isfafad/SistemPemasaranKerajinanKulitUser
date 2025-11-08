package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class UploadProofOfPaymentResponse(

	@field:SerializedName("meta")
	val meta: MetaUpladProofOfPayment? = null,

	@field:SerializedName("results")
	val results: ResultsUpladProofOfPayment? = null
)

data class ResultsUpladProofOfPayment(

	@field:SerializedName("bukti_transfer")
	val buktiTransfer: String? = null,

	@field:SerializedName("order_id")
	val orderId: Int? = null,

	@field:SerializedName("status")
	val status: String? = null
)

data class MetaUpladProofOfPayment(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
