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
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.MedCalTheme
import com.vikasbhardwaj.medicalcalculator.presentation.util.sanitize

@Composable
fun RepeatableField(
    field: Field,
    uiState: CalculatorDetailUiState,
    viewModel: CalculatorDetailViewModel
) {
    MedCalTheme {
        val key = sanitize(field.name)

        var values by remember {
            mutableStateOf(
                (uiState.inputs[key] as? List<*>)?.filterIsInstance<String>()?.toMutableList() ?: mutableListOf("")
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Text(
                text = field.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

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
                        label = { Text("Entry ${index + 1}") },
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

                    Spacer(modifier = Modifier.width(8.dp))

                    if (values.size > 1) {
                        IconButton(
                            onClick = {
                                values.removeAt(index)
                                viewModel.updateInput(
                                    key,
                                    values.filter { it.isNotBlank() }.toString()
                                )
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Remove Entry ${index + 1}",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { values.add("") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add New Entry")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Another")
            }
        }
    }
}