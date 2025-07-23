package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

@OptIn(ExperimentalMaterial3Api::class)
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
    var isDropdownExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeConfig.AppColors.textSecondary,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (options.isNotEmpty()) {
            // Dropdown field
            ExposedDropdownMenuBox(
                expanded = isDropdownExpanded,
                onExpandedChange = {
                    if (isEditable) {
                        isDropdownExpanded = !isDropdownExpanded
                    }
                }
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(placeholder) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded)
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = ThemeConfig.AppColors.focus,
                        unfocusedIndicatorColor = ThemeConfig.AppColors.border,
                        focusedTextColor = ThemeConfig.AppColors.textPrimary,
                        unfocusedTextColor = ThemeConfig.AppColors.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = isDropdownExpanded,
                    onDismissRequest = { isDropdownExpanded = false }
                ) {
                    options.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                onValueChange(selectionOption)
                                isDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        } else {
            // Regular text field
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(placeholder) },
                enabled = isEditable,
                keyboardOptions = when (fieldType) {
                    FieldType.NUMBER -> KeyboardOptions(keyboardType = KeyboardType.Number)
                    else -> KeyboardOptions.Default
                },
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = ThemeConfig.AppColors.focus,
                    unfocusedBorderColor = ThemeConfig.AppColors.border,
                    focusedLabelColor = ThemeConfig.AppColors.focus,
                    unfocusedLabelColor = ThemeConfig.AppColors.textSecondary,
                    disabledLabelColor = ThemeConfig.AppColors.textSecondary,
                    disabledTextColor = ThemeConfig.AppColors.textSecondary,
                    focusedTextColor = ThemeConfig.AppColors.textPrimary,
                    unfocusedTextColor = ThemeConfig.AppColors.textPrimary
                )
            )
        }
    }
}
