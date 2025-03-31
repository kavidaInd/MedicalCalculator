package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailUiState
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailViewModel

@Composable
fun SwitchField(field: Field, uiState: CalculatorDetailUiState, viewModel: CalculatorDetailViewModel) {
    val checked = uiState.inputs[field.name]?.equals("true", ignoreCase = true) ?: false

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = field.name, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = { isChecked ->
                viewModel.updateInput(field.name, isChecked.toString())
            }
        )
    }
}
