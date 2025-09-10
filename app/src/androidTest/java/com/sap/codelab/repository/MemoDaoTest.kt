package com.sap.codelab.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sap.codelab.model.Memo
import junit.framework.TestCase
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test

class MemoDaoTest {

    private lateinit var db: Database
    private lateinit var dao: MemoDao


    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, Database::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.getMemoDao()
    }

    @After
    fun tearDown() {
        db.close()
    }


    @Test
    fun insert_and_get() = runBlocking {
        val memo = Memo(
            1,
            "title",
            "content",
            System.currentTimeMillis(),
            48.13,
            11.57,
            false
        )
        dao.insert(memo)

        val record = dao.getMemoById(1)

        TestCase.assertNotNull(record)
        TestCase.assertEquals("title", record.title)
        TestCase.assertEquals(false, record.isDone)
    }

    @Test
    fun getAll_returns_all_rows() = runBlocking {
        dao.insert(Memo(0,"A","a",0,0.0,0.0,false))
        dao.insert(Memo(0,"B","b",0,0.0,0.0,false))
        val all = dao.getAll()
        assertEquals(2, all.size)
    }
}