package com.example.data

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

// --- Auth DTOs ---
data class ApiSignupRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "user",
    val referralCode: String? = null,
    val tenantId: String = "platform"
)

data class ApiLoginRequest(
    val email: String,
    val password: String,
    val tenantId: String = "platform"
)

data class ApiUserDto(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val tenantId: String = "platform"
)

data class ApiAuthResponse(
    val token: String? = null,
    val user: ApiUserDto? = null,
    val message: String? = null
)

// --- Wallet & Subscriptions DTOs ---
data class ApiWalletDto(
    val coins: Int,
    val flashCoins: Int,
    val xp: Int,
    val streakFreezes: Int,
    val referralCode: String
)

data class ApiWalletTransactionDto(
    val id: String,
    val type: String, // "CREDIT", "DEBIT"
    val amount: Int,
    val description: String,
    val timestamp: String
)

data class ApiWalletResponse(
    val wallet: ApiWalletDto,
    val transactions: List<ApiWalletTransactionDto>
)

data class ApiCreateOrderRequest(
    val amount: Int
)

data class ApiOrderResponse(
    val id: String,
    val amount: Int,
    val currency: String = "INR",
    val status: String = "created"
)

data class ApiPaymentVerifyRequest(
    val razorpay_order_id: String,
    val razorpay_payment_id: String,
    val razorpay_signature: String,
    val amount: Int
)

data class ApiCreateSubscriptionRequest(
    val tier: String // e.g. "GOLD"
)

data class ApiSubscriptionResponse(
    val subscriptionId: String,
    val status: String
)

// --- Quizzes & Challenges DTOs ---
data class ApiQuizProgressRequest(
    val sessionId: String,
    val currentQuestionIndex: Int,
    val timeLeft: Int,
    val answers: Map<String, String>,
    val questions: List<String> = emptyList()
)

data class ApiCompleteQuizRequest(
    val sessionId: String,
    val score: Int,
    val percentage: Double,
    val timeTaken: Int,
    val categoryStats: Map<String, Any>? = null,
    val tagStats: Map<String, Any>? = null
)

data class ApiCreateChallengeRequest(
    val quizSessionId: String,
    val title: String,
    val description: String,
    val challengedUserIds: List<String>
)

data class ApiChallengeResponse(
    val challengeCode: String,
    val status: String = "created"
)

// --- AI Mock Interviews DTOs ---
data class ApiCreateInterviewRequest(
    val topic: String,
    val description: String,
    val difficulty: String,
    val timerPerQuestion: Int,
    val questionCategories: List<String>,
    val instantFeedback: Boolean
)

// --- Question Bank DTOs ---
data class ApiBookmarkRequest(
    val questionId: String
)

// --- Referrals DTOs ---
data class ApiNudgeRequest(
    val referredUserId: String
)

data class ApiGiftShieldRequest(
    val referredUserId: String
)

// --- Community DTOs ---
data class ApiCreatePostRequest(
    val title: String,
    val content: String,
    val type: String // "Discussion", "Question", etc.
)

// --- Job Applications DTOs ---
data class ApiJobApplicationRequest(
    val title: String,
    val company: String,
    val status: String,
    val location: String,
    val url: String,
    val salaryRange: String,
    val notes: String
)

data class ApiUpdateJobApplicationRequest(
    val applicationId: String,
    val updateData: Map<String, Any>
)

// --- Profile & Settings DTOs ---
data class ApiUpdateSettingsRequest(
    val challengeTopics: List<String>? = null,
    val userApiKey: String? = null
)

// --- Standard Generic Response ---
data class ApiStandardResponse(
    val success: Boolean = true,
    val message: String? = null
)

// --- Retrofit Service Interface ---
interface JobTraqMobileApiService {

    // 1. Authentication
    @POST("api/auth/signup")
    suspend fun signup(@Body request: ApiSignupRequest): Response<ApiAuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: ApiLoginRequest): Response<ApiAuthResponse>

    @GET("api/auth/verify")
    suspend fun verifyAccount(@Query("token") token: String): Response<ApiStandardResponse>

    // 2. Wallet & Subscriptions
    @GET("api/wallet")
    suspend fun getWallet(@Header("Authorization") token: String = ""): Response<ResponseBody>

    @POST("api/payments/order")
    suspend fun createPaymentOrder(
        @Header("Authorization") token: String = "",
        @Body request: ApiCreateOrderRequest
    ): Response<ApiOrderResponse>

    @POST("api/payments/verify")
    suspend fun verifyPayment(
        @Header("Authorization") token: String = "",
        @Body request: ApiPaymentVerifyRequest
    ): Response<ApiStandardResponse>

    @POST("api/subscriptions/create")
    suspend fun createSubscription(
        @Header("Authorization") token: String = "",
        @Body request: ApiCreateSubscriptionRequest
    ): Response<ApiSubscriptionResponse>

    @POST("api/subscriptions/cancel")
    suspend fun cancelSubscription(@Header("Authorization") token: String = ""): Response<ApiStandardResponse>

    // 3. Quizzes & Challenges
    @GET("api/quizzes")
    suspend fun getQuizzes(
        @Header("Authorization") token: String = "",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseBody>

    @POST("api/quizzes/progress")
    suspend fun saveQuizProgress(
        @Header("Authorization") token: String = "",
        @Body request: ApiQuizProgressRequest
    ): Response<ApiStandardResponse>

    @POST("api/quizzes/complete")
    suspend fun completeQuiz(
        @Header("Authorization") token: String = "",
        @Body request: ApiCompleteQuizRequest
    ): Response<ApiStandardResponse>

    @POST("api/challenges/create")
    suspend fun createChallenge(
        @Header("Authorization") token: String = "",
        @Body request: ApiCreateChallengeRequest
    ): Response<ApiChallengeResponse>

    // 4. AI Mock Interviews
    @GET("api/interviews")
    suspend fun getInterviews(
        @Header("Authorization") token: String = "",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseBody>

    @POST("api/interviews/create")
    suspend fun createInterview(
        @Header("Authorization") token: String = "",
        @Body request: ApiCreateInterviewRequest
    ): Response<ApiStandardResponse>

    // 5. Question Bank
    @GET("api/questions")
    suspend fun getQuestions(
        @Header("Authorization") token: String = "",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseBody>

    @POST("api/questions/bookmark")
    suspend fun bookmarkQuestion(
        @Header("Authorization") token: String = "",
        @Body request: ApiBookmarkRequest
    ): Response<ApiStandardResponse>

    // 6. Referrals & Engagement
    @GET("api/referrals/history")
    suspend fun getReferralHistory(@Header("Authorization") token: String = ""): Response<ResponseBody>

    @POST("api/referrals/nudge")
    suspend fun nudgeReferralFriend(
        @Header("Authorization") token: String = "",
        @Body request: ApiNudgeRequest
    ): Response<ApiStandardResponse>

    @POST("api/referrals/gift")
    suspend fun giftStreakProtectShield(
        @Header("Authorization") token: String = "",
        @Body request: ApiGiftShieldRequest
    ): Response<ApiStandardResponse>

    // 7. Community Social Feed
    @GET("api/community/posts")
    suspend fun getCommunityPosts(
        @Header("Authorization") token: String = "",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseBody>

    @POST("api/community/posts")
    suspend fun createCommunityPost(
        @Header("Authorization") token: String = "",
        @Body request: ApiCreatePostRequest
    ): Response<ApiStandardResponse>

    // 8. Job Applications Tracker
    @GET("api/jobs/applications")
    suspend fun getJobApplications(
        @Header("Authorization") token: String = "",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseBody>

    @POST("api/jobs/applications")
    suspend fun addJobApplication(
        @Header("Authorization") token: String = "",
        @Body request: ApiJobApplicationRequest
    ): Response<ApiStandardResponse>

    @PUT("api/jobs/applications")
    suspend fun updateJobApplication(
        @Header("Authorization") token: String = "",
        @Body request: ApiUpdateJobApplicationRequest
    ): Response<ApiStandardResponse>

    @DELETE("api/jobs/applications")
    suspend fun deleteJobApplication(
        @Header("Authorization") token: String = "",
        @Query("applicationId") applicationId: String
    ): Response<ApiStandardResponse>

    // 9. Profile, Settings & Dashboard
    @GET("api/settings")
    suspend fun getSettings(@Header("Authorization") token: String = ""): Response<ResponseBody>

    @POST("api/settings")
    suspend fun updateSettings(
        @Header("Authorization") token: String = "",
        @Body request: ApiUpdateSettingsRequest
    ): Response<ApiStandardResponse>

    @GET("api/profile/activities")
    suspend fun getProfileActivities(
        @Header("Authorization") token: String = "",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<ResponseBody>

    @GET("api/dashboard")
    suspend fun getDashboardSummary(@Header("Authorization") token: String = ""): Response<ResponseBody>
}
