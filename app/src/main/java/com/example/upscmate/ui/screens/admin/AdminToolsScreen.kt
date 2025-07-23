package com.example.upscmate.ui.screens.admin

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.profile.SectionHeader
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Admin screen with utilities for app management
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminToolsScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Tools") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = ThemeConfig.AppColors.study,
                    navigationIconContentColor = ThemeConfig.AppColors.study
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Administrator Utilities",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ThemeConfig.AppColors.study
            )

            Text(
                text = "These tools are for administration purposes only.",
                style = MaterialTheme.typography.bodyLarge
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Syllabus Tools Section
            SectionHeader(
                title = "Syllabus Tools",
                color = ThemeConfig.AppColors.study
            )

            Row(
                modifier = Modifier.padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.study,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("Tools for managing syllabus content", style = MaterialTheme.typography.bodyMedium)
            }

            AdminActionButton(
                title = "Syllabus Format Converter",
                description = "Convert syllabus JSON files from old format to new attribute-based format",
                onClick = {
                   try {
                       // Try to launch the activity
                       val intent = Intent(context, SyllabusConverterActivity::class.java)
                       intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                       context.startActivity(intent)
                   } catch (_: Exception) {
                       // Fallback if activity is not available
                       Toast.makeText(
                           context,
                           "Syllabus conversion feature is under development",
                           Toast.LENGTH_SHORT
                       ).show()

                       // Show toast message explaining the demonstration
                       Toast.makeText(
                           context,
                           "Showing attribute-based topic display demo",
                           Toast.LENGTH_SHORT
                       ).show()

                       // Always navigate directly to a World History topic - which we know exists
                       navController.navigate("topic_detail/1000001")
                   }
               }
            )

            AdminActionButton(
               title = "Syllabus Editor",
               description = "Add, edit, or remove syllabus content and attributes",
               onClick = {
                   try {
                       // Try to launch the editor activity
                       val intent = Intent(context, SyllabusEditorActivity::class.java)
                       context.startActivity(intent)
                   } catch (_: Exception) {
                       // Fallback if activity is not available
                       Toast.makeText(
                           context,
                           "Syllabus editor will be available in the next update",
                           Toast.LENGTH_SHORT
                       ).show()
                   }
               }
           )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // System Tools Section
            SectionHeader(
                title = "System Tools",
                color = ThemeConfig.AppColors.study
            )

            Row(
                modifier = Modifier.padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = ThemeConfig.AppColors.study,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text("System maintenance tools", style = MaterialTheme.typography.bodyMedium)
            }

            AdminActionButton(
                title = "Clear App Cache",
                description = "Clear cached data from the application",
                onClick = {
                   try {
                       context.cacheDir.deleteRecursively()
                       context.externalCacheDir?.deleteRecursively()
                       Toast.makeText(context, "Cache cleared successfully", Toast.LENGTH_SHORT).show()
                   } catch (e: Exception) {
                       Toast.makeText(context, "Failed to clear cache: ${e.message}", Toast.LENGTH_SHORT).show()
                   }
               }
            )
        }
    }
}

@Composable
fun AdminActionButton(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ThemeConfig.AppColors.study
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}