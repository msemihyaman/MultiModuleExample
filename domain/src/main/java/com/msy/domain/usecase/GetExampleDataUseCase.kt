package com.msy.domain.usecase

import com.msy.core.util.Resource
import com.msy.domain.model.ExampleDataModel
import com.msy.domain.repository.ExampleDataRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetExampleDataUseCase @Inject constructor(
    private val exampleDataRepository: ExampleDataRepository
) {
    fun getExampleData(): Flow<Resource<ExampleDataModel>> {
        return exampleDataRepository.getExampleData().map {
            if (it is Resource.Success) {
                val newData = it.data.copy(
                    description = it.data.description.uppercase()
                )
                Resource.Success(newData)
            } else {
                it
            }
        }
    }
}