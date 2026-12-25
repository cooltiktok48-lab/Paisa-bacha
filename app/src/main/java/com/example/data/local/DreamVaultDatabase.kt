package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SavingsTileEntity::class,
        RoutineEntity::class,
        RoutineLogEntity::class,
        DreamEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DreamVaultDatabase : RoomDatabase() {
    abstract fun savingsTileDao(): SavingsTileDao
    abstract fun routineDao(): RoutineDao
    abstract fun dreamDao(): DreamDao

    companion object {
        @Volatile
        private var INSTANCE: DreamVaultDatabase? = null

        fun getInstance(context: Context): DreamVaultDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DreamVaultDatabase::class.java,
                    "dreamvault_local.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
