package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailUiState
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(field: Field, uiState: CalculatorDetailUiState, viewModel: CalculatorDetailViewModel) {
    val options = field.options ?: emptyList()
    val selectedOption = uiState.inputs[field.name] ?: options.firstOrNull()
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selectedOption.orEmpty(),
            onValueChange = {},
            label = { Text(field.name) },
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true), // Fix applied here
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                }
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        viewModel.updateInput(field.name, option)
                        expanded = false
                    }
                )
            }
        }
    }
}
