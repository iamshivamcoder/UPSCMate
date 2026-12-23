package com.example.upscmate.ui.components.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.upscmate.ui.theme.ThemeConfig

@Composable
fun EditProfileDialog(
    fieldName: String,
    currentValue: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    fieldType: FieldType = FieldType.TEXT,
    options: List<String> = emptyList()
) {
    var value by remember { mutableStateOf(currentValue) }
    var errorMessage by remember { mutableStateOf("") }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        ElevatedCard(
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Edit $fieldName",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ThemeConfig.AppColors.focus
                )

                Spacer(modifier = Modifier.height(16.dp))

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = ThemeConfig.AppColors.focus,
                    focusedBorderColor = ThemeConfig.AppColors.focus,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )

                when (fieldType) {
                    FieldType.TEXT -> {
                        OutlinedTextField(
                            value = value,
                            onValueChange = {
                                value = it
                                errorMessage = ""
                            },
                            label = { Text(fieldName) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            isError = errorMessage.isNotEmpty(),
                            colors = fieldColors
                        )
                    }

                    FieldType.NUMBER -> {
                        OutlinedTextField(
                            value = value,
                            onValueChange = {
                                if (it.isEmpty() || it.all { char -> char.isDigit() }) {
                                    value = it
                                    errorMessage = ""
                                } else {
                                    errorMessage = "Please enter numbers only"
                                }
                            },
                            label = { Text(fieldName) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            isError = errorMessage.isNotEmpty(),
                            colors = fieldColors
                        )
                    }

                    FieldType.DROPDOWN -> {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = value,
                                onValueChange = {},
                                label = { Text(fieldName) },
                                singleLine = true,
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                colors = fieldColors
                            )

                            Button(
                                onClick = { isDropdownExpanded = !isDropdownExpanded },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ThemeConfig.AppColors.focus
                                )
                            ) {
                                Text("Select from options")
                            }

                            DropdownMenu(
                                expanded = isDropdownExpanded,
                                onDismissRequest = { isDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                options.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            value = option
                                            isDropdownExpanded = false
                                            errorMessage = ""
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(top = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            "Cancel",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = {
                            val isValid = when (fieldType) {
                                FieldType.TEXT -> value.isNotBlank()
                                FieldType.NUMBER -> value.isNotEmpty() && value.all { it.isDigit() }
                                FieldType.DROPDOWN -> options.contains(value)
                            }
                            if (isValid) {
                                onSave(value.trim())
                            } else {
                                errorMessage = "Please enter a valid $fieldName"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ThemeConfig.AppColors.focus
                        )
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}

enum class FieldType {
    TEXT,
    NUMBER,
    DROPDOWN
}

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

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = ThemeConfig.AppColors.focus,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedLabelColor = ThemeConfig.AppColors.focus,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        if (options.isNotEmpty()) {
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
                    enabled = isEditable,
                    label = { Text(label) },
                    placeholder = { Text(placeholder) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded)
                    },
                    colors = fieldColors,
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
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(label) },
                placeholder = { Text(placeholder) },
                enabled = isEditable,
                singleLine = true,
                keyboardOptions = when (fieldType) {
                    FieldType.NUMBER -> KeyboardOptions(keyboardType = KeyboardType.Number)
                    else -> KeyboardOptions.Default
                },
                colors = fieldColors
            )
        }
    }
}