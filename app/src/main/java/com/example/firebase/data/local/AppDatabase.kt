package com.example.firebase.data.local


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.firebase.data.dao.FavoriteDao
import com.example.firebase.data.dao.MusicTagDao
import com.example.firebase.data.entitys.FavoriteEntity
import com.example.firebase.data.entitys.MusicTagEntity


@Database(
    entities = [FavoriteEntity::class, MusicTagEntity::class],
    version = 2
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun musicTagDao(): MusicTagDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "soundconnect_db"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}