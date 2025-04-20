package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailUiState
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.util.sanitize

@Composable
fun NumberInputField(
    field: Field,
    uiState: CalculatorDetailUiState,
    viewModel: CalculatorDetailViewModel
) {
    val key = sanitize(field.name)
    val hasUnits = !field.unit.isNullOrEmpty()
    val input = uiState.inputs[key] ?: ""

    var isFocused by remember { mutableStateOf(false) }
    val shouldValidate = !isFocused || uiState.showValidationErrors
    val errorText = if (shouldValidate) getValidationError(input, field) else null

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = {
                    if (it.isEmpty() || it.matches(Regex("^[0-9]*\\.?[0-9]*$"))) {
                        viewModel.updateInput(key, it)
                    }
                },
                label = {
                    val labelText = buildString {
                        append(field.name)
                        if (field.min != null || field.max != null) {
                            append(" (")
                            if (field.min != null) append("min: ${field.min}")
                            if (field.min != null && field.max != null) append(", ")
                            if (field.max != null) append("max: ${field.max}")
                            append(")")
                        }
                    }
                    Text(labelText, style = MaterialTheme.typography.labelMedium)
                },
                isError = errorText != null,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(if (hasUnits) 0.7f else 1.0f)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                    },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    errorIndicatorColor = MaterialTheme.colorScheme.error,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onBackground,
                    errorLabelColor = MaterialTheme.colorScheme.error
                )
            )

            if (hasUnits) {
                UnitDropdownField(field, uiState, viewModel)
            }
        }

        errorText?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.Start)
            )
        }
    }
}

private fun getValidationError(input: String, field: Field): String? {
    if (input.isEmpty()) return "Value is required."

    val value = input.toFloatOrNull() ?: return "Invalid number."

    if (field.min != null && value < field.min) {
        return "Value must be ≥ ${field.min}"
    }

    if (field.max != null && value > field.max) {
        return "Value must be ≤ ${field.max}"
    }

    return null
}
