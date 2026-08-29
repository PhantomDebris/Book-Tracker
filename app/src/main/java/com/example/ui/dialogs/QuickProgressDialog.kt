package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Book
import com.example.model.ReadingStatus
import com.example.ui.components.InteractiveBookProgressBar

@Composable
fun QuickProgressDialog(
    book: Book,
    onDismiss: () -> Unit,
    onSaveProgress: (Int) -> Unit
) {
    var currentPage by remember(book.currentPage) { mutableStateOf(book.currentPage) }
    var pageText by remember(book.currentPage) { mutableStateOf(book.currentPage.toString()) }
    val totalPages = if (book.totalPages > 0) book.totalPages else 1

    val currentStatus = when {
        currentPage >= totalPages -> ReadingStatus.COMPLETED
        currentPage > 0 -> ReadingStatus.READING
        else -> book.readingStatus
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Update Reading Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Animated Progress Bar
                InteractiveBookProgressBar(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    status = currentStatus,
                    onProgressChanged = { newP ->
                        currentPage = newP
                        pageText = newP.toString()
                    },
                    height = 14.dp,
                    showMilestones = true,
                    showPageLabels = true
                )

                // Quick percentage milestone chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "0%" to 0.0f,
                        "25%" to 0.25f,
                        "50%" to 0.5f,
                        "75%" to 0.75f,
                        "100%" to 1.0f
                    ).forEach { (label, fraction) ->
                        val targetPage = (totalPages * fraction).toInt()
                        val isSelected = currentPage == targetPage

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    currentPage = targetPage
                                    pageText = targetPage.toString()
                                },
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // Page Number Input
                OutlinedTextField(
                    value = pageText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        pageText = digits
                        val parsed = digits.toIntOrNull() ?: 0
                        currentPage = parsed.coerceIn(0, totalPages)
                    },
                    label = { Text("Enter Exact Page Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("quick_page_input")
                )

                // Quick Increment buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            val newP = (currentPage + 5).coerceAtMost(totalPages)
                            currentPage = newP
                            pageText = newP.toString()
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        Text("+5p", style = MaterialTheme.typography.labelSmall)
                    }

                    FilledTonalButton(
                        onClick = {
                            val newP = (currentPage + 10).coerceAtMost(totalPages)
                            currentPage = newP
                            pageText = newP.toString()
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        Text("+10p", style = MaterialTheme.typography.labelSmall)
                    }

                    FilledTonalButton(
                        onClick = {
                            val newP = (currentPage + 25).coerceAtMost(totalPages)
                            currentPage = newP
                            pageText = newP.toString()
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        Text("+25p", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveProgress(currentPage)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("save_quick_progress_btn")
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save Progress")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
