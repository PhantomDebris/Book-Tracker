package com.example.ui.dialogs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.remote.OnlineBookResult
import com.example.model.Book
import com.example.model.BookFormat
import com.example.model.ReadingStatus
import com.example.ui.components.InteractiveBookProgressBar
import com.example.ui.components.RatingBar
import com.example.ui.theme.BookSpineGradients
import com.example.ui.theme.getBookBrush

val COMMON_GENRES = listOf(
    "Fantasy", "Sci-Fi", "Literary Fiction", "Mystery", "Thriller",
    "Adventure", "Comic", "Historical Fiction", "Non-Fiction",
    "Biography", "Philosophy", "Self-Help", "Finance", "Science", "Romance"
)

val COMMON_FORMATS = listOf(
    BookFormat.HARDCOVER,
    BookFormat.EBOOK,
    BookFormat.PAPERBACK,
    BookFormat.AUDIOBOOK,
    BookFormat.NOT_ACQUIRED,
    BookFormat.PHYSICAL
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBookDialog(
    bookToEdit: Book?,
    onlineResults: List<OnlineBookResult>,
    isSearchingOnline: Boolean,
    onlineSearchError: String?,
    onSearchOnline: (String) -> Unit,
    onClearOnlineSearch: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (Book) -> Unit
) {
    val isEdit = bookToEdit != null

    var title by remember { mutableStateOf(bookToEdit?.title ?: "") }
    var series by remember { mutableStateOf(bookToEdit?.series ?: "") }
    var author by remember { mutableStateOf(bookToEdit?.author ?: "") }
    var genre by remember { mutableStateOf(bookToEdit?.genre ?: "Fantasy") }
    var secondaryGenre by remember { mutableStateOf(bookToEdit?.secondaryGenre ?: "") }
    var status by remember { mutableStateOf(bookToEdit?.readingStatus ?: ReadingStatus.WANT_TO_READ) }
    var format by remember { mutableStateOf(bookToEdit?.bookFormat ?: BookFormat.HARDCOVER) }
    var totalPagesStr by remember { mutableStateOf((bookToEdit?.totalPages ?: 350).toString()) }
    var currentPageStr by remember { mutableStateOf((bookToEdit?.currentPage ?: 0).toString()) }
    var rating by remember { mutableFloatStateOf(bookToEdit?.rating ?: 0f) }
    var startDate by remember { mutableStateOf(bookToEdit?.startDate ?: "") }
    var finishDate by remember { mutableStateOf(bookToEdit?.finishDate ?: "") }
    var readMonth by remember { mutableStateOf(bookToEdit?.readMonth ?: "") }
    var readYear by remember { mutableStateOf(bookToEdit?.readYear ?: "") }
    var isbn by remember { mutableStateOf(bookToEdit?.isbn ?: "") }
    var coverImageUrl by remember { mutableStateOf(bookToEdit?.coverImageUrl ?: "") }
    var notes by remember { mutableStateOf(bookToEdit?.notes ?: "") }
    var review by remember { mutableStateOf(bookToEdit?.review ?: "") }
    var tags by remember { mutableStateOf(bookToEdit?.tags ?: "") }
    var coverColorIndex by remember { mutableIntStateOf(bookToEdit?.coverColorIndex ?: 0) }
    var isFavorite by remember { mutableStateOf(bookToEdit?.isFavorite ?: false) }

    var searchQuery by remember { mutableStateOf("") }
    var showOnlineSearchTab by remember { mutableStateOf(!isEdit) }
    var genreDropdownExpanded by remember { mutableStateOf(false) }
    var formatDropdownExpanded by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEdit) "Edit Book" else "Add New Book",
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = { isFavorite = !isFavorite }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Toggle Favorite",
                        tint = if (isFavorite) Color(0xFFD49E3D) else MaterialTheme.colorScheme.outline
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Online Search Accordion / Banner
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = "Auto-fill",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Online Search & Auto-Fill",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            TextButton(
                                onClick = { showOnlineSearchTab = !showOnlineSearchTab },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(if (showOnlineSearchTab) "Hide" else "Search Online")
                            }
                        }

                        AnimatedVisibility(visible = showOnlineSearchTab) {
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        placeholder = { Text("Title, author, or ISBN...") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(onSearch = { onSearchOnline(searchQuery) })
                                    )

                                    Button(
                                        onClick = { onSearchOnline(searchQuery) },
                                        enabled = searchQuery.isNotBlank() && !isSearchingOnline,
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp)
                                    ) {
                                        if (isSearchingOnline) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.Search,
                                                contentDescription = "Search",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                if (onlineSearchError != null) {
                                    Text(
                                        text = onlineSearchError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }

                                // Online Results Carousel
                                if (onlineResults.isNotEmpty()) {
                                    Text(
                                        text = "Found ${onlineResults.size} matches (tap to auto-fill):",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                                    )

                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(onlineResults) { res ->
                                            Card(
                                                modifier = Modifier
                                                    .width(170.dp)
                                                    .clickable {
                                                        title = res.title
                                                        author = res.author
                                                        if (res.totalPages > 0) totalPagesStr = res.totalPages.toString()
                                                        if (res.isbn.isNotBlank()) isbn = res.isbn
                                                        if (res.coverImageUrl.isNotBlank()) coverImageUrl = res.coverImageUrl
                                                        if (res.genre.isNotBlank()) genre = res.genre
                                                        if (res.secondaryGenre.isNotBlank()) secondaryGenre = res.secondaryGenre
                                                        if (res.description.isNotBlank() && notes.isBlank()) notes = res.description.take(300)
                                                        titleError = false
                                                    },
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surface
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(8.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        if (res.coverImageUrl.isNotBlank()) {
                                                            AsyncImage(
                                                                model = res.coverImageUrl,
                                                                contentDescription = res.title,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier
                                                                    .width(42.dp)
                                                                    .height(60.dp)
                                                                    .clip(RoundedCornerShape(4.dp))
                                                            )
                                                        } else {
                                                            Surface(
                                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                                shape = RoundedCornerShape(4.dp),
                                                                modifier = Modifier
                                                                    .width(42.dp)
                                                                    .height(60.dp)
                                                            ) {
                                                                Box(contentAlignment = Alignment.Center) {
                                                                    Icon(
                                                                        imageVector = Icons.Outlined.Image,
                                                                        contentDescription = null,
                                                                        tint = MaterialTheme.colorScheme.outline,
                                                                        modifier = Modifier.size(20.dp)
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = res.title,
                                                                style = MaterialTheme.typography.labelMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = res.author,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.outline,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            if (res.totalPages > 0) {
                                                                Text(
                                                                    text = "${res.totalPages} pages",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.primary,
                                                                    fontSize = 9.sp
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Cover Preview & Image URL
                if (coverImageUrl.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = coverImageUrl,
                            contentDescription = "Cover preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(48.dp)
                                .height(68.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cover Image Connected",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = coverImageUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { coverImageUrl = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear cover URL",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) titleError = false
                    },
                    label = { Text("Book Title *") },
                    isError = titleError,
                    supportingText = if (titleError) { { Text("Title is required") } } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("book_title_input")
                )

                // Series & Author
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = series,
                        onValueChange = { series = it },
                        label = { Text("Series / Saga") },
                        placeholder = { Text("e.g. Mistborn, Dune") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("book_series_input")
                    )

                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("Author") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("book_author_input")
                    )
                }

                // Primary & Secondary Genre
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = genreDropdownExpanded,
                        onExpandedChange = { genreDropdownExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = genre,
                            onValueChange = { genre = it },
                            label = { Text("Primary Genre") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genreDropdownExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("book_genre_input")
                        )

                        ExposedDropdownMenu(
                            expanded = genreDropdownExpanded,
                            onDismissRequest = { genreDropdownExpanded = false }
                        ) {
                            COMMON_GENRES.forEach { g ->
                                DropdownMenuItem(
                                    text = { Text(g) },
                                    onClick = {
                                        genre = g
                                        genreDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = secondaryGenre,
                        onValueChange = { secondaryGenre = it },
                        label = { Text("Secondary Genre") },
                        placeholder = { Text("e.g. Epic Fantasy") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Format & ISBN
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = formatDropdownExpanded,
                        onExpandedChange = { formatDropdownExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = format.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Format / Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = formatDropdownExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = formatDropdownExpanded,
                            onDismissRequest = { formatDropdownExpanded = false }
                        ) {
                            COMMON_FORMATS.forEach { f ->
                                DropdownMenuItem(
                                    text = { Text(f.displayName) },
                                    onClick = {
                                        format = f
                                        formatDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = isbn,
                        onValueChange = { isbn = it },
                        label = { Text("ISBN") },
                        placeholder = { Text("978...") },
                        singleLine = true,
                        trailingIcon = {
                            if (isbn.isNotBlank()) {
                                IconButton(
                                    onClick = { onSearchOnline(isbn) },
                                    modifier = Modifier.testTag("isbn_fetch_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = "Fetch Metadata by ISBN",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("isbn_input")
                    )
                }

                // Reading Status Selector
                Text(
                    text = "Reading Status",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ReadingStatus.values().forEachIndexed { index, st ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = ReadingStatus.values().size),
                            onClick = {
                                status = st
                                val total = totalPagesStr.toIntOrNull() ?: 350
                                if (st == ReadingStatus.COMPLETED) {
                                    currentPageStr = total.toString()
                                } else if (st == ReadingStatus.WANT_TO_READ && currentPageStr == total.toString()) {
                                    currentPageStr = "0"
                                }
                            },
                            selected = status == st
                        ) {
                            Text(
                                text = when (st) {
                                    ReadingStatus.WANT_TO_READ -> "TBR"
                                    ReadingStatus.READING -> "Reading"
                                    ReadingStatus.COMPLETED -> "Done"
                                    ReadingStatus.DID_NOT_FINISH -> "DNF"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Interactive Animated Progress Bar Card
                val totalP = (totalPagesStr.toIntOrNull() ?: 1).coerceAtLeast(1)
                val currP = (currentPageStr.toIntOrNull() ?: 0).coerceIn(0, totalP)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Interactive Reading Progress",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        InteractiveBookProgressBar(
                            currentPage = currP,
                            totalPages = totalP,
                            status = status,
                            onProgressChanged = { newPage ->
                                currentPageStr = newPage.toString()
                                if (newPage >= totalP && status != ReadingStatus.COMPLETED) {
                                    status = ReadingStatus.COMPLETED
                                } else if (newPage > 0 && newPage < totalP && status == ReadingStatus.WANT_TO_READ) {
                                    status = ReadingStatus.READING
                                } else if (newPage == 0 && status == ReadingStatus.COMPLETED) {
                                    status = ReadingStatus.WANT_TO_READ
                                }
                            },
                            height = 14.dp,
                            showMilestones = true,
                            showPageLabels = true
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Quick Jump / Milestone Buttons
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
                                val targetPage = (totalP * fraction).toInt()
                                val isSelected = currP == targetPage

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            currentPageStr = targetPage.toString()
                                            if (fraction >= 1.0f) {
                                                status = ReadingStatus.COMPLETED
                                            } else if (fraction > 0f && status == ReadingStatus.WANT_TO_READ) {
                                                status = ReadingStatus.READING
                                            } else if (fraction == 0f && status == ReadingStatus.COMPLETED) {
                                                status = ReadingStatus.WANT_TO_READ
                                            }
                                        },
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(6.dp),
                                    border = androidx.compose.foundation.BorderStroke(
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
                    }
                }

                // Page Counts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = totalPagesStr,
                        onValueChange = { totalPagesStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Total Pages") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("book_total_pages_input")
                    )

                    OutlinedTextField(
                        value = currentPageStr,
                        onValueChange = { input ->
                            val digits = input.filter { ch -> ch.isDigit() }
                            currentPageStr = digits
                            val parsed = digits.toIntOrNull() ?: 0
                            val maxPages = totalPagesStr.toIntOrNull() ?: 350
                            if (parsed >= maxPages && status != ReadingStatus.COMPLETED) {
                                status = ReadingStatus.COMPLETED
                            }
                        },
                        label = { Text("Current Page") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("book_current_page_input")
                    )
                }

                // Rating
                Column {
                    Text(
                        text = "Rating: ${if (rating > 0) "$rating / 5.0" else "Unrated"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    RatingBar(
                        rating = rating,
                        onRatingChanged = { rating = it },
                        starSize = 24.dp
                    )
                }

                // Timeline / Dates
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start Date") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = finishDate,
                        onValueChange = { finishDate = it },
                        label = { Text("Finish Date") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Month & Year Read
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = readMonth,
                        onValueChange = { readMonth = it },
                        label = { Text("Month Read") },
                        placeholder = { Text("e.g. August 2024") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = readYear,
                        onValueChange = { readYear = it },
                        label = { Text("Year Read") },
                        placeholder = { Text("e.g. 2024") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Cover Palette
                Text(
                    text = "Spine Theme (Fallback)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    itemsIndexed(BookSpineGradients) { idx, _ ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(getBookBrush(idx))
                                .border(
                                    width = if (coverColorIndex == idx) 3.dp else 1.dp,
                                    color = if (coverColorIndex == idx) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { coverColorIndex = idx }
                        )
                    }
                }

                // Tags
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tags / Shelves") },
                    placeholder = { Text("Favorites, Cosmere, 2026 Goal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes & Takeaways") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                // Review
                OutlinedTextField(
                    value = review,
                    onValueChange = { review = it },
                    label = { Text("Book Review") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        titleError = true
                        return@Button
                    }
                    val totPages = totalPagesStr.toIntOrNull() ?: 350
                    val curPage = (currentPageStr.toIntOrNull() ?: 0).coerceIn(0, totPages)

                    val saved = Book(
                        id = bookToEdit?.id ?: 0,
                        title = title.trim(),
                        author = if (author.isBlank()) "Unknown Author" else author.trim(),
                        series = series.trim(),
                        genre = if (genre.isBlank()) "Fantasy" else genre.trim(),
                        secondaryGenre = secondaryGenre.trim(),
                        status = status.name,
                        format = format.name,
                        totalPages = if (totPages <= 0) 350 else totPages,
                        currentPage = curPage,
                        rating = rating,
                        startDate = startDate.trim(),
                        finishDate = finishDate.trim(),
                        readMonth = readMonth.trim(),
                        readYear = readYear.trim(),
                        isbn = isbn.trim(),
                        coverImageUrl = coverImageUrl.trim(),
                        dateAdded = bookToEdit?.dateAdded ?: System.currentTimeMillis(),
                        notes = notes.trim(),
                        review = review.trim(),
                        tags = tags.trim(),
                        coverColorIndex = coverColorIndex,
                        isFavorite = isFavorite
                    )
                    onSave(saved)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("save_book_btn")
            ) {
                Text(if (isEdit) "Save Changes" else "Add Book")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
