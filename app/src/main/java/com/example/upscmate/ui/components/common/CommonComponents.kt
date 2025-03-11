package com.example.upscmate.ui.components.common

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig


@Composable
fun SectionHeader(
   title: String,
   modifier: Modifier = Modifier,
   color: Color = ThemeConfig.AppColors.study
) {
   Text(
       text = title,
       style = MaterialTheme.typography.titleLarge,
       color = color,
       modifier = modifier.padding(16.dp)
   )
}

@Composable
fun LoadingIndicator(
   modifier: Modifier = Modifier,
   color: Color = ThemeConfig.AppColors.focus
) {
   CircularProgressIndicator(
       modifier = modifier,
       color = color
   )
}