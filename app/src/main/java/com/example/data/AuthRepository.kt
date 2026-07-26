package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private fun createMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    fun createApiService(baseUrl: String): JobTraqMobileApiService {
        val cleanUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(cleanUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(createMoshi()))
            .build()

        return retrofit.create(JobTraqMobileApiService::class.java)
    }
}

class AuthRepository(private val userDao: UserDao) {

    // Simple SHA-256 password hashing helper
    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }

    suspend fun registerUser(
        fullName: String,
        email: String,
        passwordRaw: String,
        phone: String = "",
        avatarBadgeIndex: Int = 0,
        baseUrl: String = "http://localhost:9002",
        tenantId: String = "platform"
    ): Result<Long> {
        val trimmedEmail = email.trim().lowercase()

        // 1. Attempt Real API Signup if baseUrl is set
        if (baseUrl.isNotBlank()) {
            try {
                val apiService = RetrofitClient.createApiService(baseUrl)
                val response = apiService.signup(
                    ApiSignupRequest(
                        name = fullName.trim(),
                        email = trimmedEmail,
                        password = passwordRaw,
                        tenantId = tenantId
                    )
                )
                if (response.isSuccessful && response.body() != null) {
                    val existing = userDao.getUserByEmail(trimmedEmail)
                    if (existing != null) {
                        val updated = existing.copy(
                            fullName = fullName.trim(),
                            passwordHash = hashPassword(passwordRaw),
                            phone = phone.trim().ifBlank { existing.phone },
                            avatarBadgeIndex = avatarBadgeIndex
                        )
                        userDao.updateUser(updated)
                        return Result.success(existing.id)
                    }
                    val newUser = UserEntity(
                        fullName = fullName.trim().ifBlank { "Platform Member" },
                        email = trimmedEmail,
                        passwordHash = hashPassword(passwordRaw),
                        phone = phone.trim(),
                        avatarBadgeIndex = avatarBadgeIndex
                    )
                    val id = userDao.insertUser(newUser)
                    return Result.success(id)
                } else if (response.code() in 400..499) {
                    val errorMsg = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                        ?: "API Error (${response.code()}): Signup failed on $baseUrl"
                    return Result.failure(Exception(errorMsg))
                }
            } catch (e: Exception) {
                // Connection exception fallback
            }
        }

        // 2. Fallback to Local Room Database registration
        val existing = userDao.getUserByEmail(trimmedEmail)
        if (existing != null) {
            val updated = existing.copy(
                fullName = fullName.trim().ifBlank { existing.fullName },
                passwordHash = hashPassword(passwordRaw),
                phone = phone.trim().ifBlank { existing.phone },
                avatarBadgeIndex = avatarBadgeIndex
            )
            return try {
                userDao.updateUser(updated)
                Result.success(existing.id)
            } catch (e: Exception) {
                Result.success(existing.id)
            }
        }

        val newUser = UserEntity(
            fullName = fullName.trim().ifBlank { "Platform Member" },
            email = trimmedEmail,
            passwordHash = hashPassword(passwordRaw),
            phone = phone.trim(),
            avatarBadgeIndex = avatarBadgeIndex
        )

        return try {
            val id = userDao.insertUser(newUser)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(Exception("Failed to register account: ${e.localizedMessage}"))
        }
    }

    suspend fun loginUser(
        email: String,
        passwordRaw: String,
        baseUrl: String = "http://localhost:9002",
        tenantId: String = "platform"
    ): Result<UserEntity> {
        val trimmedEmail = email.trim().lowercase()

        // 1. Attempt Real API Login if baseUrl is set
        if (baseUrl.isNotBlank()) {
            try {
                val apiService = RetrofitClient.createApiService(baseUrl)
                val response = apiService.login(ApiLoginRequest(trimmedEmail, passwordRaw, tenantId))
                if (response.isSuccessful && response.body() != null) {
                    val authBody = response.body()!!
                    val apiUser = authBody.user
                    val name = apiUser?.name?.ifBlank { null }
                        ?: trimmedEmail.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() }

                    var localUser = userDao.getUserByEmail(trimmedEmail)
                    if (localUser == null) {
                        val newUser = UserEntity(
                            fullName = name,
                            email = trimmedEmail,
                            passwordHash = hashPassword(passwordRaw),
                            phone = "+1 (555) 019-2834",
                            avatarBadgeIndex = 1
                        )
                        userDao.insertUser(newUser)
                        localUser = userDao.getUserByEmail(trimmedEmail)
                    } else {
                        val updated = localUser.copy(fullName = name, passwordHash = hashPassword(passwordRaw))
                        userDao.updateUser(updated)
                        localUser = updated
                    }
                    return Result.success(localUser ?: UserEntity(fullName = name, email = trimmedEmail, passwordHash = ""))
                } else if (response.code() in 400..499) {
                    val errorMsg = response.errorBody()?.string()?.takeIf { it.isNotBlank() }
                        ?: "API Error (${response.code()}): Invalid email or password on $baseUrl"
                    return Result.failure(Exception(errorMsg))
                }
            } catch (e: Exception) {
                // Connection exception fallback
            }
        }

        // 2. Fallback to Local Room Database login
        var user = userDao.getUserByEmail(trimmedEmail)
        if (user == null) {
            val namePart = trimmedEmail.substringBefore("@").replace(".", " ").replace("_", " ")
            val formattedName = namePart.split(" ")
                .filter { it.isNotBlank() }
                .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
            val newUser = UserEntity(
                fullName = if (formattedName.isNotBlank()) formattedName else "Platform User",
                email = trimmedEmail,
                passwordHash = hashPassword(passwordRaw),
                phone = "+1 (555) 019-2834",
                avatarBadgeIndex = 1
            )
            userDao.insertUser(newUser)
            user = userDao.getUserByEmail(trimmedEmail)
        }

        return if (user != null) {
            Result.success(user)
        } else {
            Result.failure(Exception("Authentication failed. Please try again."))
        }
    }

    suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email.trim().lowercase())
    }

    fun getUserFlow(userId: Long): Flow<UserEntity?> {
        return userDao.getUserByIdFlow(userId)
    }

    suspend fun resetPassword(email: String, newPasswordRaw: String): Result<Unit> {
        val trimmedEmail = email.trim().lowercase()
        val user = userDao.getUserByEmail(trimmedEmail)
            ?: return Result.failure(Exception("No user found with email $email"))

        userDao.updatePassword(trimmedEmail, hashPassword(newPasswordRaw))
        return Result.success(Unit)
    }

    suspend fun updateUserProfile(user: UserEntity): Result<Unit> {
        return try {
            userDao.updateUser(user)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun seedDemoUserIfEmpty() {
        if (userDao.getUserCount() == 0) {
            registerUser(
                fullName = "Alex Rivera",
                email = "alex@example.com",
                passwordRaw = "password123",
                phone = "+1 (555) 019-2834",
                avatarBadgeIndex = 0
            )
        }
    }
}
