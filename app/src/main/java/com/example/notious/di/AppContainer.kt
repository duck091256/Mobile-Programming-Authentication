package com.example.notious.di

import android.content.Context
import com.example.notious.Notious
import com.example.notious.data.repository.AuthRepository
import com.example.notious.data.repository.AuthRepositoryImpl
import com.example.notious.data.repository.NoteRepository
import com.example.notious.data.repository.NoteRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AppContainer(private val context: Context) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    val authRepository: AuthRepository = AuthRepositoryImpl(auth, firestore)
    val noteRepository: NoteRepository = NoteRepositoryImpl(firestore, auth, context)
}