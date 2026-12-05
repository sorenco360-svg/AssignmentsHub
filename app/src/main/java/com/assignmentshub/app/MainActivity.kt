package com.assignmentshub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.assignmentshub.app.auth.AuthManager
import com.assignmentshub.app.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AssignmentsHubTheme { App() }
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "Home", Icons.Filled.Home),
    Tab("downloads", "Downloads", Icons.Filled.Download),
    Tab("profile", "Profile", Icons.Filled.Person),
)

@Composable
fun App() {
    val ctx = LocalContext.current
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val snackbar = remember { SnackbarHostState() }
    val showBar = route != null && route != "login" && !route.startsWith("detail")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        val selected = if (tab.route == "home") route != "downloads" && route != "profile" else route == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo("home") { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = if (AuthManager.isSignedIn(ctx)) "home" else "login",
            modifier = Modifier.padding(inner),
        ) {
            composable("login") {
                LoginScreen(onSignedIn = {
                    nav.navigate("home") { popUpTo("login") { inclusive = true } }
                })
            }
            composable("home") { HomeScreen(onInstitute = { nav.navigate("institute/$it") }) }
            composable("institute/{id}") { e ->
                val id = e.arguments?.getString("id") ?: return@composable
                InstituteScreen(id, onBack = { nav.popBackStack() }, onCourse = { nav.navigate("course/$id/$it") })
            }
            composable("course/{iid}/{code}") { e ->
                val iid = e.arguments?.getString("iid") ?: return@composable
                val code = e.arguments?.getString("code") ?: return@composable
                SubjectsScreen(iid, code, onBack = { nav.popBackStack() }, onSubject = { nav.navigate("subject/$it") })
            }
            composable("subject/{code}") { e ->
                val code = e.arguments?.getString("code") ?: return@composable
                AssignmentsScreen(code, onBack = { nav.popBackStack() }, onOpen = { nav.navigate("detail/$it") }, snackbar = snackbar)
            }
            composable("detail/{id}") { e ->
                val id = e.arguments?.getString("id") ?: return@composable
                DetailScreen(id, onBack = { nav.popBackStack() }, onDownloaded = {
                    nav.navigate("downloads") { popUpTo("home") { inclusive = false } }
                })
            }
            composable("downloads") { DownloadsScreen() }
            composable("profile") {
                ProfileScreen(onSignedOut = {
                    nav.navigate("login") { popUpTo(nav.graph.id) { inclusive = true } }
                })
            }
        }
    }
}
