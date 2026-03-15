package com.example.firebase.data.dao

import androidx.room.*
import com.example.firebase.data.entitys.MusicTagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicTagDao {
    @Query("SELECT * FROM music_tags ORDER BY id DESC")
    fun getAllTags(): Flow<List<MusicTagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: MusicTagEntity)

    @Delete
    suspend fun deleteTag(tag: MusicTagEntity)
}