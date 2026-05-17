package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.time.Clock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AttributeSessionTest {

    private val clock = Clock { 9_999L }

    @Test fun setsBookId_marksConfirmed_updatesAppState() = runTest {
        val sessionRepo = FakeSessionRepo()
        val appStateRepo = FakeAppStateRepo()
        val sId = sessionRepo.insert(
            ReadingSession(
                id = 0, bookId = null, packageName = "com.amazon.kindle",
                startEpochMs = 1_000, endEpochMs = 2_000, confirmed = false,
            )
        )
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
        val sId = sessionRepo.insert(
            ReadingSession(
                id = 0, bookId = null, packageName = "com.amazon.kindle",
                startEpochMs = 1_000, endEpochMs = 2_000, confirmed = false,
            )
        )
        val sut = AttributeSession(sessionRepo, appStateRepo, clock)

        sut(sessionId = sId, bookId = null)

        val updated = sessionRepo.getById(sId)!!
        assertNull(updated.bookId)
        assertTrue(updated.confirmed)
        assertEquals(7L, appStateRepo.getLastBookId("com.amazon.kindle"))
    }
}
