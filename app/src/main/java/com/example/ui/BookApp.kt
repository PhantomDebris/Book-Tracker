package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocalLibrary
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.dialogs.AddEditBookDialog
import com.example.ui.dialogs.AddQuoteDialog
import com.example.ui.dialogs.BookDetailDialog
import com.example.ui.dialogs.EditReadingGoalDialog
import com.example.ui.dialogs.GoogleDriveBackupDialog
import com.example.ui.dialogs.GoogleSheetsSyncDialog
import com.example.ui.dialogs.QuickProgressDialog
import com.example.ui.dialogs.ThemeSelectionDialog
import com.example.ui.theme.AppThemeMode
import com.example.ui.screens.CurrentlyReadingScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.QuotesScreen
import com.example.ui.screens.ReadingDashboardScreen
import com.example.ui.screens.ReadingInsightsScreen
import com.example.ui.viewmodel.BookViewModel
import com.example.ui.viewmodel.NavigationTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookApp(
    viewModel: BookViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = when (uiState.selectedTab) {
                            NavigationTab.DASHBOARD -> "Reading Dashboard"
                            NavigationTab.LIBRARY -> "Book Library"
                            NavigationTab.READING_NOW -> "Reading Shelf"
                            NavigationTab.INSIGHTS -> "Reading Insights"
                            NavigationTab.QUOTES -> "Quote Journal"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                actions = {
                    // Theme Switcher & Display settings
                    IconButton(
                        onClick = { viewModel.openThemeDialog() },
                        modifier = Modifier.testTag("top_bar_theme_btn")
                    ) {
                        val themeIcon = when (uiState.themeMode) {
                            AppThemeMode.SYSTEM -> Icons.Filled.SettingsBrightness
                            AppThemeMode.LIGHT -> Icons.Filled.LightMode
                            AppThemeMode.MIDNIGHT_INDIGO -> Icons.Filled.NightsStay
                            AppThemeMode.BORDEAUX_VELVET -> Icons.Filled.LocalBar
                            AppThemeMode.DARK -> Icons.Filled.DarkMode
                            AppThemeMode.SEPIA -> Icons.Filled.Brightness4
                        }
                        Icon(
                            imageVector = themeIcon,
                            contentDescription = "Change Theme (${uiState.themeMode.title})",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Google Drive Cloud Backup & Restore
                    IconButton(
                        onClick = { viewModel.openDriveBackupDialog() },
                        modifier = Modifier.testTag("top_bar_drive_backup_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudUpload,
                            contentDescription = "Google Drive Cloud Backup",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Google Sheets Sync & Import
                    IconButton(
                        onClick = { viewModel.openSheetsSyncDialog() },
                        modifier = Modifier.testTag("top_bar_sheets_sync_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TableChart,
                            contentDescription = "Google Sheets Sync",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                // Tab 0: Dashboard
                NavigationBarItem(
                    selected = uiState.selectedTab == NavigationTab.DASHBOARD,
                    onClick = { viewModel.selectTab(NavigationTab.DASHBOARD) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.selectedTab == NavigationTab.DASHBOARD) Icons.Filled.Dashboard else Icons.Outlined.Dashboard,
                            contentDescription = "Dashboard"
                        )
                    },
                    label = { Text("Dashboard") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_tab_dashboard")
                )

                // Tab 1: Library
                NavigationBarItem(
                    selected = uiState.selectedTab == NavigationTab.LIBRARY,
                    onClick = { viewModel.selectTab(NavigationTab.LIBRARY) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (uiState.books.isNotEmpty()) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                        Text(uiState.books.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (uiState.selectedTab == NavigationTab.LIBRARY) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                                contentDescription = "Library"
                            )
                        }
                    },
                    label = { Text("Library") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_tab_library")
                )

                // Tab 2: Reading Now
                NavigationBarItem(
                    selected = uiState.selectedTab == NavigationTab.READING_NOW,
                    onClick = { viewModel.selectTab(NavigationTab.READING_NOW) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (uiState.currentlyReadingList.isNotEmpty()) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                        Text(uiState.currentlyReadingList.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (uiState.selectedTab == NavigationTab.READING_NOW) Icons.Filled.LocalLibrary else Icons.Outlined.LocalLibrary,
                                contentDescription = "Reading Now"
                            )
                        }
                    },
                    label = { Text("Reading") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_tab_reading_now")
                )

                // Tab 3: Insights & Goals
                NavigationBarItem(
                    selected = uiState.selectedTab == NavigationTab.INSIGHTS,
                    onClick = { viewModel.selectTab(NavigationTab.INSIGHTS) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.selectedTab == NavigationTab.INSIGHTS) Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents,
                            contentDescription = "Insights"
                        )
                    },
                    label = { Text("Insights") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_tab_insights")
                )

                // Tab 4: Quotes Journal
                NavigationBarItem(
                    selected = uiState.selectedTab == NavigationTab.QUOTES,
                    onClick = { viewModel.selectTab(NavigationTab.QUOTES) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (uiState.quotes.isNotEmpty()) {
                                    Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                        Text(uiState.quotes.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (uiState.selectedTab == NavigationTab.QUOTES) Icons.Filled.FormatQuote else Icons.Outlined.FormatQuote,
                                contentDescription = "Quotes"
                            )
                        }
                    },
                    label = { Text("Quotes") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nav_tab_quotes")
                )
            }
        },
        floatingActionButton = {
            if (uiState.selectedTab == NavigationTab.LIBRARY || uiState.selectedTab == NavigationTab.READING_NOW || uiState.selectedTab == NavigationTab.DASHBOARD) {
                FloatingActionButton(
                    onClick = { viewModel.openAddBookDialog() },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_add_book")
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Add Book")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = uiState.selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "tab_transition"
            ) { tab ->
                when (tab) {
                    NavigationTab.DASHBOARD -> ReadingDashboardScreen(
                        viewModel = viewModel
                    )
                    NavigationTab.LIBRARY -> LibraryScreen(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                    NavigationTab.READING_NOW -> CurrentlyReadingScreen(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                    NavigationTab.INSIGHTS -> ReadingInsightsScreen(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                    NavigationTab.QUOTES -> QuotesScreen(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    // Dialogs
    if (uiState.showAddEditDialog) {
        AddEditBookDialog(
            bookToEdit = uiState.bookToEdit,
            onlineResults = uiState.onlineSearchResults,
            isSearchingOnline = uiState.isSearchingOnline,
            onlineSearchError = uiState.onlineSearchError,
            onSearchOnline = { query -> viewModel.searchOnlineBooks(query) },
            onClearOnlineSearch = { viewModel.clearOnlineSearch() },
            onDismiss = {
                viewModel.clearOnlineSearch()
                viewModel.closeAddEditDialog()
            },
            onSave = { book -> viewModel.saveBook(book) }
        )
    }

    uiState.selectedBookForDetail?.let { book ->
        BookDetailDialog(
            book = book,
            quotes = uiState.quotes,
            onDismiss = { viewModel.closeBookDetail() },
            onEdit = {
                viewModel.closeBookDetail()
                viewModel.openEditBookDialog(book)
            },
            onDelete = { viewModel.deleteBook(book) },
            onToggleFavorite = { viewModel.toggleFavorite(book) },
            onUpdateProgress = { newPage -> viewModel.updateBookProgress(book.id, newPage, book.totalPages) },
            onUpdateRating = { rating -> viewModel.saveBook(book.copy(rating = rating)) },
            onAddQuote = { viewModel.openAddQuoteDialog(book) },
            onDeleteQuote = { quoteId -> viewModel.deleteQuote(quoteId) }
        )
    }

    uiState.showQuickProgressDialogFor?.let { book ->
        QuickProgressDialog(
            book = book,
            onDismiss = { viewModel.closeQuickProgressDialog() },
            onSaveProgress = { newPage -> viewModel.updateBookProgress(book.id, newPage, book.totalPages) }
        )
    }

    if (uiState.showSheetsSyncDialog) {
        GoogleSheetsSyncDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.closeSheetsSyncDialog() }
        )
    }

    if (uiState.showAddQuoteDialog) {
        AddQuoteDialog(
            books = uiState.books,
            preselectedBook = uiState.preselectedBookForQuote,
            onDismiss = { viewModel.closeAddQuoteDialog() },
            onSaveQuote = { bookId, title, author, text, page, chapter ->
                viewModel.saveQuote(bookId, title, author, text, page, chapter)
            }
        )
    }

    // Edit Reading Goal Dialog
    if (uiState.showEditGoalDialog) {
        EditReadingGoalDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.closeEditGoalDialog() }
        )
    }

    // Google Drive Backup & Recovery Dialog
    if (uiState.showDriveBackupDialog) {
        GoogleDriveBackupDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.closeDriveBackupDialog() }
        )
    }

    // Reading Theme Selection Dialog
    if (uiState.showThemeDialog) {
        ThemeSelectionDialog(
            currentThemeMode = uiState.themeMode,
            useDynamicColor = uiState.useDynamicColor,
            onSelectTheme = { mode -> viewModel.setThemeMode(mode) },
            onToggleDynamicColor = { enabled -> viewModel.setDynamicColor(enabled) },
            onDismiss = { viewModel.closeThemeDialog() }
        )
    }
}
