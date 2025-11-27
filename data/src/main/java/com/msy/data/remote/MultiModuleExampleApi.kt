package com.msy.data.remote

import com.msy.data.remote.dto.ExampleDataDTO
import retrofit2.http.GET

interface MultiModuleExampleApi {
    @GET("/data")
    suspend fun getExampleData(): ExampleDataDTO
}
