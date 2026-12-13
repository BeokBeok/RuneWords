package com.beok.runewords.detail.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.detail.data.model.RuneWordsDetailTable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RuneWordsDetailDAOTest {

    private val database = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        RuneWordsDetailDatabase::class.java
    ).allowMainThreadQueries().build()
    private val dao = database.runeWordsDetailDAO()

    @After
    fun tearDown() = database.close()

    @Test
    fun `저장한 룬워드를_목록 컬럼까지 그대로 읽는다`() = runTest {
        val table = table(name = "call_to_arms")

        dao.insert(table)

        assertEquals(listOf(table), dao.findBy("call_to_arms").first())
    }

    @Test
    fun `같은 이름을 다시 저장하면_덮어쓴다`() = runTest {
        dao.insert(table(name = "enigma", levelLimit = 1))
        dao.insert(table(name = "enigma", levelLimit = 65))

        assertEquals(listOf(65), dao.findBy("enigma").first().map { it.levelLimit })
    }

    @Test
    fun `밑줄이 붙은 이름으로 저장한 룬워드도_밑줄 없는 이름으로 찾는다`() = runTest {
        dao.insert(table(name = "void_"))

        assertEquals(listOf("void_"), dao.findBy("void").first().map { it.name })
    }

    @Test
    fun `이름이 앞부분만 같은 룬워드는_찾지 않는다`() = runTest {
        dao.insert(table(name = "spirit"))
        dao.insert(table(name = "spirit_ward"))

        assertEquals(listOf("spirit"), dao.findBy("spirit").first().map { it.name })
    }

    @Test
    fun `저장하지 않은 이름은_빈 목록이다`() = runTest {
        assertEquals(emptyList<RuneWordsDetailTable>(), dao.findBy("grief").first())
    }

    private fun table(name: String, levelLimit: Int = 57) = RuneWordsDetailTable(
        name = name,
        runeCombination = listOf("amn", "ral", "mal", "ist", "ohm"),
        type = listOf("all_weapons"),
        option = "rune_word_${name}_option",
        levelLimit = levelLimit
    )
}
