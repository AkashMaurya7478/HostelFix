package com.cse226.hostelfix.data.repository

import com.cse226.hostelfix.data.model.User
import com.cse226.hostelfix.data.model.UserRole
import com.cse226.hostelfix.domain.model.Resource
import com.cse226.hostelfix.domain.repository.AuthRepository
import com.cse226.hostelfix.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

/**
 * Concrete implementation of AuthRepository using Firebase Auth and Cloud Firestore.
 */
class AuthRepositoryImpl(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override fun login(email: String, password: String): Flow<Resource<User>> = flow {
        emit(Resource.Loading)
        try {
            val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val uid = authResult.user?.uid ?: throw IllegalStateException("User ID not found.")

            val documentSnapshot = firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .await()

            if (documentSnapshot.exists()) {
                val user = documentSnapshot.toObject(User::class.java)?.let {
                    val resolvedId = if (it.userId.isBlank()) documentSnapshot.id else it.userId
                    val resolvedEmail = if (it.email.isBlank()) it.emailId else it.email
                    it.copy(userId = resolvedId, email = resolvedEmail)
                }
                if (user != null) {
                    emit(Resource.Success(user))
                } else {
                    emit(Resource.Error("Failed to parse user profile."))
                }
            } else {
                emit(Resource.Error("User record not found in system database."))
            }
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            emit(Resource.Error("Invalid email or password."))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Authentication failed."))
        }
    }

    override fun registerStudent(
        email: String,
        password: String,
        fullName: String,
        phoneNumber: String,
        hostelName: String,
        blockNumber: String,
        roomNumber: String
    ): Flow<Resource<User>> = flow {
        emit(Resource.Loading)
        try {
            val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val uid = authResult.user?.uid ?: throw IllegalStateException("Registration failed.")

            val newUser = User(
                userId = uid,
                email = email.trim(),
                fullName = fullName.trim(),
                role = UserRole.STUDENT.name,
                phoneNumber = phoneNumber.trim(),
                hostelName = hostelName.trim(),
                blockNumber = blockNumber.trim(),
                roomNumber = roomNumber.trim(),
                createdAt = System.currentTimeMillis()
            )

            firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .set(newUser)
                .await()

            emit(Resource.Success(newUser))
        } catch (e: FirebaseAuthUserCollisionException) {
            emit(Resource.Error("An account with this email already exists."))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Registration failed."))
        }
    }

    override fun sendPasswordReset(email: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            auth.sendPasswordResetEmail(email.trim()).await()
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Failed to send reset email."))
        }
    }

    override fun logout() {
        auth.signOut()
    }

    override suspend fun getCurrentUser(): User? {
        val uid = currentUserId ?: return null
        return try {
            val snapshot = firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .await()
            snapshot.toObject(User::class.java)?.let {
                val resolvedId = if (it.userId.isBlank()) snapshot.id else it.userId
                val resolvedEmail = if (it.email.isBlank()) it.emailId else it.email
                it.copy(userId = resolvedId, email = resolvedEmail)
            }
        } catch (e: Exception) {
            null
        }
    }

    override fun getCurrentUserFlow(): Flow<User?> = callbackFlow {
        val uid = currentUserId
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = firestore.collection(Constants.COLLECTION_USERS)
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val user = snapshot?.toObject(User::class.java)?.let {
                    val resolvedId = if (it.userId.isBlank()) snapshot.id else it.userId
                    val resolvedEmail = if (it.email.isBlank()) it.emailId else it.email
                    it.copy(userId = resolvedId, email = resolvedEmail)
                }
                trySend(user)
            }

        awaitClose { listener.remove() }
    }

    override suspend fun updateFcmToken(token: String) {
        val uid = currentUserId ?: return
        try {
            firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .update("fcmToken", token)
                .await()
        } catch (_: Exception) {
            // Non-critical background sync
        }
    }
}
