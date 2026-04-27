package com.example.upscmate.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Contact",
                        color = ThemeConfig.AppColors.focus,
                        style =
                            MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.focus,
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = ThemeConfig.AppColors.getSurfaceColor(0),
                    ),
            )
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.getSurfaceColor(1),
                    ),
                elevation =
                    CardDefaults.cardElevation(
                        defaultElevation = 2.dp,
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ContactSection(
                        title = "Email",
                        icon = Icons.Default.Email,
                        content = "developer@upscmate.com",
                        color = ThemeConfig.AppColors.focus,
                    )

                    ContactSection(
                        title = "Support",
                        icon = Icons.AutoMirrored.Filled.Help,
                        content = "support@upscmate.com",
                        color = ThemeConfig.AppColors.special,
                    )

                    ContactSection(
                        title = "Business Inquiries",
                        icon = Icons.Default.Business,
                        content = "business@upscmate.com",
                        color = ThemeConfig.AppColors.premium,
                    )

                    HorizontalDivider(
                        color = ThemeConfig.AppColors.border,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )

                    Text(
                        text = "Social Media",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.focus,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )

                    ContactSection(
                        title = "LinkedIn",
                        icon = Icons.Default.Person,
                        content = "linkedin.com/in/shivam-kumar",
                        color = ThemeConfig.AppColors.focus,
                    )

                    ContactSection(
                        title = "GitHub",
                        icon = Icons.Default.Code,
                        content = "github.com/shivamkumar",
                        color = ThemeConfig.AppColors.study,
                    )

                    HorizontalDivider(
                        color = ThemeConfig.AppColors.border,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )

                    Text(
                        text = "Response Time: Within 24-48 hours",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = ThemeConfig.AppColors.textSecondary,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: String,
    color: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = color,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeConfig.AppColors.textSecondary,
            )
        }
    }
}
