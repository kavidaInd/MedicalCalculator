package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailUiState
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.util.sanitize

@Composable
fun RepeatableField(
    field: Field,
    uiState: CalculatorDetailUiState,
    viewModel: CalculatorDetailViewModel
) {
    val key = sanitize(field.name)

    var values by remember {
        mutableStateOf(
            (uiState.inputs[key] as? List<*>)?.filterIsInstance<String>()?.toMutableList() ?: mutableListOf("")
        )
    }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp)) {

        Text(text = field.name, style = MaterialTheme.typography.titleMedium)

        values.forEachIndexed { index, value ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = {
                        values[index] = it
                        viewModel.updateInput(
                            key,
                            values.filter { it.isNotBlank() }.toString()
                        )
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Entry ${index + 1}") }
                )

                Spacer(modifier = Modifier.width(8.dp))

                if (values.size > 1) {
                    IconButton(onClick = {
                        values.removeAt(index)
                        viewModel.updateInput(
                            key,
                            values.filter { it.isNotBlank() }.toString()
                        )
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            values.add("")
        }) {
            Icon(Icons.Default.Add, contentDescription = "Add")
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Another")
        }
    }
}
