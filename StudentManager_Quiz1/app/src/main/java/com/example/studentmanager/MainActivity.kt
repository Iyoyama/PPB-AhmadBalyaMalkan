package com.example.studentmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studentmanager.data.StudentViewModel
import com.example.studentmanager.ui.navigation.Routes
import com.example.studentmanager.ui.screens.splash.SplashScreen
import com.example.studentmanager.ui.screens.studentform.StudentFormScreen
import com.example.studentmanager.ui.screens.studentlist.StudentListScreen
import com.example.studentmanager.ui.theme.StudentManagerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudentManagerTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StudentManagerApp()
                }
            }
        }
    }
}

@Composable
fun StudentManagerApp() {
    val appNavController = rememberNavController()
    val sharedViewModel: StudentViewModel = viewModel()

    NavHost(navController = appNavController, startDestination = Routes.SPLASH_SCREEN) {
        composable(Routes.SPLASH_SCREEN) {
            SplashScreen(onSplashFinished = {
                appNavController.navigate(Routes.LIST_SCREEN) {
                    popUpTo(Routes.SPLASH_SCREEN) { inclusive = true }
                }
            })
        }
        composable(Routes.LIST_SCREEN) {
            StudentListScreen(
                studentVM = sharedViewModel,
                onAddClick = { appNavController.navigate(Routes.ADD_SCREEN) },
                onEditClick = { uid -> appNavController.navigate(Routes.editStudent(uid)) }
            )
        }
        composable(Routes.ADD_SCREEN) {
            StudentFormScreen(
                studentVM = sharedViewModel,
                uid = null,
                onFinish = { appNavController.popBackStack() }
            )
        }
        composable(
            route = Routes.EDIT_SCREEN,
            arguments = listOf(navArgument("uid") { type = NavType.StringType })
        ) { entry ->
            StudentFormScreen(
                studentVM = sharedViewModel,
                uid = entry.arguments?.getString("uid"),
                onFinish = { appNavController.popBackStack() }
            )
        }
    }
}
