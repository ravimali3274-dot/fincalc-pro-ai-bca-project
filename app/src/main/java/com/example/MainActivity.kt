package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.db.AppDatabase
import com.example.data.repository.FinanceRepository
import com.example.ui.FinanceViewModel
import com.example.ui.FinanceViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.FinBackground
import com.example.ui.theme.FinPrimary
import com.example.ui.theme.FinSecondary
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()

        // Init databases + repo singletons (Simple, decoupled architecture)
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = FinanceRepository(database.historyDao(), database.budgetDao())
        
        val viewModelFactory = FinanceViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[FinanceViewModel::class.java]

        setContent {
            val isDarkTheme by viewModel.isDarkMode.collectAsState()
            
            MyApplicationTheme(darkTheme = isDarkTheme) {
                MainAppScaffold(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppScaffold(viewModel: FinanceViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Verify if bottom bar is required (hide on calculator workspace and splash screen)
    val showBottomBar = currentRoute != "calculator/{calcId}" && currentRoute != "splash"

    val navigationItems = listOf(
        NavigationItem("dashboard", "Home", Icons.Default.Dashboard),
        NavigationItem("chat", "AI Advice", Icons.Default.AutoAwesome),
        NavigationItem("budget", "Ledger", Icons.Default.AccountBalance),
        NavigationItem("history", "History", Icons.Default.History),
        NavigationItem("settings", "Settings", Icons.Default.Settings)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = FinBackground,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = FinBackground,
                    contentColor = TextPrimary,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .drawBehind {
                            // Immersive UI top micro-border
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                ) {
                    navigationItems.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo("dashboard") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (isSelected) FinPrimary else TextSecondary.copy(alpha = 0.40f)
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    color = if (isSelected) FinPrimary else TextSecondary.copy(alpha = 0.40f),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = FinPrimary.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(
                if (showBottomBar) innerPadding else PaddingValues(0.dp)
            )
        ) {
            composable("splash") {
                SplashScreen(
                    onSplashComplete = {
                        navController.navigate("dashboard") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                )
            }

            composable("dashboard") {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToCalculator = { calcId ->
                        navController.navigate("calculator/$calcId")
                    }
                )
            }
            
            composable("chat") {
                ChatScreen(viewModel = viewModel)
            }
            
            composable("budget") {
                BudgetScreen(viewModel = viewModel)
            }
            
            composable("history") {
                HistoryScreen(
                    viewModel = viewModel,
                    onNavigateToCalculator = { calcId ->
                        navController.navigate("calculator/$calcId")
                    }
                )
            }
            
            composable("settings") {
                SettingsScreen(viewModel = viewModel)
            }

            composable(
                route = "calculator/{calcId}",
                arguments = listOf(navArgument("calcId") { type = NavType.StringType })
            ) { backStackEntry ->
                val calcId = backStackEntry.arguments?.getString("calcId") ?: "sip"
                CalculatorScreen(
                    calcId = calcId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
