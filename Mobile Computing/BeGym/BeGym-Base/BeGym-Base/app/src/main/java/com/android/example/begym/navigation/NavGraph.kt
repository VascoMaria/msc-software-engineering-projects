package com.android.example.begym.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.android.example.begym.ui.screens.BeGymTopAppBar
import com.android.example.begym.ui.screens.BeGymUiState
import com.android.example.begym.ui.screens.HomeScreen
import com.android.example.begym.ui.screens.LoginScreen
import com.android.example.begym.ui.screens.ProfileScreen
import com.android.example.begym.ui.screens.RecordsScreen
import com.android.example.begym.ui.screens.SignUpScreen
import com.android.example.begym.ui.screens.TopRecordsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavGraph(navController: NavHostController, beGymData: BeGymUiState.Success){
    NavHost(
        navController = navController,
        startDestination = Screens.Login.route
    ) {
        composable(route = Screens.Login.route){
            val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
            Scaffold(
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                topBar = { BeGymTopAppBar(scrollBehavior = scrollBehavior) }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                ) {
                    LoginScreen(navController = navController, data = beGymData)
                }
            }
        }
        composable(route = Screens.BeGym.route+ "?username={username}"){ navBackStack ->
            //extracting the argument
            val usernameShow: String = navBackStack.arguments?.getString("username")!!
            //launching screen
            LaunchHomeScreen(navController, beGymData, usernameShow)
        }
        composable(route = Screens.Signup.route){
            val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
            Scaffold(
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                topBar = { BeGymTopAppBar(scrollBehavior = scrollBehavior) }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                ) {
                    SignUpScreen(navController = navController, data = beGymData)
                }
            }
        }
        composable(route = Screens.Profile.route+ "?username={username}"){ navBackStack ->
            //extracting the argument
            val usernameShow: String = navBackStack.arguments?.getString("username")!!
            //launching screen
            val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
            Scaffold(
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                topBar = { BeGymTopAppBar(scrollBehavior = scrollBehavior) }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                ) {
                    ProfileScreen(
                        navController = navController, data = beGymData,
                        username = usernameShow
                    )
                }
            }
        }

        composable(route = Screens.Records.route+ "?username={username}"){ navBackStack ->
            //extracting the argument
            val usernameShow: String = navBackStack.arguments?.getString("username")!!
            //launching screen
            val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
            Scaffold(
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                topBar = { BeGymTopAppBar(scrollBehavior = scrollBehavior) }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                ) {
                    RecordsScreen(
                        navController = navController, data = beGymData,
                        username = usernameShow
                    )
                }
            }
        }

        composable(route = Screens.TopRecords.route+ "?username={username}"){ navBackStack ->
            //extracting the argument
            val usernameShow: String = navBackStack.arguments?.getString("username")!!
            //launching screen
            val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
            Scaffold(
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                topBar = { BeGymTopAppBar(scrollBehavior = scrollBehavior) }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it)
                ) {
                    TopRecordsScreen(
                        navController = navController, data = beGymData,
                        username = usernameShow
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchHomeScreen(navController: NavHostController, data: BeGymUiState.Success, username: String) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { BeGymTopAppBar(scrollBehavior = scrollBehavior) }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) {
            HomeScreen(navController = navController, data = data, username = username)
        }
    }
}