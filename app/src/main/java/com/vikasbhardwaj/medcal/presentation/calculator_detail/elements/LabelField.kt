package com.vikasbhardwaj.medcal.presentation.calculator_detail.elements

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medcal.data.remote.dto.Field
import com.vikasbhardwaj.medcal.presentation.ui.theme.MedCalTheme

@Composable
fun LabelField(field: Field) {
    MedCalTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = field.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}