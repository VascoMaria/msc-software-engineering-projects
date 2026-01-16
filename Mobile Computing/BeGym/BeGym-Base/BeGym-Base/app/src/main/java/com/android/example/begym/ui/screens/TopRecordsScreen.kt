package com.android.example.begym.ui.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.android.example.begym.R
import com.android.example.begym.navigation.Screens

@Composable
fun TopRecordsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    data: BeGymUiState.Success,
    username: String
) {
    // Inicializa os exercícios no nó 'topRecords' se não existirem
    val exercises = listOf("Bicep", "LegPress", "BenchPress")
    for (exercise in exercises) {
        val topRecordQuery = data.topRecords.child(exercise).get()
        val userRecordQuery = data.records.child(username).child(exercise).get()

        while (!topRecordQuery.isComplete || !userRecordQuery.isComplete) {
            /* Aguarda a consulta terminar */
        }

        val topRecordValue = topRecordQuery.result.child("value").value as Long?
        val userRecordValue = userRecordQuery.result.value as Long?

        // Se o nó 'topRecords' não existir ou o valor do usuário for maior, atualiza
        if (!topRecordQuery.result.exists() || (userRecordValue != null && topRecordValue != null && userRecordValue > topRecordValue)) {
            data.topRecords.child(exercise).child("value").setValue(userRecordValue)
            data.topRecords.child(exercise).child("username").setValue(username)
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
            Text("Top Records")
        }

        for (exercise in exercises) {
            val topRecordValueQuery = data.topRecords.child(exercise).child("value").get()
            val topRecordUsernameQuery = data.topRecords.child(exercise).child("username").get()

            while (!topRecordValueQuery.isComplete || !topRecordUsernameQuery.isComplete) {
                /* Aguarda a consulta terminar */
            }

            val topRecordValue = topRecordValueQuery.result.value as Long
            val topRecordUsername = topRecordUsernameQuery.result.value as String

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = modifier.padding(
                    top = 16.dp
                )
            ) {
                Column {
                    Text(text = "$exercise:")
                    Text(text = "Value: $topRecordValue, Username: $topRecordUsername")
                }
            }
        }

        Row(
            modifier = modifier.padding(
                top = 16.dp
            )
        ) {
            Button(
                onClick = { navController.navigate(Screens.Records.route.replace("{username}", username)) },
            ) {
                Text("Back")
            }
        }
    }
}




