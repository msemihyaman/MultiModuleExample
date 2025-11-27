package com.msy.presentation.exampleDataView

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msy.core.util.Resource
import com.msy.domain.usecase.GetExampleDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExampleDataViewModel @Inject constructor(
    private val getExampleDataUseCase: GetExampleDataUseCase
) : ViewModel() {
    private val _exampleDataState = MutableStateFlow(ExampleDataState())
    val exampleDataState = _exampleDataState.asStateFlow()

    init {
        getExampleData()
    }

    fun getExampleData() {
        getExampleDataUseCase.getExampleData().onEach { resource ->
            when (resource) {
                is Resource.Loading -> {
                    _exampleDataState.update {
                        it.copy(isLoading = true)
                    }
                }

                is Resource.Success -> {
                    _exampleDataState.update {
                        it.copy(
                            isLoading = false,
                            data = resource.data,
                            error = null
                        )
                    }
                }

                is Resource.Error -> {
                    _exampleDataState.update {
                        it.copy(
                            isLoading = false,
                            error = resource.message,
                            data = resource.data
                        )
                    }
                }
            }
        }.launchIn(viewModelScope)
    }
}
