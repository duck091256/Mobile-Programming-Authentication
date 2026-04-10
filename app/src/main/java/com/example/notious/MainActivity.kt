package com.example.notious

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.example.notious.ui.auth.LoginScreen
import com.example.notious.ui.notes.NoteListScreen
import com.example.notious.ui.notes.NoteDetailScreen
import com.example.notious.ui.theme.NotiousTheme
import com.example.notious.ui.admin.AdminPanelScreen
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NotiousTheme() {
                val navController = rememberNavController()
                val startDest = if (FirebaseAuth.getInstance().currentUser != null)
                    "notes" else "login"

                NavHost(navController, startDestination = startDest) {
                    composable("login") { LoginScreen(navController) }
                    composable("notes") { NoteListScreen(navController) }
                    composable("admin_panel") { AdminPanelScreen(navController) }
                    composable("add")   { NoteDetailScreen(navController, null) }
                    composable("edit/{noteId}") { back ->
                        NoteDetailScreen(navController, back.arguments?.getString("noteId"), isReadOnly = false)
                    }
                    composable("view/{noteId}") { back ->
                        NoteDetailScreen(navController, back.arguments?.getString("noteId"), isReadOnly = true)
                    }
                }
            }
        }
    }
}