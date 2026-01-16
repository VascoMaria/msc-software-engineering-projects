package com.example.diceroller.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import com.example.diceroller.BusinessCard
import com.example.diceroller.Dice3
import com.example.diceroller.Dice4
import com.example.diceroller.Dice5
import com.example.diceroller.Dice6
import com.example.diceroller.DiceResult
import com.example.diceroller.DiceWithButtonAndImage
@Composable
fun NavGraph (navController: NavHostController){
    NavHost(
        navController = navController,
        startDestination = Screens.Roll.route)
    {
        composable(route = Screens.Roll.route) {
            // This screen doesn't need any content as it's only for navigation
        }
        composable(route = Screens.DiceResult.route + "?result={result}") { navBackStack ->
            // Extract the result from the navigation argument
            val result = navBackStack.arguments?.getString("result")?.toIntOrNull() ?: 1
            when (result) {
                1 -> BusinessCard(navController = navController)
                2 -> DiceResult(navController = navController, resultShow = result)
                3 -> Dice3(navController = navController, resultShow = result)
                4 -> Dice4(navController = navController)
                5 -> Dice5(navController = navController, resultShow = result)
                6 -> Dice6(navController = navController, resultShow = result)
            }
        }


        composable(route = Screens.Roll.route){
            DiceWithButtonAndImage(navController = navController)
        }
        composable(route = Screens.Roll.route+ "?result={result}"){ navBackStack ->
            //extracting the argument
            var resultShow: Int = navBackStack.arguments?.getString("result")?.toIntOrNull()?:1
            DiceWithButtonAndImage(navController = navController, resultShow = resultShow)
        }

        composable(route = Screens.DiceResult.route+ "?result={result}"){ navBackStack ->
            //extracting the argument
            var resultShow: Int = navBackStack.arguments?.getString("result")?.toIntOrNull()?:1
            DiceResult(navController = navController, resultShow = resultShow)
        }
        composable(route = Screens.Dice3.route+ "?result={result}"){ navBackStack ->
            //extracting the argument
            var resultShow: Int = navBackStack.arguments?.getString("result")?.toIntOrNull()?:1
            Dice3(navController = navController, resultShow = resultShow)
        }

        composable(route = Screens.Dice5.route+ "?result={result}"){ navBackStack ->
            //extracting the argument
            var resultShow: Int = navBackStack.arguments?.getString("result")?.toIntOrNull()?:5
            Dice5(navController = navController, resultShow = resultShow)
        }

        composable(route = Screens.Dice6.route+ "?result={result}"){ navBackStack ->
            //extracting the argument
            var resultShow: Int = navBackStack.arguments?.getString("result")?.toIntOrNull()?:6
            Dice6(navController = navController, resultShow = resultShow)
        }

        composable(route = Screens.Dice4.route){
            Dice4(navController = navController)
        }

        composable(route = Screens.BusinessCard.route){
            BusinessCard(navController = navController)
        }

    }
}
