package com.example.fieldlog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [VisitEntity::class], version = 1, exportSchema = true)
abstract class VisitDatabase : RoomDatabase() {
    abstract fun visitDao(): VisitDao

    companion object {
        @Volatile
        private var instance: VisitDatabase? = null

        fun get(context: Context): VisitDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                VisitDatabase::class.java,
                "visits.db"
            ).build().also { instance = it }
        }
    }
}
