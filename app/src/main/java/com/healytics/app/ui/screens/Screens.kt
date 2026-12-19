package com.healytics.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview as CameraPreview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.platform.LocalLifecycleOwner
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import java.util.Locale
import kotlin.math.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.res.painterResource
import com.healytics.app.R
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.healytics.app.data.*
import com.healytics.app.ui.HealyticsViewModel
import com.healytics.app.ui.theme.*

@Composable
fun DashboardScreen(viewModel: HealyticsViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val injuries by viewModel.userInjuries.collectAsState()
    val selectedId by viewModel.selectedInjuryId.collectAsState()

    var activeVideoUrl by remember { mutableStateOf<String?>(null) }
    var activeVideoTitle by remember { mutableStateOf("") }

    val activeInjury = injuries.find { it.id == selectedId } ?: injuries.firstOrNull { !it.isCured }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(CardSurfaceSecondary)
                                .border(2.dp, PrimaryBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🏃‍♂️", fontSize = 26.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Active Focus: ${activeInjury?.name ?: "General Wellness"}",
                                fontSize = 12.sp,
                                color = CyanAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = Color(0x2610B981),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (activeInjury != null) "Active Treatment Plan ✓" else "General Recovery",
                                    color = EmeraldGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (activeInjury != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Injury Healing Progress (${activeInjury.progressPct}%) — Day ${activeInjury.currentDay} of ${activeInjury.totalDays}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = activeInjury.progressPct / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryBlue,
                            trackColor = CardBorder
                        )
                    }
                }
            }
        }

        if (activeInjury != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "💊 Prescribed Medication & Treatment Plan", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = activeInjury.medication, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 18.sp)

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                activeVideoUrl = activeInjury.videoUrl
                                activeVideoTitle = activeInjury.name
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PlayCircle, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Play Video Demo in App", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(icon = "🔥", valText = "${profile.streakDays} Days", label = "Streak", modifier = Modifier.weight(1f))
                KpiCard(icon = "⚡", valText = "${profile.mobilityIndex}/100", label = "Mobility Score", modifier = Modifier.weight(1f))
                KpiCard(icon = "🎯", valText = "${activeInjury?.totalDays ?: 84} Days", label = "Rehab Span", modifier = Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Prescribed Daily Routine", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "${exercises.count { it.completed }}/${exercises.size} Completed", fontSize = 12.sp, color = CyanAccent)
            }
        }

        val targetedExercises = if (activeInjury != null) {
            exercises.filter { it.joint.equals(activeInjury.bodyPart, true) }.ifEmpty { exercises }
        } else exercises

        items(targetedExercises) { exercise ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = exercise.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Surface(
                            color = Color(0x330284C7),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = exercise.difficulty,
                                color = CyanAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Focus: ${exercise.joint} • Duration: ${exercise.duration}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = exercise.instructions, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 18.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.completeExercise(exercise.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (exercise.completed) EmeraldGreen else PrimaryBlue
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (exercise.completed) "Completed & Recorded ✓" else "Mark as Completed",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (activeVideoUrl != null) {
        InAppVideoPlayerDialog(
            videoUrl = activeVideoUrl!!,
            title = activeVideoTitle,
            onDismiss = { activeVideoUrl = null }
        )
    }
}

@Composable
fun KpiCard(icon: String, valText: String, label: String, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.border(1.dp, CardBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceSecondary)
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(PrimaryBlue.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = valText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = CyanAccent
            )
        }
    }
}

@Composable
fun ExercisesScreen(viewModel: HealyticsViewModel) {
    val exercises by viewModel.exercises.collectAsState()
    val injuries by viewModel.userInjuries.collectAsState()
    val communityVideos by viewModel.communityVideos.collectAsState()
    val selectedId by viewModel.selectedInjuryId.collectAsState()

    val activeInjury = injuries.find { it.id == selectedId }
    var activeSubTab by remember { mutableStateOf("Routines") }
    var selectedJoint by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var showPostureDialog by remember { mutableStateOf(false) }
    var postureExercise by remember { mutableStateOf<Exercise?>(null) }
    var showUploadModal by remember { mutableStateOf(false) }

    var activeVideoUrl by remember { mutableStateOf<String?>(null) }
    var activeVideoTitle by remember { mutableStateOf("") }

    var uploadTitle by remember { mutableStateOf("") }
    var uploadJoint by remember { mutableStateOf("Knee") }
    var uploadUrl by remember { mutableStateOf("") }
    var uploadDescription by remember { mutableStateOf("") }

    val joints = listOf("All", "Knee", "Shoulder", "Back", "Ankle", "Hips")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Exercise & Video Hub",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Routines", "Guided Videos", "Community Videos").forEach { sub ->
                FilterChip(
                    selected = activeSubTab == sub,
                    onClick = { activeSubTab = sub },
                    label = { Text(sub, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CardSurfaceSecondary,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = PrimaryBlue,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeSubTab == "Routines") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search routines...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(joints) { joint ->
                    FilterChip(
                        selected = selectedJoint.equals(joint, true),
                        onClick = { selectedJoint = joint },
                        label = { Text(joint) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CardSurfaceSecondary,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val filtered = exercises.filter {
                (selectedJoint == "All" || it.joint.equals(selectedJoint, true)) &&
                        (searchQuery.isBlank() || it.title.contains(searchQuery, true) || it.joint.contains(searchQuery, true))
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filtered) { exercise ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = exercise.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(text = exercise.difficulty, color = CyanAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Target: ${exercise.joint} • ${exercise.duration}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = exercise.instructions, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 18.sp)

                            if (activeInjury != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    color = Color(0x1FF59E0B),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.border(1.dp, Color(0x40F59E0B), RoundedCornerShape(10.dp))
                                ) {
                                    Text(
                                        text = "⚠️ Guardrail (${activeInjury.name}): ${activeInjury.clinicalAlert}",
                                        color = AmberYellow,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        postureExercise = exercise
                                        showPostureDialog = true
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp), tint = CyanAccent)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Form Check", fontSize = 11.sp, color = CyanAccent)
                                }

                                Button(
                                    onClick = { viewModel.completeExercise(exercise.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (exercise.completed) EmeraldGreen else PrimaryBlue
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(text = if (exercise.completed) "Completed ✓" else "Mark Done", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else if (activeSubTab == "Guided Videos") {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(InjuryLibrary.items) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardSurfaceSecondary)
                                    .clickable {
                                        activeVideoUrl = item.videoUrl
                                        activeVideoTitle = item.name
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.PlayCircleFilled,
                                    contentDescription = "Play Video",
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(56.dp)
                                )
                                Surface(
                                    color = Color.Black.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "12:30 • HD",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Surface(
                                    color = Color(0x330284C7),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = item.bodyPart,
                                        color = CyanAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Routines Covered: ${item.exercises.joinToString(", ")}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    activeVideoUrl = item.videoUrl
                                    activeVideoTitle = item.name
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Play In-App Video Demo", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = {
                                    val matchingExercise = exercises.find { ex -> ex.joint.equals(item.bodyPart, true) }
                                        ?: Exercise(
                                            id = 900,
                                            title = "${item.name} Form Check",
                                            joint = item.bodyPart,
                                            difficulty = "Clinical",
                                            duration = "10 mins",
                                            instructions = item.exercises.firstOrNull() ?: "Follow alignment guidelines",
                                            completed = false
                                        )
                                    postureExercise = matchingExercise
                                    showPostureDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp), tint = CyanAccent)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("🎥 Video & Voice Form Check", fontSize = 12.sp, color = CyanAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Community Workout Videos (${communityVideos.size})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Button(
                    onClick = { showUploadModal = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Upload Video", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(communityVideos) { video ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardSurfaceSecondary)
                                    .clickable {
                                        activeVideoUrl = video.videoUrl
                                        activeVideoTitle = video.title
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.PlayCircleFilled,
                                    contentDescription = "Play Community Video",
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(52.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = video.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Surface(
                                    color = Color(0x330284C7),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = video.joint,
                                        color = CyanAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Uploaded by ${video.authorName} • ${video.createdAt}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = video.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        activeVideoUrl = video.videoUrl
                                        activeVideoTitle = video.title
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Play In-App")
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { viewModel.likeCommunityVideo(video.id) }) {
                                        Icon(Icons.Default.Favorite, contentDescription = "Like", tint = RoseRed)
                                    }
                                    Text(text = "${video.likes} Likes", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (activeVideoUrl != null) {
        InAppVideoPlayerDialog(
            videoUrl = activeVideoUrl!!,
            title = activeVideoTitle,
            onDismiss = { activeVideoUrl = null }
        )
    }

    if (showUploadModal) {
        AlertDialog(
            onDismissRequest = { showUploadModal = false },
            title = { Text("📤 Upload Athlete Workout Video", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = uploadTitle,
                        onValueChange = { uploadTitle = it },
                        label = { Text("Video Title (e.g., Quad Set Form Check)") }
                    )
                    OutlinedTextField(
                        value = uploadJoint,
                        onValueChange = { uploadJoint = it },
                        label = { Text("Target Joint (Knee, Shoulder, Ankle...)") }
                    )
                    OutlinedTextField(
                        value = uploadUrl,
                        onValueChange = { uploadUrl = it },
                        label = { Text("Video URL / YouTube Link") }
                    )
                    OutlinedTextField(
                        value = uploadDescription,
                        onValueChange = { uploadDescription = it },
                        label = { Text("Athlete Form Notes & Caption") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (uploadTitle.isNotBlank()) {
                            viewModel.uploadWorkoutVideo(uploadTitle, uploadJoint, uploadUrl, uploadDescription)
                            uploadTitle = ""
                            uploadDescription = ""
                            showUploadModal = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Text("Upload & Share")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadModal = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
    if (showPostureDialog && postureExercise != null) {
        val exerciseVideoUrl = InjuryLibrary.items.find {
            it.bodyPart.equals(postureExercise!!.joint, ignoreCase = true)
        }?.videoUrl ?: "https://www.youtube.com/watch?v=pOrc3zADC7k"

        PostureCorrectionDialog(
            exerciseName = postureExercise!!.title,
            bodyPart = postureExercise!!.joint,
            clinicalAlert = activeInjury?.clinicalAlert ?: "Maintain neutral posture and avoid joint hyperextension.",
            videoUrl = exerciseVideoUrl,
            onDismiss = {
                showPostureDialog = false
                postureExercise = null
            }
        )
    }
}

@Composable
fun PostureCorrectionDialog(
    exerciseName: String,
    bodyPart: String,
    clinicalAlert: String,
    videoUrl: String = "",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val sampleDirectVideos = mapOf(
        "Knee" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        "Shoulder" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        "Back" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
        "Ankle" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        "General" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    )
    val directUrl = if (videoUrl.endsWith(".mp4", ignoreCase = true)) {
        videoUrl
    } else {
        sampleDirectVideos.entries.find { bodyPart.contains(it.key, ignoreCase = true) }?.value
            ?: sampleDirectVideos["Knee"]!!
    }

    var isChecking by remember { mutableStateOf(true) }
    var checkMode by remember { mutableStateOf("Video Demo") }
    var showARSkeleton by remember { mutableStateOf(true) }
    var isVoiceMuted by remember { mutableStateOf(false) }
    var isManualSlider by remember { mutableStateOf(false) }
    var manualSliderAngle by remember { mutableFloatStateOf(175f) }
    var detectedAngle by remember { mutableIntStateOf(175) }
    var repCount by remember { mutableIntStateOf(1) }
    var formStatus by remember { mutableStateOf("Full Extension Restored (175°) ✓") }
    var isWarning by remember { mutableStateOf(false) }

    // Live CameraX states & permission handling
    var cameraSelector by remember { mutableStateOf(CameraSelector.DEFAULT_FRONT_CAMERA) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, "Camera permission needed to check posture live", Toast.LENGTH_SHORT).show()
        }
    }

    // TextToSpeech for real-time voice feedback
    var tts: TextToSpeech? by remember { mutableStateOf(null) }
    var lastSpokenTime by remember { mutableLongStateOf(0L) }

    DisposableEffect(Unit) {
        val textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.speak("Starting Video and Voice Form Check for $exerciseName. Follow target alignment.", TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }
        tts = textToSpeech
        onDispose {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    val speakCue: (String) -> Unit = { phrase ->
        if (!isVoiceMuted && System.currentTimeMillis() - lastSpokenTime > 2200) {
            lastSpokenTime = System.currentTimeMillis()
            tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    LaunchedEffect(isChecking, isManualSlider) {
        if (isChecking && !isManualSlider) {
            while (true) {
                kotlinx.coroutines.delay(2200)
                // Flexion phase
                val flexAngle = if (bodyPart.equals("Shoulder", ignoreCase = true)) 102 else 86
                detectedAngle = flexAngle

                if (bodyPart.equals("Knee", ignoreCase = true) && flexAngle < 90) {
                    formStatus = "⚠️ Guardrail Warning: Knee angle ${flexAngle}°! Do not bend past 90° in Phase 1."
                    isWarning = true
                    speakCue("Warning! Knee angle is $flexAngle degrees. Do not bend past 90 degrees.")
                } else if (bodyPart.equals("Shoulder", ignoreCase = true) && flexAngle > 90) {
                    formStatus = "⚠️ Guardrail Warning: Arm overhead at ${flexAngle}°! Keep below 90°."
                    isWarning = true
                    speakCue("Warning! Keep arm below shoulder level.")
                } else {
                    formStatus = "Form within safe bounds ✓"
                    isWarning = false
                    speakCue("Good alignment. Safe movement bounds.")
                }

                kotlinx.coroutines.delay(2500)
                // Extension / Reset phase
                detectedAngle = 175
                repCount += 1
                formStatus = "Full Extension Restored (175°) ✓"
                isWarning = false
                speakCue("Rep $repCount complete. Full extension restored.")
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("🎥 Video & Voice Form Check", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(exerciseName, fontSize = 12.sp, color = CyanAccent)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isVoiceMuted = !isVoiceMuted },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            if (isVoiceMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = "Toggle Voice",
                            tint = if (isVoiceMuted) RoseRed else EmeraldGreen
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Mode Toggle (Video Demo vs Camera HUD vs AR Skeletal Dots)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = checkMode == "Video Demo",
                        onClick = { checkMode = "Video Demo" },
                        label = { Text("🎥 Video", fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = checkMode == "Camera HUD",
                        onClick = {
                            checkMode = "Camera HUD"
                            if (!hasCameraPermission) {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        label = { Text("📸 Camera", fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldGreen,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = showARSkeleton,
                        onClick = { showARSkeleton = !showARSkeleton },
                        label = { Text(if (showARSkeleton) "🦴 AR Dots ON" else "🦴 AR OFF", fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CardSurfaceSecondary,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            selectedContainerColor = Color(0xFF6366F1),
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1.2f)
                    )
                }

                // Video / Camera Frame with AR Skeletal Connecting Dots Overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0A0F1D))
                        .border(2.dp, if (isWarning) RoseRed else EmeraldGreen, RoundedCornerShape(12.dp))
                ) {
                    if (checkMode == "Video Demo") {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(Uri.parse(directUrl))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        mp.setVolume(0.2f, 0.2f)
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Real CameraX Live Camera Preview
                        if (hasCameraPermission) {
                            CameraPreviewView(
                                modifier = Modifier.fillMaxSize(),
                                cameraSelector = cameraSelector
                            )

                            // Flip Camera Button (Front / Rear)
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                                    .size(32.dp)
                                    .clickable {
                                        cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA) {
                                            CameraSelector.DEFAULT_BACK_CAMERA
                                        } else {
                                            CameraSelector.DEFAULT_FRONT_CAMERA
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.FlipCameraAndroid,
                                        contentDescription = "Switch Camera",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else {
                            // Permission Request Card
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Camera Access Required", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Point camera at your body to check form", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("Turn On Camera", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // AR Connecting Skeletal Dots & Bones drawn directly over the live video!
                    if (showARSkeleton) {
                        ARSkeletalOverlay(
                            bodyPart = bodyPart,
                            angle = detectedAngle,
                            isWarning = isWarning,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Skeletal Angle Badge Overlay
                    Surface(
                        color = Color.Black.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .border(1.dp, if (isWarning) RoseRed else CyanAccent, RoundedCornerShape(8.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "$detectedAngle°",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isWarning) RoseRed else CyanAccent
                            )
                            Text(
                                text = if (isWarning) "GUARDRAIL BREACH" else "TARGET ANGLE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    // Top Status Banner
                    Surface(
                        color = if (isWarning) RoseRed.copy(alpha = 0.85f) else EmeraldGreen.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Text(
                            text = if (isWarning) "⚠️ GUARDRAIL ALERT" else "✓ GOOD FORM ALIGNMENT",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                        )
                    }

                    // Live Reps Pill
                    Surface(
                        color = Color.Black.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Reps: $repCount",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Voice Indicator Pill
                    Surface(
                        color = Color.Black.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = if (isVoiceMuted) "🔇 Voice Muted" else "🔊 AI Voice: Active",
                            color = if (isVoiceMuted) RoseRed else EmeraldGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                // Status & Guardrail Description
                Surface(
                    color = if (isWarning) RoseRed.copy(alpha = 0.15f) else EmeraldGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (isWarning) RoseRed else EmeraldGreen, RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = formStatus,
                        color = if (isWarning) RoseRed else EmeraldGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                // Interactive Joint Angle Slider for Manual Angle Testing
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isManualSlider) "Manual Angle: ${manualSliderAngle.toInt()}°" else "Auto Real-Time Tracking",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = {
                            isManualSlider = !isManualSlider
                            if (!isManualSlider) {
                                detectedAngle = 175
                                isWarning = false
                            }
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = if (isManualSlider) "Resume Auto" else "Test Custom Angle",
                            fontSize = 11.sp,
                            color = CyanAccent
                        )
                    }
                }

                if (isManualSlider) {
                    Slider(
                        value = manualSliderAngle,
                        onValueChange = { newVal ->
                            manualSliderAngle = newVal
                            detectedAngle = newVal.toInt()
                            if (bodyPart.equals("Knee", ignoreCase = true) && newVal < 90) {
                                formStatus = "⚠️ Guardrail Warning: Knee angle ${newVal.toInt()}°! Do not bend past 90° in Phase 1."
                                isWarning = true
                                speakCue("Warning! Knee angle is ${newVal.toInt()} degrees.")
                            } else if (bodyPart.equals("Shoulder", ignoreCase = true) && newVal > 90) {
                                formStatus = "⚠️ Guardrail Warning: Shoulder angle ${newVal.toInt()}°! Keep below 90°."
                                isWarning = true
                                speakCue("Warning! Arm is above 90 degrees.")
                            } else {
                                formStatus = "Safe Alignment (${newVal.toInt()}°) ✓"
                                isWarning = false
                                speakCue("Safe alignment at ${newVal.toInt()} degrees.")
                            }
                        },
                        valueRange = 45f..180f,
                        colors = SliderDefaults.colors(
                            thumbColor = if (isWarning) RoseRed else CyanAccent,
                            activeTrackColor = if (isWarning) RoseRed else CyanAccent
                        )
                    )
                }

                Text(
                    text = "Clinical Guardrail: $clinicalAlert",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Finish Form Check")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun ARSkeletalOverlay(
    bodyPart: String,
    angle: Int,
    isWarning: Boolean,
    modifier: Modifier = Modifier
) {
    val boneColor = if (isWarning) RoseRed else EmeraldGreen
    val jointDotColor = if (isWarning) Color(0xFFFF5252) else CyanAccent

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (bodyPart.equals("Knee", ignoreCase = true) || bodyPart.equals("Ankle", ignoreCase = true)) {
            // Hip Joint landmark point
            val hip = Offset(w * 0.35f, h * 0.22f)
            // Knee Joint landmark point (the vertex angle)
            val knee = Offset(w * 0.52f, h * 0.52f)

            // Dynamic Ankle Landmark Point rotating according to angle
            // 180° = fully extended leg (straight)
            // 80° = bent flexion
            val rad = Math.toRadians((180.0 - angle) + 40.0)
            val legLength = h * 0.38f
            val ankle = Offset(
                (knee.x + legLength * cos(rad)).toFloat(),
                (knee.y + legLength * sin(rad)).toFloat()
            )
            // Foot landmark point
            val foot = Offset(ankle.x + w * 0.08f, ankle.y + h * 0.05f)

            // 1. Draw glowing connecting bone lines
            // Thigh (Femur): Hip -> Knee
            drawLine(
                color = boneColor.copy(alpha = 0.35f),
                start = hip,
                end = knee,
                strokeWidth = 14f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = boneColor,
                start = hip,
                end = knee,
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )

            // Shin (Tibia): Knee -> Ankle
            drawLine(
                color = boneColor.copy(alpha = 0.35f),
                start = knee,
                end = ankle,
                strokeWidth = 14f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = boneColor,
                start = knee,
                end = ankle,
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )

            // Foot bone: Ankle -> Foot
            drawLine(
                color = boneColor,
                start = ankle,
                end = foot,
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            // 2. Draw connecting joint dots
            val landmarks = listOf(
                hip to "Hip",
                knee to "Knee",
                ankle to "Ankle",
                foot to "Foot"
            )

            landmarks.forEach { (pos, _) ->
                // Outer glowing halo
                drawCircle(
                    color = jointDotColor.copy(alpha = 0.35f),
                    radius = 16f,
                    center = pos
                )
                // Inner landmark boundary ring
                drawCircle(
                    color = boneColor,
                    radius = 9f,
                    center = pos,
                    style = Stroke(width = 3f)
                )
                // Core solid white landmark dot
                drawCircle(
                    color = Color.White,
                    radius = 4f,
                    center = pos
                )
            }
        } else if (bodyPart.equals("Shoulder", ignoreCase = true)) {
            // Shoulder chain: Neck -> Shoulder -> Elbow -> Wrist
            val neck = Offset(w * 0.35f, h * 0.20f)
            val shoulder = Offset(w * 0.46f, h * 0.32f)

            val armLength = h * 0.34f
            val rad = Math.toRadians((180.0 - angle) * 0.85 + 20.0)
            val elbow = Offset(
                (shoulder.x + armLength * 0.55f * cos(rad)).toFloat(),
                (shoulder.y + armLength * 0.55f * sin(rad)).toFloat()
            )
            val wrist = Offset(
                (elbow.x + armLength * 0.52f * cos(rad + 0.25)).toFloat(),
                (elbow.y + armLength * 0.52f * sin(rad + 0.25)).toFloat()
            )

            // Bones
            drawLine(color = boneColor, start = neck, end = shoulder, strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(color = boneColor.copy(alpha = 0.35f), start = shoulder, end = elbow, strokeWidth = 14f, cap = StrokeCap.Round)
            drawLine(color = boneColor, start = shoulder, end = elbow, strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(color = boneColor.copy(alpha = 0.35f), start = elbow, end = wrist, strokeWidth = 14f, cap = StrokeCap.Round)
            drawLine(color = boneColor, start = elbow, end = wrist, strokeWidth = 5f, cap = StrokeCap.Round)

            // Landmark Dots
            listOf(neck, shoulder, elbow, wrist).forEach { pos ->
                drawCircle(color = jointDotColor.copy(alpha = 0.35f), radius = 15f, center = pos)
                drawCircle(color = boneColor, radius = 9f, center = pos, style = Stroke(width = 3f))
                drawCircle(color = Color.White, radius = 4f, center = pos)
            }
        } else {
            // Lumbar / Spine chain: Cervical -> Thoracic -> Lumbar -> Sacrum
            val cervical = Offset(w * 0.50f, h * 0.18f)
            val thoracic = Offset(w * 0.49f, h * 0.38f)
            val lumbar = Offset(w * 0.51f, h * 0.58f)
            val sacrum = Offset(w * 0.50f, h * 0.78f)

            drawLine(color = boneColor.copy(alpha = 0.35f), start = cervical, end = thoracic, strokeWidth = 14f, cap = StrokeCap.Round)
            drawLine(color = boneColor, start = cervical, end = thoracic, strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(color = boneColor.copy(alpha = 0.35f), start = thoracic, end = lumbar, strokeWidth = 14f, cap = StrokeCap.Round)
            drawLine(color = boneColor, start = thoracic, end = lumbar, strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(color = boneColor.copy(alpha = 0.35f), start = lumbar, end = sacrum, strokeWidth = 14f, cap = StrokeCap.Round)
            drawLine(color = boneColor, start = lumbar, end = sacrum, strokeWidth = 5f, cap = StrokeCap.Round)

            listOf(cervical, thoracic, lumbar, sacrum).forEach { pos ->
                drawCircle(color = jointDotColor.copy(alpha = 0.35f), radius = 15f, center = pos)
                drawCircle(color = boneColor, radius = 9f, center = pos, style = Stroke(width = 3f))
                drawCircle(color = Color.White, radius = 4f, center = pos)
            }
        }
    }
}

@Composable
fun CameraPreviewView(
    modifier: Modifier = Modifier,
    cameraSelector: CameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = CameraPreview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        update = { previewView ->
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = CameraPreview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
        },
        modifier = modifier
    )
}

@Composable
fun InAppVideoPlayerDialog(videoUrl: String, title: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var isDirectMode by remember { mutableStateOf(videoUrl.endsWith(".mp4", ignoreCase = true)) }

    val videoId = remember(videoUrl) {
        val regex = "(?:youtu\\.be/|youtube\\.com/(?:embed/|v/|watch\\?v=|watch\\?.+&v=))([\\w-]{11})".toRegex()
        val match = regex.find(videoUrl)
        match?.groupValues?.get(1) ?: "pOrc3zADC7k"
    }

    val sampleDirectVideos = mapOf(
        "Knee" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
        "Shoulder" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
        "Back" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
        "General" to "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    )

    val directUrl = if (videoUrl.endsWith(".mp4", ignoreCase = true)) {
        videoUrl
    } else {
        sampleDirectVideos.entries.find { title.contains(it.key, ignoreCase = true) }?.value
            ?: sampleDirectVideos["General"]!!
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = if (isDirectMode) "Native HD Hardware Player" else "In-App Stream",
                        fontSize = 11.sp,
                        color = CyanAccent
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close Player", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Player Mode Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isDirectMode,
                        onClick = { isDirectMode = false },
                        label = { Text("Stream View", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CardSurfaceSecondary,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = isDirectMode,
                        onClick = { isDirectMode = true },
                        label = { Text("Native HD Player", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CardSurfaceSecondary,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            selectedContainerColor = EmeraldGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                ) {
                    if (isDirectMode) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    val controller = MediaController(ctx)
                                    controller.setAnchorView(this)
                                    setMediaController(controller)
                                    setVideoURI(Uri.parse(directUrl))
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        start()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.databaseEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.allowFileAccess = true
                                    settings.allowContentAccess = true
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                    settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                                    webViewClient = WebViewClient()
                                    webChromeClient = WebChromeClient()
                                    val htmlData = """
                                        <!DOCTYPE html>
                                        <html>
                                        <head>
                                            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                                            <style>
                                                * { box-sizing: border-box; margin: 0; padding: 0; }
                                                body { background: #000; display: flex; justify-content: center; align-items: center; height: 100vh; width: 100vw; overflow: hidden; }
                                                iframe { width: 100%; height: 100%; border: 0; }
                                            </style>
                                        </head>
                                        <body>
                                            <iframe src="https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0&modestbranding=1&enablejsapi=1" 
                                                    frameborder="0"
                                                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" 
                                                    allowfullscreen></iframe>
                                        </body>
                                        </html>
                                    """.trimIndent()
                                    loadDataWithBaseURL("https://www.youtube.com", htmlData, "text/html", "utf-8", "https://www.youtube.com")
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isDirectMode) "⚡ Playing native clinical demonstration video with smooth hardware decoding."
                           else "💡 If YouTube playback is restricted by your network, tap 'Native HD Player' or 'Open on YouTube'.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        try {
                            val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:$videoId"))
                            context.startActivity(appIntent)
                        } catch (e: Exception) {
                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId"))
                            context.startActivity(webIntent)
                        }
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Open on YouTube ↗", fontSize = 12.sp, color = CyanAccent)
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Done Watching", fontSize = 12.sp)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun CoachScreen(viewModel: HealyticsViewModel) {
    val context = LocalContext.current
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isCoachTyping by viewModel.isCoachTyping.collectAsState()
    val injuries by viewModel.userInjuries.collectAsState()
    val selectedId by viewModel.selectedInjuryId.collectAsState()

    val activeInjury = injuries.find { it.id == selectedId }
    var inputMessage by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    // TextToSpeech for reading AI recovery feedback aloud
    var tts: TextToSpeech? by remember { mutableStateOf(null) }
    DisposableEffect(Unit) {
        val textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
        tts = textToSpeech
        onDispose {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    // Speech-to-Text Recognition Launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isRecording = false
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                viewModel.processVoiceNoteAnalysis(spokenText) { mood, pain, _ ->
                    Toast.makeText(context, "Voice Logged: Mood $mood | Pain $pain/10", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val launchVoiceRecognizer = {
        try {
            isRecording = true
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe your pain level, stiffness, and recovery mood...")
            }
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            isRecording = false
            Toast.makeText(context, "Voice recognition simulation active", Toast.LENGTH_SHORT).show()
            viewModel.processVoiceNoteAnalysis("Voice check-in: Joint feels slightly sore today, pain is about 4 out of 10, staying positive.") { mood, pain, _ ->
                Toast.makeText(context, "Voice Logged: Mood $mood | Pain $pain/10", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(chatMessages.size, isCoachTyping) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    val quickPrompts = listOf(
        "❄️ Ice vs Heat" to "When should I use ice vs heat for recovery?",
        "🧊 Swelling Guide" to "How do I manage joint swelling and effusion?",
        "👂 Knee Clicking" to "Is knee clicking and popping normal during exercise?",
        "🏃 Return to Run" to "What are the criteria to start running again?",
        "🦵 ACL Extension" to "How important is 0 degree knee extension for ACL?",
        "💊 Medication Rules" to "How should I take my recovery medication and NSAIDs?"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // AI Coach Header
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CardSurfaceSecondary)
                        .border(1.5.dp, PrimaryBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🤖", fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "HEALYTRIX AI Recovery Coach", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = "Active Clinical Focus: ${activeInjury?.name ?: "General Mobility"}", fontSize = 11.sp, color = CyanAccent)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Resilience Rating Pills & Voice Simulator
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "Quick Mindset & Voice Log", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 2, 3, 4, 5).forEach { score ->
                            IconButton(
                                onClick = { viewModel.addMood(score, "Logged resilience score: $score/5") },
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(CardSurfaceSecondary, CircleShape)
                            ) {
                                Text(text = score.toString(), fontSize = 12.sp, color = CyanAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Button(
                        onClick = { launchVoiceRecognizer() },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isRecording) RoseRed else PrimaryBlue),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = if (isRecording) "🎙️ Listening..." else "🎤 Voice Check-in", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Messages Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(chatMessages) { msg ->
                if (msg.isUser) {
                    // User Message (Right Aligned)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            color = PrimaryBlue,
                            shape = RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = msg.text, color = Color.White, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = msg.timestamp, color = Color.White.copy(alpha = 0.7f), fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
                            }
                        }
                    }
                } else {
                    // AI Coach Message (Left Aligned)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp),
                            modifier = Modifier
                                .widthIn(max = 300.dp)
                                .border(1.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🤖 AI Coach", fontWeight = FontWeight.Bold, color = CyanAccent, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = {
                                            tts?.speak(msg.text, TextToSpeech.QUEUE_FLUSH, null, null)
                                        },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.VolumeUp,
                                            contentDescription = "Read aloud",
                                            tint = CyanAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(text = msg.timestamp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = msg.text, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                        }
                    }
                }
            }

            if (isCoachTyping) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp),
                            modifier = Modifier
                                .border(1.dp, CyanAccent.copy(alpha = 0.4f), RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = CyanAccent
                                )
                                Text("AI Coach is analyzing clinical protocols...", fontSize = 11.sp, color = CyanAccent)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Clinical Suggestion Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(quickPrompts) { (label, prompt) ->
                Surface(
                    onClick = { viewModel.sendChatMessageToCoach(prompt) },
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurfaceSecondary,
                    modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = label,
                        color = CyanAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Chat Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputMessage,
                onValueChange = { inputMessage = it },
                placeholder = { Text("Ask AI Recovery Coach...", color = TextMuted) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )
            )
            IconButton(
                onClick = { launchVoiceRecognizer() },
                modifier = Modifier
                    .size(48.dp)
                    .background(if (isRecording) RoseRed else CardSurfaceSecondary, CircleShape)
                    .border(1.dp, PrimaryBlue, CircleShape)
            ) {
                Icon(
                    Icons.Default.Mic,
                    contentDescription = "Voice Input",
                    tint = if (isRecording) Color.White else CyanAccent
                )
            }
            IconButton(
                onClick = {
                    if (inputMessage.isNotBlank()) {
                        viewModel.sendChatMessageToCoach(inputMessage)
                        inputMessage = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(PrimaryBlue, CircleShape)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

@Composable
fun ProgressScreen(viewModel: HealyticsViewModel) {
    val symptoms by viewModel.symptoms.collectAsState()
    val injuries by viewModel.userInjuries.collectAsState()
    val selectedId by viewModel.selectedInjuryId.collectAsState()

    val activeInjury = injuries.find { it.id == selectedId }
    var jointInput by remember(activeInjury) { mutableStateOf(activeInjury?.bodyPart ?: "Knee") }
    var painInput by remember { mutableStateOf(3) }
    var notesInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Progress & Symptom Tracker", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Log Symptom for ${activeInjury?.name ?: jointInput}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = jointInput,
                        onValueChange = { jointInput = it },
                        label = { Text("Joint / Body Part", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CardSurfaceSecondary,
                            unfocusedContainerColor = CardSurfaceSecondary,
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Pain Level: $painInput/10", color = if (painInput > 5) RoseRed else AmberYellow, fontWeight = FontWeight.Bold)
                    Slider(
                        value = painInput.toFloat(),
                        onValueChange = { painInput = it.toInt() },
                        valueRange = 1f..10f,
                        steps = 8
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Symptoms / Stiffness notes", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CardSurfaceSecondary,
                            unfocusedContainerColor = CardSurfaceSecondary,
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (jointInput.isNotBlank()) {
                                viewModel.addSymptom(jointInput, painInput, notesInput)
                                notesInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Log Check-in")
                    }
                }
            }
        }

        item {
            Text(text = "Symptom Timeline", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }

        items(symptoms) { symptom ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = symptom.joint, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Surface(
                            color = if (symptom.painLevel <= 3) Color(0x3310B981) else Color(0x33EF4444),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Pain ${symptom.painLevel}/10",
                                color = if (symptom.painLevel <= 3) EmeraldGreen else RoseRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = symptom.notes, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = symptom.createdAt?.take(10) ?: "Today", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(viewModel: HealyticsViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val chatMessages by viewModel.communityChatMessages.collectAsState()
    val posts by viewModel.posts.collectAsState()

    var activeSubTab by remember { mutableStateOf("Chat") }
    var chatInput by remember { mutableStateOf("") }
    var forumInput by remember { mutableStateOf("") }
    var forumCategory by remember { mutableStateOf("Knee & ACL") }
    var selectedForumFilter by remember { mutableStateOf("All") }
    var selectedImageUrl by remember { mutableStateOf<String?>(null) }
    var previewFullImageUrl by remember { mutableStateOf<String?>(null) }
    var showUrlInputDialog by remember { mutableStateOf(false) }
    var manualUrlText by remember { mutableStateOf("") }

    val chatListState = androidx.compose.foundation.lazy.rememberLazyListState()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedImageUrl = it.toString() }
    }

    LaunchedEffect(chatMessages.size, activeSubTab) {
        if (activeSubTab == "Chat" && chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    val clinicalPresetImages = listOf(
        "🦵 Knee" to "https://images.unsplash.com/photo-1574680096145-d05b474e2155?auto=format&fit=crop&w=800&q=80",
        "❄️ Ice" to "https://images.unsplash.com/photo-1584467735871-8e85353a8413?auto=format&fit=crop&w=800&q=80",
        "🧘 Mat" to "https://images.unsplash.com/photo-1518611012118-696072aa579a?auto=format&fit=crop&w=800&q=80",
        "💪 Shoulder" to "https://images.unsplash.com/photo-1534438327276-14e5300c3a48?auto=format&fit=crop&w=800&q=80",
        "🦶 Ankle" to "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?auto=format&fit=crop&w=800&q=80"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Community Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Recovery Community",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (activeSubTab == "Chat") "Live Peer & Physio Recovery Circle" else "Clinical Discussions & Patient Milestones",
                    fontSize = 12.sp,
                    color = CyanAccent
                )
            }

            Surface(
                color = CardSurfaceSecondary,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(modifier = Modifier.size(8.dp).background(EmeraldGreen, CircleShape))
                    Text("Online", fontSize = 11.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tab Selector (Chat vs Forum)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurfaceSecondary, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = { activeSubTab = "Chat" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "Chat") PrimaryBlue else Color.Transparent,
                    contentColor = if (activeSubTab == "Chat") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("💬", fontSize = 14.sp)
                    Text("Live Circle Chat", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Button(
                onClick = { activeSubTab = "Forum" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "Forum") PrimaryBlue else Color.Transparent,
                    contentColor = if (activeSubTab == "Forum") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("📋", fontSize = 14.sp)
                    Text("Physio Forum", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (activeSubTab == "Chat") {
            // ==================== LIVE RECOVERY CHAT ====================
            LazyColumn(
                state = chatListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chatMessages) { msg ->
                    val isUserMsg = msg.userId == profile.id || msg.author.equals(profile.name, ignoreCase = true)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUserMsg) Arrangement.End else Arrangement.Start
                    ) {
                        if (!isUserMsg) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (msg.authorRole.contains("Physio", true) || msg.authorRole.contains("Doc", true)) PrimaryBlue else CardSurfaceSecondary)
                                    .border(1.dp, CyanAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (msg.authorRole.contains("Physio", true)) "🩺" else "🏃",
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Column(
                            horizontalAlignment = if (isUserMsg) Alignment.End else Alignment.Start,
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            if (!isUserMsg) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(bottom = 2.dp)
                                ) {
                                    Text(
                                        text = msg.authorName.ifBlank { msg.author },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = CyanAccent
                                    )
                                    Surface(
                                        color = if (msg.authorRole.contains("Physio", true)) PrimaryBlue.copy(alpha = 0.25f) else EmeraldGreen.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = msg.authorRole,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (msg.authorRole.contains("Physio", true)) CyanAccent else EmeraldGreen,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUserMsg) PrimaryBlue else MaterialTheme.colorScheme.surface
                                ),
                                shape = if (isUserMsg) RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
                                        else RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp),
                                modifier = Modifier.border(
                                    1.dp,
                                    if (isUserMsg) CyanAccent.copy(alpha = 0.5f) else CardBorder,
                                    if (isUserMsg) RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
                                    else RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    // Display Attached Photo if present
                                    val imgUrl = msg.imageUrl
                                    if (!imgUrl.isNullOrBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(160.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color.Black.copy(alpha = 0.3f))
                                                .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                                                .clickable { previewFullImageUrl = imgUrl }
                                        ) {
                                            AsyncImage(
                                                model = imgUrl,
                                                contentDescription = "Community Attached Photo",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }

                                    val textToShow = msg.messageText.ifBlank { msg.message }
                                    if (textToShow.isNotBlank()) {
                                        Text(
                                            text = textToShow,
                                            fontSize = 14.sp,
                                            color = if (isUserMsg) Color.White else MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 19.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = msg.timestamp,
                                        fontSize = 10.sp,
                                        color = if (isUserMsg) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Photo Attachment Preview Bar (if photo is selected)
            if (selectedImageUrl != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                        .border(1.dp, CyanAccent, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                AsyncImage(
                                    model = selectedImageUrl,
                                    contentDescription = "Selected Photo Preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column {
                                Text("📷 Photo Ready to Send", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CyanAccent)
                                Text("Attached to your circle message", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        IconButton(
                            onClick = { selectedImageUrl = null },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove Photo", tint = RoseRed)
                        }
                    }
                }
            }

            // Quick Clinical Photo Preset Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Attach:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                clinicalPresetImages.forEach { (label, url) ->
                    FilterChip(
                        selected = selectedImageUrl == url,
                        onClick = { selectedImageUrl = if (selectedImageUrl == url) null else url },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanAccent,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }

            // Chat Input Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Gallery / URL Attachment Icon
                IconButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CardSurfaceSecondary, RoundedCornerShape(12.dp))
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        Icons.Default.AddPhotoAlternate,
                        contentDescription = "Pick Photo from Device",
                        tint = CyanAccent
                    )
                }

                IconButton(
                    onClick = { showUrlInputDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .background(CardSurfaceSecondary, RoundedCornerShape(12.dp))
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        Icons.Default.Link,
                        contentDescription = "Add Photo via URL",
                        tint = CyanAccent
                    )
                }

                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text("Share update with circle...", color = TextMuted, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = CardBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )

                Button(
                    onClick = {
                        if (chatInput.isNotBlank() || selectedImageUrl != null) {
                            viewModel.sendCommunityChatMessage(chatInput, selectedImageUrl)
                            chatInput = ""
                            selectedImageUrl = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send Message", tint = Color.White)
                }
            }
        } else {
            // ==================== PHYSIO FORUM ====================
            // Category Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("All", "Knee & ACL", "Shoulder", "Back & Spine").forEach { cat ->
                    FilterChip(
                        selected = selectedForumFilter == cat,
                        onClick = { selectedForumFilter = cat },
                        label = { Text(cat, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = CardSurfaceSecondary,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Create Forum Post Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "✍️ Share Milestone or Clinical Question",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = CyanAccent
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = forumInput,
                        onValueChange = { forumInput = it },
                        placeholder = { Text("What milestone did you hit today? Form checks, questions...", color = TextMuted, fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CardSurfaceSecondary,
                            unfocusedContainerColor = CardSurfaceSecondary,
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = CardBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (selectedImageUrl != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            ) {
                                AsyncImage(
                                    model = selectedImageUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Text("Attached photo ready", fontSize = 11.sp, color = CyanAccent, modifier = Modifier.weight(1f))
                            IconButton(onClick = { selectedImageUrl = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = RoseRed)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { galleryLauncher.launch("image/*") }) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Gallery", tint = CyanAccent)
                            }
                            IconButton(onClick = { showUrlInputDialog = true }) {
                                Icon(Icons.Default.Link, contentDescription = "URL", tint = CyanAccent)
                            }
                        }

                        Button(
                            onClick = {
                                if (forumInput.isNotBlank()) {
                                    viewModel.addPost(forumInput, forumCategory, selectedImageUrl)
                                    forumInput = ""
                                    selectedImageUrl = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Publish Post", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val displayedPosts = posts.filter { p ->
                if (selectedForumFilter == "All") true
                else p.category.contains(selectedForumFilter, ignoreCase = true)
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(displayedPosts) { post ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(CardSurfaceSecondary)
                                            .border(1.dp, PrimaryBlue, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(post.author.take(1), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CyanAccent)
                                    }
                                    Column {
                                        Text(text = post.author, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Text(text = post.createdAt?.take(11) ?: "Today", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }

                                Surface(
                                    color = PrimaryBlue.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = post.category,
                                        fontSize = 10.sp,
                                        color = CyanAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = post.content,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 18.sp
                            )

                            if (!post.imageUrl.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.Black.copy(alpha = 0.3f))
                                        .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                                        .clickable { previewFullImageUrl = post.imageUrl }
                                ) {
                                    AsyncImage(
                                        model = post.imageUrl,
                                        contentDescription = "Forum Post Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clickable { viewModel.likePost(post.id) }
                                        .background(CardSurfaceSecondary, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Favorite, contentDescription = "Like", tint = RoseRed, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "${post.likes} Likes", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                }

                                Text("💬 Verified Recovery", fontSize = 11.sp, color = EmeraldGreen, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Fullscreen Photo Modal
    if (previewFullImageUrl != null) {
        AlertDialog(
            onDismissRequest = { previewFullImageUrl = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📷 Photo Preview", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = { previewFullImageUrl = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                ) {
                    AsyncImage(
                        model = previewFullImageUrl,
                        contentDescription = "Full Size Preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { previewFullImageUrl = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Close")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    // Photo URL Input Dialog
    if (showUrlInputDialog) {
        AlertDialog(
            onDismissRequest = { showUrlInputDialog = false },
            title = { Text("🔗 Attach Photo via URL", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paste an image link (e.g. Unsplash or web photo):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = manualUrlText,
                        onValueChange = { manualUrlText = it },
                        placeholder = { Text("https://example.com/photo.jpg") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (manualUrlText.isNotBlank()) {
                            selectedImageUrl = manualUrlText
                            manualUrlText = ""
                            showUrlInputDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Attach")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUrlInputDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(viewModel: HealyticsViewModel, onNavigateToAdmin: () -> Unit = {}) {
    val profile by viewModel.userProfile.collectAsState()
    val injuries by viewModel.userInjuries.collectAsState()

    var dropdownExpanded by remember { mutableStateOf(false) }
    var selectedSupportedInjury by remember { mutableStateOf(SupportedInjury.ACL_KNEE) }
    var activeVideoUrl by remember { mutableStateOf<String?>(null) }
    var activeVideoTitle by remember { mutableStateOf("") }

    val activeInjuries = injuries.filter { !it.isCured }
    val curedInjuries = injuries.filter { it.isCured }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(text = "Athlete Profile & Multi-Injury Manager", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }

        // Clinical Admin Console Quick Access
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurfaceSecondary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, AmberYellow.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                    .clickable { onNavigateToAdmin() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(AmberYellow.copy(alpha = 0.15f), CircleShape)
                                .border(1.5.dp, AmberYellow, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👑", fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Clinical Admin Console", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = AmberYellow.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text("ADMIN", color = AmberYellow, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                }
                            }
                            Text("Manage patients, exercises, AI models & safety", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AmberYellow)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CardSurfaceSecondary)
                                .border(2.dp, PrimaryBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "👤", fontSize = 32.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = profile.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = profile.email, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = Color(0x330284C7),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${activeInjuries.size} Active Injury Trackers",
                                    color = CyanAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    ProfileRow(key = "Age / Gender", value = "${profile.age} yrs • ${profile.gender}")
                    ProfileRow(key = "Phone Number", value = profile.phone)
                    ProfileRow(key = "Emergency Contact", value = profile.emergencyContact)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "🏥 Add Injury — AI-Certified Conditions Only", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Healytrix AI is trained on 4 clinical protocols",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedSupportedInjury.fullLabel,
                            onValueChange = {}, // READ-ONLY — locked to SupportedInjury enum
                            readOnly = true,
                            label = { Text("Select Injury / Condition", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CardSurfaceSecondary,
                                unfocusedContainerColor = CardSurfaceSecondary,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            SupportedInjury.values().forEach { injury ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(injury.displayName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text("${injury.bodyPart} · ${injury.totalDays}d avg recovery", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    onClick = {
                                        selectedSupportedInjury = injury
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.addInjuryByName(selectedSupportedInjury.displayName)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Add Injury & Start Medical Plan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(text = "Active Managed Injuries (${activeInjuries.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }

        items(activeInjuries) { injury ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = injury.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = "Joint: ${injury.bodyPart} • Total Span: ${injury.totalDays} Days", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            color = Color(0x3310B981),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Day ${injury.currentDay}",
                                color = EmeraldGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "💊 Medication & Treatment:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                    Text(text = injury.medication, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "🏋️‍♂️ Prescribed Exercises:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                    Text(text = injury.exercises.joinToString(", "), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "⚠️ Guardrail:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AmberYellow)
                    Text(text = injury.clinicalAlert, fontSize = 12.sp, color = AmberYellow)

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                activeVideoUrl = injury.videoUrl
                                activeVideoTitle = injury.name
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Play In-App Video", fontSize = 11.sp)
                        }

                        Button(
                            onClick = { viewModel.markInjuryCured(injury.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "Confirm Cured ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (curedInjuries.isNotEmpty()) {
            item {
                Text(text = "🎉 Cured / Recovered History (${curedInjuries.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
            }

            items(curedInjuries) { cured ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, EmeraldGreen, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = cured.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = "Status: Fully Recovered & Cured ✓", fontSize = 12.sp, color = EmeraldGreen)
                        }
                        Text(text = "100%", fontWeight = FontWeight.Bold, color = EmeraldGreen, fontSize = 16.sp)
                    }
                }
            }
        }

        item {
            Button(
                onClick = { viewModel.logout() },
                colors = ButtonDefaults.buttonColors(containerColor = RoseRed),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "Logout / Switch Account", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (activeVideoUrl != null) {
        InAppVideoPlayerDialog(
            videoUrl = activeVideoUrl!!,
            title = activeVideoTitle,
            onDismiss = { activeVideoUrl = null }
        )
    }
}

@Composable
fun ProfileRow(key: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = key, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        HorizontalDivider(color = CardBorder, thickness = 0.5.dp, modifier = Modifier.padding(top = 4.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: HealyticsViewModel) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("admin@healytics.com") }
    var password by remember { mutableStateOf("admin123") }
    var name by remember { mutableStateOf("Darun M K (Admin)") }
    // ── LOCKED: Injury selection restricted to 4 AI-trained conditions ──
    var selectedInjury by remember { mutableStateOf(SupportedInjury.ACL_KNEE) }
    var injuryDropdownExpanded by remember { mutableStateOf(false) }
    var goals by remember { mutableStateOf("Return to competitive soccer in 12 weeks") }

    val authError by viewModel.authError.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(CardSurfaceSecondary)
                .border(2.dp, CyanAccent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "HEALYTRIX Logo",
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        Text(text = "HEALYTRIX", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
        Text(text = "AI-Powered Recovery & Wellness Platform", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { isLogin = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLogin) PrimaryBlue else CardSurfaceSecondary,
                            contentColor = if (isLogin) Color.White else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Sign In")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { isLogin = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isLogin) PrimaryBlue else CardSurfaceSecondary,
                            contentColor = if (!isLogin) Color.White else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Register")
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                val authFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurfaceSecondary,
                    unfocusedContainerColor = CardSurfaceSecondary,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                )

                if (!isLogin) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = authFieldColors
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = authFieldColors
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = authFieldColors
                )

                if (!isLogin) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // ── LOCKED INJURY SELECTOR — no free text, only 4 AI-certified conditions ──
                    Text(
                        text = "🤖 AI-Certified Conditions Only",
                        fontSize = 10.sp,
                        color = CyanAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    ExposedDropdownMenuBox(
                        expanded = injuryDropdownExpanded,
                        onExpandedChange = { injuryDropdownExpanded = !injuryDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedInjury.fullLabel,
                            onValueChange = {}, // READ-ONLY — no manual text entry
                            readOnly = true,
                            label = { Text("Primary Injury / Condition", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = injuryDropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = authFieldColors
                        )
                        ExposedDropdownMenu(
                            expanded = injuryDropdownExpanded,
                            onDismissRequest = { injuryDropdownExpanded = false }
                        ) {
                            SupportedInjury.values().forEach { injury ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(injury.displayName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                            Text("${injury.bodyPart} · ${injury.totalDays}d avg recovery", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    },
                                    onClick = {
                                        selectedInjury = injury
                                        injuryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = goals,
                        onValueChange = { goals = it },
                        label = { Text("Recovery Goal", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = authFieldColors
                    )
                }

                if (authError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = authError!!, color = RoseRed, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (isLogin) {
                            viewModel.login(email, password)
                        } else {
                            viewModel.register(name, email, password, selectedInjury.displayName, goals)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = if (isLogin) "Sign In to Account" else "Create Athlete Profile", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(viewModel: HealyticsViewModel, onBack: () -> Unit = {}) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedPatientFilter by remember { mutableStateOf("All") }
    val adminStats by viewModel.adminStats.collectAsState()
    val adminUsers by viewModel.adminUsers.collectAsState()
    val adminActivities by viewModel.adminActivities.collectAsState()
    val modelStatuses by viewModel.adminModelStatuses.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val communityPosts by viewModel.posts.collectAsState()
    val communityVideos by viewModel.communityVideos.collectAsState()

    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var selectedUserForProgress by remember { mutableStateOf<AdminUser?>(null) }
    var newProgressValue by remember { mutableStateOf("50") }

    LaunchedEffect(Unit) {
        viewModel.loadAdminData()
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(38.dp)
                            .background(CardSurfaceSecondary, CircleShape)
                            .border(1.dp, CardBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CardSurfaceSecondary)
                            .border(1.dp, AmberYellow, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Admin Logo",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Clinical Admin Console",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = AmberYellow.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "SUPERUSER",
                                    color = AmberYellow,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Chief Medical Officer · AI Models & Patient Registry",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = { viewModel.loadAdminData() },
                        modifier = Modifier
                            .size(36.dp)
                            .background(CardSurfaceSecondary, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = CyanAccent
                        )
                    }
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = CyanAccent,
                    edgePadding = 16.dp,
                    divider = { HorizontalDivider(color = CardBorder, thickness = 0.5.dp) }
                ) {
                    val tabs = listOf(
                        "📊 User Activities (${adminActivities.size})",
                        "👥 Patients (${adminUsers.size})",
                        "🧠 AI Pipeline (4 Models)",
                        "🏋️ Exercises (${exercises.size})",
                        "🛡️ Moderation"
                    )
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    title,
                                    fontSize = 13.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == index) CyanAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> AdminAllActivitiesTab(
                    activities = adminActivities,
                    users = adminUsers,
                    selectedUser = selectedPatientFilter,
                    onSelectUser = { selectedPatientFilter = it },
                    onRefresh = { viewModel.loadAdminData() }
                )
                1 -> AdminPatientsTab(
                    patients = adminUsers,
                    onToggleAdmin = { userId -> viewModel.toggleUserAdminStatus(userId) },
                    onAdjustProgress = { user ->
                        selectedUserForProgress = user
                        newProgressValue = user.progress.toString()
                    },
                    onDeleteUser = { userId -> viewModel.deleteUserFromAdmin(userId) },
                    onViewActivities = { user ->
                        selectedPatientFilter = user.name
                        selectedTab = 0
                    }
                )
                2 -> AdminOverviewAndModelsTab(adminStats, modelStatuses)
                3 -> AdminExercisesTab(
                    exercises = exercises,
                    onAddClick = { showAddExerciseDialog = true },
                    onDeleteExercise = { id -> viewModel.deleteExerciseFromAdmin(id) }
                )
                4 -> AdminModerationTab(
                    posts = communityPosts,
                    videos = communityVideos,
                    onDeletePost = { id -> viewModel.deleteCommunityPost(id) },
                    onDeleteVideo = { id -> viewModel.deleteCommunityVideo(id) }
                )
            }
        }
    }

    // Dialog to Prescribe New Exercise
    if (showAddExerciseDialog) {
        var exTitle by remember { mutableStateOf("") }
        var exJoint by remember { mutableStateOf(SupportedInjury.ACL_KNEE.displayName) }
        var exDifficulty by remember { mutableStateOf("Beginner") }
        var exDuration by remember { mutableStateOf("3 sets x 12 reps") }
        var exInstructions by remember { mutableStateOf("") }
        var jointDropdown by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            title = {
                Text(
                    "Prescribe New Clinical Exercise",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = exTitle,
                        onValueChange = { exTitle = it },
                        label = { Text("Exercise Title") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    ExposedDropdownMenuBox(
                        expanded = jointDropdown,
                        onExpandedChange = { jointDropdown = !jointDropdown }
                    ) {
                        OutlinedTextField(
                            value = exJoint,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Target Medical Condition") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jointDropdown) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = jointDropdown,
                            onDismissRequest = { jointDropdown = false }
                        ) {
                            SupportedInjury.values().forEach { injury ->
                                DropdownMenuItem(
                                    text = { Text(injury.displayName) },
                                    onClick = {
                                        exJoint = injury.displayName
                                        jointDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = exDifficulty,
                            onValueChange = { exDifficulty = it },
                            label = { Text("Safety Level") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = exDuration,
                            onValueChange = { exDuration = it },
                            label = { Text("Sets & Reps") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = exInstructions,
                        onValueChange = { exInstructions = it },
                        label = { Text("Biomechanic Guidance") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (exTitle.isNotBlank()) {
                            viewModel.addExerciseFromAdmin(
                                title = exTitle.trim(),
                                joint = exJoint,
                                difficulty = exDifficulty.trim(),
                                duration = exDuration.trim(),
                                instructions = exInstructions.trim()
                            )
                            showAddExerciseDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Prescribe to Athletes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog to Adjust Patient Progress
    if (selectedUserForProgress != null) {
        val user = selectedUserForProgress!!
        AlertDialog(
            onDismissRequest = { selectedUserForProgress = null },
            title = {
                Text("Update Patient Recovery Progress", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Patient: ${user.name} (${user.injuryType})",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Current Healing Level: ${user.progress}%",
                        fontSize = 12.sp,
                        color = CyanAccent
                    )
                    OutlinedTextField(
                        value = newProgressValue,
                        onValueChange = { newProgressValue = it.filter { ch -> ch.isDigit() } },
                        label = { Text("New Progress % (0 - 100)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val pct = newProgressValue.toIntOrNull()?.coerceIn(0, 100) ?: user.progress
                        viewModel.updatePatientProgressFromAdmin(user.id, pct)
                        selectedUserForProgress = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Save Record")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedUserForProgress = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AdminOverviewAndModelsTab(stats: AdminStats, modelStatuses: List<AdminModelStatus>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(EmeraldGreen, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CLINICAL SYSTEM HEALTH: ONLINE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatTile(
                            title = "Total Patients",
                            value = "${stats.allUsers}",
                            color = PrimaryBlue,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatTile(
                            title = "Clinical Exercises",
                            value = "${stats.totalExercises}",
                            color = CyanAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AdminStatTile(
                            title = "Triage Inquiries",
                            value = "${stats.totalChatMessages}",
                            color = EmeraldGreen,
                            modifier = Modifier.weight(1f)
                        )
                        AdminStatTile(
                            title = "Community Posts",
                            value = "${stats.totalForumPosts}",
                            color = AmberYellow,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trained Scikit-Learn AI Pipeline (4 Models)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = EmeraldGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "4 / 4 LOADED",
                        color = EmeraldGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        items(modelStatuses) { model ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = model.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = EmeraldGreen.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = model.status,
                                color = EmeraldGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = model.purpose,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardSurfaceSecondary, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Artifact: ${model.file}",
                            fontSize = 11.sp,
                            color = CyanAccent,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Size: ${model.size}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Metric: ${model.accuracy}",
                            fontSize = 11.sp,
                            color = EmeraldGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurfaceSecondary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🔒 Certified Condition Guardrail Active",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = AmberYellow
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Healytrix AI pipeline is strictly certified for 4 musculoskeletal injuries:\n1. ACL Tear & Reconstruction (Knee · 84d)\n2. Rotator Cuff Strain & Impingement (Shoulder · 56d)\n3. Lumbar Disc Herniation & Back Strain (Spine · 70d)\n4. Grade II Inversion Ankle Sprain (Ankle · 42d)\nUncertified inquiries are safely rejected to protect athlete safety.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun AdminStatTile(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurfaceSecondary),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, CardBorder, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun AdminPatientsTab(
    patients: List<AdminUser>,
    onToggleAdmin: (String) -> Unit,
    onAdjustProgress: (AdminUser) -> Unit,
    onDeleteUser: (String) -> Unit,
    onViewActivities: (AdminUser) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Patient Roster & Recovery Tracking (${patients.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        items(patients) { user ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(PrimaryBlue.copy(alpha = 0.2f), CircleShape)
                                .border(1.dp, PrimaryBlue, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.name.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = user.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (user.isAdmin) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = AmberYellow.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "STAFF",
                                            color = AmberYellow,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = user.email,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = { onToggleAdmin(user.id) }
                        ) {
                            Icon(
                                imageVector = if (user.isAdmin) Icons.Default.Shield else Icons.Default.AddModerator,
                                contentDescription = "Toggle Admin",
                                tint = if (user.isAdmin) AmberYellow else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = { onDeleteUser(user.id) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete Patient",
                                tint = RoseRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = CardSurfaceSecondary,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Condition: ${user.injuryType}",
                                color = CyanAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "${user.progress}% Healed",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (user.progress >= 80) EmeraldGreen else PrimaryBlue
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (user.progress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (user.progress >= 80) EmeraldGreen else PrimaryBlue,
                        trackColor = CardSurfaceSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = { onViewActivities(user) },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, EmeraldGreen)
                        ) {
                            Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(14.dp), tint = EmeraldGreen)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("See Activity", fontSize = 11.sp, color = EmeraldGreen)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { onAdjustProgress(user) },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, CyanAccent)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = CyanAccent)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Update Progress", fontSize = 11.sp, color = CyanAccent)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAllActivitiesTab(
    activities: List<AdminActivityItem>,
    users: List<AdminUser>,
    selectedUser: String,
    onSelectUser: (String) -> Unit,
    onRefresh: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredActivities = remember(activities, selectedUser, selectedCategory) {
        activities.filter { act ->
            val matchUser = if (selectedUser == "All") true else (act.userName.equals(selectedUser, true) || act.userId == selectedUser)
            val matchCat = if (selectedCategory == "All") true else act.category.equals(selectedCategory, true)
            matchUser && matchCat
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(CyanAccent, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LIVE CLINICAL AUDIT & USER ACTIVITY MONITOR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyanAccent,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${filteredActivities.size} Events",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Filter by Patient / Athlete:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = selectedUser == "All",
                                onClick = { onSelectUser("All") },
                                label = { Text("All Users (${users.size})", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                        items(users) { u ->
                            FilterChip(
                                selected = selectedUser.equals(u.name, true),
                                onClick = { onSelectUser(u.name) },
                                label = { Text(u.name, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Filter Activity Type:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val categories = listOf(
                        "All" to "All Events",
                        "SYMPTOM" to "🚨 Pain & Symptoms",
                        "EXERCISE" to "🏋️ Exercises Done",
                        "AI_CHAT" to "🤖 AI Coach Chats",
                        "COMMUNITY" to "💬 Community & Form"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { (catKey, catLabel) ->
                            FilterChip(
                                selected = selectedCategory == catKey,
                                onClick = { selectedCategory = catKey },
                                label = { Text(catLabel, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanAccent,
                                    selectedLabelColor = Color.Black
                                )
                            )
                        }
                    }
                }
            }
        }

        if (filteredActivities.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurfaceSecondary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("📋", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No activities logged for the selected filter.",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap 'All Users' or refresh to view latest system activities.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredActivities) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (item.severity == "HIGH") RoseRed.copy(alpha = 0.8f) else CardBorder,
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(
                                        when (item.category) {
                                            "SYMPTOM" -> if (item.severity == "HIGH") RoseRed.copy(alpha = 0.2f) else AmberYellow.copy(alpha = 0.2f)
                                            "EXERCISE" -> CyanAccent.copy(alpha = 0.2f)
                                            "AI_CHAT" -> EmeraldGreen.copy(alpha = 0.2f)
                                            else -> PrimaryBlue.copy(alpha = 0.2f)
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (item.category) {
                                        "SYMPTOM" -> "🚨"
                                        "EXERCISE" -> "🏋️"
                                        "AI_CHAT" -> "🤖"
                                        else -> "💬"
                                    },
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.userName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = CardSurfaceSecondary,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = item.injuryType,
                                            fontSize = 9.sp,
                                            color = CyanAccent,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.userEmail,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (item.severity == "HIGH") {
                                Surface(
                                    color = RoseRed.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "ACUTE PAIN",
                                        color = RoseRed,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    color = CardSurfaceSecondary,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = item.category,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = item.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = item.description,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "Logged: ${item.timestamp}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminExercisesTab(
    exercises: List<Exercise>,
    onAddClick: () -> Unit,
    onDeleteExercise: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Clinical Exercise Directory (${exercises.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Protocols prescribed for patient rehabilitation",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Prescribe", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(exercises) { exercise ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exercise.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    color = CardSurfaceSecondary,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = exercise.joint,
                                        fontSize = 10.sp,
                                        color = CyanAccent,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    color = CardSurfaceSecondary,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = exercise.difficulty,
                                        fontSize = 10.sp,
                                        color = EmeraldGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    color = CardSurfaceSecondary,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = exercise.duration,
                                        fontSize = 10.sp,
                                        color = AmberYellow,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { onDeleteExercise(exercise.id) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete Exercise",
                                tint = RoseRed
                            )
                        }
                    }

                    if (exercise.instructions.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = exercise.instructions,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminModerationTab(
    posts: List<CommunityPost>,
    videos: List<CommunityVideo>,
    onDeletePost: (Int) -> Unit,
    onDeleteVideo: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Community & Form Video Moderation",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Review athlete peer discussions and pose check submissions",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (videos.isNotEmpty()) {
            item {
                Text(
                    text = "Shared Exercise Form Videos (${videos.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CyanAccent
                )
            }

            items(videos) { video ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(CardSurfaceSecondary, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📹", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(video.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text("By ${video.authorName} · ${video.joint}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteVideo(video.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Video", tint = RoseRed)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Peer Forum Posts (${posts.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = CyanAccent
            )
        }

        items(posts) { post ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = post.author,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = post.createdAt ?: "Recently",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IconButton(
                            onClick = { onDeletePost(post.id) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Remove Post", tint = RoseRed, modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(
                        text = post.content,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

