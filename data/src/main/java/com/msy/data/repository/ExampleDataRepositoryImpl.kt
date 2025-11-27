package com.msy.data.repository

import androidx.compose.foundation.layout.Row
import com.msy.core.util.Resource
import com.msy.data.local.dao.ExampleDao
import com.msy.data.local.entitiy.ExampleEntity
import com.msy.data.remote.MultiModuleExampleApi
import com.msy.data.remote.dto.ExampleDataDTO
import com.msy.domain.model.ExampleDataModel
import com.msy.domain.repository.ExampleDataRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExampleDataRepositoryImpl @Inject constructor(
    private val api: MultiModuleExampleApi,
    private val dao: ExampleDao
) : ExampleDataRepository {
    override fun getExampleData(): Flow<Resource<ExampleDataModel>> = flow {
        val localDataList = dao.getExampleDataSnapshot()
        val cachedData = localDataList?.firstOrNull()

        if (cachedData != null) {
            val domainData = ExampleEntity.toDomain(cachedData)
            emit(Resource.Success(domainData))
        } else {
            emit(Resource.Loading())
        }

        try {
            val remoteDataResponse = api.getExampleData()
            val dataModel = ExampleDataDTO.toDomain(remoteDataResponse)
            dao.insertData(listOf(ExampleEntity.fromDomain(dataModel)))
        } catch (e: Exception) {
            val currentDomainData =
                if (cachedData != null) ExampleEntity.toDomain(cachedData) else null
            emit(
                Resource.Error(
                    message = e.localizedMessage ?: "An unexpected error occurred",
                    data = currentDomainData
                )
            )
        }

        emitAll(
            dao.getExampleData().map {
                if (it.isNotEmpty()) {
                    val domainData = ExampleEntity.toDomain(it.first())
                    Resource.Success(domainData)
                } else {
                    Resource.Error("No data available")
                }
            }
        )
    }
}

