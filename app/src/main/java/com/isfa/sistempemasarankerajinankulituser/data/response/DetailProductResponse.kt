package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class DetailProductResponse(

	@field:SerializedName("meta")
	val meta: MetaDetailProduct? = null,

	@field:SerializedName("results")
	val results: ResultsDetailProduct? = null
)

data class Kategori(

	@field:SerializedName("Nama")
	val nama: String? = null,

	@field:SerializedName("ID")
	val iD: Int? = null
)

data class Product(

	@field:SerializedName("Kategori")
	val kategori: Kategori? = null,

	@field:SerializedName("Gambar")
	val gambar: String? = null,

	@field:SerializedName("Nama")
	val nama: String? = null,

	@field:SerializedName("BeratGram")
	val beratGram: Int? = null,

	@field:SerializedName("KategoriID")
	val kategoriID: Int? = null,

	@field:SerializedName("Harga")
	val harga: Int? = null,

	@field:SerializedName("CreatedAt")
	val createdAt: String? = null,

	@field:SerializedName("Deskripsi")
	val deskripsi: String? = null,

	@field:SerializedName("Stok")
	val stok: Int? = null,

	@field:SerializedName("ID")
	val iD: Int? = null,

	@field:SerializedName("DeletedAt")
	val deletedAt: Any? = null,

	@field:SerializedName("UpdatedAt")
	val updatedAt: String? = null
)

data class ResultsDetailProduct(

	@field:SerializedName("product")
	val product: Product? = null,

	@field:SerializedName("recommendations")
	val recommendations: List<RecommendationsItem?>? = null
)

data class RecommendationsItem(

	@field:SerializedName("nama")
	val nama: String? = null,

	@field:SerializedName("harga")
	val harga: Int? = null,

	@field:SerializedName("similarity")
	val similarity: Any? = null,

	@field:SerializedName("product_id")
	val productId: Int? = null,

	@field:SerializedName("gambar")
	val gambar: String? = null
)

data class MetaDetailProduct(

	@field:SerializedName("success")
	val success: Boolean? = null,

	@field:SerializedName("message")
	val message: String? = null
)
