package com.example.myapp009amynotehub.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) – „objednávka“ pro Room.
 * Popíšeme, co chceme s tabulkou dělat, a Room podle toho vygeneruje SQL kód.
 */
@Dao
interface NoteDao {

    // CREATE – vloží novou poznámku
    @Insert
    suspend fun insert(note: Note)

    // READ – všechny poznámky jako Flow (při každé změně v DB přijde nový seznam)
    @Query("SELECT * FROM note_table ORDER BY id DESC")
    fun getAllNotes(): Flow<List<Note>>

    // READ – jedna poznámka podle ID (pro editaci)
    @Query("SELECT * FROM note_table WHERE id = :id")
    suspend fun getNoteById(id: Int): Note?

    // SEARCH – hledá zadaný řetězec v názvu nebo obsahu
    @Query(
        """
        SELECT * FROM note_table
        WHERE title LIKE '%' || :search || '%'
           OR content LIKE '%' || :search || '%'
        ORDER BY id DESC
        """
    )
    fun searchNotes(search: String): Flow<List<Note>>

    // UPDATE – uloží změny existující poznámky
    @Update
    suspend fun update(note: Note)

    // DELETE – smaže poznámku
    @Delete
    suspend fun delete(note: Note)
}
