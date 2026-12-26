package com.beok.runewords.combination.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.beok.runewords.combination.data.model.RuneTable

@Database(
    entities = [RuneTable::class],
    version = 3
)
@TypeConverters(RuneWordsCacheListTypeConverter::class)
internal abstract class RuneDatabase : RoomDatabase() {
    abstract fun runeDAO(): RuneDAO

    companion object {
        // v1 캐시는 룬워드 이름만 문자열 배열로 저장해 새 형식으로 읽을 수 없으므로 비웁니다.
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM rune")
            }
        }

        // v2 캐시에는 룬 조합, 아이템 종류, 레벨이 없다. 빈 카드를 표시하지 않도록 비운다.
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM rune")
            }
        }
    }
}
