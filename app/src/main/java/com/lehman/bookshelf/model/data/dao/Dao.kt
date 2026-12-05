package com.lehman.bookshelf.model.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lehman.bookshelf.model.data.db.Entity
import kotlinx.coroutines.flow.Flow

@Dao
interface Dao {
    @Query("SELECT * FROM books order by timestamp DESC")
    fun getAllEntries(): Flow<List<Entity>>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(entry: Entity)
    @Update
    suspend fun update(entry: Entity)
    @Delete
    suspend fun remove(entry: Entity)
}