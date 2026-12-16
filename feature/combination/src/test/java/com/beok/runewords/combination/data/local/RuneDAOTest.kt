package com.beok.runewords.combination.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.combination.data.model.RuneTable
import com.beok.runewords.combination.data.model.RuneWordsCache
import com.beok.runewords.combination.domain.model.GameMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RuneDAOTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        RuneDatabase::class.java
    ).allowMainThreadQueries().build()
    private val dao = database.runeDAO()

    @After
    fun tearDown() = database.close()

    @Test
    fun `룬별로 저장한 룬워드 목록을_게임 모드까지 그대로 읽는다`() = runTest {
        val table = RuneTable(
            name = "zod",
            runewords = listOf(
                RuneWordsCache(name = "breath_of_the_dying"),
                RuneWordsCache(name = "obsession", mode = GameMode.entries.last())
            )
        )
        dao.insert(table)
        dao.insert(RuneTable(name = "el", runewords = listOf(RuneWordsCache(name = "steel"))))

        assertEquals(listOf(table), dao.findRuneWordsBy("zod").first())
    }

    @Test
    fun `같은 룬을 다시 저장하면_목록을 덮어쓴다`() = runTest {
        dao.insert(RuneTable(name = "zod", runewords = listOf(RuneWordsCache(name = "obsession"))))
        dao.insert(RuneTable(name = "zod", runewords = emptyList()))

        assertEquals(
            listOf(RuneTable(name = "zod", runewords = emptyList())),
            dao.findRuneWordsBy("zod").first()
        )
    }

    @Test
    fun `저장하지 않은 룬은_빈 목록이다`() = runTest {
        assertEquals(emptyList<RuneTable>(), dao.findRuneWordsBy("ber").first())
    }
}
