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
fun Dice5(navController: NavController, resultShow: Int = 3 , modifier: Modifier =
    Modifier.fillMaxSize().wrapContentSize(
        Alignment.Center)) {

    var result by remember { mutableStateOf(resultShow) }
    val imageResource = when (resultShow) {
        1 -> R.drawable.dice_1
        2 -> R.drawable.dice_2
        3 -> R.drawable.dice_3
        4 -> R.drawable.dice_4
        5 -> R.drawable.dice_5
        else -> R.drawable.dice_6
    }

    var newResult by remember { mutableStateOf(resultShow) }
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painter = painterResource(imageResource), contentDescription = result.toString())

        Button(
            onClick = { navController.navigate(Screens.Roll.route)},
        ) {
            Text(text = (stringResource(R.string.back)), fontSize = 24.sp)
        }

        TextField(
            value = newResult.toString(),
            onValueChange = {
                if (it.isNotBlank()) {
                    newResult = it.toInt()
                }
            },
            label = { Text("Escolhe um numero de 1 a 6 para o Dice") }
        )

        Button(
            onClick = {
                navController.navigate(
                    Screens.Dice5.route//Just modify your route accordingly
                        .replace(
                            oldValue = "{result}",
                            newValue = (newResult).toString()
                        )
                )
            }
        ) {
            Text(text = (stringResource(R.string.update)), fontSize = 24.sp)
        }



    }
}