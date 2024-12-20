package com.dicoding.dstoryapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query


@Dao
interface StoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(users: List<StoryEntity>)

    @Query("DELETE FROM StoryEntity")
    fun deleteAll()

    @Query("SELECT * FROM StoryEntity")
    fun getAllLocalData(): List<StoryEntity>
}