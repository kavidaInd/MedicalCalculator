package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    val numberRegex = Regex("^[0-9]*\\.?[0-9]*$")
    val input = uiState.inputs[key] ?: ""
    val showError = input.isNotEmpty() && !isValidNumber(input, field)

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
                    if (it.matches(numberRegex)) {
                        val number = it.toFloatOrNull()

                        val isValid = number != null && when {
                            field.min != null && number < field.min -> false
                            field.max != null && number > field.max -> false
                            else -> true
                        }

                        if (isValid || number == null) {
                            viewModel.updateInput(key, it)
                        }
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
                isError = showError,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(if (hasUnits) 0.7f else 1.0f),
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

        if (showError) {
            Text(
                text = "Value must be between ${field.min} and ${field.max}",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.Start)
            )
        }
    }
}

private fun isValidNumber(input: String, field: Field): Boolean {
    val number = input.toFloatOrNull()
    return number != null && (field.min == null || number >= field.min) && (field.max == null || number <= field.max)
}