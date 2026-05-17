# HarvestBook V1 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship a Play Store-ready Android app that auto-detects reading sessions in ebook apps via `UsageStatsManager`, lets users attribute each session to a book with smart defaults, and shows daily reading time + per-book totals — all stored locally in Room.

**Architecture:** Multi-module (per `CLAUDE.md`): `:app` hosts NavHost + DI container + WorkManager wiring; `:core:domain` holds pure-Kotlin models + repository interfaces + use cases; `:core:database` implements the repositories; `:core:tracking` wraps `UsageStatsManager` and runs a periodic `ReconciliationWorker`; `:feature:*` modules own their Compose screens. Manual constructor DI via an `Application`-owned `AppContainer` — no Hilt (avoids more AGP 9.x + KSP drama).

**Tech Stack:** Kotlin 2.2.10, Compose (BOM 2026.02.01), Material3, Room 2.8.4, KSP 2.2.10-2.0.2, WorkManager (to add), Navigation Compose (to add), DataStore Preferences (to add), `kotlinx-coroutines-android` (to add), AGP 9.2.1, minSdk 26 / target 36.

**Scoping decisions locked:**
- Tracking: WorkManager batch reconciliation every ~15 min (no foreground service in V1)
- Attribution UX: notification → modal bottom sheet
- Stats screen: deferred to V1.1
- DI: manual constructor injection via `AppContainer`

---

## Module dependency graph (target end of V1)

```
:app ──► :feature:onboarding ──┐
   ├──► :feature:today ────────┤
   ├──► :feature:library ──────┤──► :core:domain
   ├──► :core:tracking ────────┤
   └──► :core:database ────────┘──► :core:domain

:core:database also depends on :core:domain (implements its repository interfaces).
:core:tracking depends on :core:domain + :core:database.
:feature:* depend on :core:domain only (plus Compose, ViewModel).
```

`:feature:stats` stays empty scaffold for V1.

---

## File structure summary

### `:core:domain` (currently empty — entire content created in Phase 1)
- `model/Book.kt`, `model/ReadingSession.kt`, `model/TrackedApp.kt`, `model/AppPreset.kt`
- `repository/BookRepository.kt`, `repository/ReadingSessionRepository.kt`, `repository/TrackedAppRepository.kt`, `repository/AppStateRepository.kt`
- `time/Clock.kt` (interface) + `time/SystemClock.kt` (impl)
- `usecase/ReconcileSessions.kt`, `usecase/AttributeSession.kt`, `usecase/GetTodaySummary.kt`, `usecase/GetLibrary.kt`, `usecase/AddBook.kt`, `usecase/SetTrackedApp.kt`

### `:core:database` (add to existing)
- Add `:core:domain` dependency
- `mapper/EntityMappers.kt` (entity ↔ domain model)
- `repository/RoomBookRepository.kt`, `repository/RoomReadingSessionRepository.kt`, `repository/RoomTrackedAppRepository.kt`, `repository/RoomAppStateRepository.kt`

### `:core:tracking` (entire content created in Phase 2)
- `permission/UsagePermissionChecker.kt`
- `usage/UsageStatsReader.kt` (wraps `UsageStatsManager.queryEvents`)
- `usage/SessionDetector.kt` (event stream → list of completed sessions)
- `apps/AppPresets.kt` (Kindle, Libby, Kobo, GPB, Moon+) + `apps/InstalledAppLookup.kt`
- `worker/ReconciliationWorker.kt` + `worker/ReconciliationScheduler.kt`
- `notification/AttributionNotifier.kt` + `notification/NotificationChannels.kt`

### `:app`
- `HarvestBookApplication.kt`
- `di/AppContainer.kt` + `di/AppContainerCompositionLocal.kt`
- `MainActivity.kt` (rewrite — host NavHost)
- `nav/AppNavHost.kt`, `nav/Routes.kt`
- `ui/theme/Color.kt` (rewrite — warm-paper palette), `ui/theme/Type.kt` (rewrite), `ui/theme/Theme.kt` (rewrite), `ui/theme/Shapes.kt` (new)
- `ui/settings/SettingsScreen.kt` + `ui/settings/SettingsViewModel.kt`
- `ui/attribution/AttributionSheet.kt` + `ui/attribution/AttributionViewModel.kt`
- `prefs/OnboardingPrefs.kt` (DataStore — tracks first-launch-done flag)

### `:feature:onboarding`
- `OnboardingNavGraph.kt`, `OnboardingViewModel.kt`
- `screen/WelcomeScreen.kt`, `screen/UsageAccessScreen.kt`, `screen/NotificationsScreen.kt`, `screen/PickAppsScreen.kt`

### `:feature:today`
- `TodayScreen.kt`, `TodayViewModel.kt`

### `:feature:library`
- `LibraryScreen.kt`, `LibraryViewModel.kt`
- `BookDetailScreen.kt`, `BookDetailViewModel.kt`
- `AddBookDialog.kt`

### `:app/src/main/AndroidManifest.xml` — add permissions + register Application class

---

## Acceptance criteria (V1 ships when all green)

Mapped to user verification list:

1. **Onboarding** walks new user through Usage Access → Notifications → Pick apps → Today screen (Phases 1-3)
2. **Reading in Kindle ~5 min, leaving** → within 15 min, app shows unattributed session + posts notification (Phases 2, 4, 7)
3. **Tap notification → attribution sheet** opens, pick book, save (Phases 6, 7)
4. **Next Kindle session → smart default** = previous book (Phase 6)
5. **Today shows confirmed session; Library shows cumulative time** (Phases 4, 5)
6. **Kill app, reboot phone, reopen** → data persists, WorkManager survives (Phase 9 verification)
7. **`gradlew.bat test` green** end-to-end (every phase)

---

# Phase 1 — Foundation: domain layer + repositories + dependency catalog

**Goal:** Establish `:core:domain` with models, repository interfaces, use cases (all pure Kotlin, TDD). Update `:core:database` to implement repositories. Add the rest of the deps we'll need across the build.

### Task 1.1: Extend version catalog

**Files:**
- Modify: `gradle/libs.versions.toml`

- [ ] **Step 1: Add versions + libraries + plugin entries**

Edit `gradle/libs.versions.toml`. Add to `[versions]`:

```toml
coroutines = "1.11.0"
navigationCompose = "2.10.0"
workManager = "2.10.5"
datastore = "1.1.7"
lifecycleViewmodelCompose = "2.10.0"
```

Add to `[libraries]`:

```toml
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }
androidx-work-runtime-ktx = { group = "androidx.work", name = "work-runtime-ktx", version.ref = "workManager" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-work-testing = { group = "androidx.work", name = "work-testing", version.ref = "workManager" }
```

No plugin changes.

- [ ] **Step 2: Verify the catalog parses**

Run: `gradlew.bat help -q`
Expected: BUILD SUCCESSFUL, no catalog errors.

- [ ] **Step 3: Commit**

```bash
git add gradle/libs.versions.toml
git commit -m "build: add coroutines/navigation/workmanager/datastore to version catalog"
```

---

### Task 1.2: Domain models

**Files:**
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/model/Book.kt`
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/model/ReadingSession.kt`
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/model/TrackedApp.kt`
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/model/AppPreset.kt`
- Test: `core/domain/src/test/kotlin/com/example/harvestbook/core/domain/model/ReadingSessionTest.kt`

- [ ] **Step 1: Write failing test for `ReadingSession.durationMs`**

```kotlin
// core/domain/src/test/kotlin/com/example/harvestbook/core/domain/model/ReadingSessionTest.kt
package com.example.harvestbook.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingSessionTest {
    @Test fun durationMs_isEndMinusStart() {
        val s = ReadingSession(
            id = 1L, bookId = null, packageName = "com.amazon.kindle",
            startEpochMs = 1_000L, endEpochMs = 1_500L, confirmed = false
        )
        assertEquals(500L, s.durationMs)
    }
}
```

- [ ] **Step 2: Run test, expect compile failure**

Run: `gradlew.bat :core:domain:test`
Expected: FAIL (class `ReadingSession` not found).

- [ ] **Step 3: Create the models**

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/model/Book.kt
package com.example.harvestbook.core.domain.model

data class Book(
    val id: Long,
    val title: String,
    val author: String?,
    val createdAt: Long,
)
```

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/model/ReadingSession.kt
package com.example.harvestbook.core.domain.model

data class ReadingSession(
    val id: Long,
    val bookId: Long?,
    val packageName: String,
    val startEpochMs: Long,
    val endEpochMs: Long,
    val confirmed: Boolean,
) {
    val durationMs: Long get() = endEpochMs - startEpochMs
}
```

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/model/TrackedApp.kt
package com.example.harvestbook.core.domain.model

data class TrackedApp(
    val packageName: String,
    val displayName: String,
    val enabled: Boolean,
)
```

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/model/AppPreset.kt
package com.example.harvestbook.core.domain.model

data class AppPreset(
    val packageName: String,
    val displayName: String,
    val brandHex: String,
)

object AppPresets {
    val ALL: List<AppPreset> = listOf(
        AppPreset("com.amazon.kindle", "Kindle", "#FF9900"),
        AppPreset("com.overdrive.mobile.android.libby", "Libby", "#3164D9"),
        AppPreset("com.kobobooks.android", "Kobo", "#B12704"),
        AppPreset("com.google.android.apps.books", "Google Play Books", "#4285F4"),
        AppPreset("com.flyersoft.moonreaderp", "Moon+ Reader", "#8E44AD"),
        AppPreset("com.flyersoft.moonreader", "Moon+ Reader", "#8E44AD"),
    )
}
```

- [ ] **Step 4: Verify test passes**

Run: `gradlew.bat :core:domain:test`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add core/domain/src
git commit -m "feat(domain): add Book, ReadingSession, TrackedApp, AppPreset models"
```

---

### Task 1.3: Repository interfaces + Clock abstraction

**Files:**
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/time/Clock.kt`
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/repository/BookRepository.kt`
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/repository/ReadingSessionRepository.kt`
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/repository/TrackedAppRepository.kt`
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/repository/AppStateRepository.kt`
- Modify: `core/domain/build.gradle.kts` (add coroutines)

- [ ] **Step 1: Add coroutines dep to `:core:domain`**

```kotlin
// core/domain/build.gradle.kts — full file
plugins {
    alias(libs.plugins.kotlinJvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

dependencies {
    api(libs.kotlinx.coroutines.android.let { dep ->
        // Use core, not -android in pure JVM module
        dep
    })
}
```

Correction — pure JVM module should use `kotlinx-coroutines-core`. Adjust catalog:

In `gradle/libs.versions.toml` `[libraries]` add:

```toml
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "coroutines" }
```

Then `core/domain/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.kotlinJvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

dependencies {
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
```

- [ ] **Step 2: Add Clock interface + SystemClock**

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/time/Clock.kt
package com.example.harvestbook.core.domain.time

fun interface Clock {
    fun nowMs(): Long
}

class SystemClock : Clock {
    override fun nowMs(): Long = System.currentTimeMillis()
}
```

- [ ] **Step 3: Repository interfaces**

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/repository/BookRepository.kt
package com.example.harvestbook.core.domain.repository

import com.example.harvestbook.core.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeAll(): Flow<List<Book>>
    suspend fun getById(id: Long): Book?
    suspend fun upsert(book: Book): Long
    suspend fun delete(book: Book)
}
```

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/repository/ReadingSessionRepository.kt
package com.example.harvestbook.core.domain.repository

import com.example.harvestbook.core.domain.model.ReadingSession
import kotlinx.coroutines.flow.Flow

interface ReadingSessionRepository {
    suspend fun insert(session: ReadingSession): Long
    suspend fun update(session: ReadingSession)
    suspend fun getById(id: Long): ReadingSession?
    fun observeForRange(startMs: Long, endMs: Long): Flow<List<ReadingSession>>
    fun observeForBook(bookId: Long): Flow<List<ReadingSession>>
    fun observeUnconfirmed(): Flow<List<ReadingSession>>
}
```

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/repository/TrackedAppRepository.kt
package com.example.harvestbook.core.domain.repository

import com.example.harvestbook.core.domain.model.TrackedApp
import kotlinx.coroutines.flow.Flow

interface TrackedAppRepository {
    fun observeAll(): Flow<List<TrackedApp>>
    fun observeEnabled(): Flow<List<TrackedApp>>
    suspend fun upsert(app: TrackedApp)
    suspend fun setEnabled(packageName: String, enabled: Boolean)
}
```

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/repository/AppStateRepository.kt
package com.example.harvestbook.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface AppStateRepository {
    fun observeLastBookId(packageName: String): Flow<Long?>
    suspend fun getLastBookId(packageName: String): Long?
    suspend fun setLastBookId(packageName: String, bookId: Long?, nowMs: Long)
}
```

- [ ] **Step 4: Run tests + build to verify catalog is wired**

Run: `gradlew.bat :core:domain:build`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add gradle/libs.versions.toml core/domain
git commit -m "feat(domain): add Clock + repository interfaces"
```

---

### Task 1.4: `ReconcileSessions` use case (TDD)

**Goal:** Given a list of (packageName, startMs, endMs) tuples from the tracker, persist any whose end is more recent than the last-seen end per package. Idempotent — re-running with overlapping windows must not double-insert.

**Files:**
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/ReconcileSessions.kt`
- Test: `core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/ReconcileSessionsTest.kt`

- [ ] **Step 1: Fake `ReadingSessionRepository` for tests**

```kotlin
// core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/FakeSessionRepo.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeSessionRepo : ReadingSessionRepository {
    private val state = MutableStateFlow<List<ReadingSession>>(emptyList())
    val all: List<ReadingSession> get() = state.value
    private var nextId = 1L

    override suspend fun insert(session: ReadingSession): Long {
        val withId = session.copy(id = nextId++)
        state.value = state.value + withId
        return withId.id
    }
    override suspend fun update(session: ReadingSession) {
        state.value = state.value.map { if (it.id == session.id) session else it }
    }
    override suspend fun getById(id: Long): ReadingSession? = state.value.find { it.id == id }
    override fun observeForRange(startMs: Long, endMs: Long): Flow<List<ReadingSession>> =
        state.map { it.filter { s -> s.startEpochMs < endMs && s.endEpochMs > startMs } }
    override fun observeForBook(bookId: Long): Flow<List<ReadingSession>> =
        state.map { it.filter { s -> s.bookId == bookId } }
    override fun observeUnconfirmed(): Flow<List<ReadingSession>> =
        state.map { it.filter { s -> !s.confirmed } }
}
```

- [ ] **Step 2: Write failing tests**

```kotlin
// core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/ReconcileSessionsTest.kt
package com.example.harvestbook.core.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ReconcileSessionsTest {

    @Test fun insertsNewSessions_asUnconfirmed() = runTest {
        val repo = FakeSessionRepo()
        val sut = ReconcileSessions(repo)

        val detected = listOf(
            DetectedSession("com.amazon.kindle", 1_000L, 1_500L),
            DetectedSession("com.amazon.kindle", 2_000L, 2_800L),
        )
        val inserted = sut(detected)

        assertEquals(2, inserted)
        assertEquals(2, repo.all.size)
        assertEquals(false, repo.all[0].confirmed)
        assertEquals(null, repo.all[0].bookId)
    }

    @Test fun skipsAlreadyKnownSessions() = runTest {
        val repo = FakeSessionRepo()
        val sut = ReconcileSessions(repo)
        sut(listOf(DetectedSession("com.amazon.kindle", 1_000L, 1_500L)))

        val insertedSecondCall = sut(listOf(
            DetectedSession("com.amazon.kindle", 1_000L, 1_500L), // duplicate
            DetectedSession("com.amazon.kindle", 2_000L, 2_800L), // new
        ))

        assertEquals(1, insertedSecondCall)
        assertEquals(2, repo.all.size)
    }

    @Test fun perPackageIsolation() = runTest {
        val repo = FakeSessionRepo()
        val sut = ReconcileSessions(repo)
        sut(listOf(DetectedSession("com.amazon.kindle", 1_000L, 1_500L)))

        val inserted = sut(listOf(
            DetectedSession("com.overdrive.mobile.android.libby", 1_000L, 1_500L),
        ))

        assertEquals(1, inserted) // same window, different package = new
    }
}
```

- [ ] **Step 3: Run, expect compile failure**

Run: `gradlew.bat :core:domain:test --tests "*ReconcileSessionsTest*"`
Expected: FAIL.

- [ ] **Step 4: Implement `ReconcileSessions`**

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/ReconcileSessions.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.first

data class DetectedSession(
    val packageName: String,
    val startEpochMs: Long,
    val endEpochMs: Long,
)

class ReconcileSessions(
    private val sessions: ReadingSessionRepository,
) {
    /** Returns count of newly-inserted sessions. */
    suspend operator fun invoke(detected: List<DetectedSession>): Int {
        if (detected.isEmpty()) return 0
        val windowStart = detected.minOf { it.startEpochMs }
        val windowEnd = detected.maxOf { it.endEpochMs }
        val existing = sessions
            .observeForRange(windowStart - 1, windowEnd + 1)
            .first()
        val existingKey: Set<Triple<String, Long, Long>> = existing
            .map { Triple(it.packageName, it.startEpochMs, it.endEpochMs) }
            .toSet()

        var inserted = 0
        for (d in detected) {
            val key = Triple(d.packageName, d.startEpochMs, d.endEpochMs)
            if (key in existingKey) continue
            sessions.insert(ReadingSession(
                id = 0L,
                bookId = null,
                packageName = d.packageName,
                startEpochMs = d.startEpochMs,
                endEpochMs = d.endEpochMs,
                confirmed = false,
            ))
            inserted++
        }
        return inserted
    }
}
```

- [ ] **Step 5: Run tests, expect PASS**

Run: `gradlew.bat :core:domain:test --tests "*ReconcileSessionsTest*"`
Expected: 3 tests pass.

- [ ] **Step 6: Commit**

```bash
git add core/domain/src
git commit -m "feat(domain): add ReconcileSessions use case (idempotent insert)"
```

---

### Task 1.5: `AttributeSession` use case (TDD)

**Goal:** Set a session's `bookId` + `confirmed=true`, and update `AppStateRepository.lastBookId` for that package.

**Files:**
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/AttributeSession.kt`
- Test: `core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/AttributeSessionTest.kt`
- Create test helper: `core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/FakeAppStateRepo.kt`

- [ ] **Step 1: Fake `AppStateRepository`**

```kotlin
// core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/FakeAppStateRepo.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.repository.AppStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeAppStateRepo : AppStateRepository {
    private data class Row(val pkg: String, val bookId: Long?, val updatedAt: Long)
    private val state = MutableStateFlow<List<Row>>(emptyList())

    override fun observeLastBookId(packageName: String): Flow<Long?> =
        state.map { rows -> rows.firstOrNull { it.pkg == packageName }?.bookId }

    override suspend fun getLastBookId(packageName: String): Long? =
        state.value.firstOrNull { it.pkg == packageName }?.bookId

    override suspend fun setLastBookId(packageName: String, bookId: Long?, nowMs: Long) {
        state.value = state.value.filterNot { it.pkg == packageName } +
            Row(packageName, bookId, nowMs)
    }
}
```

- [ ] **Step 2: Failing test**

```kotlin
// core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/AttributeSessionTest.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.time.Clock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AttributeSessionTest {

    private val clock = Clock { 9_999L }

    @Test fun setsBookId_marksConfirmed_updatesAppState() = runTest {
        val sessionRepo = FakeSessionRepo()
        val appStateRepo = FakeAppStateRepo()
        val sId = sessionRepo.insert(ReadingSession(
            id = 0, bookId = null, packageName = "com.amazon.kindle",
            startEpochMs = 1_000, endEpochMs = 2_000, confirmed = false,
        ))
        val sut = AttributeSession(sessionRepo, appStateRepo, clock)

        sut(sessionId = sId, bookId = 42L)

        val updated = sessionRepo.getById(sId)!!
        assertEquals(42L, updated.bookId)
        assertTrue(updated.confirmed)
        assertEquals(42L, appStateRepo.getLastBookId("com.amazon.kindle"))
    }

    @Test fun nullBookId_marksWasntReading_doesNotUpdateAppState() = runTest {
        val sessionRepo = FakeSessionRepo()
        val appStateRepo = FakeAppStateRepo()
        appStateRepo.setLastBookId("com.amazon.kindle", 7L, 0L)
        val sId = sessionRepo.insert(ReadingSession(
            id = 0, bookId = null, packageName = "com.amazon.kindle",
            startEpochMs = 1_000, endEpochMs = 2_000, confirmed = false,
        ))
        val sut = AttributeSession(sessionRepo, appStateRepo, clock)

        sut(sessionId = sId, bookId = null)

        val updated = sessionRepo.getById(sId)!!
        assertEquals(null, updated.bookId)
        assertTrue(updated.confirmed)
        // app state untouched
        assertEquals(7L, appStateRepo.getLastBookId("com.amazon.kindle"))
    }
}
```

- [ ] **Step 3: Run, expect FAIL**

Run: `gradlew.bat :core:domain:test --tests "*AttributeSessionTest*"`
Expected: FAIL.

- [ ] **Step 4: Implement**

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/AttributeSession.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.repository.AppStateRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.time.Clock

class AttributeSession(
    private val sessions: ReadingSessionRepository,
    private val appState: AppStateRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(sessionId: Long, bookId: Long?) {
        val s = sessions.getById(sessionId) ?: return
        sessions.update(s.copy(bookId = bookId, confirmed = true))
        if (bookId != null) {
            appState.setLastBookId(s.packageName, bookId, clock.nowMs())
        }
    }
}
```

- [ ] **Step 5: Run, expect PASS**

Run: `gradlew.bat :core:domain:test --tests "*AttributeSessionTest*"`
Expected: 2 tests pass.

- [ ] **Step 6: Commit**

```bash
git add core/domain/src
git commit -m "feat(domain): add AttributeSession use case"
```

---

### Task 1.6: `:core:database` implements the repository interfaces

**Files:**
- Modify: `core/database/build.gradle.kts` (add `:core:domain` dep)
- Create: `core/database/src/main/java/com/example/harvestbook/core/database/mapper/EntityMappers.kt`
- Create: `core/database/src/main/java/com/example/harvestbook/core/database/repository/RoomBookRepository.kt`
- Create: `core/database/src/main/java/com/example/harvestbook/core/database/repository/RoomReadingSessionRepository.kt`
- Create: `core/database/src/main/java/com/example/harvestbook/core/database/repository/RoomTrackedAppRepository.kt`
- Create: `core/database/src/main/java/com/example/harvestbook/core/database/repository/RoomAppStateRepository.kt`
- Test: `core/database/src/test/java/com/example/harvestbook/core/database/repository/RoomBookRepositoryTest.kt` (one round-trip test as smoke)

- [ ] **Step 1: Add domain dep**

Edit `core/database/build.gradle.kts`, add to `dependencies { ... }`:

```kotlin
implementation(project(":core:domain"))
```

- [ ] **Step 2: Mappers**

```kotlin
// core/database/src/main/java/com/example/harvestbook/core/database/mapper/EntityMappers.kt
package com.example.harvestbook.core.database.mapper

import com.example.harvestbook.core.database.entity.AppStateEntity
import com.example.harvestbook.core.database.entity.BookEntity
import com.example.harvestbook.core.database.entity.ReadingSessionEntity
import com.example.harvestbook.core.database.entity.TrackedAppEntity
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.model.TrackedApp

fun BookEntity.toDomain() = Book(id, title, author, createdAt)
fun Book.toEntity() = BookEntity(id, title, author, createdAt)

fun ReadingSessionEntity.toDomain() = ReadingSession(
    id = id, bookId = bookId, packageName = packageName,
    startEpochMs = startEpochMs, endEpochMs = endEpochMs, confirmed = confirmed,
)
fun ReadingSession.toEntity() = ReadingSessionEntity(
    id = id, bookId = bookId, packageName = packageName,
    startEpochMs = startEpochMs, endEpochMs = endEpochMs, confirmed = confirmed,
)

fun TrackedAppEntity.toDomain() = TrackedApp(packageName, displayName, enabled)
fun TrackedApp.toEntity() = TrackedAppEntity(packageName, displayName, enabled)
```

Note: confirm exact entity field names by reading `core/database/src/main/java/com/example/harvestbook/core/database/entity/*.kt` before pasting — adjust if names differ.

- [ ] **Step 3: Repository implementations**

```kotlin
// core/database/src/main/java/com/example/harvestbook/core/database/repository/RoomBookRepository.kt
package com.example.harvestbook.core.database.repository

import com.example.harvestbook.core.database.dao.BookDao
import com.example.harvestbook.core.database.mapper.toDomain
import com.example.harvestbook.core.database.mapper.toEntity
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomBookRepository(private val dao: BookDao) : BookRepository {
    override fun observeAll(): Flow<List<Book>> = dao.observeAll().map { it.map { e -> e.toDomain() } }
    override suspend fun getById(id: Long): Book? = dao.getById(id)?.toDomain()
    override suspend fun upsert(book: Book): Long = dao.upsert(book.toEntity())
    override suspend fun delete(book: Book) = dao.delete(book.toEntity())
}
```

```kotlin
// core/database/src/main/java/com/example/harvestbook/core/database/repository/RoomReadingSessionRepository.kt
package com.example.harvestbook.core.database.repository

import com.example.harvestbook.core.database.dao.ReadingSessionDao
import com.example.harvestbook.core.database.mapper.toDomain
import com.example.harvestbook.core.database.mapper.toEntity
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomReadingSessionRepository(private val dao: ReadingSessionDao) : ReadingSessionRepository {
    override suspend fun insert(session: ReadingSession): Long = dao.insert(session.toEntity())
    override suspend fun update(session: ReadingSession) = dao.update(session.toEntity())
    override suspend fun getById(id: Long): ReadingSession? = dao.getById(id)?.toDomain()
    override fun observeForRange(startMs: Long, endMs: Long) =
        dao.observeForRange(startMs, endMs).map { it.map { e -> e.toDomain() } }
    override fun observeForBook(bookId: Long) =
        dao.observeForBook(bookId).map { it.map { e -> e.toDomain() } }
    override fun observeUnconfirmed() =
        dao.observeUnconfirmed().map { it.map { e -> e.toDomain() } }
}
```

```kotlin
// core/database/src/main/java/com/example/harvestbook/core/database/repository/RoomTrackedAppRepository.kt
package com.example.harvestbook.core.database.repository

import com.example.harvestbook.core.database.dao.TrackedAppDao
import com.example.harvestbook.core.database.mapper.toDomain
import com.example.harvestbook.core.database.mapper.toEntity
import com.example.harvestbook.core.domain.model.TrackedApp
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import kotlinx.coroutines.flow.map

class RoomTrackedAppRepository(private val dao: TrackedAppDao) : TrackedAppRepository {
    override fun observeAll() = dao.observeAll().map { it.map { e -> e.toDomain() } }
    override fun observeEnabled() = dao.observeEnabled().map { it.map { e -> e.toDomain() } }
    override suspend fun upsert(app: TrackedApp) = dao.upsert(app.toEntity())
    override suspend fun setEnabled(packageName: String, enabled: Boolean) =
        dao.setEnabled(packageName, enabled)
}
```

```kotlin
// core/database/src/main/java/com/example/harvestbook/core/database/repository/RoomAppStateRepository.kt
package com.example.harvestbook.core.database.repository

import com.example.harvestbook.core.database.dao.AppStateDao
import com.example.harvestbook.core.database.entity.AppStateEntity
import com.example.harvestbook.core.domain.repository.AppStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomAppStateRepository(private val dao: AppStateDao) : AppStateRepository {
    override fun observeLastBookId(packageName: String): Flow<Long?> =
        dao.observe(packageName).map { it?.lastBookId }

    override suspend fun getLastBookId(packageName: String): Long? =
        dao.getOnce(packageName)?.lastBookId

    override suspend fun setLastBookId(packageName: String, bookId: Long?, nowMs: Long) {
        dao.upsert(AppStateEntity(packageName = packageName, lastBookId = bookId, updatedAt = nowMs))
    }
}
```

- [ ] **Step 4: Smoke test for one repo**

```kotlin
// core/database/src/test/java/com/example/harvestbook/core/database/repository/RoomBookRepositoryTest.kt
package com.example.harvestbook.core.database.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.harvestbook.core.database.HarvestBookDatabase
import com.example.harvestbook.core.domain.model.Book
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomBookRepositoryTest {
    private lateinit var db: HarvestBookDatabase
    private lateinit var sut: RoomBookRepository

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            HarvestBookDatabase::class.java,
        ).allowMainThreadQueries().build()
        sut = RoomBookRepository(db.bookDao())
    }

    @After fun tearDown() { db.close() }

    @Test fun upsertThenObserve_returnsBook() = runTest {
        val id = sut.upsert(Book(id = 0, title = "Dune", author = "Frank Herbert", createdAt = 1L))
        val all = sut.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("Dune", all[0].title)
        assertEquals(id, all[0].id)
    }
}
```

- [ ] **Step 5: Run all tests**

Run: `gradlew.bat test`
Expected: all green.

- [ ] **Step 6: Commit**

```bash
git add core/database
git commit -m "feat(database): implement domain repositories backed by Room"
```

---

# Phase 2 — Tracking layer: usage stats reader + session detector + worker

**Goal:** Detect completed reading sessions in tracked apps from `UsageStatsManager.queryEvents`, drive `ReconcileSessions`, schedule periodic `ReconciliationWorker`. Add manifest permissions.

### Task 2.1: Manifest permissions + Application class registration

**Files:**
- Modify: `app/src/main/AndroidManifest.xml`

- [ ] **Step 1: Add permissions and `android:name`**

```xml
<!-- app/src/main/AndroidManifest.xml -->
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.PACKAGE_USAGE_STATS"
        tools:ignore="ProtectedPermissions" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES"
        tools:ignore="QueryAllPackagesPermission" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />

    <application
        android:name=".HarvestBookApplication"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.HarvestBook"
        tools:targetApi="31">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.HarvestBook">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

(Preserve any existing manifest content not shown above.)

- [ ] **Step 2: Commit**

```bash
git add app/src/main/AndroidManifest.xml
git commit -m "build: declare PACKAGE_USAGE_STATS, POST_NOTIFICATIONS, QUERY_ALL_PACKAGES"
```

---

### Task 2.2: `:core:tracking` build config + permission checker

**Files:**
- Modify: `core/tracking/build.gradle.kts`
- Create: `core/tracking/src/main/AndroidManifest.xml` (minimal)
- Create: `core/tracking/src/main/java/com/example/harvestbook/core/tracking/permission/UsagePermissionChecker.kt`

- [ ] **Step 1: Set up build.gradle.kts**

```kotlin
// core/tracking/build.gradle.kts
plugins {
    alias(libs.plugins.androidLibrary)
}

android {
    namespace = "com.example.harvestbook.core.tracking"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions { unitTests { isIncludeAndroidResources = true } }
}

dependencies {
    implementation(project(":core:domain"))
    implementation(project(":core:database"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.work.runtime.ktx)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.work.testing)
}
```

- [ ] **Step 2: Minimal manifest**

```xml
<!-- core/tracking/src/main/AndroidManifest.xml -->
<manifest xmlns:android="http://schemas.android.com/apk/res/android" />
```

- [ ] **Step 3: Usage permission checker**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/permission/UsagePermissionChecker.kt
package com.example.harvestbook.core.tracking.permission

import android.app.AppOpsManager
import android.content.Context
import android.os.Process

class UsagePermissionChecker(private val context: Context) {
    fun isGranted(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }
}
```

- [ ] **Step 4: Build verify**

Run: `gradlew.bat :core:tracking:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add core/tracking
git commit -m "feat(tracking): scaffold module + UsagePermissionChecker"
```

---

### Task 2.3: `SessionDetector` — pure transform from raw events (TDD)

**Goal:** Given a chronological list of `(packageName, type, timestampMs)` events from `UsageStatsManager.queryEvents` and a set of tracked packages, produce `DetectedSession`s for matched MOVE_TO_FOREGROUND → MOVE_TO_BACKGROUND pairs. Minimum session duration 30s (configurable) to avoid noise.

**Files:**
- Create: `core/tracking/src/main/java/com/example/harvestbook/core/tracking/usage/SessionDetector.kt`
- Test: `core/tracking/src/test/java/com/example/harvestbook/core/tracking/usage/SessionDetectorTest.kt`

- [ ] **Step 1: Failing tests**

```kotlin
// core/tracking/src/test/java/com/example/harvestbook/core/tracking/usage/SessionDetectorTest.kt
package com.example.harvestbook.core.tracking.usage

import com.example.harvestbook.core.domain.usecase.DetectedSession
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionDetectorTest {

    private val tracked = setOf("com.amazon.kindle", "com.overdrive.mobile.android.libby")
    private val sut = SessionDetector(trackedPackages = tracked, minDurationMs = 30_000)

    private fun fg(pkg: String, t: Long) = UsageEvent(pkg, EventKind.FOREGROUND, t)
    private fun bg(pkg: String, t: Long) = UsageEvent(pkg, EventKind.BACKGROUND, t)

    @Test fun pairsForegroundWithBackground() {
        val out = sut.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            bg("com.amazon.kindle", 61_000),
        ))
        assertEquals(listOf(DetectedSession("com.amazon.kindle", 1_000, 61_000)), out)
    }

    @Test fun ignoresUntrackedPackages() {
        val out = sut.detect(listOf(
            fg("com.spotify.music", 1_000),
            bg("com.spotify.music", 61_000),
        ))
        assertEquals(emptyList<DetectedSession>(), out)
    }

    @Test fun discardsShortSessions() {
        val out = sut.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            bg("com.amazon.kindle", 5_000), // 4s < 30s threshold
        ))
        assertEquals(emptyList<DetectedSession>(), out)
    }

    @Test fun discardsUnpairedForeground() {
        val out = sut.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            // no matching background
        ))
        assertEquals(emptyList<DetectedSession>(), out)
    }

    @Test fun handlesInterleavedApps() {
        val out = sut.detect(listOf(
            fg("com.amazon.kindle", 1_000),
            fg("com.overdrive.mobile.android.libby", 2_000), // user switched
            bg("com.amazon.kindle", 2_000),
            bg("com.overdrive.mobile.android.libby", 65_000),
        ))
        // Kindle 1000-2000 = 1s short → discarded
        // Libby 2000-65000 = 63s → kept
        assertEquals(
            listOf(DetectedSession("com.overdrive.mobile.android.libby", 2_000, 65_000)),
            out,
        )
    }
}
```

- [ ] **Step 2: Run, expect FAIL**

Run: `gradlew.bat :core:tracking:test --tests "*SessionDetectorTest*"`
Expected: FAIL.

- [ ] **Step 3: Implement**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/usage/SessionDetector.kt
package com.example.harvestbook.core.tracking.usage

import com.example.harvestbook.core.domain.usecase.DetectedSession

enum class EventKind { FOREGROUND, BACKGROUND }

data class UsageEvent(val packageName: String, val kind: EventKind, val timestampMs: Long)

class SessionDetector(
    private val trackedPackages: Set<String>,
    private val minDurationMs: Long = 30_000,
) {
    fun detect(events: List<UsageEvent>): List<DetectedSession> {
        val openStart = HashMap<String, Long>()
        val out = mutableListOf<DetectedSession>()
        for (e in events.sortedBy { it.timestampMs }) {
            if (e.packageName !in trackedPackages) continue
            when (e.kind) {
                EventKind.FOREGROUND -> openStart[e.packageName] = e.timestampMs
                EventKind.BACKGROUND -> {
                    val start = openStart.remove(e.packageName) ?: continue
                    val duration = e.timestampMs - start
                    if (duration >= minDurationMs) {
                        out += DetectedSession(e.packageName, start, e.timestampMs)
                    }
                }
            }
        }
        return out
    }
}
```

- [ ] **Step 4: Run, expect PASS**

Run: `gradlew.bat :core:tracking:test --tests "*SessionDetectorTest*"`
Expected: 5 tests pass.

- [ ] **Step 5: Commit**

```bash
git add core/tracking/src
git commit -m "feat(tracking): SessionDetector pairs fg/bg events into sessions"
```

---

### Task 2.4: `UsageStatsReader` — wraps the system API

**Files:**
- Create: `core/tracking/src/main/java/com/example/harvestbook/core/tracking/usage/UsageStatsReader.kt`

Note: hard to TDD this directly (system API), so it's a thin wrapper; SessionDetector covers the logic.

- [ ] **Step 1: Implement**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/usage/UsageStatsReader.kt
package com.example.harvestbook.core.tracking.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

class UsageStatsReader(private val context: Context) {
    fun readEventsBetween(startMs: Long, endMs: Long): List<UsageEvent> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val raw = usm.queryEvents(startMs, endMs)
        val out = mutableListOf<UsageEvent>()
        val cursor = UsageEvents.Event()
        while (raw.hasNextEvent()) {
            raw.getNextEvent(cursor)
            val kind = when (cursor.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> EventKind.FOREGROUND
                UsageEvents.Event.MOVE_TO_BACKGROUND -> EventKind.BACKGROUND
                else -> continue
            }
            out += UsageEvent(cursor.packageName, kind, cursor.timeStamp)
        }
        return out
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add core/tracking/src
git commit -m "feat(tracking): UsageStatsReader wraps queryEvents"
```

---

### Task 2.5: `ReconciliationWorker` + scheduler

**Files:**
- Create: `core/tracking/src/main/java/com/example/harvestbook/core/tracking/worker/ReconciliationWorker.kt`
- Create: `core/tracking/src/main/java/com/example/harvestbook/core/tracking/worker/ReconciliationScheduler.kt`

- [ ] **Step 1: Worker**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/worker/ReconciliationWorker.kt
package com.example.harvestbook.core.tracking.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.usage.SessionDetector
import com.example.harvestbook.core.tracking.usage.UsageStatsReader
import kotlinx.coroutines.flow.first

class ReconciliationWorker(
    appContext: Context,
    params: WorkerParameters,
    private val reader: UsageStatsReader,
    private val trackedApps: TrackedAppRepository,
    private val reconcile: ReconcileSessions,
    private val clock: Clock,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val now = clock.nowMs()
        // Look back 24h on every run; ReconcileSessions is idempotent.
        val from = now - 24L * 60 * 60 * 1000
        val tracked = trackedApps.observeEnabled().first().map { it.packageName }.toSet()
        if (tracked.isEmpty()) return Result.success()

        val detector = SessionDetector(trackedPackages = tracked)
        val events = reader.readEventsBetween(from, now)
        val detected = detector.detect(events)
        reconcile(detected)
        return Result.success()
    }
}
```

- [ ] **Step 2: Worker factory + scheduler**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/worker/ReconciliationScheduler.kt
package com.example.harvestbook.core.tracking.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.usage.UsageStatsReader
import java.util.concurrent.TimeUnit

class ReconciliationScheduler(private val context: Context) {
    fun schedule() {
        val req = PeriodicWorkRequestBuilder<ReconciliationWorker>(15, TimeUnit.MINUTES)
            .setConstraints(Constraints.NONE)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            req,
        )
    }

    companion object {
        const val WORK_NAME = "harvestbook.reconciliation"
    }
}
```

- [ ] **Step 3: Custom WorkerFactory (since we constructor-inject deps)**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/worker/ReconciliationWorkerFactory.kt
package com.example.harvestbook.core.tracking.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.usage.UsageStatsReader

class ReconciliationWorkerFactory(
    private val reader: UsageStatsReader,
    private val trackedApps: TrackedAppRepository,
    private val reconcile: ReconcileSessions,
    private val clock: Clock,
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? = when (workerClassName) {
        ReconciliationWorker::class.java.name ->
            ReconciliationWorker(appContext, workerParameters, reader, trackedApps, reconcile, clock)
        else -> null
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add core/tracking/src
git commit -m "feat(tracking): ReconciliationWorker + Scheduler + WorkerFactory"
```

---

# Phase 3 — App shell: theme, DI container, NavHost, Application class

**Goal:** Stand up the application class, wire DI, replace the Hello World MainActivity with a NavHost that routes between Onboarding / Today / Library / Settings. Apply the warm-paper theme.

### Task 3.1: Update `:app` build deps

**Files:**
- Modify: `app/build.gradle.kts`

- [ ] **Step 1: Add deps**

In `dependencies { ... }`, add:

```kotlin
implementation(project(":core:domain"))
implementation(project(":core:database"))
implementation(project(":core:tracking"))
implementation(project(":feature:onboarding"))
implementation(project(":feature:today"))
implementation(project(":feature:library"))
implementation(libs.kotlinx.coroutines.android)
implementation(libs.androidx.navigation.compose)
implementation(libs.androidx.work.runtime.ktx)
implementation(libs.androidx.datastore.preferences)
implementation(libs.androidx.lifecycle.viewmodel.compose)
implementation(libs.androidx.lifecycle.runtime.compose)
```

- [ ] **Step 2: Commit**

```bash
git add app/build.gradle.kts
git commit -m "build(app): wire core + feature modules and add nav/work/datastore deps"
```

---

### Task 3.2: Warm-paper theme

**Files:**
- Modify: `app/src/main/java/com/example/harvestbook/ui/theme/Color.kt`
- Modify: `app/src/main/java/com/example/harvestbook/ui/theme/Theme.kt`
- Modify: `app/src/main/java/com/example/harvestbook/ui/theme/Type.kt`
- Create: `app/src/main/java/com/example/harvestbook/ui/theme/Shapes.kt`

- [ ] **Step 1: Colors**

```kotlin
// app/src/main/java/com/example/harvestbook/ui/theme/Color.kt
package com.example.harvestbook.ui.theme

import androidx.compose.ui.graphics.Color

val PaperCream = Color(0xFFF5F0E6)
val PaperWhite = Color(0xFFFFFEF9)
val PaperDivider = Color(0xFFEBE3D2)
val InkDark = Color(0xFF2C2418)
val InkMuted = Color(0xFF6B5D45)
val AccentUmber = Color(0xFF8B5A2B)
val AccentSoft = Color(0xFFD4B896)
val SuccessForest = Color(0xFF4A7C59)
val WarningGold = Color(0xFFB8860B)
val ErrorTerracotta = Color(0xFFA0432B)

val DarkBg = Color(0xFF1C1814)
val DarkSurface = Color(0xFF262219)
val DarkText = Color(0xFFE8E0D0)
val DarkAccent = Color(0xFFD4B896)
```

- [ ] **Step 2: Theme**

```kotlin
// app/src/main/java/com/example/harvestbook/ui/theme/Theme.kt
package com.example.harvestbook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightScheme = lightColorScheme(
    primary = AccentUmber,
    onPrimary = PaperWhite,
    primaryContainer = AccentSoft,
    onPrimaryContainer = InkDark,
    secondary = AccentUmber,
    background = PaperCream,
    onBackground = InkDark,
    surface = PaperWhite,
    onSurface = InkDark,
    surfaceVariant = PaperDivider,
    onSurfaceVariant = InkMuted,
    error = ErrorTerracotta,
    onError = PaperWhite,
)

private val DarkScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkBg,
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkText,
    error = ErrorTerracotta,
    onError = DarkText,
)

@Composable
fun HarvestBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = HarvestBookTypography,
        shapes = HarvestBookShapes,
        content = content,
    )
}
```

- [ ] **Step 3: Typography**

```kotlin
// app/src/main/java/com/example/harvestbook/ui/theme/Type.kt
package com.example.harvestbook.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Sans = FontFamily.Default
private val Serif = FontFamily.Serif

val HarvestBookTypography = Typography(
    displayLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 36.sp),
    displayMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 32.sp),
    titleLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    titleSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 15.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontSize = 14.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontSize = 12.sp),
)
```

- [ ] **Step 4: Shapes**

```kotlin
// app/src/main/java/com/example/harvestbook/ui/theme/Shapes.kt
package com.example.harvestbook.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val HarvestBookShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)
```

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/example/harvestbook/ui/theme
git commit -m "feat(app): warm-paper Material 3 theme"
```

---

### Task 3.3: `AppContainer` (manual DI) + Application class

**Files:**
- Create: `app/src/main/java/com/example/harvestbook/di/AppContainer.kt`
- Create: `app/src/main/java/com/example/harvestbook/di/LocalAppContainer.kt`
- Create: `app/src/main/java/com/example/harvestbook/HarvestBookApplication.kt`
- Create: `app/src/main/java/com/example/harvestbook/prefs/OnboardingPrefs.kt`

- [ ] **Step 1: OnboardingPrefs (DataStore)**

```kotlin
// app/src/main/java/com/example/harvestbook/prefs/OnboardingPrefs.kt
package com.example.harvestbook.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("onboarding_prefs")

class OnboardingPrefs(private val context: Context) {
    private val keyComplete = booleanPreferencesKey("complete")

    fun observeComplete(): Flow<Boolean> =
        context.dataStore.data.map { it[keyComplete] ?: false }

    suspend fun markComplete() {
        context.dataStore.edit { it[keyComplete] = true }
    }
}
```

- [ ] **Step 2: AppContainer**

```kotlin
// app/src/main/java/com/example/harvestbook/di/AppContainer.kt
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
import com.example.harvestbook.core.domain.usecase.AttributeSession
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.permission.UsagePermissionChecker
import com.example.harvestbook.core.tracking.usage.UsageStatsReader
import com.example.harvestbook.core.tracking.worker.ReconciliationScheduler
import com.example.harvestbook.core.tracking.worker.ReconciliationWorkerFactory
import com.example.harvestbook.prefs.OnboardingPrefs

class AppContainer(context: Context) {
    val clock: Clock = SystemClock()

    val database: HarvestBookDatabase = Room.databaseBuilder(
        context.applicationContext,
        HarvestBookDatabase::class.java,
        "harvestbook.db",
    ).build()

    val bookRepository: BookRepository = RoomBookRepository(database.bookDao())
    val sessionRepository: ReadingSessionRepository = RoomReadingSessionRepository(database.readingSessionDao())
    val trackedAppRepository: TrackedAppRepository = RoomTrackedAppRepository(database.trackedAppDao())
    val appStateRepository: AppStateRepository = RoomAppStateRepository(database.appStateDao())

    val reconcileSessions = ReconcileSessions(sessionRepository)
    val attributeSession = AttributeSession(sessionRepository, appStateRepository, clock)

    val usageReader = UsageStatsReader(context.applicationContext)
    val permissionChecker = UsagePermissionChecker(context.applicationContext)

    val workerFactory = ReconciliationWorkerFactory(
        reader = usageReader,
        trackedApps = trackedAppRepository,
        reconcile = reconcileSessions,
        clock = clock,
    )

    val scheduler = ReconciliationScheduler(context.applicationContext)
    val onboardingPrefs = OnboardingPrefs(context.applicationContext)
}
```

- [ ] **Step 3: CompositionLocal**

```kotlin
// app/src/main/java/com/example/harvestbook/di/LocalAppContainer.kt
package com.example.harvestbook.di

import androidx.compose.runtime.compositionLocalOf

val LocalAppContainer = compositionLocalOf<AppContainer> {
    error("AppContainer not provided")
}
```

- [ ] **Step 4: Application class**

```kotlin
// app/src/main/java/com/example/harvestbook/HarvestBookApplication.kt
package com.example.harvestbook

import android.app.Application
import androidx.work.Configuration
import com.example.harvestbook.di.AppContainer

class HarvestBookApplication : Application(), Configuration.Provider {
    lateinit var container: AppContainer
        private set

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(container.workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Defer scheduling until onboarding completes & permission granted (Phase 7)
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/example/harvestbook
git commit -m "feat(app): AppContainer DI + HarvestBookApplication + OnboardingPrefs"
```

---

### Task 3.4: NavHost skeleton + Routes + MainActivity rewrite

**Files:**
- Create: `app/src/main/java/com/example/harvestbook/nav/Routes.kt`
- Create: `app/src/main/java/com/example/harvestbook/nav/AppNavHost.kt`
- Modify: `app/src/main/java/com/example/harvestbook/MainActivity.kt`

- [ ] **Step 1: Routes**

```kotlin
// app/src/main/java/com/example/harvestbook/nav/Routes.kt
package com.example.harvestbook.nav

object Routes {
    const val ONBOARDING = "onboarding"
    const val TODAY = "today"
    const val LIBRARY = "library"
    const val BOOK_DETAIL = "book/{bookId}"
    fun bookDetail(bookId: Long) = "book/$bookId"
    const val SETTINGS = "settings"
    const val ATTRIBUTION = "attribution/{sessionId}"
    fun attribution(sessionId: Long) = "attribution/$sessionId"
}
```

- [ ] **Step 2: NavHost (stubs for now — wired in Phases 3-8)**

```kotlin
// app/src/main/java/com/example/harvestbook/nav/AppNavHost.kt
package com.example.harvestbook.nav

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.harvestbook.di.LocalAppContainer
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun AppNavHost() {
    val container = LocalAppContainer.current
    val complete by container.onboardingPrefs.observeComplete().collectAsState(initial = null)
    val startDest = when (complete) {
        null -> null // still loading — show splash
        true -> Routes.TODAY
        false -> Routes.ONBOARDING
    }

    if (startDest == null) {
        Scaffold { padding -> Text("Loading…", modifier = Modifier.fillMaxSize()) }
        return
    }

    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = startDest) {
        composable(Routes.ONBOARDING) { Text("ONBOARDING — todo") }
        composable(Routes.TODAY) { Text("TODAY — todo") }
        composable(Routes.LIBRARY) { Text("LIBRARY — todo") }
        composable(Routes.SETTINGS) { Text("SETTINGS — todo") }
        composable(Routes.BOOK_DETAIL) { Text("BOOK DETAIL — todo") }
        composable(Routes.ATTRIBUTION) { Text("ATTRIBUTION — todo") }
    }
}
```

- [ ] **Step 3: MainActivity**

```kotlin
// app/src/main/java/com/example/harvestbook/MainActivity.kt
package com.example.harvestbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import com.example.harvestbook.di.LocalAppContainer
import com.example.harvestbook.nav.AppNavHost
import com.example.harvestbook.ui.theme.HarvestBookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as HarvestBookApplication).container
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                HarvestBookTheme {
                    AppNavHost()
                }
            }
        }
    }
}
```

- [ ] **Step 4: Verify build**

Run: `gradlew.bat :app:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/example/harvestbook
git commit -m "feat(app): NavHost skeleton with route stubs + first-launch routing"
```

User checkpoint: this is a good moment to click Run in Android Studio. Expected: app launches, shows "ONBOARDING — todo" placeholder text (first launch routes there).

---

# Phase 4 — Onboarding flow

**Goal:** Wire the 4 onboarding screens, persist tracked apps from the Pick Apps step, mark onboarding complete on finish, and schedule the worker.

### Task 4.1: Set up `:feature:onboarding` deps

**Files:**
- Modify: `feature/onboarding/build.gradle.kts`

- [ ] **Step 1: Build config**

```kotlin
// feature/onboarding/build.gradle.kts
plugins {
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.kotlinCompose)
}

android {
    namespace = "com.example.harvestbook.feature.onboarding"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { compose = true }
}

dependencies {
    implementation(project(":core:domain"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

- [ ] **Step 2: Commit**

```bash
git add feature/onboarding/build.gradle.kts
git commit -m "build(feature:onboarding): Compose + nav deps"
```

---

### Task 4.2: OnboardingViewModel + step state

**Files:**
- Create: `feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/OnboardingViewModel.kt`

- [ ] **Step 1: ViewModel**

```kotlin
// feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/OnboardingViewModel.kt
package com.example.harvestbook.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.AppPreset
import com.example.harvestbook.core.domain.model.AppPresets
import com.example.harvestbook.core.domain.model.TrackedApp
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppRow(
    val preset: AppPreset,
    val installed: Boolean,
    val selected: Boolean,
)

class OnboardingViewModel(
    private val trackedApps: TrackedAppRepository,
    private val installedPackages: Set<String>,
) : ViewModel() {
    private val _rows = MutableStateFlow(
        AppPresets.ALL.distinctBy { it.packageName }.map { preset ->
            AppRow(preset, installed = preset.packageName in installedPackages, selected = preset.packageName in installedPackages)
        }
    )
    val rows: StateFlow<List<AppRow>> = _rows.asStateFlow()

    fun toggle(packageName: String) {
        _rows.update { list ->
            list.map { if (it.preset.packageName == packageName) it.copy(selected = !it.selected) else it }
        }
    }

    fun commitSelections(onDone: () -> Unit) {
        viewModelScope.launch {
            _rows.value.forEach { row ->
                trackedApps.upsert(
                    TrackedApp(
                        packageName = row.preset.packageName,
                        displayName = row.preset.displayName,
                        enabled = row.selected && row.installed,
                    )
                )
            }
            onDone()
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add feature/onboarding/src
git commit -m "feat(onboarding): ViewModel with app selection state"
```

---

### Task 4.3: Four onboarding screens

**Files:**
- Create: `feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/screen/WelcomeScreen.kt`
- Create: `feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/screen/UsageAccessScreen.kt`
- Create: `feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/screen/NotificationsScreen.kt`
- Create: `feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/screen/PickAppsScreen.kt`
- Create: `feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/OnboardingNavGraph.kt`

- [ ] **Step 1: WelcomeScreen**

```kotlin
// feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/screen/WelcomeScreen.kt
package com.example.harvestbook.feature.onboarding.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun WelcomeScreen(onContinue: () -> Unit) {
    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Text("📚", fontSize = 72.sp)
            Spacer(Modifier.height(24.dp))
            Text("HarvestBook", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(16.dp))
            Text(
                "Track time across your ebook apps.\nAll data stays on your phone.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1f))
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                Text("Get started →")
            }
        }
    }
}
```

- [ ] **Step 2: UsageAccessScreen**

```kotlin
// feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/screen/UsageAccessScreen.kt
package com.example.harvestbook.feature.onboarding.screen

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

@Composable
fun UsageAccessScreen(
    isGranted: () -> Boolean,
    onContinue: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var granted by remember { mutableStateOf(isGranted()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) granted = isGranted()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("●○○", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(32.dp))
            Text("📊", fontSize = 56.sp)
            Spacer(Modifier.height(24.dp))
            Text("Allow Usage Access", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            Text(
                "Android needs your permission to tell HarvestBook which apps you're using. Without it, we can't track reading time.\n\nTap below → find HarvestBook → toggle on → back arrow.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1f))
            if (granted) {
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                    Text("Granted ✓ — continue")
                }
            } else {
                Button(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Open Android Settings") }
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = onContinue) { Text("Skip for now") }
            }
        }
    }
}
```

- [ ] **Step 3: NotificationsScreen**

```kotlin
// feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/screen/NotificationsScreen.kt
package com.example.harvestbook.feature.onboarding.screen

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NotificationsScreen(onContinue: () -> Unit) {
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> onContinue() }

    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("●●○", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(32.dp))
            Text("🔔", fontSize = 56.sp)
            Spacer(Modifier.height(24.dp))
            Text("Allow notifications", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            Text(
                "When you finish a session, we'll ping you to confirm which book.\n\nOne tap, done.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= 33) {
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onContinue()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Allow") }
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onContinue) { Text("Not now") }
        }
    }
}
```

- [ ] **Step 4: PickAppsScreen**

```kotlin
// feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/screen/PickAppsScreen.kt
package com.example.harvestbook.feature.onboarding.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.harvestbook.feature.onboarding.AppRow
import com.example.harvestbook.feature.onboarding.OnboardingViewModel

@Composable
fun PickAppsScreen(
    viewModel: OnboardingViewModel,
    onDone: () -> Unit,
) {
    val rows by viewModel.rows.collectAsState()
    Scaffold(
        bottomBar = {
            Box(Modifier.fillMaxWidth().padding(24.dp)) {
                Button(
                    onClick = { viewModel.commitSelections(onDone) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Done →") }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp),
        ) {
            Text("●●●", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(16.dp))
            Text("Which apps do you read in?", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                "Toggle on the apps you use to read. You can change this later.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rows, key = { it.preset.packageName }) { row ->
                    AppToggleRow(row = row, onToggle = { viewModel.toggle(row.preset.packageName) })
                }
            }
        }
    }
}

@Composable
private fun AppToggleRow(row: AppRow, onToggle: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(Color(android.graphics.Color.parseColor(row.preset.brandHex))),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(row.preset.displayName, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (row.installed) "installed" else "not installed",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = row.selected && row.installed,
                onCheckedChange = { onToggle() },
                enabled = row.installed,
            )
        }
    }
}
```

(Add necessary imports for `clip`, `background`: `androidx.compose.foundation.background`, `androidx.compose.ui.draw.clip`.)

- [ ] **Step 5: NavGraph**

```kotlin
// feature/onboarding/src/main/java/com/example/harvestbook/feature/onboarding/OnboardingNavGraph.kt
package com.example.harvestbook.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.harvestbook.feature.onboarding.screen.NotificationsScreen
import com.example.harvestbook.feature.onboarding.screen.PickAppsScreen
import com.example.harvestbook.feature.onboarding.screen.UsageAccessScreen
import com.example.harvestbook.feature.onboarding.screen.WelcomeScreen

fun NavGraphBuilder.onboardingGraph(
    navController: NavController,
    viewModel: OnboardingViewModel,
    isUsageAccessGranted: () -> Boolean,
    onComplete: () -> Unit,
) {
    composable("onboarding/welcome") {
        WelcomeScreen(onContinue = { navController.navigate("onboarding/usage") })
    }
    composable("onboarding/usage") {
        UsageAccessScreen(
            isGranted = isUsageAccessGranted,
            onContinue = { navController.navigate("onboarding/notifications") },
        )
    }
    composable("onboarding/notifications") {
        NotificationsScreen(onContinue = { navController.navigate("onboarding/apps") })
    }
    composable("onboarding/apps") {
        PickAppsScreen(viewModel = viewModel, onDone = onComplete)
    }
}
```

- [ ] **Step 6: Commit**

```bash
git add feature/onboarding/src
git commit -m "feat(onboarding): 4 screens + nav graph"
```

---

### Task 4.4: Hook Onboarding into AppNavHost; wire installed app detection

**Files:**
- Create: `app/src/main/java/com/example/harvestbook/util/InstalledAppLookup.kt`
- Modify: `app/src/main/java/com/example/harvestbook/nav/AppNavHost.kt`
- Modify: `app/src/main/java/com/example/harvestbook/di/AppContainer.kt`

- [ ] **Step 1: InstalledAppLookup**

```kotlin
// app/src/main/java/com/example/harvestbook/util/InstalledAppLookup.kt
package com.example.harvestbook.util

import android.content.Context
import android.content.pm.PackageManager

class InstalledAppLookup(private val context: Context) {
    fun installedPackages(): Set<String> =
        context.packageManager.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
            .map { it.packageName }
            .toSet()
}
```

- [ ] **Step 2: Expose from AppContainer**

Add to `AppContainer`:

```kotlin
val installedAppLookup = com.example.harvestbook.util.InstalledAppLookup(context.applicationContext)
```

- [ ] **Step 3: Wire AppNavHost**

Replace stub composable for `Routes.ONBOARDING` and add onboarding sub-routes. Updated `AppNavHost.kt`:

```kotlin
// app/src/main/java/com/example/harvestbook/nav/AppNavHost.kt
package com.example.harvestbook.nav

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.harvestbook.di.LocalAppContainer
import com.example.harvestbook.feature.onboarding.OnboardingViewModel
import com.example.harvestbook.feature.onboarding.onboardingGraph
import kotlinx.coroutines.launch

@Composable
fun AppNavHost() {
    val container = LocalAppContainer.current
    val complete by container.onboardingPrefs.observeComplete().collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()

    if (complete == null) {
        Scaffold { _ -> Text("Loading…", modifier = Modifier.fillMaxSize()) }
        return
    }

    val startDest = if (complete == true) Routes.TODAY else "onboarding/welcome"

    val onboardingVm = remember {
        OnboardingViewModel(
            trackedApps = container.trackedAppRepository,
            installedPackages = container.installedAppLookup.installedPackages(),
        )
    }

    NavHost(navController = navController, startDestination = startDest) {
        onboardingGraph(
            navController = navController,
            viewModel = onboardingVm,
            isUsageAccessGranted = { container.permissionChecker.isGranted() },
            onComplete = {
                scope.launch {
                    container.onboardingPrefs.markComplete()
                    container.scheduler.schedule()
                    navController.navigate(Routes.TODAY) {
                        popUpTo("onboarding/welcome") { inclusive = true }
                    }
                }
            },
        )
        composable(Routes.TODAY) { Text("TODAY — todo") }
        composable(Routes.LIBRARY) { Text("LIBRARY — todo") }
        composable(Routes.SETTINGS) { Text("SETTINGS — todo") }
        composable(Routes.BOOK_DETAIL) { Text("BOOK DETAIL — todo") }
        composable(Routes.ATTRIBUTION) { Text("ATTRIBUTION — todo") }
    }
}
```

- [ ] **Step 4: Build**

Run: `gradlew.bat :app:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/example/harvestbook
git commit -m "feat(app): wire onboarding nav + installed app detection"
```

User checkpoint: click Run in Android Studio → step through onboarding → grant Usage Access on real device → land on "TODAY — todo".

---

# Phase 5 — Today screen

**Goal:** Today screen shows today's reading total, unattributed sessions, and confirmed sessions grouped by book.

### Task 5.1: `GetTodaySummary` use case (TDD)

**Files:**
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/GetTodaySummary.kt`
- Test: `core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/GetTodaySummaryTest.kt`

- [ ] **Step 1: Failing test**

```kotlin
// core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/GetTodaySummaryTest.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class GetTodaySummaryTest {

    private val zone = ZoneId.of("UTC")
    private val nowInstant = Instant.parse("2026-05-17T10:00:00Z")
    private val clock = Clock { nowInstant.toEpochMilli() }

    @Test fun groupsTodayByBook_withTotals() = runTest {
        val sessions = FakeSessionRepo()
        val books = FakeBookRepo().apply {
            put(Book(id = 1, title = "Dune", author = "Frank", createdAt = 0))
            put(Book(id = 2, title = "Hail Mary", author = "Andy", createdAt = 0))
        }
        // 2 sessions today for book 1, 1 for book 2, 1 unattributed
        val todayStart = Instant.parse("2026-05-17T07:00:00Z").toEpochMilli()
        sessions.insert(ReadingSession(0, 1, "k", todayStart, todayStart + 60_000, true))
        sessions.insert(ReadingSession(0, 1, "k", todayStart + 70_000, todayStart + 130_000, true))
        sessions.insert(ReadingSession(0, 2, "k", todayStart + 200_000, todayStart + 260_000, true))
        sessions.insert(ReadingSession(0, null, "k", todayStart + 300_000, todayStart + 360_000, false))

        val sut = GetTodaySummary(sessions, books, clock, zone)
        val out = sut().first()

        assertEquals(180_000L, out.totalDurationMs) // confirmed only? See decision below
        assertEquals(1, out.unattributedCount)
        assertEquals(2, out.byBook.size)
    }
}

// fake book repo
private class FakeBookRepo : com.example.harvestbook.core.domain.repository.BookRepository {
    private val byId = mutableMapOf<Long, Book>()
    fun put(b: Book) { byId[b.id] = b }
    override fun observeAll() = kotlinx.coroutines.flow.flowOf(byId.values.toList())
    override suspend fun getById(id: Long) = byId[id]
    override suspend fun upsert(book: Book) = book.id.also { byId[it] = book }
    override suspend fun delete(book: Book) { byId.remove(book.id) }
}
```

**Decision:** `totalDurationMs` includes ALL today sessions (confirmed + unattributed), so user sees the time even before attribution. Adjust expected to 240_000. Fix the test:

```kotlin
assertEquals(240_000L, out.totalDurationMs)
```

- [ ] **Step 2: Run, expect FAIL**

Run: `gradlew.bat :core:domain:test --tests "*GetTodaySummaryTest*"`
Expected: FAIL.

- [ ] **Step 3: Implement**

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/GetTodaySummary.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class BookSummary(val book: Book, val totalDurationMs: Long, val sessions: List<ReadingSession>)
data class TodaySummary(
    val totalDurationMs: Long,
    val byBook: List<BookSummary>,
    val unattributedCount: Int,
    val unattributedSessions: List<ReadingSession>,
    val confirmedSessions: List<ReadingSession>,
)

class GetTodaySummary(
    private val sessions: ReadingSessionRepository,
    private val books: BookRepository,
    private val clock: Clock,
    private val zone: ZoneId = ZoneId.systemDefault(),
) {
    operator fun invoke(): Flow<TodaySummary> {
        val today = LocalDate.ofInstant(Instant.ofEpochMilli(clock.nowMs()), zone)
        val startMs = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val endMs = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return combine(
            sessions.observeForRange(startMs, endMs),
            books.observeAll(),
        ) { list, allBooks ->
            val byId = allBooks.associateBy { it.id }
            val total = list.sumOf { it.durationMs }
            val confirmed = list.filter { it.confirmed }
            val unattributed = list.filter { !it.confirmed }
            val byBook = confirmed
                .filter { it.bookId != null }
                .groupBy { it.bookId!! }
                .mapNotNull { (id, ss) ->
                    byId[id]?.let { b -> BookSummary(b, ss.sumOf { it.durationMs }, ss) }
                }
            TodaySummary(
                totalDurationMs = total,
                byBook = byBook,
                unattributedCount = unattributed.size,
                unattributedSessions = unattributed,
                confirmedSessions = confirmed,
            )
        }
    }
}
```

- [ ] **Step 4: Run, expect PASS**

Run: `gradlew.bat :core:domain:test --tests "*GetTodaySummaryTest*"`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add core/domain/src
git commit -m "feat(domain): GetTodaySummary use case"
```

---

### Task 5.2: `:feature:today` build + ViewModel + Screen

**Files:**
- Modify: `feature/today/build.gradle.kts` (same shape as `:feature:onboarding`)
- Create: `feature/today/src/main/java/com/example/harvestbook/feature/today/TodayViewModel.kt`
- Create: `feature/today/src/main/java/com/example/harvestbook/feature/today/TodayScreen.kt`

- [ ] **Step 1: build.gradle.kts**

Use the same shape as `:feature:onboarding/build.gradle.kts` (Task 4.1), with namespace `com.example.harvestbook.feature.today`. Include `:core:domain` and `:core:tracking` deps (need `UsagePermissionChecker` for the banner).

Add to feature/today/build.gradle.kts deps:
```kotlin
implementation(project(":core:domain"))
implementation(project(":core:tracking"))
```

- [ ] **Step 2: ViewModel**

```kotlin
// feature/today/src/main/java/com/example/harvestbook/feature/today/TodayViewModel.kt
package com.example.harvestbook.feature.today

import androidx.lifecycle.ViewModel
import com.example.harvestbook.core.domain.model.AppPresets
import com.example.harvestbook.core.domain.usecase.GetTodaySummary
import com.example.harvestbook.core.domain.usecase.TodaySummary
import kotlinx.coroutines.flow.Flow

class TodayViewModel(
    getTodaySummary: GetTodaySummary,
    val isUsagePermissionGranted: () -> Boolean,
) : ViewModel() {
    val summary: Flow<TodaySummary> = getTodaySummary()

    fun displayNameFor(packageName: String): String =
        AppPresets.ALL.firstOrNull { it.packageName == packageName }?.displayName ?: packageName
}
```

- [ ] **Step 3: Screen**

```kotlin
// feature/today/src/main/java/com/example/harvestbook/feature/today/TodayScreen.kt
package com.example.harvestbook.feature.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.harvestbook.core.domain.usecase.TodaySummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onClickUnattributed: (sessionId: Long) -> Unit,
    onClickSettings: () -> Unit,
) {
    val summary by viewModel.summary.collectAsState(initial = null)
    val permissionGranted = viewModel.isUsagePermissionGranted()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HarvestBook") },
                actions = {
                    IconButton(onClick = onClickSettings) { Text("⚙") }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            if (!permissionGranted) {
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("⚠ Usage access is off", style = MaterialTheme.typography.titleMedium)
                        Text("We can't track without it.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Today", style = MaterialTheme.typography.titleLarge)
            val today = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
            Text(today, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))

            val s = summary
            when {
                s == null -> Text("Loading…")
                s.totalDurationMs == 0L && s.unattributedCount == 0 -> EmptyToday()
                else -> TodayContent(s, viewModel::displayNameFor, onClickUnattributed)
            }
        }
    }
}

@Composable
private fun TodayContent(
    s: TodaySummary,
    pkgDisplayName: (String) -> String,
    onClickUnattributed: (Long) -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(formatDuration(s.totalDurationMs), fontSize = 36.sp)
            val nBooks = s.byBook.size
            val nSessions = s.confirmedSessions.size + s.unattributedCount
            Text(
                "across $nSessions sessions · $nBooks books",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    if (s.unattributedCount > 0) {
        Text(
            "⚠ ${s.unattributedCount} session${if (s.unattributedCount > 1) "s" else ""} need${if (s.unattributedCount == 1) "s" else ""} a book",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 300.dp)) {
            items(s.unattributedSessions, key = { it.id }) { ses ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onClickUnattributed(ses.id) },
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${pkgDisplayName(ses.packageName)} · ${formatDuration(ses.durationMs)}",
                            style = MaterialTheme.typography.titleMedium)
                        Text(formatTimeRange(ses.startEpochMs, ses.endEpochMs),
                            style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
    if (s.confirmedSessions.isNotEmpty()) {
        Text("Sessions", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(s.confirmedSessions, key = { it.id }) { ses ->
                val book = s.byBook.firstOrNull { it.sessions.contains(ses) }?.book
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(book?.title ?: "(no book)", style = MaterialTheme.typography.titleMedium)
                        book?.author?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                        Text("${pkgDisplayName(ses.packageName)} · ${formatDuration(ses.durationMs)}",
                            style = MaterialTheme.typography.labelMedium)
                        Text(formatTimeRange(ses.startEpochMs, ses.endEpochMs),
                            style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyToday() {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("📖", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text("No reading tracked yet", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Open Kindle, Libby, or one of your tracked apps. We'll detect it.",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun formatDuration(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "${h}h ${m}m" else "${m} min"
}

private fun formatTimeRange(startMs: Long, endMs: Long): String {
    val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    return "${fmt.format(Date(startMs))} → ${fmt.format(Date(endMs))}"
}
```

- [ ] **Step 4: Commit**

```bash
git add feature/today
git commit -m "feat(today): TodayScreen + ViewModel"
```

---

### Task 5.3: Wire Today into AppNavHost

**Files:**
- Modify: `app/src/main/java/com/example/harvestbook/nav/AppNavHost.kt`
- Modify: `app/src/main/java/com/example/harvestbook/di/AppContainer.kt` (add `getTodaySummary`)

- [ ] **Step 1: Add use case to container**

In `AppContainer.kt`, add:

```kotlin
val getTodaySummary = com.example.harvestbook.core.domain.usecase.GetTodaySummary(
    sessions = sessionRepository,
    books = bookRepository,
    clock = clock,
)
```

- [ ] **Step 2: Replace Today stub in NavHost**

Replace `composable(Routes.TODAY) { Text("TODAY — todo") }` with:

```kotlin
composable(Routes.TODAY) {
    val vm = remember {
        com.example.harvestbook.feature.today.TodayViewModel(
            getTodaySummary = container.getTodaySummary,
            isUsagePermissionGranted = { container.permissionChecker.isGranted() },
        )
    }
    com.example.harvestbook.feature.today.TodayScreen(
        viewModel = vm,
        onClickUnattributed = { sessionId ->
            navController.navigate(Routes.attribution(sessionId))
        },
        onClickSettings = { navController.navigate(Routes.SETTINGS) },
    )
}
```

- [ ] **Step 3: Verify build**

Run: `gradlew.bat :app:assembleDebug`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/example/harvestbook
git commit -m "feat(app): wire TodayScreen into nav"
```

User checkpoint: run on device. After finishing onboarding, should land on Today's empty state.

---

# Phase 6 — Library, Book Detail, Add Book

**Goal:** Library list with cumulative time. Tap-through Book Detail. Add-book dialog.

### Task 6.1: `GetLibrary` use case (TDD)

**Files:**
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/GetLibrary.kt`
- Test: `core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/GetLibraryTest.kt`

- [ ] **Step 1: Failing test**

```kotlin
// core/domain/src/test/kotlin/com/example/harvestbook/core/domain/usecase/GetLibraryTest.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetLibraryTest {
    @Test fun cumulativeTime_perBook_descBySumTime() = runTest {
        val books = FakeBookRepo().apply {
            put(Book(1, "Dune", "Frank", 0))
            put(Book(2, "Hail Mary", "Andy", 0))
        }
        val sessions = FakeSessionRepo()
        sessions.insert(ReadingSession(0, 1, "k", 0, 60_000, true))
        sessions.insert(ReadingSession(0, 1, "k", 100_000, 160_000, true))
        sessions.insert(ReadingSession(0, 2, "k", 0, 600_000, true))

        val out = GetLibrary(books, sessions).invoke().first()
        assertEquals(listOf(2L, 1L), out.map { it.book.id }) // Hail Mary first (more time)
        assertEquals(600_000L, out[0].totalMs)
        assertEquals(2, out[0].sessionsCount)
    }
}

private class FakeBookRepo : com.example.harvestbook.core.domain.repository.BookRepository {
    private val state = kotlinx.coroutines.flow.MutableStateFlow<List<Book>>(emptyList())
    fun put(b: Book) { state.value = state.value + b }
    override fun observeAll() = state
    override suspend fun getById(id: Long) = state.value.firstOrNull { it.id == id }
    override suspend fun upsert(book: Book): Long { state.value = state.value + book; return book.id }
    override suspend fun delete(book: Book) { state.value = state.value - book }
}
```

Wait — there's a count bug. Sessions for book 2 = only 1 session (with id 0 → renamed by insert). Adjust test expectation: `assertEquals(1, out[0].sessionsCount)` for book 2, but actually we want both books in order. Re-fix: there are 1 session for Hail Mary (600s) and 2 for Dune (60s + 60s = 120s). Hail Mary still first (600 > 120). Update assertions to match:

```kotlin
assertEquals(1, out[0].sessionsCount) // Hail Mary
assertEquals(2, out[1].sessionsCount) // Dune
```

- [ ] **Step 2: Run, expect FAIL**

Run: `gradlew.bat :core:domain:test --tests "*GetLibraryTest*"`
Expected: FAIL.

- [ ] **Step 3: Implement**

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/GetLibrary.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class LibraryEntry(
    val book: Book,
    val totalMs: Long,
    val sessionsCount: Int,
    val lastReadEpochMs: Long?,
)

class GetLibrary(
    private val books: BookRepository,
    private val sessions: ReadingSessionRepository,
) {
    operator fun invoke(): Flow<List<LibraryEntry>> =
        combine(
            books.observeAll(),
            sessions.observeForRange(Long.MIN_VALUE / 2, Long.MAX_VALUE / 2),
        ) { allBooks, allSessions ->
            val byBook = allSessions.filter { it.bookId != null }.groupBy { it.bookId!! }
            allBooks.map { book ->
                val list = byBook[book.id].orEmpty()
                LibraryEntry(
                    book = book,
                    totalMs = list.sumOf { it.durationMs },
                    sessionsCount = list.size,
                    lastReadEpochMs = list.maxOfOrNull { it.endEpochMs },
                )
            }.sortedByDescending { it.totalMs }
        }
}
```

- [ ] **Step 4: Run, expect PASS**

Run: `gradlew.bat :core:domain:test --tests "*GetLibraryTest*"`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add core/domain
git commit -m "feat(domain): GetLibrary use case"
```

---

### Task 6.2: `AddBook` use case + Library screens

**Files:**
- Create: `core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/AddBook.kt`
- Modify: `feature/library/build.gradle.kts`
- Create: `feature/library/src/main/java/com/example/harvestbook/feature/library/LibraryViewModel.kt`
- Create: `feature/library/src/main/java/com/example/harvestbook/feature/library/LibraryScreen.kt`
- Create: `feature/library/src/main/java/com/example/harvestbook/feature/library/AddBookDialog.kt`
- Create: `feature/library/src/main/java/com/example/harvestbook/feature/library/BookDetailViewModel.kt`
- Create: `feature/library/src/main/java/com/example/harvestbook/feature/library/BookDetailScreen.kt`

- [ ] **Step 1: AddBook use case**

```kotlin
// core/domain/src/main/kotlin/com/example/harvestbook/core/domain/usecase/AddBook.kt
package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.time.Clock

class AddBook(
    private val books: BookRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(title: String, author: String?): Long {
        return books.upsert(Book(id = 0, title = title.trim(), author = author?.trim()?.ifBlank { null }, createdAt = clock.nowMs()))
    }
}
```

- [ ] **Step 2: build.gradle.kts (same shape as feature/onboarding) with `:core:domain` dep**

- [ ] **Step 3: LibraryViewModel**

```kotlin
// feature/library/src/main/java/com/example/harvestbook/feature/library/LibraryViewModel.kt
package com.example.harvestbook.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.usecase.AddBook
import com.example.harvestbook.core.domain.usecase.GetLibrary
import com.example.harvestbook.core.domain.usecase.LibraryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class LibraryViewModel(
    getLibrary: GetLibrary,
    private val addBook: AddBook,
) : ViewModel() {
    val entries: Flow<List<LibraryEntry>> = getLibrary()

    fun addBook(title: String, author: String?, onDone: (Long) -> Unit) {
        viewModelScope.launch {
            val id = addBook(title, author)
            onDone(id)
        }
    }
}
```

- [ ] **Step 4: AddBookDialog**

```kotlin
// feature/library/src/main/java/com/example/harvestbook/feature/library/AddBookDialog.kt
package com.example.harvestbook.feature.library

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun AddBookDialog(
    onAdd: (title: String, author: String?) -> Unit,
    onCancel: () -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onCancel) {
        Card(Modifier.padding(8.dp)) {
            Column(Modifier.padding(24.dp)) {
                Text("Add a book", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Title") }, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = author, onValueChange = { author = it },
                    label = { Text("Author (optional)") }, modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onCancel) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onAdd(title, author.ifBlank { null }) },
                        enabled = title.isNotBlank(),
                    ) { Text("Add") }
                }
            }
        }
    }
}
```

- [ ] **Step 5: LibraryScreen**

```kotlin
// feature/library/src/main/java/com/example/harvestbook/feature/library/LibraryScreen.kt
package com.example.harvestbook.feature.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.harvestbook.core.domain.usecase.LibraryEntry

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onClickBook: (bookId: Long) -> Unit,
) {
    val entries by viewModel.entries.collectAsState(initial = emptyList())
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Library") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, null) }
        },
    ) { padding ->
        if (entries.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("📚", fontSize = 64.sp)
                Spacer(Modifier.height(16.dp))
                Text("No books yet", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text("Tap + to add one, or attribute a reading session.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(entries, key = { it.book.id }) { entry ->
                    BookCard(entry, onClick = { onClickBook(entry.book.id) })
                }
            }
        }
    }

    if (showAdd) {
        AddBookDialog(
            onAdd = { title, author ->
                viewModel.addBook(title, author) {
                    showAdd = false
                }
            },
            onCancel = { showAdd = false },
        )
    }
}

@Composable
private fun BookCard(entry: LibraryEntry, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(entry.book.title, style = MaterialTheme.typography.titleMedium)
            entry.book.author?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            Spacer(Modifier.height(4.dp))
            Text(
                "${formatDuration(entry.totalMs)} · ${entry.sessionsCount} sessions",
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
```

- [ ] **Step 6: BookDetailViewModel + Screen (minimum viable)**

```kotlin
// feature/library/src/main/java/com/example/harvestbook/feature/library/BookDetailViewModel.kt
package com.example.harvestbook.feature.library

import androidx.lifecycle.ViewModel
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class BookDetailViewModel(
    private val books: BookRepository,
    private val sessions: ReadingSessionRepository,
    val bookId: Long,
) : ViewModel() {
    val book: Flow<Book?> = flow { emit(books.getById(bookId)) }
    val sessionsFlow: Flow<List<ReadingSession>> = sessions.observeForBook(bookId)
}
```

```kotlin
// feature/library/src/main/java/com/example/harvestbook/feature/library/BookDetailScreen.kt
package com.example.harvestbook.feature.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookDetailScreen(viewModel: BookDetailViewModel, onBack: () -> Unit) {
    val book by viewModel.book.collectAsState(initial = null)
    val sessions by viewModel.sessionsFlow.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(book?.title ?: "") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            book?.author?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            Spacer(Modifier.height(16.dp))
            val total = sessions.sumOf { it.endEpochMs - it.startEpochMs }
            Text("${formatDuration(total)} · ${sessions.size} sessions",
                style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sessions, key = { it.id }) { s ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(formatDuration(s.endEpochMs - s.startEpochMs),
                                style = MaterialTheme.typography.titleMedium)
                            Text(formatTimeRange(s.startEpochMs, s.endEpochMs),
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

private fun formatTimeRange(startMs: Long, endMs: Long): String {
    val fmt = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault())
    return "${fmt.format(Date(startMs))} → ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(endMs))}"
}
```

- [ ] **Step 7: Wire Library + BookDetail into AppNavHost**

Add to container:
```kotlin
val getLibrary = com.example.harvestbook.core.domain.usecase.GetLibrary(bookRepository, sessionRepository)
val addBookUseCase = com.example.harvestbook.core.domain.usecase.AddBook(bookRepository, clock)
```

In NavHost, replace Library + BookDetail stubs:

```kotlin
composable(Routes.LIBRARY) {
    val vm = remember {
        com.example.harvestbook.feature.library.LibraryViewModel(
            getLibrary = container.getLibrary,
            addBook = container.addBookUseCase,
        )
    }
    com.example.harvestbook.feature.library.LibraryScreen(
        viewModel = vm,
        onClickBook = { id -> navController.navigate(Routes.bookDetail(id)) },
    )
}
composable(Routes.BOOK_DETAIL) { backStackEntry ->
    val bookId = backStackEntry.arguments?.getString("bookId")?.toLongOrNull() ?: 0L
    val vm = remember(bookId) {
        com.example.harvestbook.feature.library.BookDetailViewModel(
            books = container.bookRepository,
            sessions = container.sessionRepository,
            bookId = bookId,
        )
    }
    com.example.harvestbook.feature.library.BookDetailScreen(
        viewModel = vm,
        onBack = { navController.popBackStack() },
    )
}
```

- [ ] **Step 8: Build + commit**

Run: `gradlew.bat :app:assembleDebug` → SUCCESS
```bash
git add core/domain feature/library app/src/main/java/com/example/harvestbook
git commit -m "feat(library): Library + BookDetail screens + AddBook flow"
```

---

# Phase 7 — Attribution sheet + notifications + bottom nav

**Goal:** Modal attribution sheet reachable from notification or Today chip. Smart default = last book in app. Notifications posted by ReconciliationWorker for each new unattributed session.

### Task 7.1: Notification channel + notifier

**Files:**
- Create: `core/tracking/src/main/java/com/example/harvestbook/core/tracking/notification/NotificationChannels.kt`
- Create: `core/tracking/src/main/java/com/example/harvestbook/core/tracking/notification/AttributionNotifier.kt`

- [ ] **Step 1: Channels**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/notification/NotificationChannels.kt
package com.example.harvestbook.core.tracking.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService

object NotificationChannels {
    const val ATTRIBUTION = "harvestbook_attribution"

    fun ensureCreated(context: Context) {
        val nm = context.getSystemService<NotificationManager>() ?: return
        if (nm.getNotificationChannel(ATTRIBUTION) == null) {
            nm.createNotificationChannel(
                NotificationChannel(
                    ATTRIBUTION,
                    "Attribution prompts",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Asks you to confirm which book a finished reading session belongs to"
                    setShowBadge(true)
                }
            )
        }
    }
}
```

Add `androidx.core:core-ktx` already in app — but `:core:tracking` needs it. Add to `core/tracking/build.gradle.kts`:

```kotlin
implementation(libs.androidx.core.ktx)
```

- [ ] **Step 2: Notifier**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/notification/AttributionNotifier.kt
package com.example.harvestbook.core.tracking.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat

class AttributionNotifier(private val context: Context) {
    fun notify(sessionId: Long, packageName: String, durationMs: Long) {
        NotificationChannels.ensureCreated(context)

        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("harvestbook://attribution/$sessionId")
            setPackage(context.packageName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context, sessionId.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notif = NotificationCompat.Builder(context, NotificationChannels.ATTRIBUTION)
            .setSmallIcon(android.R.drawable.ic_menu_agenda)
            .setContentTitle("📖 ${durationMs / 60_000} min in ${displayName(packageName)}")
            .setContentText("Tap to confirm which book")
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        androidx.core.app.NotificationManagerCompat.from(context).run {
            if (areNotificationsEnabled()) notify(sessionId.toInt(), notif)
        }
    }

    private fun displayName(pkg: String): String =
        com.example.harvestbook.core.domain.model.AppPresets.ALL
            .firstOrNull { it.packageName == pkg }?.displayName ?: pkg
}
```

- [ ] **Step 3: Commit**

```bash
git add core/tracking
git commit -m "feat(tracking): notification channel + AttributionNotifier"
```

---

### Task 7.2: Worker posts notifications for new unattributed sessions

**Files:**
- Modify: `core/tracking/src/main/java/com/example/harvestbook/core/tracking/worker/ReconciliationWorker.kt`
- Modify: `core/tracking/src/main/java/com/example/harvestbook/core/tracking/worker/ReconciliationWorkerFactory.kt`

- [ ] **Step 1: Update worker**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/worker/ReconciliationWorker.kt
package com.example.harvestbook.core.tracking.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.notification.AttributionNotifier
import com.example.harvestbook.core.tracking.usage.SessionDetector
import com.example.harvestbook.core.tracking.usage.UsageStatsReader
import kotlinx.coroutines.flow.first

class ReconciliationWorker(
    appContext: Context,
    params: WorkerParameters,
    private val reader: UsageStatsReader,
    private val trackedApps: TrackedAppRepository,
    private val sessions: ReadingSessionRepository,
    private val reconcile: ReconcileSessions,
    private val notifier: AttributionNotifier,
    private val clock: Clock,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val now = clock.nowMs()
        val from = now - 24L * 60 * 60 * 1000
        val tracked = trackedApps.observeEnabled().first().map { it.packageName }.toSet()
        if (tracked.isEmpty()) return Result.success()

        val detector = SessionDetector(trackedPackages = tracked)
        val events = reader.readEventsBetween(from, now)
        val detected = detector.detect(events)
        val inserted = reconcile(detected)

        if (inserted > 0) {
            // Notify only for the newest unattributed sessions in the look-back window
            val unattributed = sessions.observeUnconfirmed().first()
            val newOnes = unattributed.takeLast(inserted)
            newOnes.forEach { s ->
                notifier.notify(s.id, s.packageName, s.endEpochMs - s.startEpochMs)
            }
        }
        return Result.success()
    }
}
```

- [ ] **Step 2: Update factory**

```kotlin
// core/tracking/src/main/java/com/example/harvestbook/core/tracking/worker/ReconciliationWorkerFactory.kt
package com.example.harvestbook.core.tracking.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import com.example.harvestbook.core.domain.time.Clock
import com.example.harvestbook.core.domain.usecase.ReconcileSessions
import com.example.harvestbook.core.tracking.notification.AttributionNotifier
import com.example.harvestbook.core.tracking.usage.UsageStatsReader

class ReconciliationWorkerFactory(
    private val reader: UsageStatsReader,
    private val trackedApps: TrackedAppRepository,
    private val sessions: ReadingSessionRepository,
    private val reconcile: ReconcileSessions,
    private val notifier: AttributionNotifier,
    private val clock: Clock,
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? = when (workerClassName) {
        ReconciliationWorker::class.java.name -> ReconciliationWorker(
            appContext, workerParameters,
            reader, trackedApps, sessions, reconcile, notifier, clock,
        )
        else -> null
    }
}
```

- [ ] **Step 3: Update AppContainer with notifier + new factory params**

```kotlin
val attributionNotifier = AttributionNotifier(context.applicationContext)
val workerFactory = ReconciliationWorkerFactory(
    reader = usageReader,
    trackedApps = trackedAppRepository,
    sessions = sessionRepository,
    reconcile = reconcileSessions,
    notifier = attributionNotifier,
    clock = clock,
)
```

- [ ] **Step 4: Commit**

```bash
git add core/tracking app/src/main/java/com/example/harvestbook/di
git commit -m "feat(tracking): worker posts attribution notification per new unattributed session"
```

---

### Task 7.3: Attribution sheet (modal bottom sheet)

**Files:**
- Create: `app/src/main/java/com/example/harvestbook/ui/attribution/AttributionViewModel.kt`
- Create: `app/src/main/java/com/example/harvestbook/ui/attribution/AttributionSheet.kt`

- [ ] **Step 1: ViewModel**

```kotlin
// app/src/main/java/com/example/harvestbook/ui/attribution/AttributionViewModel.kt
package com.example.harvestbook.ui.attribution

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.Book
import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.repository.AppStateRepository
import com.example.harvestbook.core.domain.repository.BookRepository
import com.example.harvestbook.core.domain.repository.ReadingSessionRepository
import com.example.harvestbook.core.domain.usecase.AddBook
import com.example.harvestbook.core.domain.usecase.AttributeSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AttributionState(
    val session: ReadingSession? = null,
    val books: List<Book> = emptyList(),
    val defaultBookId: Long? = null,
    val selectedBookId: Long? = null,
)

class AttributionViewModel(
    private val sessions: ReadingSessionRepository,
    private val books: BookRepository,
    private val appState: AppStateRepository,
    private val attribute: AttributeSession,
    private val addBook: AddBook,
    val sessionId: Long,
) : ViewModel() {

    private val _state = MutableStateFlow(AttributionState())
    val state: StateFlow<AttributionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val s = sessions.getById(sessionId)
            val allBooks = books.observeAll().first()
            val lastBookId = s?.let { appState.getLastBookId(it.packageName) }
            _state.value = AttributionState(
                session = s,
                books = allBooks,
                defaultBookId = lastBookId,
                selectedBookId = lastBookId,
            )
        }
    }

    fun select(bookId: Long?) {
        _state.value = _state.value.copy(selectedBookId = bookId)
    }

    fun addBookInline(title: String, author: String?) {
        viewModelScope.launch {
            val id = addBook(title, author)
            val newList = books.observeAll().first()
            _state.value = _state.value.copy(books = newList, selectedBookId = id)
        }
    }

    fun confirm(onDone: () -> Unit) {
        viewModelScope.launch {
            attribute(sessionId, _state.value.selectedBookId)
            onDone()
        }
    }

    fun skip(onDone: () -> Unit) {
        viewModelScope.launch {
            attribute(sessionId, null)
            onDone()
        }
    }
}
```

- [ ] **Step 2: Sheet**

```kotlin
// app/src/main/java/com/example/harvestbook/ui/attribution/AttributionSheet.kt
package com.example.harvestbook.ui.attribution

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.harvestbook.core.domain.model.AppPresets
import com.example.harvestbook.feature.library.AddBookDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttributionSheet(
    viewModel: AttributionViewModel,
    onDone: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDone, sheetState = sheetState) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
            Text("What did you read?", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            state.session?.let { s ->
                val pkgDisplay = AppPresets.ALL.firstOrNull { it.packageName == s.packageName }?.displayName ?: s.packageName
                Text("$pkgDisplay · ${(s.endEpochMs - s.startEpochMs) / 60_000} min",
                    style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(16.dp))
            if (state.books.isEmpty()) {
                Text("Your library is empty. Add your first book:",
                    style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { showAdd = true }) { Text("+ Add book") }
            } else {
                Text("Pick a book", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(state.books, key = { it.id }) { book ->
                        val isSelected = state.selectedBookId == book.id
                        val isDefault = state.defaultBookId == book.id
                        Card(
                            onClick = { viewModel.select(book.id) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                 else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                RadioButton(selected = isSelected, onClick = { viewModel.select(book.id) })
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(book.title, style = MaterialTheme.typography.titleMedium)
                                    book.author?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                                }
                                if (isDefault) Text("⭐", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showAdd = true }) { Text("+ Add new book") }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth()) {
                TextButton(onClick = { viewModel.skip(onDone) }) { Text("Wasn't reading") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { viewModel.confirm(onDone) },
                    enabled = state.selectedBookId != null,
                ) { Text("Confirm") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    if (showAdd) {
        AddBookDialog(
            onAdd = { title, author ->
                viewModel.addBookInline(title, author)
                showAdd = false
            },
            onCancel = { showAdd = false },
        )
    }
}
```

- [ ] **Step 3: Wire attribution route + deep link**

In `AppContainer`:
```kotlin
// AddBook + AttributeSession already in container
```

In `AppNavHost`, replace attribution stub:

```kotlin
composable(
    route = Routes.ATTRIBUTION,
    arguments = listOf(navArgument("sessionId") { type = NavType.LongType }),
    deepLinks = listOf(navDeepLink { uriPattern = "harvestbook://attribution/{sessionId}" }),
) { backStackEntry ->
    val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: return@composable
    val vm = remember(sessionId) {
        com.example.harvestbook.ui.attribution.AttributionViewModel(
            sessions = container.sessionRepository,
            books = container.bookRepository,
            appState = container.appStateRepository,
            attribute = container.attributeSession,
            addBook = container.addBookUseCase,
            sessionId = sessionId,
        )
    }
    com.example.harvestbook.ui.attribution.AttributionSheet(
        viewModel = vm,
        onDone = { navController.popBackStack() },
    )
}
```

(Add imports: `androidx.navigation.NavType`, `androidx.navigation.compose.navArgument`, `androidx.navigation.navDeepLink`.)

In MainActivity, opt-in for deep link handling by passing intent to NavController (the default `setContent` doesn't auto-handle this — use `navController.handleDeepLink(intent)` in `onNewIntent`). For V1 simplicity, NavHost's `deepLinks` block handles app-launch case; for ON_NEW_INTENT, override:

```kotlin
override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
}
```

(NavHost re-reads on recomposition.)

Also add to MainActivity manifest `<intent-filter>`:

```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="harvestbook" android:host="attribution" />
</intent-filter>
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/example/harvestbook app/src/main/AndroidManifest.xml
git commit -m "feat(app): AttributionSheet + deep-link route from notification"
```

---

### Task 7.4: Bottom navigation (Today | Library | Settings)

**Files:**
- Create: `app/src/main/java/com/example/harvestbook/nav/BottomBar.kt`
- Modify: `app/src/main/java/com/example/harvestbook/nav/AppNavHost.kt` (host bottom bar)

- [ ] **Step 1: BottomBar**

```kotlin
// app/src/main/java/com/example/harvestbook/nav/BottomBar.kt
package com.example.harvestbook.nav

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

private data class Tab(val route: String, val label: String, val emoji: String)

private val tabs = listOf(
    Tab(Routes.TODAY, "Today", "📖"),
    Tab(Routes.LIBRARY, "Library", "📚"),
    Tab(Routes.SETTINGS, "Settings", "⚙"),
)

@Composable
fun BottomBar(navController: NavHostController) {
    val backEntry by navController.currentBackStackEntryAsState()
    val current = backEntry?.destination?.route
    val show = current in tabs.map { it.route }
    if (!show) return
    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = current == tab.route,
                onClick = {
                    if (current != tab.route) {
                        navController.navigate(tab.route) {
                            popUpTo(Routes.TODAY) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Text(tab.emoji) },
                label = { Text(tab.label) },
            )
        }
    }
}
```

- [ ] **Step 2: Wrap NavHost in Scaffold with BottomBar**

In `AppNavHost.kt`, wrap the NavHost call:

```kotlin
Scaffold(bottomBar = { BottomBar(navController) }) { padding ->
    androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.padding(padding)) {
        NavHost(navController = navController, startDestination = startDest) {
            // … all composable destinations
        }
    }
}
```

- [ ] **Step 3: Build + commit**

Run: `gradlew.bat :app:assembleDebug` → SUCCESS

```bash
git add app/src/main/java/com/example/harvestbook
git commit -m "feat(app): bottom navigation between Today/Library/Settings"
```

User checkpoint: open the app, switch tabs, confirm bottom nav shows on Today/Library/Settings and hides on Onboarding/Attribution/BookDetail.

---

# Phase 8 — Settings screen

**Goal:** Manage tracked apps, see permission status, basic data actions.

### Task 8.1: SettingsScreen + ViewModel

**Files:**
- Create: `app/src/main/java/com/example/harvestbook/ui/settings/SettingsViewModel.kt`
- Create: `app/src/main/java/com/example/harvestbook/ui/settings/SettingsScreen.kt`

- [ ] **Step 1: ViewModel**

```kotlin
// app/src/main/java/com/example/harvestbook/ui/settings/SettingsViewModel.kt
package com.example.harvestbook.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.harvestbook.core.domain.model.TrackedApp
import com.example.harvestbook.core.domain.repository.TrackedAppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val trackedApps: TrackedAppRepository,
    val isUsageGranted: () -> Boolean,
) : ViewModel() {
    val apps: Flow<List<TrackedApp>> = trackedApps.observeAll()

    fun setEnabled(packageName: String, enabled: Boolean) {
        viewModelScope.launch { trackedApps.setEnabled(packageName, enabled) }
    }
}
```

- [ ] **Step 2: Screen**

```kotlin
// app/src/main/java/com/example/harvestbook/ui/settings/SettingsScreen.kt
package com.example.harvestbook.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val apps by viewModel.apps.collectAsState(initial = emptyList())
    val granted = viewModel.isUsageGranted()
    val context = LocalContext.current

    Scaffold(topBar = { TopAppBar(title = { Text("Settings") }) }) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            Text("TRACKED APPS", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 320.dp)) {
                items(apps, key = { it.packageName }) { app ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text(app.displayName, modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium)
                            Switch(
                                checked = app.enabled,
                                onCheckedChange = { viewModel.setEnabled(app.packageName, it) },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("PERMISSIONS", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text("Usage access", Modifier.weight(1f))
                    Text(if (granted) "granted ✓" else "off")
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = {
                        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                    }) { Text("Open") }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("ABOUT", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Text("HarvestBook v1.0", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
```

- [ ] **Step 3: Wire into nav**

In `AppNavHost.kt`, replace Settings stub:

```kotlin
composable(Routes.SETTINGS) {
    val vm = remember {
        com.example.harvestbook.ui.settings.SettingsViewModel(
            trackedApps = container.trackedAppRepository,
            isUsageGranted = { container.permissionChecker.isGranted() },
        )
    }
    com.example.harvestbook.ui.settings.SettingsScreen(viewModel = vm)
}
```

- [ ] **Step 4: Build + commit**

```bash
git add app/src/main/java/com/example/harvestbook
git commit -m "feat(app): SettingsScreen with tracked-app toggles + permission status"
```

User checkpoint: open Settings, toggle Kindle off, confirm state persists across app restarts.

---

# Phase 9 — Verification, polish, final smoke test

**Goal:** Run the full acceptance test on device. Fix anything that breaks.

### Task 9.1: Run all unit tests

- [ ] Run `gradlew.bat test` and confirm green across all modules.

### Task 9.2: Manual acceptance test on Samsung S24 Ultra

Walk through this checklist on the physical device. If anything breaks, fix it in a follow-up task before declaring V1 done.

- [ ] **Fresh install** (uninstall first via `adb uninstall com.example.harvestbook`)
- [ ] **Onboarding**: Welcome → Usage Access (grant in system settings → return → checkmark appears) → Notifications (grant) → Pick Apps (toggle on Kindle and Libby) → Done
- [ ] **Lands on Today**, empty state ("No reading tracked yet")
- [ ] **Open Kindle, read ≥1 min, switch away**
- [ ] **Wait up to 15 min** (or manually trigger: `adb shell am broadcast -a androidx.work.diagnostics.REQUEST_DIAGNOSTICS -p com.example.harvestbook`)
- [ ] **Notification appears**: "📖 X min in Kindle"
- [ ] **Tap notification** → attribution sheet opens
- [ ] **Tap "+ Add new book"** → enter "Project Hail Mary" → Add → it's now selected
- [ ] **Tap Confirm** → sheet dismisses → returns to Today
- [ ] **Today now shows "Project Hail Mary" session under Sessions section**
- [ ] **Library tab**: book appears with cumulative time
- [ ] **Read in Kindle again (≥1 min) → attribution prompt** → "Project Hail Mary" is preselected (smart default)
- [ ] **Reboot phone, reopen app** → data persists; Today still shows sessions
- [ ] **Settings** → toggle Kindle off → confirm subsequent reading is not tracked

### Task 9.3: Tag V1

```bash
git tag v1.0.0
git push origin v1.0.0
```

---

## Notes & known V1 constraints

- 15-minute reconciliation cadence means notifications can lag up to ~15 min after closing the app. Users see all sessions on next open regardless.
- No real-time foreground service in V1 (Play Store-friendly).
- No book cover art, no Goodreads import, no stats charts — all V1.1.
- Audiobook detection via `MediaSession` deferred.
- Repository implementations live in `:core:database` — works for V1 size; if the project grows, extract to `:core:data`.
