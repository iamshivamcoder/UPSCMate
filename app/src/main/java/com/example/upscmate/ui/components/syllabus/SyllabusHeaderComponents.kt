package com.example.upscmate.ui.components.syllabus

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.common.text.SectionTitle
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Header and title components for syllabus screens
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusTopBar(
   title: String,
   onBackClicked: () -> Unit,
   navController: NavController? = null
) {
  TopAppBar(
      title = { 
          SectionTitle(
              text = title, 
              color = ThemeConfig.AppColors.study
          ) 
      },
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

/**
* Legacy version for backward compatibility
*/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusTopBar(
   title: String,
   navController: NavController
) {
   SyllabusTopBar(
       title = title,
       onBackClicked = { navController.navigateUp() }
   )
}