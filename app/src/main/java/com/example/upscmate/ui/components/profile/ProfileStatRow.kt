package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.AppSpacing

/**
 * A row component for displaying profile statistics with an icon, label and value
 *
 * @param label The description of the statistic
 * @param value The value of the statistic
 * @param icon The icon representing this statistic type
 * @param color The color for the icon
 * @param modifier Optional modifier for customizing the row
 */
@Composable
fun ProfileStatRow(
   label: String,
   value: String,
   icon: ImageVector,
   color: Color = MaterialTheme.colorScheme.primary,
   modifier: Modifier = Modifier
) {
   Row(
       modifier = modifier
           .fillMaxWidth()
           .padding(vertical = AppSpacing.small),
       verticalAlignment = Alignment.CenterVertically
   ) {
       Icon(
           imageVector = icon,
           contentDescription = null,
           tint = color,
           modifier = Modifier.size(24.dp)
       )
       
       Spacer(modifier = Modifier.width(AppSpacing.medium))
       
       Column(modifier = Modifier.weight(1f)) {
           Text(
               text = label,
               style = MaterialTheme.typography.bodySmall,
               color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
           )
           
           Text(
               text = value,
               style = MaterialTheme.typography.bodyLarge,
               color = MaterialTheme.colorScheme.onSurface
           )
       }
   }
}