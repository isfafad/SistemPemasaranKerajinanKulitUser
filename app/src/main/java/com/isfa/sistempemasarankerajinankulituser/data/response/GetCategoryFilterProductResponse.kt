package com.isfa.sistempemasarankerajinankulituser.data.response

import com.google.gson.annotations.SerializedName

data class GetCategoryFilterProductResponse(

    @field:SerializedName("meta")
    val meta: MetaCatalog? = null,

    @field:SerializedName("results")
    val results: List<ResultsItemCatalog?>? = null
)