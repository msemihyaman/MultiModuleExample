package com.msy.presentation.exampleDataView

import com.msy.domain.model.ExampleDataModel

data class ExampleDataState (
    val isLoading: Boolean = false,
    val data: ExampleDataModel? = null,
    val error: String? = null
)
