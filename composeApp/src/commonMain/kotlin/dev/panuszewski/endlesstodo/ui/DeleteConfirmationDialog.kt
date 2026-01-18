package dev.panuszewski.endlesstodo.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun DeleteConfirmationDialog(
    sectionName: String,
    taskCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Delete Section",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            val message = if (taskCount > 0) {
                "Are you sure you want to delete \"$sectionName\"? This will also delete $taskCount task${if (taskCount == 1) "" else "s"}."
            } else {
                "Are you sure you want to delete \"$sectionName\"?"
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text(
                    text = "Delete",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text(text = "Cancel")
            }
        },
        modifier = modifier
    )
}
