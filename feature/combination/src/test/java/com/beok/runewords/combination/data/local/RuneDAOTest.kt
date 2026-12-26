package com.beok.runewords.combination.data.local

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.beok.runewords.combination.data.model.RuneTable
import com.beok.runewords.combination.data.model.RuneWordsCache
import com.beok.runewords.common.model.GameMode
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
                RuneWordsCache(
                    name = "breath_of_the_dying",
                    runeCombination = listOf("vex", "hel", "el", "eld", "zod", "eth"),
                    type = listOf("all_weapons"),
                    levelLimit = 69
                ),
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

    @Test
    fun `v2 캐시는_비운다`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        createV2Database(context)

        val migrated = Room.databaseBuilder(context, RuneDatabase::class.java, DB_NAME)
            .addMigrations(RuneDatabase.MIGRATION_1_2, RuneDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()

        assertEquals(emptyList<RuneTable>(), migrated.runeDAO().findRuneWordsBy("zod").first())
        migrated.close()
    }

    private fun createV2Database(context: Context) {
        val callback = object : SupportSQLiteOpenHelper.Callback(2) {
            override fun onCreate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE rune (name TEXT NOT NULL, runewords TEXT NOT NULL, " +
                        "PRIMARY KEY(name))"
                )
                db.execSQL("INSERT INTO rune VALUES ('zod', '[{\"name\":\"obsession\"}]')")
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

    private companion object {
        const val DB_NAME = "rune_migration_test.db"
    }
}
