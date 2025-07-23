package com.example.upscmate.ui.components.common.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = color,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun PageHeader(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = color,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(vertical = 16.dp)
    )
}

@Composable
fun ContentSection(
    modifier: Modifier = Modifier,
    verticalSpacing: Int = 16,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing.dp)
    ) {
        content()
    }
}

@Composable
fun RowSection(
    modifier: Modifier = Modifier,
    horizontalSpacing: Int = 16,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing.dp)
    ) {
        content()
    }
}

@Composable
fun CardSection(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = color
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
    }
}

/**
 * A custom layout that arranges its children in a flow, similar to FlexBox in CSS.
 * Children will be placed in rows, wrapping to a new row when they don't fit.
 */
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalSpacing: Dp = 0.dp,
    verticalSpacing: Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val rows = mutableListOf<List<Placeable>>()
        var currentRow = mutableListOf<Placeable>()
        var currentRowWidth = 0

        measurables.forEach { measurable ->
            val placeable = measurable.measure(constraints.copy(minWidth = 0))

            if (currentRowWidth + placeable.width > constraints.maxWidth && currentRow.isNotEmpty()) {
                rows.add(currentRow)
                currentRow = mutableListOf()
                currentRowWidth = 0
            }

            currentRow.add(placeable)
            currentRowWidth += placeable.width + horizontalSpacing.roundToPx()
        }

        if (currentRow.isNotEmpty()) {
            rows.add(currentRow)
        }

        val width = constraints.maxWidth
        val totalRowsHeight = rows.sumOf { row ->
            row.maxOf { it.height } + verticalSpacing.roundToPx()
        } - verticalSpacing.roundToPx() // Subtract last spacing

        // Calculate the total height based on constraints
        val height = constraints.maxHeight.coerceAtLeast(totalRowsHeight)

        layout(width, height) {
            var y = when (verticalArrangement) {
                Arrangement.Top -> 0
                Arrangement.Center -> (height - totalRowsHeight) / 2
                Arrangement.Bottom -> height - totalRowsHeight
                else -> 0
            }

            rows.forEach { row ->
                var x = when (horizontalArrangement) {
                    Arrangement.Start -> 0
                    Arrangement.Center -> (width - row.sumOf { it.width } - (row.size - 1) * horizontalSpacing.roundToPx()) / 2
                    Arrangement.End -> width - row.sumOf { it.width } - (row.size - 1) * horizontalSpacing.roundToPx()
                    else -> 0
                }

                val rowHeight = row.maxOf { it.height }
                row.forEach { placeable ->
                    placeable.place(x, y)
                    x += placeable.width + horizontalSpacing.roundToPx()
                }

                y += rowHeight + verticalSpacing.roundToPx()
            }
        }
    }
}