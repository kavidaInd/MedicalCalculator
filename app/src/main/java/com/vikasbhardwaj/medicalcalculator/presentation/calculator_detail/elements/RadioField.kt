package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailUiState
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailViewModel

@Composable
fun RadioField(field: Field, uiState: CalculatorDetailUiState, viewModel: CalculatorDetailViewModel) {
    val options = field.options ?: emptyList()
    val selected = uiState.inputs[field.name] ?: options.firstOrNull()

    Column {
        Text(text = field.name)
        options.forEach { option ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = option == selected,
                    onClick = { viewModel.updateInput(field.name, option) }
                )
                Text(text = option)
            }
        }
    }
}
