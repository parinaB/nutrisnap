package com.nutrisnap.data.remote

import com.nutrisnap.data.remote.dto.UsdaSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface UsdaFdcApiService {

    @GET("v1/foods/search")
    suspend fun searchFoods(
        @Query("query") query: String,
        @Query("pageSize") pageSize: Int = 20,
        @Query("api_key") apiKey: String = "DEMO_KEY",
        @Query("dataType") dataType: String = "Foundation,SR Legacy"
    ): UsdaSearchResponse
}
