package com.msy.domain.repository

import com.msy.core.util.Resource
import com.msy.domain.model.ExampleDataModel
import kotlinx.coroutines.flow.Flow

interface ExampleDataRepository {
    fun getExampleData(): Flow<Resource<ExampleDataModel>>
}
