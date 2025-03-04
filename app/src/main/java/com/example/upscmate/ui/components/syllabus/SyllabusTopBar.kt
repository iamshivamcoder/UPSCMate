package com.example.upscmate.ui.components.syllabus

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

/**
* TopBar for syllabus screens with navigation and AI help button
*/
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusTopBar(
   title: String,
   navController: NavController,
   showAiHelp: Boolean = true,
   onNavigateBack: (() -> Unit)? = null
) {
   TopAppBar(
       title = { 
           Text(
               text = title, 
               maxLines = 1, 
               overflow = TextOverflow.Ellipsis,
               color = ThemeConfig.AppColors.study
           ) 
       },
       navigationIcon = {
           IconButton(onClick = { 
               onNavigateBack?.invoke() ?: navController.navigateUp() 
           }) {
               Icon(
                   imageVector = Icons.AutoMirrored.Filled.ArrowBack, 
                   contentDescription = "Back",
                   tint = ThemeConfig.AppColors.study
               )
           }
       },
       actions = {
           if (showAiHelp) {
               IconButton(onClick = { /* AI Help implementation */ }) {
                   Icon(
                       imageVector = Icons.Filled.AutoAwesome, 
                       contentDescription = "AI Help",
                       tint = ThemeConfig.AppColors.study
                   )
               }
           }
       },
       colors = TopAppBarDefaults.topAppBarColors(
           containerColor = MaterialTheme.colorScheme.surface
       )
   )
}