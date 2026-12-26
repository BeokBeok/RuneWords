package com.beok.runewords.detail.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.beok.runewords.detail.data.model.RuneWordsDetailTable

@Database(
    entities = [RuneWordsDetailTable::class],
    version = 2
)
@TypeConverters(StringListTypeConverter::class)
internal abstract class RuneWordsDetailDatabase : RoomDatabase() {
    abstract fun runeWordsDetailDAO(): RuneWordsDetailDAO

    companion object {
        // v1 캐시에는 게임 모드가 없다. 전용 룬워드를 모두 제작 가능으로 잘못 표시하지 않도록 비운다.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM detail")
                db.execSQL("ALTER TABLE detail ADD COLUMN mode TEXT NOT NULL DEFAULT 'ALL'")
            }
        }
    }
}
