package com.healytics.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.healytics.app.R
import com.healytics.app.ui.HealyticsViewModel
import com.healytics.app.ui.screens.*
import com.healytics.app.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: HealyticsViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            HealytrixTheme(isDark = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel)
                }
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : Screen("dashboard", "Overview", Icons.Default.Home)
    object Exercises : Screen("exercises", "Exercises", Icons.Default.FitnessCenter)
    object Coach : Screen("coach", "AI Coach", Icons.Default.Psychology)
    object Progress : Screen("progress", "Symptoms", Icons.Default.Timeline)
    object Community : Screen("community", "Community", Icons.Default.Forum)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Admin : Screen("admin", "Admin", Icons.Default.AdminPanelSettings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: HealyticsViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val userInjuries by viewModel.userInjuries.collectAsState()
    val selectedInjuryId by viewModel.selectedInjuryId.collectAsState()

    if (!isLoggedIn) {
        AuthScreen(viewModel)
    } else {
        val navController = rememberNavController()
        val items = listOf(
            Screen.Dashboard,
            Screen.Exercises,
            Screen.Coach,
            Screen.Progress,
            Screen.Community,
            Screen.Profile
        )

        val activeInjuries = userInjuries.filter { !it.isCured }

        Scaffold(
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CardSurfaceSecondary)
                                        .border(1.5.dp, CyanAccent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.app_logo),
                                        contentDescription = "HEALYTRIX Logo",
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column {
                                    Text(
                                        text = "HEALYTRIX",
                                        fontSize = 17.sp,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Recovery & Wellness",
                                        fontSize = 10.sp,
                                        color = CyanAccent,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                                    )
                                }
                            }
                        },
                        actions = {
                            val isAdmin by viewModel.isAdmin.collectAsState()
                            if (isAdmin) {
                                IconButton(onClick = { navController.navigate(Screen.Admin.route) }) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = "Clinical Admin Console",
                                        tint = AmberYellow
                                    )
                                }
                            }
                            Surface(
                                color = CardSurfaceSecondary,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .border(1.dp, CardBorder, androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("🔥", fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("14d", fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = AmberYellow)
                                }
                            }
                            IconButton(onClick = { viewModel.toggleTheme() }) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Dark/Light Mode",
                                    tint = CyanAccent
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )

                    if (activeInjuries.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Active Tracker: ", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(activeInjuries) { injury ->
                                    FilterChip(
                                        selected = selectedInjuryId == injury.id,
                                        onClick = { viewModel.selectInjury(injury.id) },
                                        label = { Text(injury.name, fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = CardSurfaceSecondary,
                                            labelColor = MaterialTheme.colorScheme.onSurface,
                                            selectedContainerColor = PrimaryBlue,
                                            selectedLabelColor = Color.White
                                        ),
                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = CardBorder, thickness = 0.5.dp)
                }
            },
            bottomBar = {
                Column {
                    HorizontalDivider(color = CardBorder, thickness = 0.5.dp)
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp
                    ) {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = navBackStackEntry?.destination?.route

                        items.forEach { screen ->
                            val isSelected = currentRoute == screen.route
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        screen.icon,
                                        contentDescription = screen.title,
                                        tint = if (isSelected) CyanAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                label = {
                                    Text(
                                        screen.title,
                                        fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal,
                                        fontSize = 11.sp
                                    )
                                },
                                selected = isSelected,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CyanAccent,
                                    selectedTextColor = CyanAccent,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = PrimaryBlue.copy(alpha = 0.18f)
                                ),
                                onClick = {
                                    if (currentRoute != screen.route) {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Dashboard.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Dashboard.route) { DashboardScreen(viewModel) }
                composable(Screen.Exercises.route) { ExercisesScreen(viewModel) }
                composable(Screen.Coach.route) { CoachScreen(viewModel) }
                composable(Screen.Progress.route) { ProgressScreen(viewModel) }
                composable(Screen.Community.route) { CommunityScreen(viewModel) }
                composable(Screen.Profile.route) {
                    ProfileScreen(
                        viewModel = viewModel,
                        onNavigateToAdmin = { navController.navigate(Screen.Admin.route) }
                    )
                }
                composable(Screen.Admin.route) {
                    AdminPanelScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
