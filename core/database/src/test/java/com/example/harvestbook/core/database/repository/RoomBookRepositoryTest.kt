package com.example.harvestbook.core.database.repository

import androidx.room.Room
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
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class RoomBookRepositoryTest {
    private lateinit var db: HarvestBookDatabase
    private lateinit var sut: RoomBookRepository

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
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
