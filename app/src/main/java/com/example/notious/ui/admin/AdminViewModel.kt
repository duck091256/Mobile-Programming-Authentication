package com.example.notious.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.notious.data.model.AdminUser
import com.example.notious.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val users: StateFlow<List<AdminUser>> = authRepository.getAllUsers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updateUserRole(uid: String, newRole: String) {
        viewModelScope.launch {
            authRepository.updateUserRole(uid, newRole)
        }
    }

    fun deleteUser(uid: String) {
        viewModelScope.launch {
            authRepository.deleteUser(uid)
        }
    }
}

class AdminViewModelFactory(
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return AdminViewModel(authRepository) as T
    }
}
