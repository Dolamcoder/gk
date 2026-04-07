package com.example.gk.data.repository

import com.example.gk.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val userCollection = db.collection("users")

    suspend fun register(
        email: String,
        password: String,
        name: String
    ): Result<String> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("Không tạo được user")

            val user = User(
                id = uid,
                email = email,
                name = name,
                role = "user"
            )

            userCollection.document(uid).set(user).await()

            Result.success(uid)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("Login thất bại")

            Result.success(uid)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUser(): Result<User?> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(null)

            val doc = userCollection.document(uid).get().await()
            val user = doc.toObject(User::class.java)

            Result.success(user)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun getAllUsers(): Result<List<User>> {
        return try {
            val snapshot = userCollection.get().await()
            val users = snapshot.toObjects(User::class.java)
            Result.success(users)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun updateUserRole(userId: String, role: String): Result<Unit> {
        return try {
            userCollection.document(userId)
                .update("role", role)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }
}
