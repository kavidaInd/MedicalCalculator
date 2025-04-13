package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailUiState
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.util.sanitize

@Composable
fun TextInputField(field: Field, uiState: CalculatorDetailUiState, viewModel: CalculatorDetailViewModel) {
    val key = sanitize(field.name)
    val hasUnits = field.unit?.isNotEmpty()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = uiState.inputs[key] ?: "",
            onValueChange = { viewModel.updateInput(key, it) },
            label = { Text(field.name) },
            modifier = Modifier.weight(if (hasUnits == true) 0.7f else 1.0f)
        )

        if (hasUnits == true) {
            UnitDropdownField(field, uiState, viewModel)
        }
    }
}
