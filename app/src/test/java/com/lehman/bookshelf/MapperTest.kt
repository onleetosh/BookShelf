package com.lehman.bookshelf

import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.model.data.db.Entity
import com.lehman.bookshelf.model.data.mapper.toDomain
import com.lehman.bookshelf.model.data.mapper.toEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class MapperTest {
    @Test
    fun entityToDomain_isCompleted() {
        val actual = Entity(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = true
        )
        val arranged = Book(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = true
        )
        assertEquals(arranged, actual.toDomain())
    }

    @Test
    fun entityToDomain_notCompleted() {
        val act = Entity(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = false
        )
        val arranged = Book(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = false
        )
        assertEquals(arranged, act.toDomain())
    }

    @Test
    fun entityToDomain_incorrectMapping() {
        val act = Entity(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tashi",
            coverUrl = null,
            isCompleted = true
        )
        val arranged = Book(
            id = "987512",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = true
        )
        assertNotEquals(arranged, act.toDomain())
    }
    @Test
    fun domainToEntity_notCompleted() {
        val act = Book(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = false
        )
        val arranged = Entity(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = false
        )
        assertEquals(arranged, act.toEntity())
    }
    @Test
    fun domainToEntity_isCompleted() {
        val act = Book(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = true
        )
        val arranged = Entity(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = true
        )
        assertEquals(arranged, act.toEntity())
    }
    @Test
    fun domainToEntity_incorrectMapping() {
        val act = Book(
            id = "1a2c3bs7",
            title = "Test",
            author = "Tashi",
            coverUrl = null,
            isCompleted = true
        )
        val arranged = Entity(
            id = "987512",
            title = "Test",
            author = "Tosh",
            coverUrl = null,
            isCompleted = true
        )
        assertNotEquals(arranged, act.toEntity())
    }
}