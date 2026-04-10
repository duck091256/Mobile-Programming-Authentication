package com.example.notious.data.repository

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.notious.data.model.Note
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine
import kotlin.jvm.java

class NoteRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val context: Context
) : NoteRepository {

    private val collection
        get() = firestore.collection("notes")

    override fun getNotes(): Flow<List<Note>> = callbackFlow {
        val listener = collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val notes = snapshot?.documents?.mapNotNull {
                    it.toObject(Note::class.java)?.copy(id = it.id)
                } ?: emptyList()
                trySend(notes)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun addNote(
        title: String,
        description: String,
        fileUri: Uri?
    ): Result<Unit> {
        return try {
            val docRef = collection.document()
            var fileUrl: String? = null
            var fileName: String? = null

            if (fileUri != null) {
                val upload = uploadToCloudinary(fileUri, docRef.id)
                fileUrl = upload.first
                fileName = upload.second
            }

            val note = Note(
                id = docRef.id,
                title = title,
                description = description,
                fileUrl = fileUrl,
                fileName = fileName,
                ownerId = auth.currentUser!!.uid
            )
            docRef.set(note).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateNote(note: Note, newFileUri: Uri?): Result<Unit> {
        return try {
            var fileUrl = note.fileUrl
            var fileName = note.fileName

            if (newFileUri != null) {
                // Xóa file cũ trên Cloudinary nếu có
                note.fileUrl?.let { deleteFromCloudinary(it) }
                val upload = uploadToCloudinary(newFileUri, note.id)
                fileUrl = upload.first
                fileName = upload.second
            }

            collection.document(note.id).set(
                note.copy(fileUrl = fileUrl, fileName = fileName)
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteNote(noteId: String): Result<Unit> {
        return try {
            val doc = collection.document(noteId).get().await()
            val note = doc.toObject(Note::class.java)
            note?.fileUrl?.let { deleteFromCloudinary(it) }

            collection.document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Cloudinary helpers ---

    private suspend fun uploadToCloudinary(
        uri: Uri,
        noteId: String
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
        val extension = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mimeType) ?: "bin"
        val fileName = "file_${System.currentTimeMillis()}.$extension"

        val resourceType = when {
            mimeType.startsWith("image") -> "image"
            mimeType.startsWith("video") -> "video"
            else -> "raw"
        }

        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw Exception("Không thể đọc file")
        val fileBytes = inputStream.readBytes()
        inputStream.close()

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("upload_preset", "notious_unsigned")
            .addFormDataPart("folder", "notious/${auth.currentUser!!.uid}/$noteId")
            .addFormDataPart("public_id", fileName)
            .addFormDataPart(
                "file",
                fileName,
                fileBytes.toRequestBody(mimeType.toMediaType())
            )
            .build()

        val request = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/dnwwbh6pm/$resourceType/upload")
            .post(requestBody)
            .build()

        val client = OkHttpClient()
        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()
            ?: throw Exception("Không có response từ Cloudinary")

        if (!response.isSuccessful) throw Exception("Upload thất bại: $responseBody")

        val json = JSONObject(responseBody)
        val url = json.getString("secure_url")

        Pair(url, fileName)
    }

    private fun deleteFromCloudinary(fileUrl: String) {
        try {
            // Lấy public_id từ URL
            // URL dạng: https://res.cloudinary.com/cloud/image/upload/v123/notious/uid/noteId/fileName
            val publicId = fileUrl
                .substringAfter("/upload/")
                .substringAfter("/") // bỏ version vNNN
                .substringBeforeLast(".") // bỏ extension
            MediaManager.get().cloudinary.uploader().destroy(publicId, emptyMap<String, Any>())
        } catch (_: Exception) {}
    }
}