package com.example.upscmate.ui.screens.profile.security

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.components.profile.SettingsSwitchItem
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataCollectionScreen(
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Data Collection Settings",
                        color = ThemeConfig.AppColors.focus,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.focus
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences("data_collection_prefs", Context.MODE_PRIVATE) }
            
            // Explanation card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = ThemeConfig.AppColors.getSurfaceColor(1)
                )
            ) {
                Text(
                    text = "Control what data is collected and how it's used by the app",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Usage statistics
            var usageStatsEnabled by remember { mutableStateOf(prefs.getBoolean("usage_stats", true)) }
            SettingsSwitchItem(
                title = "Usage Statistics",
                description = "Allow the app to collect data about how you use the app to improve your experience",
                isChecked = usageStatsEnabled,
                onCheckedChange = { 
                    usageStatsEnabled = it 
                    prefs.edit().putBoolean("usage_stats", it).apply()
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Study analytics
            var studyAnalyticsEnabled by remember { mutableStateOf(prefs.getBoolean("study_analytics", true)) }
            SettingsSwitchItem(
                title = "Study Analytics",
                description = "Track your study patterns to provide personalized recommendations",
                isChecked = studyAnalyticsEnabled,
                onCheckedChange = { 
                    studyAnalyticsEnabled = it 
                    prefs.edit().putBoolean("study_analytics", it).apply()
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Performance tracking
            var performanceTrackingEnabled by remember { mutableStateOf(prefs.getBoolean("perf_tracking", true)) }
            SettingsSwitchItem(
                title = "Performance Tracking",
                description = "Collect data about your test performance to show progress and insights",
                isChecked = performanceTrackingEnabled,
                onCheckedChange = { 
                    performanceTrackingEnabled = it 
                    prefs.edit().putBoolean("perf_tracking", it).apply()
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Crash reports
            var crashReportsEnabled by remember { mutableStateOf(prefs.getBoolean("crash_reports", true)) }
            SettingsSwitchItem(
                title = "Crash Reports",
                description = "Send anonymous crash reports to help improve app stability",
                isChecked = crashReportsEnabled,
                onCheckedChange = { 
                    crashReportsEnabled = it 
                    prefs.edit().putBoolean("crash_reports", it).apply()
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Third party analytics
            var thirdPartyEnabled by remember { mutableStateOf(prefs.getBoolean("third_party", false)) }
            SettingsSwitchItem(
                title = "Third-party Analytics",
                description = "Allow third-party analytics to improve app features (no personal data shared)",
                isChecked = thirdPartyEnabled,
                onCheckedChange = { 
                    thirdPartyEnabled = it 
                    prefs.edit().putBoolean("third_party", it).apply()
                }
            )
        }
    }
}