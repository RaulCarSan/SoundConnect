package com.example.firebase.data.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.example.firebase.data.entitys.MusicEntity

@Dao
interface MusicDao {
    @Query("SELECT * FROM music_favorites ORDER BY id DESC")
    fun getAllFavorites(): Flow<List<MusicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(music: MusicEntity)

    @Delete
    suspend fun deleteFavorite(music: MusicEntity)
}