package com.msy.presentation.exampleDataView.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.msy.presentation.exampleDataView.ExampleDataState
import com.msy.presentation.exampleDataView.ExampleDataViewModel

@Composable
fun ExampleDataView(
    viewModel: ExampleDataViewModel = hiltViewModel()
) {
    ExampleDataViewContent(
        getExampleDataState = viewModel.exampleDataState.collectAsState(),
        getExampleData = { viewModel.getExampleData() }
    )
}

@Composable
private fun ExampleDataViewContent(
    getExampleDataState: State<ExampleDataState>,
    getExampleData: () -> Unit = { }
) {
    Column(
        modifier = Modifier.statusBarsPadding()
    ) {
        when {
            getExampleDataState.value.isLoading -> {
                Text(text = "Loading...")
            }

            getExampleDataState.value.error != null -> {
                Text(text = getExampleDataState.value.error!!)
            }

            getExampleDataState.value.data != null -> {
                Text(text = getExampleDataState.value.data.toString())
            }
        }

        Button(
            onClick = {
                getExampleData()
            },
            modifier = Modifier
        ) {
            Text(text = "Fetch Example Data")
        }
    }

}

@Preview
@Composable
private fun ExampleDataView() {
    ExampleDataViewContent(
        getExampleDataState = remember { mutableStateOf(ExampleDataState()) }
    )
}