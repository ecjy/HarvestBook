package com.example.harvestbook.core.database

import androidx.room.Room
import com.example.harvestbook.core.database.dao.BookDao
import com.example.harvestbook.core.database.dao.ReadingSessionDao
import com.example.harvestbook.core.database.entity.BookEntity
import com.example.harvestbook.core.database.entity.ReadingSessionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class HarvestBookDatabaseTest {

    private lateinit var db: HarvestBookDatabase
    private lateinit var bookDao: BookDao
    private lateinit var sessionDao: ReadingSessionDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            HarvestBookDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
        bookDao = db.bookDao()
        sessionDao = db.readingSessionDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insertedBook_isRetrievedById() = runTest {
        val id = bookDao.upsert(
            BookEntity(title = "Project Hail Mary", author = "Andy Weir", createdAt = 1_700_000_000L)
        )
        val fetched = bookDao.getById(id)
        assertNotNull(fetched)
        assertEquals("Project Hail Mary", fetched!!.title)
        assertEquals("Andy Weir", fetched.author)
        assertEquals(1_700_000_000L, fetched.createdAt)
    }

    @Test
    fun session_linksToBook_andDefaultsUnconfirmed() = runTest {
        val bookId = bookDao.upsert(BookEntity(title = "Dune", author = "Frank Herbert", createdAt = 1L))
        val sessionId = sessionDao.insert(
            ReadingSessionEntity(
                bookId = bookId,
                packageName = "com.amazon.kindle",
                startEpochMs = 1_000L,
                endEpochMs = 2_000L
                // confirmed defaults to false
            )
        )

        val sessions = sessionDao.observeForBook(bookId).first()
        assertEquals(1, sessions.size)
        assertEquals(sessionId, sessions[0].id)
        assertEquals(bookId, sessions[0].bookId)
        assertFalse(sessions[0].confirmed)

        // Same session also appears in the unconfirmed feed
        val unconfirmed = sessionDao.observeUnconfirmed().first()
        assertEquals(1, unconfirmed.size)
        assertEquals(sessionId, unconfirmed[0].id)
    }

    @Test
    fun booksFlow_reflectsNewInsert() = runTest {
        val initial = bookDao.observeAll().first()
        assertTrue(initial.isEmpty())

        bookDao.upsert(BookEntity(title = "Snow Crash", author = "Neal Stephenson", createdAt = 2L))

        val after = bookDao.observeAll().first()
        assertEquals(1, after.size)
        assertEquals("Snow Crash", after[0].title)
    }
}
