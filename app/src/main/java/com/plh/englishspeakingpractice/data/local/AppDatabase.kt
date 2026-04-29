package com.plh.englishspeakingpractice.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.data.model.PracticeMode

@Database(
    entities = [PracticeSessionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(AppTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun practiceSessionDao(): PracticeSessionDao

    companion object {
        fun create(context: Context): AppDatabase = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "english-speaking-practice.db"
        ).build()
    }
}

class AppTypeConverters {
    @TypeConverter
    fun fromLevel(value: CefrLevel): String = value.name

    @TypeConverter
    fun toLevel(value: String): CefrLevel = CefrLevel.valueOf(value)

    @TypeConverter
    fun fromMode(value: PracticeMode): String = value.name

    @TypeConverter
    fun toMode(value: String): PracticeMode = PracticeMode.valueOf(value)

    @TypeConverter
    fun fromFormat(value: PracticeFormat): String = value.name

    @TypeConverter
    fun toFormat(value: String): PracticeFormat = PracticeFormat.valueOf(value)
}
