package com.example.upscmate.ui.components.study.mindmap

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.theme.ThemeConfig

/**
 * Dialog for creating a new Mind Map
 */
@Composable
fun CreateMapDialog(
    title: String,
    subject: String,
    topic: String,
    onTitleChange: (String) -> Unit,
    onSubjectChange: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create Mind Map",
                color = ThemeConfig.AppColors.study,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            androidx.compose.foundation.layout.Column(
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = onSubjectChange,
                    label = { Text("Subject") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )

                OutlinedTextField(
                    value = topic,
                    onValueChange = onTopicChange,
                    label = { Text("Topic") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemeConfig.AppColors.study,
                        focusedLabelColor = ThemeConfig.AppColors.study,
                        cursorColor = ThemeConfig.AppColors.study
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = title.isNotBlank() && subject.isNotBlank() && topic.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Dialog for editing a Mind Map node
 */
@Composable
fun EditNodeDialog(
    content: String,
    onContentChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Node",
                color = ThemeConfig.AppColors.study,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = content,
                onValueChange = onContentChange,
                label = { Text("Content") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ThemeConfig.AppColors.study,
                    focusedLabelColor = ThemeConfig.AppColors.study,
                    cursorColor = ThemeConfig.AppColors.study
                )
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Dialog for adding a new Mind Map node
 */
@Composable
fun AddNodeDialog(
    content: String,
    onContentChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add New Node",
                color = ThemeConfig.AppColors.study,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            OutlinedTextField(
                value = content,
                onValueChange = onContentChange,
                label = { Text("Node Content") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ThemeConfig.AppColors.study,
                    focusedLabelColor = ThemeConfig.AppColors.study,
                    cursorColor = ThemeConfig.AppColors.study
                )
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ThemeConfig.AppColors.study
                )
            ) {
                Text("Cancel")
            }
        }
    )
}