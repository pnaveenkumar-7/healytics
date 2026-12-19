package com.healytics.app.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// ---------------------------------------------------------------------------
// AI Service Response Models
// ---------------------------------------------------------------------------
data class AiChatResponse(
    val reply: String,
    val injury_tag: String? = null,
    val confidence: Double? = null,
    val is_in_scope: Boolean = false
)

data class RecoveryPrediction(
    val injury_tag: String,
    val injury_label: String,
    val predicted_total_days: Int,
    val days_elapsed: Int,
    val healing_percentage: Double,
    val days_remaining: Int,
    val stage: String
)

data class SafetyCheck(
    val safety_level: String,
    val recommendation: String
)

data class VoiceAnalysisResponse(
    val detected_mood: String,
    val resilience_score: Int,
    val estimated_pain_level: Int,
    val clinical_reply: String,
    val safety_recommendation: String,
    val auto_logged_symptom: Boolean
)

interface ApiService {
    @POST("users/login")
    suspend fun login(@Body body: Map<String, String>): Map<String, Any>

    @POST("users/register")
    suspend fun register(@Body body: Map<String, Any>): Map<String, Any>

    @GET("users/profile")
    suspend fun getProfile(@Query("user_id") userId: Int = 1): UserProfile

    @GET("exercises")
    suspend fun getExercises(): List<Exercise>

    @POST("user-exercises/complete")
    suspend fun completeExercise(@Body body: Map<String, Int>): Map<String, Any>

    @GET("mood")
    suspend fun getMoodCheckIns(): List<MoodCheckIn>

    @POST("mood")
    suspend fun postMoodCheckIn(@Body body: Map<String, Any>): Map<String, Any>

    @POST("mood/chat")
    suspend fun chatWithCoach(@Body body: Map<String, Any>): Map<String, Any>

    @GET("symptoms")
    suspend fun getSymptoms(): List<SymptomLog>

    @POST("symptoms")
    suspend fun postSymptom(@Body body: Map<String, Any>): SymptomLog

    @GET("community/chat")
    suspend fun getCommunityChat(): CommunityChatResponse

    @POST("community/chat")
    suspend fun postCommunityChat(@Body body: Map<String, Any>): CommunityChatMessage

    @GET("community")
    suspend fun getCommunityPosts(@Query("category") category: String? = null): List<CommunityPost>

    @POST("community")
    suspend fun postCommunity(@Body body: Map<String, Any>): CommunityPost

    @POST("community/{id}/like")
    suspend fun likePost(@Path("id") postId: Int): Map<String, Any>

    @GET("community/videos")
    suspend fun getCommunityVideos(): List<CommunityVideo>

    @POST("community/videos")
    suspend fun postCommunityVideo(@Body body: Map<String, Any>): CommunityVideo

    // -----------------------------------------------------------------------
    // AI Service Endpoints (Healytrix 3-in-1 Scikit-Learn Pipeline)
    // -----------------------------------------------------------------------

    @POST("ai/chat")
    suspend fun aiChat(@Body body: Map<String, Any>): AiChatResponse

    @POST("ai/predict-recovery")
    suspend fun aiPredictRecovery(@Body body: Map<String, Any>): RecoveryPrediction

    @POST("ai/safety-check")
    suspend fun aiSafetyCheck(@Body body: Map<String, Any>): SafetyCheck

    @GET("ai/supported-injuries")
    suspend fun aiSupportedInjuries(): Map<String, Any>

    @POST("ai/voice-analysis")
    suspend fun aiVoiceAnalysis(@Body body: Map<String, Any>): VoiceAnalysisResponse

    // -----------------------------------------------------------------------
    // Admin & Clinical Dashboard Endpoints
    // -----------------------------------------------------------------------
    @GET("admin/stats")
    suspend fun getAdminStats(): AdminStats

    @GET("admin/users")
    suspend fun getAdminUsers(
        @Query("search") search: String = "",
        @Query("filter") filter: String = "All"
    ): Map<String, List<AdminUser>>

    @POST("admin/users/{user_id}/toggle-admin")
    suspend fun toggleAdmin(@Path("user_id") userId: Int): Map<String, Any>

    @POST("admin/users/{user_id}/progress")
    suspend fun updateUserProgress(@Path("user_id") userId: Int, @Body body: Map<String, Int>): Map<String, Any>

    @DELETE("admin/users/{user_id}")
    suspend fun deleteUser(@Path("user_id") userId: Int): Map<String, Any>

    @GET("admin/activities")
    suspend fun getAdminActivities(
        @Query("user_id") userId: Int? = null,
        @Query("limit") limit: Int = 50
    ): Map<String, List<AdminActivityItem>>

    companion object {
        private const val BASE_URL = "http://10.0.2.2:8080/"

        val instance: ApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
