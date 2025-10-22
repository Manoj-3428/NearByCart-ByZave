package com.example.nearbycart.repository

import android.content.Context
import com.example.nearbycart.data.User
import com.example.nearbycart.data.dao.UserDao
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val userDao: UserDao
) {
    private val auth: FirebaseAuth = Firebase.auth

    fun getCurrentUser(): Flow<User?> = userDao.getCurrentUser()

    suspend fun signInWithEmail(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val user = User(
                    uid = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    name = firebaseUser.displayName ?: "",
                    photoUrl = firebaseUser.photoUrl?.toString(),
                    lastLogin = System.currentTimeMillis(),
                    lastLocationLat = null,
                    lastLocationLng = null,
                    lastLocationName = null
                )
                userDao.insertUser(user)
                Result.success(user)
            } else {
                Result.failure(Exception("Sign in failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmail(email: String, password: String, name: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                firebaseUser.updateProfile(profileUpdates).await()
                
                val user = User(
                    uid = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    name = name,
                    photoUrl = firebaseUser.photoUrl?.toString(),
                    lastLogin = System.currentTimeMillis(),
                    lastLocationLat = null,
                    lastLocationLng = null,
                    lastLocationName = null
                )
                userDao.insertUser(user)
                Result.success(user)
            } else {
                Result.failure(Exception("Sign up failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(idToken: String): Result<User> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val user = User(
                    uid = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    name = firebaseUser.displayName ?: "",
                    photoUrl = firebaseUser.photoUrl?.toString(),
                    lastLogin = System.currentTimeMillis(),
                    lastLocationLat = null,
                    lastLocationLng = null,
                    lastLocationName = null
                )
                userDao.insertUser(user)
                Result.success(user)
            } else {
                Result.failure(Exception("Google sign in failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(name: String, photoUrl: String?): Result<Unit> {
        return try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                userDao.updateUserProfile(currentUser.uid, name, photoUrl)
                Result.success(Unit)
            } else {
                Result.failure(Exception("No user signed in"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserLocation(lat: Double, lng: Double, locationName: String?): Result<Unit> {
        return try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                userDao.updateUserLocation(currentUser.uid, lat, lng, locationName)
                Result.success(Unit)
            } else {
                Result.failure(Exception("No user signed in"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        auth.signOut()
        userDao.deleteUser()
    }

    fun isUserSignedIn(): Boolean = auth.currentUser != null
}
