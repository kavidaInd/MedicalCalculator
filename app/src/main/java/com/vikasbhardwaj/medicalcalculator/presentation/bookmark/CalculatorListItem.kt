package com.vikasbhardwaj.medicalcalculator.presentation.bookmark

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorEntity

import androidx.compose.foundation.clickable

@Composable
fun CalculatorListItem(
    calculator: CalculatorEntity,
    isBookmarked: Boolean,
    onBookmarkClick: (CalculatorEntity) -> Unit,
    onItemClick: (CalculatorEntity) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onItemClick(calculator) }, // ✅ Make card clickable
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = calculator.name, style = MaterialTheme.typography.bodyLarge)
                Text(text = calculator.description, style = MaterialTheme.typography.bodyMedium)
            }

            IconButton(onClick = { onBookmarkClick(calculator) }) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark"
                )
            }
        }
    }
}
