package com.healytics.app.data

import com.google.gson.annotations.SerializedName

// ============================================================
// SupportedInjury — Strict enum locked to 4 AI-trained conditions
// ============================================================
enum class SupportedInjury(
    val displayName: String,
    val bodyPart: String,
    val totalDays: Int,
    val tag: String
) {
    ACL_KNEE(
        displayName = "ACL Tear & Reconstruction",
        bodyPart = "Knee",
        totalDays = 84,
        tag = "acl_knee"
    ),
    ROTATOR_CUFF(
        displayName = "Rotator Cuff Strain",
        bodyPart = "Shoulder",
        totalDays = 56,
        tag = "rotator_cuff"
    ),
    LUMBAR_SPINE(
        displayName = "Lumbar Disc & Back Pain",
        bodyPart = "Back",
        totalDays = 70,
        tag = "lumbar_spine"
    ),
    ANKLE_SPRAIN(
        displayName = "Grade II Ankle Sprain",
        bodyPart = "Ankle",
        totalDays = 42,
        tag = "ankle_sprain"
    );

    /** Full label shown in dropdowns and profile cards */
    val fullLabel: String get() = "$displayName (${bodyPart})"

    companion object {
        fun fromTag(tag: String): SupportedInjury? = values().find { it.tag == tag }
        fun fromDisplayName(name: String): SupportedInjury? = values().find {
            it.displayName.equals(name, ignoreCase = true) || it.fullLabel.equals(name, ignoreCase = true)
        }
    }
}

data class ChatMessage(
    val id: String = System.currentTimeMillis().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: String = "Just now"
)

data class CommunityChatMessage(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("message_id") val messageId: Int = 0,
    @SerializedName("user_id") val userId: Int = 1,
    @SerializedName("author") val author: String = "Alex Athlete",
    @SerializedName("author_name") val authorName: String = "Alex Athlete",
    @SerializedName("author_role") val authorRole: String = "Athlete",
    @SerializedName("message") val message: String = "",
    @SerializedName("message_text") val messageText: String = "",
    @SerializedName("timestamp") val timestamp: String = "Just now",
    @SerializedName("image_url") val imageUrl: String? = null
)

data class CommunityChatResponse(
    @SerializedName("messages") val messages: List<CommunityChatMessage> = emptyList()
)

data class CommunityVideo(
    @SerializedName("id") val id: String,
    @SerializedName("author_name") val authorName: String,
    @SerializedName("title") val title: String,
    @SerializedName("joint") val joint: String,
    @SerializedName("video_url") val videoUrl: String,
    @SerializedName("description") val description: String,
    @SerializedName("likes") var likes: Int,
    @SerializedName("created_at") val createdAt: String
)

data class InjuryLibraryItem(
    val name: String,
    val bodyPart: String,
    val medication: String,
    val exercises: List<String>,
    val videoUrl: String,
    val totalDays: Int,
    val clinicalAlert: String
)

object InjuryLibrary {
    /** LOCKED to SupportedInjury enum — only 4 AI-trained conditions allowed */
    val items = listOf(
        InjuryLibraryItem(
            name = SupportedInjury.ACL_KNEE.displayName,
            bodyPart = SupportedInjury.ACL_KNEE.bodyPart,
            medication = "NSAIDs (Ibuprofen 400mg 2x/day), Cold Compression Ice 20 mins 3x/day",
            exercises = listOf("Knee Strengthening Basics", "Quad Sets & Heel Slides", "Straight Leg Raises"),
            videoUrl = "https://www.youtube.com/watch?v=pOrc3zADC7k",
            totalDays = SupportedInjury.ACL_KNEE.totalDays,
            clinicalAlert = "Avoid sharp knee flexion past 90 degrees during early healing phase."
        ),
        InjuryLibraryItem(
            name = SupportedInjury.ROTATOR_CUFF.displayName,
            bodyPart = SupportedInjury.ROTATOR_CUFF.bodyPart,
            medication = "Topical Anti-inflammatory Gel (Diclofenac), Heat Compression 15 mins",
            exercises = listOf("Shoulder Mobility & Flexibility", "Pendulum Swings", "Doorway Pec Stretch"),
            videoUrl = "https://www.youtube.com/watch?v=6u8QpNmQy_g",
            totalDays = SupportedInjury.ROTATOR_CUFF.totalDays,
            clinicalAlert = "Never force the arm overhead if sharp impinging pain occurs."
        ),
        InjuryLibraryItem(
            name = SupportedInjury.LUMBAR_SPINE.displayName,
            bodyPart = SupportedInjury.LUMBAR_SPINE.bodyPart,
            medication = "Muscle Relaxants (as prescribed), Lumbar Support Belt during standing",
            exercises = listOf("Lower Back Pain Relief", "Pelvic Tilts", "Cat-Camel Core Stretch"),
            videoUrl = "https://www.youtube.com/watch?v=DWmGArQBtFI",
            totalDays = SupportedInjury.LUMBAR_SPINE.totalDays,
            clinicalAlert = "Avoid heavy forward bending under load or rapid spinal twisting."
        ),
        InjuryLibraryItem(
            name = SupportedInjury.ANKLE_SPRAIN.displayName,
            bodyPart = SupportedInjury.ANKLE_SPRAIN.bodyPart,
            medication = "R.I.C.E Protocol, Elastic Compression Bandage, Topical Arnica",
            exercises = listOf("Ankle Rehabilitation Program", "Ankle Alphabet", "Single Leg Balance"),
            videoUrl = "https://www.youtube.com/watch?v=g-iXYapbuqk",
            totalDays = SupportedInjury.ANKLE_SPRAIN.totalDays,
            clinicalAlert = "Wear ankle support brace when attempting early weight-bearing."
        )
    )
}

data class UserInjury(
    val id: String,
    val name: String,
    val bodyPart: String,
    val medication: String,
    val exercises: List<String>,
    val videoUrl: String,
    val clinicalAlert: String,
    val startDate: String,
    val totalDays: Int,
    var currentDay: Int,
    var progressPct: Int,
    var isCured: Boolean = false
)

data class UserProfile(
    @SerializedName("id") val id: Int = 1,
    @SerializedName("name") val name: String = "Alex Athlete",
    @SerializedName("email") val email: String = "athlete@healytics.com",
    @SerializedName("user_type") val userType: String = "Athlete",
    @SerializedName("age") val age: Int = 22,
    @SerializedName("gender") val gender: String = "Male",
    @SerializedName("phone") val phone: String = "+1-555-0199",
    @SerializedName("emergency_contact") val emergencyContact: String = "Coach Smith (+1-555-0198)",
    @SerializedName("mobility_index") val mobilityIndex: Int = 85,
    @SerializedName("streak_days") val streakDays: Int = 14
)

data class Exercise(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("joint") val joint: String,
    @SerializedName("difficulty") val difficulty: String,
    @SerializedName("duration") val duration: String,
    @SerializedName("instructions") val instructions: String,
    @SerializedName("completed") var completed: Boolean = false
)

data class MoodCheckIn(
    @SerializedName("id") val id: Int?,
    @SerializedName("score") val score: Int,
    @SerializedName("note") val note: String,
    @SerializedName("ai_feedback") val aiFeedback: String?,
    @SerializedName("created_at") val createdAt: String?
)

data class SymptomLog(
    @SerializedName("id") val id: Int?,
    @SerializedName("joint") val joint: String,
    @SerializedName("pain_level") val painLevel: Int,
    @SerializedName("notes") val notes: String,
    @SerializedName("created_at") val createdAt: String?
)

data class CommunityPost(
    @SerializedName("id") val id: Int,
    @SerializedName("author") val author: String,
    @SerializedName("content") val content: String,
    @SerializedName("category") val category: String,
    @SerializedName("likes") var likes: Int,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("created_at") val createdAt: String?
)

// ============================================================
// Admin Panel Models & Clinical Audit Structures
// ============================================================
data class AdminStats(
    @SerializedName("all_users") val allUsers: Int = 14,
    @SerializedName("patient_count") val patientCount: Int = 8,
    @SerializedName("athlete_count") val athleteCount: Int = 4,
    @SerializedName("doctor_count") val doctorCount: Int = 2,
    @SerializedName("total_exercises") val totalExercises: Int = 8,
    @SerializedName("total_forum_posts") val totalForumPosts: Int = 6,
    @SerializedName("total_chat_messages") val totalChatMessages: Int = 32,
    @SerializedName("system_status") val systemStatus: String = "Healthy (AI Clinical Pipeline Online)"
)

data class AdminUser(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("userType") val userType: String,
    @SerializedName("progress") val progress: Int,
    @SerializedName("isAdmin") val isAdmin: Boolean,
    @SerializedName("injuryType") val injuryType: String
)

data class AdminModelStatus(
    val name: String,
    val purpose: String,
    val file: String,
    val status: String,
    val accuracy: String,
    val size: String
)

data class AdminActivityItem(
    @SerializedName("id") val id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("userName") val userName: String,
    @SerializedName("userEmail") val userEmail: String,
    @SerializedName("injuryType") val injuryType: String,
    @SerializedName("category") val category: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("timestamp") val timestamp: String,
    @SerializedName("severity") val severity: String = "NORMAL"
)

