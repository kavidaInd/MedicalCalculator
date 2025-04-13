package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailUiState
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.util.sanitize
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DateField(
    field: Field,
    uiState: CalculatorDetailUiState,
    viewModel: CalculatorDetailViewModel
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()) }

    val key = sanitize(field.name)
    val currentValue = uiState.inputs[key]
    val selectedCalendar = remember {
        Calendar.getInstance().apply {
            currentValue?.let {
                runCatching {
                    time = dateFormat.parse(it) ?: Date()
                }
            }
        }
    }

    var dateText by remember { mutableStateOf(currentValue ?: dateFormat.format(Date())) }

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                selectedCalendar.set(year, month, dayOfMonth)
                val selectedDate = dateFormat.format(selectedCalendar.time)
                dateText = selectedDate
                viewModel.updateInput(key, selectedDate)
            },
            selectedCalendar.get(Calendar.YEAR),
            selectedCalendar.get(Calendar.MONTH),
            selectedCalendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    OutlinedTextField(
        value = dateText,
        onValueChange = {},
        label = { Text(field.name) },
        readOnly = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { datePickerDialog.show() },
        trailingIcon = {
            IconButton(onClick = { datePickerDialog.show() }) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Pick date"
                )
            }
        }
    )
}