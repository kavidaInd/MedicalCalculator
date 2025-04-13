package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailUiState
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.util.sanitize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiSelectField(
    field: Field,
    uiState: CalculatorDetailUiState,
    viewModel: CalculatorDetailViewModel
) {
    val key = sanitize(field.name)
    val optionsMap = field.optionsValue ?: emptyMap()
    val options = optionsMap.keys.toList()

    var expanded by remember { mutableStateOf(false) }

    val selectedValues = remember(uiState.inputs[key]) {
        mutableStateListOf<String>().apply {
            val current = uiState.inputs[key]?.split(",")?.map { it.trim() } ?: emptyList()
            current.forEach { value ->
                val keyLabel = optionsMap.entries.find { it.value.toString() == value }?.key
                if (keyLabel != null) add(keyLabel)
            }
        }
    }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)) {

        Text(text = field.name, style = MaterialTheme.typography.labelLarge)

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            OutlinedTextField(
                value = selectedValues.joinToString(", "),
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                }
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    val isSelected = selectedValues.contains(option)

                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(option)
                            }
                        },
                        onClick = {
                            if (isSelected) {
                                selectedValues.remove(option)
                            } else {
                                selectedValues.add(option)
                            }
                            val selectedMapped = selectedValues.mapNotNull { optionsMap[it]?.toString() }
                            viewModel.updateInput(key, selectedMapped.joinToString(","))
                        }
                    )
                }
            }
        }
    }
}