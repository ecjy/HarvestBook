package com.example.harvestbook.core.domain.usecase

import com.example.harvestbook.core.domain.model.ReadingSession
import com.example.harvestbook.core.domain.model.SessionSource
import com.example.harvestbook.core.domain.time.Clock
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveManualSessionTest {
    private val clock = Clock { 5_000L }

    @Test fun savesManualSession_confirmed_withPhoto() = runTest {
        val sessionRepo = FakeSessionRepo()
        val appStateRepo = FakeAppStateRepo()
        val sut = SaveManualSession(sessionRepo, appStateRepo, clock)

        val id = sut(bookId = 7, startEpochMs = 1_000, endEpochMs = 4_000, photoUri = "content://photo")

        val s = sessionRepo.getById(id)!!
        assertEquals(7L, s.bookId)
        assertEquals(ReadingSession.PACKAGE_HARDCOPY, s.packageName)
        assertTrue(s.confirmed)
        assertEquals(SessionSource.MANUAL, s.source)
        assertEquals("content://photo", s.photoUri)
        assertEquals(7L, appStateRepo.getLastBookId(ReadingSession.PACKAGE_HARDCOPY))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroDuration() = runTest {
        val sut = SaveManualSession(FakeSessionRepo(), FakeAppStateRepo(), clock)
        sut(bookId = 1, startEpochMs = 1_000, endEpochMs = 1_000, photoUri = null)
    }
}
