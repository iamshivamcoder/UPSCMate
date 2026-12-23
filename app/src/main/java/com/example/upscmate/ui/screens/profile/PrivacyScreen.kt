package com.example.upscmate.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.upscmate.ui.navigation.Screen
import com.example.upscmate.ui.theme.ThemeConfig

private data class PrivacyItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val tintOverride: Color? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(navController: NavController) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val securityItems = remember {
        listOf(
            PrivacyItem(
                title = "Change Password",
                subtitle = "Update your account password",
                icon = Icons.Default.Password,
                route = Screen.ChangePassword.route
            ),
            PrivacyItem(
                title = "Two-Factor Authentication",
                subtitle = "Check MFA enrollment status",
                icon = Icons.Default.PhonelinkLock,
                route = Screen.TwoFactorAuth.route
            ),
            PrivacyItem(
                title = "Login History",
                subtitle = "Review recent sign-in activity",
                icon = Icons.Default.History,
                route = Screen.LoginHistory.route
            )
        )
    }

    val dataItems = remember {
        listOf(
            PrivacyItem(
                title = "Data Collection Settings",
                subtitle = "Manage analytics and diagnostics",
                icon = Icons.Default.PrivacyTip,
                route = Screen.DataCollection.route
            ),
            PrivacyItem(
                title = "Export Your Data",
                subtitle = "Download your study records as JSON",
                icon = Icons.Default.Download,
                route = Screen.ExportData.route
            ),
            PrivacyItem(
                title = "Delete Account Data",
                subtitle = "Permanently remove account & local data",
                icon = Icons.Default.DeleteForever,
                route = Screen.DeleteAccount.route,
                tintOverride = Color.Unspecified
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Privacy & Security",
                        color = ThemeConfig.AppColors.important,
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
                            tint = ThemeConfig.AppColors.important
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 })
                ) {
                    PrivacySectionCard(
                        title = "Account Security",
                        icon = Icons.Default.Lock,
                        items = securityItems,
                        accentColor = ThemeConfig.AppColors.important,
                        onItemClick = { navController.navigate(it.route) }
                    )
                }
            }

            item {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
                ) {
                    PrivacySectionCard(
                        title = "Data Privacy",
                        icon = Icons.Default.Security,
                        items = dataItems,
                        accentColor = ThemeConfig.AppColors.focus,
                        onItemClick = { navController.navigate(it.route) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacySectionCard(
    title: String,
    icon: ImageVector,
    items: List<PrivacyItem>,
    accentColor: Color,
    onItemClick: (PrivacyItem) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            items.forEachIndexed { index, item ->
                val itemColor = if (item.tintOverride == Color.Unspecified) {
                    MaterialTheme.colorScheme.error
                } else {
                    item.tintOverride ?: accentColor
                }
                PrivacyOptionRow(
                    item = item,
                    color = itemColor,
                    onClick = { onItemClick(item) }
                )
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyOptionRow(
    item: PrivacyItem,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (item.tintOverride == Color.Unspecified) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Open ${item.title}",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}