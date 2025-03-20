package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

@Composable
fun ProfileEditField(
    label: String,
    value: String,
    placeholder: String = "Not set",
    onValueChange: (String) -> Unit,
    fieldType: FieldType = FieldType.TEXT,
    options: List<String> = emptyList(),
    isEditable: Boolean = true
) {
    var showDialog by remember { mutableStateOf(false) }

    // Determine the actual field type based on options provided
    val effectiveFieldType = if (options.isNotEmpty()) FieldType.DROPDOWN else fieldType

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.textSecondary,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .border(
                    width = 1.dp,
                    color = ThemeConfig.AppColors.border,
                    shape = RoundedCornerShape(8.dp)
                )
                .then(if (isEditable) Modifier.clickable { showDialog = true } else Modifier)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value.ifEmpty { placeholder },
                style = MaterialTheme.typography.bodyLarge,
                color = if (value.isEmpty()) ThemeConfig.AppColors.textSecondary else ThemeConfig.AppColors.textPrimary,
                modifier = Modifier.weight(1f)
            )

            if (isEditable) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit $label",
                    tint = ThemeConfig.AppColors.focus
                )
            }
        }

        if (showDialog && isEditable) {
            EditProfileDialog(
                fieldName = label,
                currentValue = value,
                onDismiss = { showDialog = false },
                onSave = {
                    onValueChange(it)
                    showDialog = false
                },
                fieldType = effectiveFieldType,
                options = options
            )
        }
    }
}