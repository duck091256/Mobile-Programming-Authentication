package com.example.notious.data.repository

import android.net.Uri
import com.example.notious.data.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun addNote(title: String, description: String, fileUri: Uri?): Result<Unit>
    suspend fun updateNote(note: Note, newFileUri: Uri?): Result<Unit>
    suspend fun deleteNote(noteId: String): Result<Unit>
}