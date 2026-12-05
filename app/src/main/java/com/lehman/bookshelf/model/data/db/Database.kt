package com.lehman.bookshelf.model.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lehman.bookshelf.model.data.dao.Dao
@Database(entities = [Entity::class], version = 1, exportSchema = false)
abstract class BookDatabase : RoomDatabase() {
    abstract fun bookDao(): Dao
    companion object{
        @Volatile
        private var INSTANCE: BookDatabase? = null
        fun getDatabase(content: Context): BookDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    content.applicationContext,
                    BookDatabase::class.java,
                    "book.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}