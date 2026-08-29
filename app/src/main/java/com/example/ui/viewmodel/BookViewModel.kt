package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BookDatabase
import com.example.data.remote.DriveBackupResult
import com.example.data.remote.DriveRestoreResult
import com.example.data.remote.GoogleDriveBackupService
import com.example.data.remote.GoogleDriveFileItem
import com.example.data.remote.OnlineBookResult
import com.example.data.repository.BookRepository
import com.example.data.repository.ImportResult
import com.example.model.Book
import com.example.model.BookFormat
import com.example.model.ReadingQuote
import com.example.model.ReadingSession
import com.example.model.ReadingStatus
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class NavigationTab {
    DASHBOARD,
    LIBRARY,
    READING_NOW,
    INSIGHTS,
    QUOTES
}

enum class BookSortOption(val displayName: String) {
    RECENTLY_ADDED("Recently Added"),
    TITLE_ASC("Title (A-Z)"),
    AUTHOR_ASC("Author (A-Z)"),
    SERIES_ASC("Series (A-Z)"),
    RATING_DESC("Highest Rating"),
    PROGRESS_DESC("Most Progress"),
    PAGES_DESC("Longest Books")
}

data class ReadingStats(
    val totalBooks: Int = 0,
    val completedBooks: Int = 0,
    val currentlyReadingBooks: Int = 0,
    val wantToReadBooks: Int = 0,
    val notAcquiredBooks: Int = 0,
    val dnfBooks: Int = 0,
    val totalPagesRead: Int = 0,
    val totalPagesInLibrary: Int = 0,
    val averageRating: Float = 0f,
    val ratedBooksCount: Int = 0,
    val yearlyGoal: Int = 20,
    val dailyPagesGoal: Int = 30,
    val readingChallengeYear: Int = 2026,
    val goalPercentage: Float = 0f,
    val todayPagesRead: Int = 0,
    val todayReadingMinutes: Int = 0,
    val currentStreakDays: Int = 0,
    val weeklyPageHistory: List<Pair<String, Int>> = emptyList(), // e.g. "Mon" to 45
    val yearsReadCounts: Map<String, Int> = emptyMap(),
    val monthsReadCounts: Map<String, Int> = emptyMap(),
    val genreCounts: Map<String, Int> = emptyMap(),
    val secondaryGenreCounts: Map<String, Int> = emptyMap(),
    val formatCounts: Map<BookFormat, Int> = emptyMap(),
    val ratingCounts: Map<Int, Int> = emptyMap(),
    val topSeries: List<Pair<String, Pair<Int, Int>>> = emptyList(), // Series -> (Completed, Total)
    val topAuthors: List<Pair<String, Int>> = emptyList()
)

data class BookFilterParams(
    val tab: NavigationTab = NavigationTab.DASHBOARD,
    val query: String = "",
    val statusFilter: ReadingStatus? = null,
    val genreFilter: String? = null,
    val seriesFilter: String? = null,
    val sort: BookSortOption = BookSortOption.RECENTLY_ADDED,
    val isGrid: Boolean = true,
    val yearlyGoal: Int = 25,
    val dailyPagesGoal: Int = 30,
    val readingChallengeYear: Int = 2026,
    val goalNotes: String = "Read consistently every single day",
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val showThemeDialog: Boolean = false
)

data class BookUiState(
    val books: List<Book> = emptyList(),
    val filteredBooks: List<Book> = emptyList(),
    val currentlyReadingList: List<Book> = emptyList(),
    val completedList: List<Book> = emptyList(),
    val wantToReadList: List<Book> = emptyList(),
    val quotes: List<ReadingQuote> = emptyList(),
    val readingSessions: List<ReadingSession> = emptyList(),
    val selectedTab: NavigationTab = NavigationTab.DASHBOARD,
    val searchQuery: String = "",
    val selectedStatusFilter: ReadingStatus? = null,
    val selectedGenreFilter: String? = null,
    val selectedSeriesFilter: String? = null,
    val sortOption: BookSortOption = BookSortOption.RECENTLY_ADDED,
    val isGridView: Boolean = true,
    val yearlyGoal: Int = 25,
    val dailyPagesGoal: Int = 30,
    val readingChallengeYear: Int = 2026,
    val goalNotes: String = "Read consistently every single day",
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val showThemeDialog: Boolean = false,
    val stats: ReadingStats = ReadingStats(),
    val availableGenres: List<String> = emptyList(),
    val availableSeries: List<String> = emptyList(),
    val selectedBookForDetail: Book? = null,
    val showAddEditDialog: Boolean = false,
    val bookToEdit: Book? = null,
    val showQuickProgressDialogFor: Book? = null,
    val showSheetsSyncDialog: Boolean = false,
    val showDriveBackupDialog: Boolean = false,
    val showEditGoalDialog: Boolean = false,
    val isBackingUp: Boolean = false,
    val isRestoring: Boolean = false,
    val lastBackupTime: Long = 0L,
    val lastBackupFileName: String = "",
    val lastBackupCount: Int = 0,
    val availableDriveBackups: List<GoogleDriveFileItem> = emptyList(),
    val showAddQuoteDialog: Boolean = false,
    val preselectedBookForQuote: Book? = null,
    val onlineSearchResults: List<OnlineBookResult> = emptyList(),
    val isSearchingOnline: Boolean = false,
    val onlineSearchError: String? = null,
    val toastMessage: String? = null
)

class BookViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BookRepository
    val driveService: GoogleDriveBackupService = GoogleDriveBackupService(application)
    private val prefs = application.getSharedPreferences("book_tracker_prefs", Context.MODE_PRIVATE)

    private fun loadInitialFilterParams(): BookFilterParams {
        val savedThemeStr = prefs.getString("app_theme_mode", AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
        val savedTheme = try {
            AppThemeMode.valueOf(savedThemeStr)
        } catch (e: Exception) {
            AppThemeMode.SYSTEM
        }
        val dynamicColor = prefs.getBoolean("app_dynamic_color", false)
        val savedGoal = prefs.getInt("yearly_goal", 25)
        val savedDaily = prefs.getInt("daily_pages_goal", 30)
        val savedYear = prefs.getInt("challenge_year", 2026)
        val savedNotes = prefs.getString("goal_notes", "Read consistently every single day") ?: "Read consistently every single day"

        return BookFilterParams(
            yearlyGoal = savedGoal,
            dailyPagesGoal = savedDaily,
            readingChallengeYear = savedYear,
            goalNotes = savedNotes,
            themeMode = savedTheme,
            useDynamicColor = dynamicColor
        )
    }

    private val filterParams = MutableStateFlow(loadInitialFilterParams())

    private val _selectedBookForDetail = MutableStateFlow<Book?>(null)
    private val _showAddEditDialog = MutableStateFlow(false)
    private val _bookToEdit = MutableStateFlow<Book?>(null)
    private val _showQuickProgressDialogFor = MutableStateFlow<Book?>(null)
    private val _showSheetsSyncDialog = MutableStateFlow(false)
    private val _showDriveBackupDialog = MutableStateFlow(false)
    private val _showEditGoalDialog = MutableStateFlow(false)
    private val _isBackingUp = MutableStateFlow(false)
    private val _isRestoring = MutableStateFlow(false)
    private val _availableDriveBackups = MutableStateFlow<List<GoogleDriveFileItem>>(emptyList())
    private val _showAddQuoteDialog = MutableStateFlow(false)
    private val _preselectedBookForQuote = MutableStateFlow<Book?>(null)
    private val _onlineSearchResults = MutableStateFlow<List<OnlineBookResult>>(emptyList())
    private val _isSearchingOnline = MutableStateFlow(false)
    private val _onlineSearchError = MutableStateFlow<String?>(null)
    private val _toastMessage = MutableStateFlow<String?>(null)

    init {
        val db = BookDatabase.getDatabase(application)
        repository = BookRepository(db.bookDao(), db.readingQuoteDao(), db.readingSessionDao())
    }

    val uiState: StateFlow<BookUiState> = combine(
        repository.allBooks,
        repository.allQuotes,
        repository.allReadingSessions,
        filterParams,
        _selectedBookForDetail,
        _showAddEditDialog,
        _isBackingUp,
        _isRestoring,
        _availableDriveBackups
    ) { params ->
        val allBooks = params[0] as List<Book>
        val allQuotes = params[1] as List<ReadingQuote>
        val allSessions = params[2] as List<ReadingSession>
        val filters = params[3] as BookFilterParams
        val selectedDetail = params[4] as Book?
        val showAddEdit = params[5] as Boolean
        val backingUp = params[6] as Boolean
        val restoring = params[7] as Boolean
        val driveBackups = params[8] as List<GoogleDriveFileItem>

        // Check if database needs seeding on first run
        if (allBooks.isEmpty()) {
            viewModelScope.launch {
                repository.resetToSampleData()
            }
        }

        // Available genres and series from current library
        val genres = allBooks.map { it.genre.trim() }.filter { it.isNotBlank() }.distinct().sorted()
        val seriesList = allBooks.map { it.series.trim() }.filter { it.isNotBlank() }.distinct().sorted()

        // Filter and sort
        val filtered = allBooks.filter { book ->
            val matchesQuery = filters.query.isBlank() ||
                    book.title.contains(filters.query, ignoreCase = true) ||
                    book.author.contains(filters.query, ignoreCase = true) ||
                    book.series.contains(filters.query, ignoreCase = true) ||
                    book.genre.contains(filters.query, ignoreCase = true) ||
                    book.secondaryGenre.contains(filters.query, ignoreCase = true) ||
                    book.tags.contains(filters.query, ignoreCase = true)

            val matchesStatus = filters.statusFilter == null || book.readingStatus == filters.statusFilter
            val matchesGenre = filters.genreFilter == null || book.genre.equals(filters.genreFilter, ignoreCase = true)
            val matchesSeries = filters.seriesFilter == null || book.series.equals(filters.seriesFilter, ignoreCase = true)

            matchesQuery && matchesStatus && matchesGenre && matchesSeries
        }.let { list ->
            when (filters.sort) {
                BookSortOption.RECENTLY_ADDED -> list.sortedByDescending { it.dateAdded }
                BookSortOption.TITLE_ASC -> list.sortedBy { it.title.lowercase(Locale.getDefault()) }
                BookSortOption.AUTHOR_ASC -> list.sortedBy { it.author.lowercase(Locale.getDefault()) }
                BookSortOption.SERIES_ASC -> list.sortedBy { it.series.lowercase(Locale.getDefault()).ifEmpty { "zzz" } }
                BookSortOption.RATING_DESC -> list.sortedByDescending { it.rating }
                BookSortOption.PROGRESS_DESC -> list.sortedByDescending { it.progressPercentage }
                BookSortOption.PAGES_DESC -> list.sortedByDescending { it.totalPages }
            }
        }

        val readingList = allBooks.filter { it.readingStatus == ReadingStatus.READING }
        val completedList = allBooks.filter { it.readingStatus == ReadingStatus.COMPLETED }
        val wantToReadList = allBooks.filter { it.readingStatus == ReadingStatus.WANT_TO_READ }
        val notAcquiredList = allBooks.filter { it.bookFormat == BookFormat.NOT_ACQUIRED }
        val dnfList = allBooks.filter { it.readingStatus == ReadingStatus.DID_NOT_FINISH }

        val pagesRead: Int = allBooks.sumOf { book ->
            if (book.readingStatus == ReadingStatus.COMPLETED) book.totalPages else book.currentPage
        }
        val totalPagesInLib: Int = allBooks.sumOf { it.totalPages }

        val ratedBooks = allBooks.filter { it.rating > 0 }
        val avgRating: Float = if (ratedBooks.isNotEmpty()) {
            ratedBooks.map { it.rating }.average().toFloat()
        } else 0f

        val currentGoal = filters.yearlyGoal
        val goalPct: Float = (completedList.size.toFloat() / currentGoal.toFloat()).coerceIn(0f, 1f)

        // Streak & Today stats
        val todayCalendar = Calendar.getInstance()
        val todayMidnight = todayCalendar.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todaySessions = allSessions.filter { it.date >= todayMidnight }
        val todayPages = todaySessions.sumOf { it.pagesRead }.coerceAtLeast(0)
        val todayMins = todaySessions.sumOf { it.durationMinutes }.coerceAtLeast(0)

        // 7-day sparkline history
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val weeklyHistory = (6 downTo 0).map { daysAgo ->
            val dayCal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfDay = dayCal.timeInMillis
            val endOfDay = startOfDay + 86_400_000L
            val daySessions = allSessions.filter { it.date in startOfDay until endOfDay }
            val sumPages = daySessions.sumOf { it.pagesRead }
            Pair(dayFormat.format(dayCal.time), sumPages)
        }

        // Calculate simple consecutive reading streak
        var streak = if (todaySessions.isNotEmpty()) 1 else 0
        var checkCal = Calendar.getInstance()
        for (i in 1..30) {
            checkCal.add(Calendar.DAY_OF_YEAR, -1)
            val dStart = checkCal.apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val dEnd = dStart + 86_400_000L
            val hadSession = allSessions.any { it.date in dStart until dEnd }
            if (hadSession) {
                streak++
            } else {
                break
            }
        }
        if (streak == 0 && allBooks.isNotEmpty()) {
            streak = 1 // encourage reading
        }

        // Year Breakdown
        val yearMap = mutableMapOf<String, Int>()
        allBooks.filter { it.readingStatus == ReadingStatus.COMPLETED }.forEach { b ->
            val y = if (b.readYear.isNotBlank()) b.readYear.trim() else if (b.finishDate.length >= 4) b.finishDate.substring(0, 4) else "2026"
            yearMap[y] = (yearMap[y] ?: 0) + 1
        }
        val sortedYears = yearMap.toSortedMap(compareBy { it })

        // Month Breakdown
        val monthMap = mutableMapOf<String, Int>()
        allBooks.filter { it.readingStatus == ReadingStatus.COMPLETED }.forEach { b ->
            if (b.readMonth.isNotBlank()) {
                val m = b.readMonth.split(" ").firstOrNull() ?: b.readMonth
                monthMap[m] = (monthMap[m] ?: 0) + 1
            }
        }

        // Primary Genres
        val genreMap = mutableMapOf<String, Int>()
        allBooks.forEach { b ->
            val g = if (b.genre.isNotBlank()) b.genre.trim() else "Other"
            genreMap[g] = (genreMap[g] ?: 0) + 1
        }

        // Secondary Genres
        val sGenreMap = mutableMapOf<String, Int>()
        allBooks.forEach { b ->
            if (b.secondaryGenre.isNotBlank()) {
                val sg = b.secondaryGenre.trim()
                sGenreMap[sg] = (sGenreMap[sg] ?: 0) + 1
            }
        }

        // Formats
        val formatMap = mutableMapOf<BookFormat, Int>()
        allBooks.forEach { b ->
            formatMap[b.bookFormat] = (formatMap[b.bookFormat] ?: 0) + 1
        }

        // Ratings
        val ratingMap = mutableMapOf(5 to 0, 4 to 0, 3 to 0, 2 to 0, 1 to 0)
        allBooks.forEach { b ->
            val rounded = b.rating.toInt().coerceIn(1, 5)
            if (b.rating > 0) {
                ratingMap[rounded] = (ratingMap[rounded] ?: 0) + 1
            }
        }

        // Top Series Progress (Completed / Total)
        val seriesGroups = allBooks.filter { it.series.isNotBlank() }
            .groupBy { it.series.trim() }
            .map { (name, books) ->
                val comp = books.count { it.readingStatus == ReadingStatus.COMPLETED }
                Pair(name, Pair(comp, books.size))
            }
            .sortedByDescending { it.second.second }
            .take(8)

        // Top Authors
        val authorGroups = allBooks
            .groupBy { it.author.trim() }
            .filter { it.key.isNotBlank() && it.key != "Unknown Author" }
            .map { Pair(it.key, it.value.size) }
            .sortedByDescending { it.second }
            .take(8)

        val (lastBTime, lastBName, lastBCount) = driveService.getLastBackupInfo()

        val stats = ReadingStats(
            totalBooks = allBooks.size,
            completedBooks = completedList.size,
            currentlyReadingBooks = readingList.size,
            wantToReadBooks = wantToReadList.size,
            notAcquiredBooks = notAcquiredList.size,
            dnfBooks = dnfList.size,
            totalPagesRead = pagesRead,
            totalPagesInLibrary = totalPagesInLib,
            averageRating = avgRating,
            ratedBooksCount = ratedBooks.size,
            yearlyGoal = currentGoal,
            dailyPagesGoal = filters.dailyPagesGoal,
            readingChallengeYear = filters.readingChallengeYear,
            goalPercentage = goalPct,
            todayPagesRead = todayPages,
            todayReadingMinutes = todayMins,
            currentStreakDays = streak,
            weeklyPageHistory = weeklyHistory,
            yearsReadCounts = sortedYears,
            monthsReadCounts = monthMap,
            genreCounts = genreMap.toList().sortedByDescending { it.second }.toMap(),
            secondaryGenreCounts = sGenreMap.toList().sortedByDescending { it.second }.toMap(),
            formatCounts = formatMap,
            ratingCounts = ratingMap,
            topSeries = seriesGroups,
            topAuthors = authorGroups
        )

        val refreshedDetail = selectedDetail?.let { cur -> allBooks.find { it.id == cur.id } ?: cur }

        BookUiState(
            books = allBooks,
            filteredBooks = filtered,
            currentlyReadingList = readingList,
            completedList = completedList,
            wantToReadList = wantToReadList,
            quotes = allQuotes,
            readingSessions = allSessions,
            selectedTab = filters.tab,
            searchQuery = filters.query,
            selectedStatusFilter = filters.statusFilter,
            selectedGenreFilter = filters.genreFilter,
            selectedSeriesFilter = filters.seriesFilter,
            sortOption = filters.sort,
            isGridView = filters.isGrid,
            yearlyGoal = currentGoal,
            dailyPagesGoal = filters.dailyPagesGoal,
            readingChallengeYear = filters.readingChallengeYear,
            goalNotes = filters.goalNotes,
            themeMode = filters.themeMode,
            useDynamicColor = filters.useDynamicColor,
            showThemeDialog = filters.showThemeDialog,
            stats = stats,
            availableGenres = genres,
            availableSeries = seriesList,
            selectedBookForDetail = refreshedDetail,
            showAddEditDialog = showAddEdit,
            bookToEdit = _bookToEdit.value,
            showQuickProgressDialogFor = _showQuickProgressDialogFor.value,
            showSheetsSyncDialog = _showSheetsSyncDialog.value,
            showDriveBackupDialog = _showDriveBackupDialog.value,
            showEditGoalDialog = _showEditGoalDialog.value,
            isBackingUp = backingUp,
            isRestoring = restoring,
            lastBackupTime = lastBTime,
            lastBackupFileName = lastBName,
            lastBackupCount = lastBCount,
            availableDriveBackups = driveBackups,
            showAddQuoteDialog = _showAddQuoteDialog.value,
            preselectedBookForQuote = _preselectedBookForQuote.value,
            onlineSearchResults = _onlineSearchResults.value,
            isSearchingOnline = _isSearchingOnline.value,
            onlineSearchError = _onlineSearchError.value,
            toastMessage = _toastMessage.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BookUiState()
    )

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString("app_theme_mode", mode.name).apply()
        filterParams.update { it.copy(themeMode = mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean("app_dynamic_color", enabled).apply()
        filterParams.update { it.copy(useDynamicColor = enabled) }
    }

    fun cycleThemeMode() {
        val current = filterParams.value.themeMode
        val nextMode = when (current) {
            AppThemeMode.MIDNIGHT_INDIGO -> AppThemeMode.BORDEAUX_VELVET
            AppThemeMode.BORDEAUX_VELVET -> AppThemeMode.LIGHT
            AppThemeMode.LIGHT -> AppThemeMode.DARK
            AppThemeMode.DARK -> AppThemeMode.SEPIA
            AppThemeMode.SEPIA -> AppThemeMode.SYSTEM
            AppThemeMode.SYSTEM -> AppThemeMode.MIDNIGHT_INDIGO
        }
        setThemeMode(nextMode)
        _toastMessage.value = "Theme switched to ${nextMode.title}"
    }

    fun openThemeDialog() {
        filterParams.update { it.copy(showThemeDialog = true) }
    }

    fun closeThemeDialog() {
        filterParams.update { it.copy(showThemeDialog = false) }
    }

    fun selectTab(tab: NavigationTab) {
        filterParams.update { it.copy(tab = tab) }
    }

    fun setSearchQuery(query: String) {
        filterParams.update { it.copy(query = query) }
    }

    fun setStatusFilter(status: ReadingStatus?) {
        filterParams.update { it.copy(statusFilter = status) }
    }

    fun setGenreFilter(genre: String?) {
        filterParams.update { it.copy(genreFilter = genre) }
    }

    fun setSeriesFilter(series: String?) {
        filterParams.update { it.copy(seriesFilter = series) }
    }

    fun setSortOption(option: BookSortOption) {
        filterParams.update { it.copy(sort = option) }
    }

    fun toggleGridView() {
        filterParams.update { it.copy(isGrid = !it.isGrid) }
    }

    fun setYearlyGoal(goal: Int) {
        filterParams.update { it.copy(yearlyGoal = goal) }
    }

    fun setReadingGoal(yearlyBooks: Int, dailyPages: Int, year: Int, notes: String) {
        filterParams.update {
            it.copy(
                yearlyGoal = yearlyBooks,
                dailyPagesGoal = dailyPages,
                readingChallengeYear = year,
                goalNotes = notes
            )
        }
        _toastMessage.value = "Reading goals updated ($yearlyBooks books / $dailyPages pages daily)"
    }

    fun openEditGoalDialog() {
        _showEditGoalDialog.value = true
    }

    fun closeEditGoalDialog() {
        _showEditGoalDialog.value = false
    }

    fun openDriveBackupDialog() {
        _showDriveBackupDialog.value = true
        fetchDriveBackups()
    }

    fun closeDriveBackupDialog() {
        _showDriveBackupDialog.value = false
    }

    fun fetchDriveBackups(authToken: String? = null) {
        viewModelScope.launch {
            val list = driveService.listGoogleDriveBackups(authToken)
            _availableDriveBackups.value = list
        }
    }

    fun backupToGoogleDrive(authToken: String? = null, onComplete: ((DriveBackupResult) -> Unit)? = null) {
        viewModelScope.launch {
            _isBackingUp.value = true
            val currentState = uiState.value
            val result = driveService.backupToGoogleDrive(
                books = currentState.books,
                sessions = currentState.readingSessions,
                quotes = currentState.quotes,
                yearlyGoal = currentState.yearlyGoal,
                authToken = authToken
            )
            _isBackingUp.value = false
            when (result) {
                is DriveBackupResult.Success -> {
                    _toastMessage.value = result.message
                    fetchDriveBackups(authToken)
                }
                is DriveBackupResult.Error -> {
                    _toastMessage.value = result.message
                }
            }
            onComplete?.invoke(result)
        }
    }

    fun restoreFromDriveBackup(fileIdOrPath: String, authToken: String? = null, onComplete: ((DriveRestoreResult) -> Unit)? = null) {
        viewModelScope.launch {
            _isRestoring.value = true
            val result = driveService.restoreFromBackup(fileIdOrPath, authToken)
            _isRestoring.value = false
            when (result) {
                is DriveRestoreResult.Success -> {
                    repository.restoreFullBackup(result.payload)
                    if (result.payload.yearlyGoal > 0) {
                        setYearlyGoal(result.payload.yearlyGoal)
                    }
                    _toastMessage.value = "Successfully restored ${result.payload.books.size} books & records!"
                    closeDriveBackupDialog()
                }
                is DriveRestoreResult.Error -> {
                    _toastMessage.value = result.message
                }
            }
            onComplete?.invoke(result)
        }
    }

    fun exportFullBackupJson(): String {
        val currentState = uiState.value
        return driveService.createBackupJson(
            books = currentState.books,
            sessions = currentState.readingSessions,
            quotes = currentState.quotes,
            yearlyGoal = currentState.yearlyGoal
        )
    }

    fun restoreFromBackupJson(jsonString: String, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val payload = driveService.parseBackupJson(jsonString)
            if (payload != null) {
                repository.restoreFullBackup(payload)
                if (payload.yearlyGoal > 0) {
                    setYearlyGoal(payload.yearlyGoal)
                }
                _toastMessage.value = "Restored ${payload.books.size} books successfully"
                onComplete(true, "Successfully restored ${payload.books.size} books and ${payload.readingSessions.size} reading sessions.")
            } else {
                onComplete(false, "Invalid backup JSON format.")
            }
        }
    }

    fun openBookDetail(book: Book) {
        _selectedBookForDetail.value = book
    }

    fun closeBookDetail() {
        _selectedBookForDetail.value = null
    }

    fun openAddBookDialog() {
        _bookToEdit.value = null
        _onlineSearchResults.value = emptyList()
        _onlineSearchError.value = null
        _showAddEditDialog.value = true
    }

    fun openEditBookDialog(book: Book) {
        _bookToEdit.value = book
        _onlineSearchResults.value = emptyList()
        _onlineSearchError.value = null
        _showAddEditDialog.value = true
    }

    fun closeAddEditDialog() {
        _showAddEditDialog.value = false
        _bookToEdit.value = null
        _onlineSearchResults.value = emptyList()
    }

    fun openQuickProgressDialog(book: Book) {
        _showQuickProgressDialogFor.value = book
    }

    fun closeQuickProgressDialog() {
        _showQuickProgressDialogFor.value = null
    }

    fun openSheetsSyncDialog() {
        _showSheetsSyncDialog.value = true
    }

    fun closeSheetsSyncDialog() {
        _showSheetsSyncDialog.value = false
    }

    fun openAddQuoteDialog(book: Book? = null) {
        _preselectedBookForQuote.value = book
        _showAddQuoteDialog.value = true
    }

    fun closeAddQuoteDialog() {
        _showAddQuoteDialog.value = false
        _preselectedBookForQuote.value = null
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun searchOnline(query: String) {
        viewModelScope.launch {
            _isSearchingOnline.value = true
            _onlineSearchError.value = null
            try {
                val results = if (query.all { it.isDigit() || it == '-' } && query.length >= 8) {
                    val direct = repository.searchOnlineByIsbn(query)
                    if (direct != null) listOf(direct) else repository.searchOnlineBooks(query)
                } else {
                    repository.searchOnlineBooks(query)
                }
                _onlineSearchResults.value = results
                if (results.isEmpty()) {
                    _onlineSearchError.value = "No books found for \"$query\""
                }
            } catch (e: Exception) {
                _onlineSearchError.value = "Search error: ${e.localizedMessage ?: "Check connection"}"
            } finally {
                _isSearchingOnline.value = false
            }
        }
    }

    fun clearOnlineSearchResults() {
        _onlineSearchResults.value = emptyList()
        _onlineSearchError.value = null
        _isSearchingOnline.value = false
    }

    fun saveBook(book: Book) {
        viewModelScope.launch {
            if (book.id == 0L) {
                val newId = repository.insertBook(book)
                _toastMessage.value = "Added \"${book.title}\" to library"
                closeAddEditDialog()
            } else {
                repository.updateBook(book)
                _toastMessage.value = "Updated \"${book.title}\""
                closeAddEditDialog()
                if (_selectedBookForDetail.value?.id == book.id) {
                    _selectedBookForDetail.value = book
                }
            }
        }
    }

    fun deleteBook(book: Book) {
        viewModelScope.launch {
            repository.deleteBook(book)
            _toastMessage.value = "Deleted \"${book.title}\""
            closeBookDetail()
        }
    }

    fun updateBookProgress(bookId: Long, newPage: Int, totalPages: Int) {
        viewModelScope.launch {
            repository.updateProgress(bookId, newPage, totalPages)
            _toastMessage.value = "Progress updated to page $newPage of $totalPages"
        }
    }

    fun markBookCompleted(book: Book) {
        markBookAsCompleted(book)
    }

    fun markBookAsCompleted(book: Book) {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = dateFormat.format(Date())
            val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())
            val updated = book.copy(
                currentPage = book.totalPages,
                status = ReadingStatus.COMPLETED.name,
                finishDate = if (book.finishDate.isBlank()) todayStr else book.finishDate,
                readMonth = if (book.readMonth.isBlank()) monthFormat.format(Date()) else book.readMonth,
                readYear = if (book.readYear.isBlank()) yearFormat.format(Date()) else book.readYear
            )
            repository.updateBook(updated)
            _toastMessage.value = "Congratulations on finishing \"${book.title}\"!"
        }
    }

    fun quickAddPages(book: Book, delta: Int) {
        val newPage = (book.currentPage + delta).coerceIn(0, book.totalPages)
        updateBookProgress(book.id, newPage, book.totalPages)
    }

    fun toggleFavorite(book: Book) {
        viewModelScope.launch {
            val newFav = !book.isFavorite
            repository.toggleFavorite(book.id, newFav)
            _selectedBookForDetail.value = _selectedBookForDetail.value?.copy(isFavorite = newFav)
        }
    }

    fun saveQuote(bookId: Long, bookTitle: String, author: String, quoteText: String, page: Int?, chapter: String) {
        viewModelScope.launch {
            val quote = ReadingQuote(
                id = 0,
                bookId = bookId,
                bookTitle = bookTitle,
                bookAuthor = author,
                quoteText = quoteText.trim(),
                pageNumber = page,
                chapter = chapter.trim(),
                dateAdded = System.currentTimeMillis()
            )
            repository.insertQuote(quote)
            _toastMessage.value = "Quote saved to journal"
            closeAddQuoteDialog()
        }
    }

    fun deleteQuote(quoteId: Long) {
        viewModelScope.launch {
            repository.deleteQuote(quoteId)
            _toastMessage.value = "Quote removed"
        }
    }

    fun resetToSampleData() {
        viewModelScope.launch {
            repository.resetToSampleData()
            _toastMessage.value = "Reset library to default collection"
        }
    }

    suspend fun exportCsvString(): String {
        return repository.exportToCsv()
    }

    fun searchOnlineBooks(query: String) = searchOnline(query)

    fun clearOnlineSearch() = clearOnlineSearchResults()

    fun importGoogleSheetUrl(url: String, onComplete: (ImportResult) -> Unit) {
        viewModelScope.launch {
            val result = repository.importFromGoogleSheetUrl(url)
            if (result.success) {
                _toastMessage.value = result.message
            }
            onComplete(result)
        }
    }

    fun importCsvString(csv: String, onComplete: (ImportResult) -> Unit) {
        viewModelScope.launch {
            val result = repository.importFromCsv(csv)
            if (result.success) {
                _toastMessage.value = result.message
            }
            onComplete(result)
        }
    }

    val readingSessions: Flow<List<ReadingSession>> = repository.allReadingSessions

    fun getSessionsForBook(bookId: Long): Flow<List<ReadingSession>> = repository.getSessionsForBook(bookId)

    fun logReadingSession(
        bookId: Long,
        bookTitle: String,
        startPage: Int,
        endPage: Int,
        durationMinutes: Int = 0,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val session = ReadingSession(
                bookId = bookId,
                bookTitle = bookTitle,
                startPage = startPage,
                endPage = endPage,
                pagesRead = (endPage - startPage).coerceAtLeast(0),
                durationMinutes = durationMinutes,
                date = System.currentTimeMillis(),
                notes = notes
            )
            repository.insertReadingSession(session)
            // Also update current page on book
            val currentBook = _selectedBookForDetail.value ?: repository.allBooks.first().find { it.id == bookId }
            if (currentBook != null) {
                repository.updateProgress(bookId, endPage, currentBook.totalPages)
            }
            _toastMessage.value = "Reading session logged (+${session.pagesRead} pages)"
        }
    }

    fun deleteReadingSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteReadingSessionById(sessionId)
            _toastMessage.value = "Reading session deleted"
        }
    }
}
