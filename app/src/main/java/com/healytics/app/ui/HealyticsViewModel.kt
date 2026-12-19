package com.healytics.app.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healytics.app.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class HealyticsViewModel : ViewModel() {
    private val api = ApiService.instance

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    // Multi-Injury State Management
    private val _userInjuries = MutableStateFlow<List<UserInjury>>(
        listOf(
            UserInjury(
                id = "1",
                name = "ACL Tear & Meniscus",
                bodyPart = "Knee",
                medication = "NSAIDs (Ibuprofen 400mg 2x/day), Cold Compression Ice 20 mins 3x/day",
                exercises = listOf("Knee Strengthening Basics", "Quad Sets & Heel Slides", "Straight Leg Raises"),
                videoUrl = "https://www.youtube.com/watch?v=pOrc3zADC7k",
                clinicalAlert = "Avoid sharp knee flexion past 90 degrees during early healing phase.",
                startDate = "Today",
                totalDays = 84,
                currentDay = 14,
                progressPct = 40,
                isCured = false
            )
        )
    )
    val userInjuries: StateFlow<List<UserInjury>> = _userInjuries.asStateFlow()

    private val _selectedInjuryId = MutableStateFlow<String?>("1")
    val selectedInjuryId: StateFlow<String?> = _selectedInjuryId.asStateFlow()

    // AI Coach Chat Feed State
    private val _isCoachTyping = MutableStateFlow(false)
    val isCoachTyping: StateFlow<Boolean> = _isCoachTyping.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "m1",
                isUser = false,
                text = "💙 Welcome Alex! I'm your HEALYTRIX AI Recovery Coach. Ask me about icing protocols, swelling, knee clicking, range of motion, or return to sport!",
                timestamp = "Just now"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val defaultExercises = listOf(
        Exercise(1, "Knee Strengthening & Quad Sets", "Knee", "Easy", "12 mins", "Sit upright with legs extended. Tighten thigh quad muscle and press knee downward into mat for 5s reps.", false),
        Exercise(2, "Straight Leg Raises", "Knee", "Easy", "10 mins", "Lie on back. Lock knee straight and lift leg 12 inches off floor. Hold 3s, slowly lower.", false),
        Exercise(3, "Shoulder Pendulum Swings", "Shoulder", "Easy", "15 mins", "Lean forward on table. Dangle injured arm and gently sway in small relaxed circles.", false),
        Exercise(4, "Doorway Pec & Rotator Stretch", "Shoulder", "Medium", "12 mins", "Place forearm on doorframe and step forward gently to stretch chest and anterior rotator cuff.", false),
        Exercise(5, "Pelvic Tilts & Core Stabilization", "Back", "Easy", "15 mins", "Lie flat on back. Flatten lower spine against floor by engaging abdominal muscles.", false),
        Exercise(6, "Cat-Camel Rhythmic Spine Stretch", "Back", "Easy", "10 mins", "On hands and knees, slowly alternate between arching and rounding spine with smooth breathing.", false),
        Exercise(7, "Ankle Alphabet & Proprioception", "Ankle", "Medium", "14 mins", "Trace capital letters A-Z in the air with big toe to restore active range of motion.", false),
        Exercise(8, "Standing Hamstring Curls & Bridges", "Hips", "Medium", "16 mins", "Perform slow controlled hamstring curls standing, followed by double-leg glute bridges.", false)
    )

    private val _exercises = MutableStateFlow<List<Exercise>>(defaultExercises)
    val exercises: StateFlow<List<Exercise>> = _exercises.asStateFlow()

    private val _communityVideos = MutableStateFlow<List<CommunityVideo>>(
        listOf(
            CommunityVideo(
                id = "v1",
                authorName = "Alex Athlete",
                title = "Day 14 ACL Quad Set & Heel Slide Form Check",
                joint = "Knee",
                videoUrl = "https://www.youtube.com/watch?v=pOrc3zADC7k",
                description = "Focused on full terminal knee extension without compensatory quad tightening.",
                likes = 12,
                createdAt = "Today"
            ),
            CommunityVideo(
                id = "v2",
                authorName = "Jordan Physio",
                title = "Rotator Cuff Pendulum Swing - Gentle Stretch",
                joint = "Shoulder",
                videoUrl = "https://www.youtube.com/watch?v=6u8QpNmQy_g",
                description = "Demonstrating passive momentum pendulum swings for early shoulder mobility.",
                likes = 24,
                createdAt = "Yesterday"
            )
        )
    )
    val communityVideos: StateFlow<List<CommunityVideo>> = _communityVideos.asStateFlow()

    private val _moods = MutableStateFlow<List<MoodCheckIn>>(emptyList())
    val moods: StateFlow<List<MoodCheckIn>> = _moods.asStateFlow()

    private val _symptoms = MutableStateFlow<List<SymptomLog>>(emptyList())
    val symptoms: StateFlow<List<SymptomLog>> = _symptoms.asStateFlow()

    private val defaultPosts = listOf(
        CommunityPost(
            id = 1,
            author = "Alex Athlete",
            content = "Day 21 ACL Extension Milestones: Finally hitting 0 degrees extension passively with towel rolls under the ankle. Swelling is down 60% compared to week 1!",
            category = "Knee & ACL",
            likes = 18,
            imageUrl = "https://images.unsplash.com/photo-1574680096145-d05b474e2155?auto=format&fit=crop&w=800&q=80",
            createdAt = "Nov 22, 2026"
        ),
        CommunityPost(
            id = 2,
            author = "Elena Physio",
            content = "Shoulder Impingement: 3 Mistakes Athletes Make in Early Rehab. Avoid forcing active abduction past 90 degrees during the acute phase. Focus on pendulum swings and scapular retractions.",
            category = "Shoulder",
            likes = 24,
            imageUrl = "https://images.unsplash.com/photo-1518611012118-696072aa579a?auto=format&fit=crop&w=800&q=80",
            createdAt = "Nov 21, 2026"
        ),
        CommunityPost(
            id = 3,
            author = "Marcus Spine",
            content = "Lumbar Herniated Disc: Gentle flexion-extension within pain-free boundaries hydrates the spinal facet joints without compressive shearing forces.",
            category = "Back & Spine",
            likes = 15,
            imageUrl = "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?auto=format&fit=crop&w=800&q=80",
            createdAt = "Nov 20, 2026"
        )
    )

    private val defaultCommunityChat = listOf(
        CommunityChatMessage(
            id = 1,
            messageId = 1,
            userId = 2,
            author = "Dr. Jordan PT",
            authorName = "Dr. Jordan PT",
            authorRole = "Physiotherapist",
            message = "Welcome to the recovery circle! Remember: 0° knee extension is priority #1 for all ACL patients this week.",
            messageText = "Welcome to the recovery circle! Remember: 0° knee extension is priority #1 for all ACL patients this week.",
            timestamp = "09:30 AM"
        ),
        CommunityChatMessage(
            id = 2,
            messageId = 2,
            userId = 1,
            author = "Alex Athlete",
            authorName = "Alex Athlete",
            authorRole = "Athlete",
            message = "Hit 115° knee flexion today with zero acute pain during heel slides! Progress feels real.",
            messageText = "Hit 115° knee flexion today with zero acute pain during heel slides! Progress feels real.",
            timestamp = "10:15 AM",
            imageUrl = "https://images.unsplash.com/photo-1574680096145-d05b474e2155?auto=format&fit=crop&w=800&q=80"
        ),
        CommunityChatMessage(
            id = 3,
            messageId = 3,
            userId = 3,
            author = "Sarah Runner",
            authorName = "Sarah Runner",
            authorRole = "Athlete",
            message = "Has anyone used cold compression sleeves for post-workout swelling? How long per session?",
            messageText = "Has anyone used cold compression sleeves for post-workout swelling? How long per session?",
            timestamp = "11:05 AM"
        ),
        CommunityChatMessage(
            id = 4,
            messageId = 4,
            userId = 2,
            author = "Dr. Jordan PT",
            authorName = "Dr. Jordan PT",
            authorRole = "Physiotherapist",
            message = "@Sarah 15-20 minutes max with limb elevation! Never exceed 20 mins to prevent reactive vasodilation.",
            messageText = "@Sarah 15-20 minutes max with limb elevation! Never exceed 20 mins to prevent reactive vasodilation.",
            timestamp = "11:12 AM"
        )
    )

    private val _communityChatMessages = MutableStateFlow<List<CommunityChatMessage>>(defaultCommunityChat)
    val communityChatMessages: StateFlow<List<CommunityChatMessage>> = _communityChatMessages.asStateFlow()

    private val _posts = MutableStateFlow<List<CommunityPost>>(defaultPosts)
    val posts: StateFlow<List<CommunityPost>> = _posts.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // ============================================================
    // Clinical Admin & Doctor Portal State
    // ============================================================
    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminStats = MutableStateFlow(AdminStats())
    val adminStats: StateFlow<AdminStats> = _adminStats.asStateFlow()

    private val defaultAdminUsers = listOf(
        AdminUser("1", "Alex Athlete", "athlete@healytics.com", "Athlete", 40, false, "ACL Tear & Reconstruction"),
        AdminUser("2", "Dr. Jordan PT", "jordan@healytics.com", "Doctor", 100, true, "Clinical Supervisor"),
        AdminUser("3", "Sarah Runner", "sarah@runner.com", "Athlete", 65, false, "Rotator Cuff Strain"),
        AdminUser("4", "Marcus Lift", "marcus@gym.com", "Patient", 25, false, "Lumbar Disc & Back Pain"),
        AdminUser("5", "Elena Sprint", "elena@track.com", "Patient", 80, false, "Grade II Ankle Sprain")
    )
    private val _adminUsers = MutableStateFlow<List<AdminUser>>(defaultAdminUsers)
    val adminUsers: StateFlow<List<AdminUser>> = _adminUsers.asStateFlow()

    private val _adminModelStatuses = MutableStateFlow<List<AdminModelStatus>>(
        listOf(
            AdminModelStatus("NLP Injury Matcher", "Scopes symptom queries to 4 certified injuries", "trained_injury_nlp.joblib", "ONLINE", "98.2%", "84 KB"),
            AdminModelStatus("Recovery Regressor", "Predicts recovery days with patient features", "trained_recovery_regressor.joblib", "ONLINE", "R² = 0.94", "5.7 MB"),
            AdminModelStatus("Safety Classifier", "Daily exercise safety engine (Rest / Gentle / Active)", "trained_safety_classifier.joblib", "ONLINE", "100%", "1.3 MB"),
            AdminModelStatus("Clinical Outcomes Model", "Trained on 3,419 real hospital records", "trained_clinical_health_model.joblib", "LOADED", "94.6%", "6.8 MB")
        )
    )
    val adminModelStatuses: StateFlow<List<AdminModelStatus>> = _adminModelStatuses.asStateFlow()

    private val defaultAdminActivities = listOf(
        AdminActivityItem(
            id = "act_1",
            userId = "1",
            userName = "Alex Athlete",
            userEmail = "athlete@healytics.com",
            injuryType = "ACL Tear & Reconstruction",
            category = "SYMPTOM",
            title = "Reported Knee Joint Pain (Level 4/10)",
            description = "Swelling reduced compared to baseline. Completed 20 min cryotherapy.",
            timestamp = "Today at 02:45 PM",
            severity = "MODERATE"
        ),
        AdminActivityItem(
            id = "act_2",
            userId = "1",
            userName = "Alex Athlete",
            userEmail = "athlete@healytics.com",
            injuryType = "ACL Tear & Reconstruction",
            category = "EXERCISE",
            title = "Completed Session: Quad Sets & Straight Leg Raises",
            description = "3 sets x 12 reps completed without terminal extension pain.",
            timestamp = "Today at 11:20 AM",
            severity = "NORMAL"
        ),
        AdminActivityItem(
            id = "act_3",
            userId = "3",
            userName = "Sarah Runner",
            userEmail = "sarah@runner.com",
            injuryType = "Rotator Cuff Strain",
            category = "AI_CHAT",
            title = "AI Coach Consultation: Scapular Retractions",
            description = "Inquired about shoulder clicking during overhead reach. AI advised gentle mobility.",
            timestamp = "Yesterday at 05:15 PM",
            severity = "NORMAL"
        ),
        AdminActivityItem(
            id = "act_4",
            userId = "4",
            userName = "Marcus Lift",
            userEmail = "marcus@gym.com",
            injuryType = "Lumbar Disc & Back Pain",
            category = "SYMPTOM",
            title = "Logged Acute Lumbar Flare-Up (Level 7/10)",
            description = "Stiffness radiating after deadlifts. Recommended 48h rest and spinal decompression.",
            timestamp = "Nov 28, 2026",
            severity = "HIGH"
        ),
        AdminActivityItem(
            id = "act_5",
            userId = "5",
            userName = "Elena Sprint",
            userEmail = "elena@track.com",
            injuryType = "Grade II Ankle Sprain",
            category = "EXERCISE",
            title = "Completed: Single-Leg Balance & Alphabet Tracing",
            description = "Proprioception improving; full weight-bearing achieved with minimal discomfort.",
            timestamp = "Nov 27, 2026",
            severity = "NORMAL"
        ),
        AdminActivityItem(
            id = "act_6",
            userId = "1",
            userName = "Alex Athlete",
            userEmail = "athlete@healytics.com",
            injuryType = "ACL Tear & Reconstruction",
            category = "COMMUNITY",
            title = "Shared Pose Check Video: Terminal Knee Extension",
            description = "Submitted 12-second form check video for clinical peer review.",
            timestamp = "Nov 26, 2026",
            severity = "NORMAL"
        )
    )
    private val _adminActivities = MutableStateFlow<List<AdminActivityItem>>(defaultAdminActivities)
    val adminActivities: StateFlow<List<AdminActivityItem>> = _adminActivities.asStateFlow()

    init {
        loadAllData()
    }

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun sendChatMessageToCoach(userText: String) {
        if (userText.isBlank()) return
        val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = userText,
            timestamp = timeNow
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isCoachTyping.value = true

        viewModelScope.launch {
            try {
                // 1. Try the Scikit-Learn AI endpoint first
                val aiResponse = api.aiChat(mapOf("message" to userText, "user_id" to _userProfile.value.id))
                val replyText = aiResponse.reply
                val aiMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = replyText,
                    timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                )
                _chatMessages.value = _chatMessages.value + aiMsg
            } catch (e1: Exception) {
                try {
                    // 2. Fallback: legacy mood/chat endpoint
                    val response = api.chatWithCoach(mapOf("message" to userText, "user_id" to _userProfile.value.id))
                    val replyText = response["reply"] as? String ?: generateClinicalFallback(userText)
                    val aiMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = replyText,
                        timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                    )
                    _chatMessages.value = _chatMessages.value + aiMsg
                } catch (e: Exception) {
                    // 3. Full offline fallback — local clinical keyword engine
                    delay(400)
                    val replyText = generateClinicalFallback(userText)
                    val aiMsg = ChatMessage(
                        id = UUID.randomUUID().toString(),
                        isUser = false,
                        text = replyText,
                        timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                    )
                    _chatMessages.value = _chatMessages.value + aiMsg
                }
            } finally {
                _isCoachTyping.value = false
            }
        }
    }

    fun processVoiceNoteAnalysis(transcript: String, onResult: (String, Int, Int) -> Unit = { _, _, _ -> }) {
        if (transcript.isBlank()) return
        val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = "🎙️ Voice Note: \"$transcript\"",
            timestamp = timeNow
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isCoachTyping.value = true

        viewModelScope.launch {
            try {
                // Call AI voice-analysis endpoint
                val analysis = api.aiVoiceAnalysis(mapOf("transcript" to transcript, "user_id" to _userProfile.value.id))
                val aiMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = analysis.clinical_reply,
                    timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                )
                _chatMessages.value = _chatMessages.value + aiMsg

                // Auto-log into Symptom Tracker with estimated pain level
                val activeJoint = _userInjuries.value.find { it.id == _selectedInjuryId.value }?.bodyPart ?: "Knee"
                val newSymptom = SymptomLog(
                    id = (System.currentTimeMillis() % 100000).toInt(),
                    joint = activeJoint,
                    painLevel = analysis.estimated_pain_level,
                    notes = "Voice AI check-in [Mood: ${analysis.detected_mood}, Pain: ${analysis.estimated_pain_level}/10]: \"$transcript\"",
                    createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                )
                _symptoms.value = listOf(newSymptom) + _symptoms.value

                onResult(analysis.detected_mood, analysis.estimated_pain_level, analysis.resilience_score)
            } catch (e: Exception) {
                // Local offline voice tone fallback
                delay(400)
                val lower = transcript.lowercase(Locale.getDefault())
                val estimatedPain = when {
                    listOf("severe", "unbearable", "killing", "screaming", "can't walk", "throbbing").any { it in lower } -> 8
                    listOf("sharp", "intense", "hurts a lot", "bad pain").any { it in lower } -> 6
                    listOf("stiff", "sore", "aching", "pinching", "tight").any { it in lower } -> 4
                    listOf("mild", "little bit", "fine", "better").any { it in lower } -> 2
                    else -> 3
                }
                val detectedMood = when {
                    listOf("great", "strong", "ready", "happy", "motivated").any { it in lower } -> "Motivated"
                    listOf("tired", "exhausted", "drained", "sleepy", "burnout").any { it in lower } -> "Fatigued"
                    listOf("frustrated", "annoyed", "down").any { it in lower } -> "Frustrated"
                    else -> "Committed"
                }

                val fallbackReply = "🎙️ **Voice AI Logged (Mood: $detectedMood, Pain: $estimatedPain/10)**:\n" +
                    generateClinicalFallback(transcript) +
                    "\n\n*✓ Automatically logged in your Symptoms & Progress tracker!*"

                val aiMsg = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = fallbackReply,
                    timestamp = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                )
                _chatMessages.value = _chatMessages.value + aiMsg

                val activeJoint = _userInjuries.value.find { it.id == _selectedInjuryId.value }?.bodyPart ?: "Knee"
                val newSymptom = SymptomLog(
                    id = (System.currentTimeMillis() % 100000).toInt(),
                    joint = activeJoint,
                    painLevel = estimatedPain,
                    notes = "Voice AI [Mood: $detectedMood, Pain: $estimatedPain/10]: \"$transcript\"",
                    createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                )
                _symptoms.value = listOf(newSymptom) + _symptoms.value

                onResult(detectedMood, estimatedPain, if (detectedMood == "Motivated") 5 else 3)
            } finally {
                _isCoachTyping.value = false
            }
        }
    }

    private fun generateClinicalFallback(userText: String): String {
        val lower = userText.lowercase()
        return when {
            listOf("ice", "heat", "cold", "warm", "cryo").any { it in lower } ->
                "❄️ vs 🔥 **Ice vs Heat Protocol**:\n• **ICE (15–20 min)**: Use for acute pain, active inflammation, or post-workout swelling.\n• **HEAT (15–20 min)**: Use before mobility drills or for chronic muscle tightness to increase tissue pliability.\n• *Rule*: Never apply heat if the joint is warm, red, or actively swollen."

            listOf("swell", "swollen", "effusion", "puffy", "fluid").any { it in lower } ->
                "🧊 **Joint Effusion & Swelling Management**:\n1. Elevate the limb 30° above heart level.\n2. Perform 20 gentle ankle pumps or quad sets to activate the lymphatic pump.\n3. Apply cold compression for 15-20 minutes.\n4. *Alert*: If accompanied by calf tenderness or fever, contact your doctor immediately."

            listOf("click", "pop", "crack", "sound", "crepitus").any { it in lower } ->
                "👂 **Knee Clicking & Crepitus**:\n• **Painless clicking** is common and harmless—usually synovial fluid bubbles shifting or patellar tracking as quad balance recovers.\n• **Warning signs**: If clicking causes sharp pain, joint catching/locking, or giving way, pause drills and notify your PT."

            listOf("acl", "meniscus", "extension", "flexion", "bend", "straighten").any { it in lower } ->
                "🦵 **Knee & ACL Priorities**:\n• **0° Full Extension** is critical in early phases for normal walking gait. Use passive towel heel props.\n• **Quad Reactivation**: Complete 3 sets of 10-12 Quad Sets and Straight Leg Raises daily.\n• **Flexion**: Target 90° by Week 2, 110-120° by Week 6. Never force flexion past sharp pinching."

            listOf("run", "running", "jog", "sprint", "sport", "jump").any { it in lower } ->
                "🏃 **Return to Running Criteria**:\n1. Full symmetrical extension & flexion.\n2. Zero joint effusion for 72+ hours.\n3. Limb Symmetry Index (LSI) > 80% on single-leg press.\n4. 30s single-leg eyes-closed balance without hip drop.\n5. Start with 2 min walk / 1 min jog intervals on flat grass/treadmill."

            listOf("pain", "hurt", "ache", "sore", "sharp").any { it in lower } ->
                "💙 **Pain Monitoring (The 2-Hour Rule)**:\n• Mild soreness (0–3/10) that subsides within 2 hours is normal tissue remodeling.\n• If pain spikes >4/10 or lasts into the next morning, reduce drill intensity by 30% and apply cold compression for 15 minutes."

            listOf("shoulder", "rotator", "cuff", "impingement").any { it in lower } ->
                "💪 **Shoulder & Rotator Cuff Guidelines**:\n• Avoid overhead reaching past 90° during early healing.\n• Focus on gentle Pendulum Swings and scapular retraction pinches.\n• Slowly introduce light resistance band external rotations with elbow pinned to your side."

            listOf("back", "spine", "disc", "lumbar").any { it in lower } ->
                "🧘 **Spine & Lower Back Relief**:\n• Maintain a neutral spine; avoid heavy forward bending or rapid rotation.\n• Perform Pelvic Tilts, Cat-Camel rhythmic spinal stretches, and bird-dogs.\n• Engage your transverse abdominal core before standing or lifting."

            listOf("ankle", "sprain", "achilles").any { it in lower } ->
                "🦶 **Ankle Rehabilitation**:\n• Trace capital letters A-Z in the air with your big toe twice daily.\n• Practice 30s single-leg balancing near a wall to retrain ankle proprioception.\n• Progress to slow eccentric calf heel-drops on a step once pain-free."

            listOf("medication", "medicine", "pill", "ibuprofen", "nsaid").any { it in lower } ->
                "💊 **Medication Support**:\n• Take prescribed anti-inflammatories (NSAIDs) strictly with meals to protect gastric lining.\n• Medication facilitates pain-free mobility drills, but do not push past mechanical joint limits."

            listOf("tired", "exhaust", "sleep", "fatigue").any { it in lower } ->
                "🌙 **Neuro-Muscular Recovery & Sleep**:\n• Collagen synthesis and tissue repair peak during deep Stage 3/4 sleep.\n• If depleted, substitute intense drills with gentle breathing, hydration, and 8 hours of restorative sleep."

            listOf("great", "good", "happy", "better", "awesome").any { it in lower } ->
                "🌟 **Outstanding Resilience!** Positive mindset accelerates neuroplastic motor learning and reduces cortisol. Channel this into your prescribed sets with strict biomechanics!"

            listOf("rep", "set", "how many", "how long", "routine").any { it in lower } ->
                "⏱️ **Recommended Daily Structure**:\n• Mobility drills: 2–3x daily for 10–15 mins each.\n• Strength sets: 3 sets of 10–12 controlled reps with 3s slow lowering.\n• Quality of biomechanical alignment is always superior to high repetition volume."

            listOf("brace", "crutch", "crutches", "walk", "limp").any { it in lower } ->
                "🩼 **Crutch & Brace Weaning Milestones**:\n1. Zero extension lag during a straight leg raise.\n2. Normal symmetrical heel-to-toe walking gait without an antalgic limp.\n3. Surgeon/PT clearance (typically 2-4 weeks post-op).\n• *Tip*: Transition from two crutches → one crutch (held on opposite side of injured leg) → zero crutches."

            listOf("diet", "food", "protein", "nutrition", "supplement", "collagen").any { it in lower } ->
                "🥩 **Clinical Nutrition & Collagen Protocol**:\n• **Protein**: Target 1.6–2.2g per kg of bodyweight daily to prevent muscle atrophy.\n• **Collagen Synthesis**: 15g hydrolyzed collagen or gelatin + 50mg Vitamin C taken 45 minutes prior to rehab loading enhances tendon/ligament collagen crosslinking.\n• **Hydration**: At least 3 liters of water daily to maintain synovial fluid viscosity."

            listOf("scar", "massage", "incision", "scab").any { it in lower } ->
                "🩹 **Incision & Scar Tissue Mobilization**:\n• Wait until scabs naturally fall off and incisions are 100% closed (usually Week 3).\n• Use fingertips to gently mobilize skin around and across the scar in circular and perpendicular motions for 5 minutes daily.\n• Mobilize patella superiorly, inferiorly, and side-to-side to prevent adhesions."

            listOf("tendon", "tendonitis", "tendinopathy", "jumper").any { it in lower } ->
                "⚡ **Tendinopathy Loading Guidelines**:\n• Avoid complete rest—tendons require mechanical tension to remodel.\n• Start with **Isometrics**: Spanish Squat or leg extension holds at 60° (5 sets of 45 seconds at 70% max effort) for immediate analgesic pain relief.\n• Progress to slow heavy eccentrics (3 seconds down, 1 second up)."

            listOf("hamstring", "graft", "curl").any { it in lower } ->
                "🦵 **Hamstring Graft Considerations**:\n• If your ACL reconstruction used a hamstring autograft, avoid aggressive resisted knee flexion curls for the first 6 weeks to let donor site heal.\n• Progress with gentle isometric heel digs, glute bridges, and gradually eccentric Romanian Deadlifts (RDLs)."

            listOf("stiff", "tight", "stretch", "range", "rom").any { it in lower } ->
                "📐 **Restoring Range of Motion (ROM)**:\n• **Extension**: Perform prone hangs (feet off bed edge) for 5-10 minutes twice daily. Gravity provides low-load long-duration stretching.\n• **Flexion**: Use gentle seated heel slides with a towel looped around your foot. Hold end-range for 5 seconds; never bounce."

            else ->
                "💪 **Clinical Guidance**: Focus on disciplined form and honoring pain thresholds. The primary rule of progressive overload in rehab is: protect the healing tissue, maintain 0° extension, control swelling with elevation and cold therapy, and gradually rebuild neuromuscular activation. Feel free to ask about ice vs heat, knee clicking, swelling, running return, or tap 🎙️ to talk!"
        }
    }

    fun clearCoachChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = "💙 Welcome! I'm your HEALYTRIX AI Recovery Coach. Ask me any sports medicine or rehab question, tap a quick prompt, or press 🎙️ to speak!",
                timestamp = "Just now"
            )
        )
    }

    fun loadAllData() {
        viewModelScope.launch {
            try {
                _userProfile.value = api.getProfile()
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Profile sync: ${e.message}")
            }
            try {
                val apiEx = api.getExercises()
                if (apiEx.isNotEmpty()) {
                    _exercises.value = apiEx
                }
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Exercises sync: ${e.message}")
            }
            try {
                val apiMoods = api.getMoodCheckIns()
                if (apiMoods.isNotEmpty()) _moods.value = apiMoods
            } catch (e: Exception) {}
            try {
                val apiSymptoms = api.getSymptoms()
                if (apiSymptoms.isNotEmpty()) _symptoms.value = apiSymptoms
            } catch (e: Exception) {}
            try {
                val apiPosts = api.getCommunityPosts()
                if (apiPosts.isNotEmpty()) _posts.value = apiPosts
            } catch (e: Exception) {}
            try {
                val chatRes = api.getCommunityChat()
                if (chatRes.messages.isNotEmpty()) {
                    _communityChatMessages.value = chatRes.messages
                }
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Community chat sync: ${e.message}")
            }
            try {
                val apiVids = api.getCommunityVideos()
                if (apiVids.isNotEmpty()) _communityVideos.value = apiVids
            } catch (e: Exception) {}
        }
    }

    fun sendCommunityChatMessage(text: String, imageUrl: String? = null) {
        if (text.isBlank() && imageUrl.isNullOrBlank()) return
        val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val localMsg = CommunityChatMessage(
            id = (System.currentTimeMillis() % 100000).toInt(),
            messageId = (System.currentTimeMillis() % 100000).toInt(),
            userId = _userProfile.value.id,
            author = _userProfile.value.name,
            authorName = _userProfile.value.name,
            authorRole = _userProfile.value.userType,
            message = text,
            messageText = text,
            timestamp = timeNow,
            imageUrl = imageUrl
        )
        _communityChatMessages.value = _communityChatMessages.value + localMsg

        viewModelScope.launch {
            try {
                val payload = mutableMapOf<String, Any>(
                    "user_id" to _userProfile.value.id,
                    "author_name" to _userProfile.value.name,
                    "author_role" to _userProfile.value.userType,
                    "message_text" to text
                )
                if (!imageUrl.isNullOrBlank()) {
                    payload["image_url"] = imageUrl
                }
                api.postCommunityChat(payload)
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Error posting chat message to server", e)
            }
        }
    }

    fun selectInjury(id: String?) {
        _selectedInjuryId.value = id
    }

    fun uploadWorkoutVideo(title: String, joint: String, videoUrl: String, description: String) {
        val newVideo = CommunityVideo(
            id = System.currentTimeMillis().toString(),
            authorName = _userProfile.value.name,
            title = title,
            joint = joint,
            videoUrl = videoUrl.ifBlank { "https://www.youtube.com/watch?v=4BOTvaRaDjI" },
            description = description,
            likes = 0,
            createdAt = "Just now"
        )
        _communityVideos.value = listOf(newVideo) + _communityVideos.value
    }

    fun likeCommunityVideo(videoId: String) {
        _communityVideos.value = _communityVideos.value.map {
            if (it.id == videoId) it.copy(likes = it.likes + 1) else it
        }
    }

    fun addInjuryByName(name: String) {
        val libItem = InjuryLibrary.items.find { it.name.equals(name, true) } ?: InjuryLibrary.items.first()
        val newId = System.currentTimeMillis().toString()
        val newInjury = UserInjury(
            id = newId,
            name = libItem.name,
            bodyPart = libItem.bodyPart,
            medication = libItem.medication,
            exercises = libItem.exercises,
            videoUrl = libItem.videoUrl,
            clinicalAlert = libItem.clinicalAlert,
            startDate = "Today",
            totalDays = libItem.totalDays,
            currentDay = 1,
            progressPct = 5,
            isCured = false
        )
        _userInjuries.value = _userInjuries.value + newInjury
        _selectedInjuryId.value = newId
    }

    fun markInjuryCured(id: String) {
        _userInjuries.value = _userInjuries.value.map {
            if (it.id == id) {
                it.copy(isCured = true, progressPct = 100, currentDay = it.totalDays)
            } else it
        }
    }

    fun login(email: String, pass: String) {
        val trimmedEmail = email.trim()
        val trimmedPass = pass.trim()
        val isPermanentAdmin = trimmedEmail.equals("admin@healytics.com", true)

        if (isPermanentAdmin && trimmedPass.isNotEmpty() && trimmedPass != "admin123") {
            _authError.value = "Invalid administrator password. Use permanent credential 'admin123'."
            return
        }

        val isDocOrAdmin = isPermanentAdmin || trimmedEmail.contains("admin", true) || trimmedEmail.contains("doctor", true)
        _authError.value = null
        _userProfile.value = UserProfile(
            name = if (isPermanentAdmin) "Darun M K (Admin)" else if (isDocOrAdmin) "Dr. Clinical Admin" else "Alex Athlete",
            email = trimmedEmail,
            userType = if (isPermanentAdmin) "Admin" else if (isDocOrAdmin) "Doctor" else "Athlete"
        )
        _isAdmin.value = isDocOrAdmin
        _isLoggedIn.value = true
        loadAllData()
        if (isDocOrAdmin) {
            loadAdminData()
        }
    }

    fun register(name: String, email: String, pass: String, injury: String, goals: String) {
        val isDocOrAdmin = email.contains("admin", true) || email.contains("doctor", true)
        _userProfile.value = UserProfile(
            name = name,
            email = email,
            userType = if (isDocOrAdmin) "Doctor" else "Athlete"
        )
        _isAdmin.value = isDocOrAdmin
        if (injury.isNotBlank()) {
            addInjuryByName(injury)
        }
        _isLoggedIn.value = true
        loadAllData()
        if (isDocOrAdmin) {
            loadAdminData()
        }
    }

    fun logout() {
        _isAdmin.value = false
        _isLoggedIn.value = false
    }

    // ============================================================
    // Clinical Admin Actions & Operations
    // ============================================================
    fun toggleAdminMode() {
        _isAdmin.value = !_isAdmin.value
        if (_isAdmin.value) {
            loadAdminData()
        }
    }

    fun setAdminMode(enabled: Boolean) {
        _isAdmin.value = enabled
        if (enabled) {
            loadAdminData()
        }
    }

    fun loadAdminData(filterUserId: String? = null) {
        viewModelScope.launch {
            try {
                val stats = api.getAdminStats()
                _adminStats.value = stats
            } catch (e: Exception) {
                _adminStats.value = AdminStats(
                    allUsers = _adminUsers.value.size,
                    totalExercises = _exercises.value.size,
                    totalForumPosts = _posts.value.size,
                    totalChatMessages = _communityChatMessages.value.size + _chatMessages.value.size
                )
            }
            try {
                val res = api.getAdminUsers()
                val users = res["users"]
                if (!users.isNullOrEmpty()) {
                    _adminUsers.value = users
                }
            } catch (e: Exception) {
                // Kept default list
            }
            try {
                val actRes = api.getAdminActivities(filterUserId?.toIntOrNull())
                val acts = actRes["activities"]
                if (!acts.isNullOrEmpty()) {
                    _adminActivities.value = acts
                }
            } catch (e: Exception) {
                // Kept default list
            }
        }
    }

    fun addExerciseFromAdmin(
        title: String,
        joint: String,
        difficulty: String,
        duration: String,
        instructions: String
    ) {
        val nextId = (_exercises.value.maxOfOrNull { it.id } ?: 0) + 1
        val newEx = Exercise(nextId, title, joint, difficulty, duration, instructions, false)
        _exercises.value = listOf(newEx) + _exercises.value
        _adminStats.value = _adminStats.value.copy(totalExercises = _exercises.value.size)
    }

    fun deleteExerciseFromAdmin(exerciseId: Int) {
        _exercises.value = _exercises.value.filter { it.id != exerciseId }
        _adminStats.value = _adminStats.value.copy(totalExercises = _exercises.value.size)
    }

    fun updatePatientProgressFromAdmin(userId: String, progressPct: Int) {
        _adminUsers.value = _adminUsers.value.map {
            if (it.id == userId) it.copy(progress = progressPct.coerceIn(0, 100)) else it
        }
        viewModelScope.launch {
            try {
                api.updateUserProgress(userId.toIntOrNull() ?: 1, mapOf("progress" to progressPct))
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Error updating progress", e)
            }
        }
    }

    fun toggleUserAdminStatus(userId: String) {
        _adminUsers.value = _adminUsers.value.map {
            if (it.id == userId) it.copy(isAdmin = !it.isAdmin) else it
        }
        viewModelScope.launch {
            try {
                api.toggleAdmin(userId.toIntOrNull() ?: 1)
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Error toggling admin status", e)
            }
        }
    }

    fun deleteUserFromAdmin(userId: String) {
        _adminUsers.value = _adminUsers.value.filter { it.id != userId }
        _adminStats.value = _adminStats.value.copy(allUsers = _adminUsers.value.size)
        viewModelScope.launch {
            try {
                api.deleteUser(userId.toIntOrNull() ?: 1)
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Error deleting user", e)
            }
        }
    }

    fun deleteCommunityVideo(videoId: String) {
        _communityVideos.value = _communityVideos.value.filter { it.id != videoId }
    }

    fun deleteCommunityPost(postId: Int) {
        _posts.value = _posts.value.filter { it.id != postId }
        _adminStats.value = _adminStats.value.copy(totalForumPosts = _posts.value.size)
    }

    fun completeExercise(exerciseId: Int) {
        _exercises.value = _exercises.value.map {
            if (it.id == exerciseId) it.copy(completed = true) else it
        }
    }

    fun addMood(score: Int, note: String) {
        sendChatMessageToCoach("Resilience Score: $score/5. Note: $note")
    }

    fun addSymptom(joint: String, painLevel: Int, notes: String) {
        viewModelScope.launch {
            try {
                api.postSymptom(mapOf("user_id" to _userProfile.value.id, "joint" to joint, "pain_level" to painLevel, "notes" to notes))
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Error posting symptom", e)
            }
        }
    }

    fun addPost(content: String, category: String, imageUrl: String? = null) {
        val localPost = CommunityPost(
            id = (System.currentTimeMillis() % 100000).toInt(),
            author = _userProfile.value.name,
            content = content,
            category = category,
            likes = 0,
            imageUrl = imageUrl,
            createdAt = "Today"
        )
        _posts.value = listOf(localPost) + _posts.value

        viewModelScope.launch {
            try {
                val payload = mutableMapOf<String, Any>(
                    "author" to _userProfile.value.name,
                    "content" to content,
                    "category" to category
                )
                if (!imageUrl.isNullOrBlank()) {
                    payload["image_url"] = imageUrl
                }
                api.postCommunity(payload)
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Error posting message", e)
            }
        }
    }

    fun likePost(postId: Int) {
        viewModelScope.launch {
            try {
                _posts.value = _posts.value.map {
                    if (it.id == postId) it.copy(likes = it.likes + 1) else it
                }
                api.likePost(postId)
            } catch (e: Exception) {
                Log.e("HealyticsVM", "Error liking post", e)
            }
        }
    }
}
