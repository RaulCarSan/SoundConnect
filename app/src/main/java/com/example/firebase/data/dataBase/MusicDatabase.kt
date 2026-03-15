package com.example.firebase.data.dataBase

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.firebase.data.dao.MusicDao
import com.example.firebase.data.entitys.MusicEntity

@Database(entities = [MusicEntity::class], version = 1, exportSchema = false)
abstract class MusicDatabase : RoomDatabase() {
    abstract fun musicDao(): MusicDao
}