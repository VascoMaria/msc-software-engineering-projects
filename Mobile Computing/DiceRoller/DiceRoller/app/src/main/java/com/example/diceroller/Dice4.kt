package com.example.diceroller


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.diceroller.navigation.Screens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Dice4(navController: NavController, modifier: Modifier =
    Modifier.fillMaxSize().wrapContentSize(
        Alignment.Center)) {



    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        Button(
            onClick = { navController.navigate(Screens.Roll.route)},
        ) {
            Text(text = (stringResource(R.string.back)), fontSize = 24.sp)
        }
        Button(
            onClick = { navController.navigate(Screens.BusinessCard.route)},
        ) {
            Text(text = (stringResource(R.string.screen1)), fontSize = 24.sp)
        }

        Button(
            onClick = { navController.navigate(Screens.DiceResult.route)},
        ) {
            Text(text = (stringResource(R.string.screen2)), fontSize = 24.sp)
        }
        Button(
            onClick = { navController.navigate(Screens.Dice3.route)},
        ) {
            Text(text = (stringResource(R.string.screen3)), fontSize = 24.sp)
        }
        Button(
            onClick = { navController.navigate(Screens.Dice5.route)},
        ) {
            Text(text = (stringResource(R.string.screen5)), fontSize = 24.sp)
        }
        Button(
            onClick = { navController.navigate(Screens.Dice6.route)},
        ) {
            Text(text = (stringResource(R.string.screen6)), fontSize = 24.sp)
        }


    }
}