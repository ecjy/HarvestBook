package com.example.harvestbook.core.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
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
        assertFalse(repo.all[0].confirmed)
        assertNull(repo.all[0].bookId)
    }

    @Test fun skipsAlreadyKnownSessions() = runTest {
        val repo = FakeSessionRepo()
        val sut = ReconcileSessions(repo)
        sut(listOf(DetectedSession("com.amazon.kindle", 1_000L, 1_500L)))

        val insertedSecondCall = sut(listOf(
            DetectedSession("com.amazon.kindle", 1_000L, 1_500L),
            DetectedSession("com.amazon.kindle", 2_000L, 2_800L),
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

        assertEquals(1, inserted)
    }
}
