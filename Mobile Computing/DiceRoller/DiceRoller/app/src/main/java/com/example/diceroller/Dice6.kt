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
fun Dice6(navController: NavController, resultShow: Int = 1 , modifier: Modifier =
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
        Button(onClick = { result = (1..6).random()
            navController.navigate(
                Screens.Dice6.route
                    .replace(
                        oldValue = "{result}",
                        newValue = result.toString()
                    )
            )}) {
            Text(stringResource(R.string.roll))
        }

        Button(
            onClick = { navController.navigate(Screens.Roll.route.replace(
                oldValue = "{result}",
                newValue = result.toString()
            ))},
        ) {
            Text(text = (stringResource(R.string.back)), fontSize = 24.sp)
        }
    }
}