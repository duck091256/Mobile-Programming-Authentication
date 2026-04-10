package com.example.notious.data.model

data class Note(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val fileUrl: String? = null,       // Firebase Storage URL
    val fileName: String? = null,      // Tên file gốc
    val ownerId: String = "",          // UID của user → phân quyền
    val createdAt: Long = System.currentTimeMillis()
)