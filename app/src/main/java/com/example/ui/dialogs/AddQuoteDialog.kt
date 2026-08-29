package com.example.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Book

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQuoteDialog(
    books: List<Book>,
    preselectedBook: Book?,
    onDismiss: () -> Unit,
    onSaveQuote: (Long, String, String, String, Int?, String) -> Unit
) {
    var selectedBook by remember { mutableStateOf(preselectedBook ?: books.firstOrNull()) }
    var bookTitleInput by remember { mutableStateOf(selectedBook?.title ?: "") }
    var authorInput by remember { mutableStateOf(selectedBook?.author ?: "") }
    var quoteTextInput by remember { mutableStateOf("") }
    var pageNumberInput by remember { mutableStateOf("") }
    var chapterInput by remember { mutableStateOf("") }
    var bookDropdownExpanded by remember { mutableStateOf(false) }
    var quoteError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Save Quote to Journal",
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Book Selector dropdown
                if (books.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = bookDropdownExpanded,
                        onExpandedChange = { bookDropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = bookTitleInput,
                            onValueChange = { bookTitleInput = it },
                            label = { Text("Select or Type Book Title *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bookDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = bookDropdownExpanded,
                            onDismissRequest = { bookDropdownExpanded = false }
                        ) {
                            books.forEach { b ->
                                DropdownMenuItem(
                                    text = { Text("${b.title} (${b.author})") },
                                    onClick = {
                                        selectedBook = b
                                        bookTitleInput = b.title
                                        authorInput = b.author
                                        bookDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = bookTitleInput,
                        onValueChange = { bookTitleInput = it },
                        label = { Text("Book Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = authorInput,
                    onValueChange = { authorInput = it },
                    label = { Text("Author") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = quoteTextInput,
                    onValueChange = {
                        quoteTextInput = it
                        if (it.isNotBlank()) quoteError = false
                    },
                    label = { Text("Quote / Passage *") },
                    placeholder = { Text("“There is a time for any work of art when it is entirely itself...”") },
                    isError = quoteError,
                    supportingText = if (quoteError) { { Text("Quote text is required") } } else null,
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth().testTag("quote_text_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = pageNumberInput,
                        onValueChange = { pageNumberInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Page #") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = chapterInput,
                        onValueChange = { chapterInput = it },
                        label = { Text("Chapter / Section") },
                        placeholder = { Text("e.g. Chapter 4") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (quoteTextInput.isBlank()) {
                        quoteError = true
                        return@Button
                    }
                    val bookId = selectedBook?.id ?: 0L
                    val finalTitle = if (bookTitleInput.isBlank()) "Untitled Book" else bookTitleInput.trim()
                    val finalAuthor = if (authorInput.isBlank()) "Unknown" else authorInput.trim()
                    val page = pageNumberInput.toIntOrNull()

                    onSaveQuote(bookId, finalTitle, finalAuthor, quoteTextInput.trim(), page, chapterInput.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("submit_quote_btn")
            ) {
                Text("Save Quote")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
