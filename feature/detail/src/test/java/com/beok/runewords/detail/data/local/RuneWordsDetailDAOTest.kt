package com.beok.runewords.detail.data.local

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.common.model.GameMode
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
        val table = table(name = "call_to_arms").copy(mode = GameMode.LADDER)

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

    @Test
    fun `v1 캐시는_비우고 모드 컬럼을 추가한다`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        createV1Database(context)

        val migrated = Room.databaseBuilder(context, RuneWordsDetailDatabase::class.java, DB_NAME)
            .addMigrations(RuneWordsDetailDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        val migratedDao = migrated.runeWordsDetailDAO()

        assertEquals(emptyList<RuneWordsDetailTable>(), migratedDao.findBy("mosaic").first())
        val table = table(name = "mosaic").copy(mode = GameMode.STANDARD)
        migratedDao.insert(table)
        assertEquals(listOf(table), migratedDao.findBy("mosaic").first())
        migrated.close()
    }

    private fun createV1Database(context: Context) {
        val callback = object : SupportSQLiteOpenHelper.Callback(1) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE detail (name TEXT NOT NULL, runeCombination TEXT NOT NULL, " +
                        "type TEXT NOT NULL, option TEXT NOT NULL, levelLimit INTEGER NOT NULL, " +
                        "PRIMARY KEY(name))"
                )
                db.execSQL("INSERT INTO detail VALUES ('mosaic', '[]', '[]', '', 53)")
            }

            override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) =
                Unit
        }
        FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(DB_NAME)
                .callback(callback)
                .build()
        ).apply { writableDatabase }.close()
    }

    private fun table(name: String, levelLimit: Int = 57) = RuneWordsDetailTable(
        name = name,
        runeCombination = listOf("amn", "ral", "mal", "ist", "ohm"),
        type = listOf("all_weapons"),
        option = "rune_word_${name}_option",
        levelLimit = levelLimit
    )

    private companion object {
        const val DB_NAME = "detail_migration_test.db"
    }
}
