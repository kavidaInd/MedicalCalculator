package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailUiState
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.util.sanitize

@Composable
fun SliderField(
    field: Field,
    uiState: CalculatorDetailUiState,
    viewModel: CalculatorDetailViewModel
) {
    val key = sanitize(field.name)

    val min = field.min?.toFloat() ?: 0f
    val max = field.max?.toFloat() ?: 100f
    val step = field.step?.toFloat() ?: 1f
    val initialValue = uiState.inputs[key]?.toFloatOrNull() ?: min

    var sliderValue by remember { mutableFloatStateOf(initialValue.coerceIn(min, max)) }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp)) {

        Text(text = field.name)
        Spacer(modifier = Modifier.height(8.dp))

        Slider(
            value = sliderValue,
            onValueChange = {
                sliderValue = it
                viewModel.updateInput(key, it.toString())
            },
            valueRange = min..max,
            steps = ((max - min) / step).toInt().coerceAtLeast(0) - 1,
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "%.2f".format(sliderValue))
    }
}
