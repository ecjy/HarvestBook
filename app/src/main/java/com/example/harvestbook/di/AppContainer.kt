package com.example.harvestbook.di

import android.content.Context
import androidx.room.Room
import com.example.harvestbook.core.database.HarvestBookDatabase
import com.example.harvestbook.core.database.repository.RoomAppStateRepository
import com.example.harvestbook.core.database.repository.RoomBookRepository
import com.example.harvestbook.core.database.repository.RoomReadingSessionRepository
import com.example.harvestbook.core.database.repository.RoomTrackedAppRepository
import com.example.harvestbook.core.domain.repository.AppStateRepository
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.time.SystemClock
import com.example.harvestbook.core.domain.usecase.AddBook
import com.example.harvestbook.core.domain.usecase.AttributeSession
import com.example.harvestbook.core.domain.usecase.GetLibrary
import com.example.harvestbook.core.domain.usecase.GetTodaySummary
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.domain.search.BookSearchClient
import com.example.harvestbook.core.domain.search.CompositeBookSearch
import com.example.harvestbook.core.domain.usecase.SaveManualSession
import com.example.harvestbook.core.domain.usecase.SetBookDefaultApp
import com.example.harvestbook.core.domain.usecase.UpdateSessionNotes
import com.example.harvestbook.prefs.ActiveSessionPrefs
import com.example.harvestbook.prefs.GoalPrefs
import com.example.harvestbook.search.GoogleBooksClient
import com.example.harvestbook.search.OpenLibraryClient
import com.example.harvestbook.sync.Reconciler
import com.example.harvestbook.util.BatteryOptimizationHelper
import com.example.harvestbook.core.tracking.notification.AttributionNotifier
import com.example.harvestbook.core.tracking.permission.UsagePermissionChecker
import com.example.harvestbook.core.tracking.usage.UsageStatsReader
import com.example.harvestbook.core.tracking.worker.ReconciliationScheduler
import com.example.harvestbook.core.tracking.worker.ReconciliationWorkerFactory
import com.example.harvestbook.prefs.OnboardingPrefs
import com.example.harvestbook.util.InstalledAppLookup

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val clock: Clock = SystemClock()

    val database: HarvestBookDatabase = Room.databaseBuilder(
        appContext,
        HarvestBookDatabase::class.java,
        "harvestbook.db",
    )
        .addMigrations(
            HarvestBookDatabase.MIGRATION_1_2,
            HarvestBookDatabase.MIGRATION_2_3,
            HarvestBookDatabase.MIGRATION_3_4,
            HarvestBookDatabase.MIGRATION_4_5,
        )
        .build()

    val bookRepository: BookRepository = RoomBookRepository(database.bookDao())
    val sessionRepository: ReadingSessionRepository = RoomReadingSessionRepository(database.readingSessionDao())
    val trackedAppRepository: TrackedAppRepository = RoomTrackedAppRepository(database.trackedAppDao())
    val appStateRepository: AppStateRepository = RoomAppStateRepository(database.appStateDao())

    val reconcileSessions = ReconcileSessions(sessionRepository, appStateRepository)
    val attributeSession = AttributeSession(sessionRepository, appStateRepository, clock)
    val getTodaySummary = GetTodaySummary(sessionRepository, bookRepository, clock)
    val getLibrary = GetLibrary(bookRepository, sessionRepository)
    val addBook = AddBook(bookRepository, clock)
    val saveManualSession = SaveManualSession(sessionRepository, appStateRepository, clock)
    val setBookDefaultApp = SetBookDefaultApp(bookRepository)
    val updateSessionNotes = UpdateSessionNotes(sessionRepository)
    val markIntentToRead = com.example.harvestbook.core.domain.usecase.MarkIntentToRead(appStateRepository, clock)
    val getReadingStats = com.example.harvestbook.core.domain.usecase.GetReadingStats(sessionRepository, clock)
    val activeSessionPrefs = ActiveSessionPrefs(appContext)
    val goalPrefs = GoalPrefs(appContext)
    val goalReminderScheduler = com.example.harvestbook.sync.GoalReminderScheduler(appContext)

    val bookSearch: BookSearchClient = CompositeBookSearch(
        primary = GoogleBooksClient(),
        fallback = OpenLibraryClient(),
    )

    val usageReader = UsageStatsReader(appContext)
    val permissionChecker = UsagePermissionChecker(appContext)
    val attributionNotifier = AttributionNotifier(appContext)

    val workerFactory = ReconciliationWorkerFactory(
        reader = usageReader,
        trackedApps = trackedAppRepository,
        sessions = sessionRepository,
        reconcile = reconcileSessions,
        notifier = attributionNotifier,
        clock = clock,
    )

    val scheduler = ReconciliationScheduler(appContext)
    val onboardingPrefs = OnboardingPrefs(appContext)
    val installedAppLookup = InstalledAppLookup(appContext)

    val reconciler = Reconciler(
        usageReader = usageReader,
        trackedApps = trackedAppRepository,
        sessionRepo = sessionRepository,
        bookRepo = bookRepository,
        reconcile = reconcileSessions,
        notifier = attributionNotifier,
        permission = permissionChecker,
        clock = clock,
    )

    val batteryHelper = BatteryOptimizationHelper(appContext)
}
