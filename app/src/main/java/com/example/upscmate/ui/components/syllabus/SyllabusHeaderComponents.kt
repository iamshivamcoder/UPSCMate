package com.example.upscmate.ui.components.syllabus

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import com.example.upscmate.ui.components.common.text.SectionHeader
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Header and title components for syllabus screens
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StandardTopBar(title: String, onBackClicked: () -> Unit) {
    TopAppBar(
        title = { SectionHeader(title = title, color = ThemeConfig.AppColors.study) },
        navigationIcon = {
            IconButton(onClick = onBackClicked) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = ThemeConfig.AppColors.study
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}
