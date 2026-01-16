package com.example.diceroller

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.consumeAllChanges
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.diceroller.ui.theme.DiceRollerTheme

import com.example.diceroller.navigation.NavGraph
import com.example.diceroller.navigation.Screens
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    private lateinit var sensorManager: SensorManager
    private lateinit var accelerometer: Sensor
    private lateinit var listener: SensorEventListener

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DiceRollerTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
                // Inicializo o listener
                listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                            if (acceleration(event.values)) {
                                var result = (1..6).random()
                                when (result) {
                                    1 -> navController.navigate(Screens.BusinessCard.route)
                                    2 -> navController.navigate(Screens.DiceResult.route)
                                    3 -> navController.navigate(Screens.Dice3.route)
                                    4 -> navController.navigate(Screens.Dice4.route)
                                    5 -> navController.navigate(Screens.Dice5.route)
                                    6 -> navController.navigate(Screens.Dice6.route)
                                }
                            }
                        }
                    }
                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    }
                }
                sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
                accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)!!
                //Registo o listener
                sensorManager.registerListener(listener,accelerometer,SensorManager.SENSOR_DELAY_NORMAL)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Unregister the accelerometer listener when the activity is destroyed
        sensorManager.unregisterListener(listener)
    }
}

private fun acceleration(values: FloatArray): Boolean {
    val x = values[0]
    val y = values[1]
    val z = values[2]

    val acceleration = Math.sqrt((x * x + y * y + z * z).toDouble())
    return acceleration > 10
}

@Composable
fun DiceWithButtonAndImage(navController: NavController, modifier: Modifier = Modifier
    .fillMaxSize().wrapContentSize(Alignment.Center), resultShow: Int = 1) {
    var result by remember { mutableStateOf(resultShow) }
    val imageResource = when (result) {
        1 -> R.drawable.dice_1
        2 -> R.drawable.dice_2
        3 -> R.drawable.dice_3
        4 -> R.drawable.dice_4
        5 -> R.drawable.dice_5
        else -> R.drawable.dice_6
    }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    Column(
        modifier = modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painter = painterResource(imageResource), contentDescription = result.toString())
        Button(onClick = { result = (1..6).random()
            if(result == 1) {
            navController.navigate(
                Screens.BusinessCard.route
            )
        }

            if (result == 2 ){
                navController.navigate(
                    Screens.DiceResult.route
                        .replace(
                            oldValue = "{result}",
                            newValue = result.toString()
                        )
                )
            }

            if (result == 3 ){
                navController.navigate(
                    Screens.Dice3.route
                        .replace(
                            oldValue = "{result}",
                            newValue = 1.toString()
                        )
                )
            }

            if (result == 4 ){
                navController.navigate(
                    Screens.Dice4.route

                )
            }

            if (result == 5 ){
                navController.navigate(
                    Screens.Dice5.route
                        .replace(
                            oldValue = "{result}",
                            newValue = result.toString()
                        )
                )
            }

            if (result == 6 ){
                navController.navigate(
                    Screens.Dice6.route
                        .replace(
                            oldValue = "{result}",
                            newValue = 1.toString()
                        )
                )
            }


        }) {
            Text(stringResource(R.string.roll))

        }






    }
}



