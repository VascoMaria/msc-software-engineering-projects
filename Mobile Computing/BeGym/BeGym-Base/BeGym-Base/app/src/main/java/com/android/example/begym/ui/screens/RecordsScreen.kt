package com.android.example.begym.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.android.example.begym.R
import com.android.example.begym.navigation.Screens

@Composable
fun RecordsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    data: BeGymUiState.Success,
    username: String
) {
    // Refresh or create user_records node if not exists
    val userRecordsRef = data.records.child(username)

    for (exercise in listOf("Bicep", "LegPress", "BenchPress")) {
        val exerciseQuery = userRecordsRef.child(exercise).get()
        while (!exerciseQuery.isComplete) {
            /* Aguarda a consulta terminar */
        }

        if (!exerciseQuery.result.exists()) {
            // Caso não exista, cria com um valor padrão
            userRecordsRef.child(exercise).setValue(0)
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Row(
            modifier = modifier.padding(
                top = 50.dp
            )
        ) {
            Text("Your Personal Records") // $username")

        }

        for (exercise in listOf("Bicep", "LegPress", "BenchPress")) {
            val exerciseValueQuery = userRecordsRef.child(exercise).get()
            while (!exerciseValueQuery.isComplete) {
                /* Aguarda a consulta terminar */
            }

            val exerciseValue = remember { mutableStateOf(exerciseValueQuery.result.value as Long) }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = modifier.padding(
                    top = 16.dp
                )
            ) {
                Column {


                    Text(text = "$exercise:")
                    OutlinedTextField(
                        value = exerciseValue.value.toString(),
                        onValueChange = {
                            // Atualiza o valor localmente
                            exerciseValue.value = it.toLongOrNull() ?: 0
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .padding(start = 8.dp),
                        label = { Text("Enter Value") }
                    )

                    // Adicione um botão para salvar o valor no banco de dados
                    Button(
                        onClick = {
                            // Atualiza o valor no banco de dados
                            userRecordsRef.child(exercise).setValue(exerciseValue.value)
                        },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Save")
                    }
                }
            }
        }

        Row(
            modifier = modifier.padding(
                top = 16.dp
            )
        ) {
            Button(
                onClick = { navController.navigate(Screens.Profile.route.replace("{username}", username)) },
            ) {
                Text("Back")
            }
            Button(
                onClick = {
                    navController.navigate(Screens.TopRecords.route.replace("{username}", username))
                },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text("Top Records Participate")
            }




        }
    }
}
