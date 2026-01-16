package com.android.example.begym.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.android.example.begym.R
import com.android.example.begym.navigation.Screens

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    data: BeGymUiState.Success
) {
    val context = LocalContext.current

    val u = stringResource(R.string.username)
    val p = stringResource(R.string.password)
    var username by remember { mutableStateOf( "" ) }
    var password by remember { mutableStateOf( "" ) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text( text = u )
        TextField(
            supportingText = { u },
            value = username,
            onValueChange = { username = it },
            label = { u },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text( text = p )
        TextField(
            supportingText = { p },
            value = password,
            onValueChange = { password = it },
            label = { p },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ){
            Button(
                modifier = modifier,
                onClick = {
                    /* check inputs */
                    if (username == "") {
                        /* print message saying username is required */
                        Toast.makeText(
                            context,
                            "Username field is required!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (password == "") {
                        /* print message saying password is required */
                        Toast.makeText(context,
                            "Password field is required!",
                            Toast.LENGTH_SHORT).show()
                    } else {
                        /* handle inputs */
                        when (checkUser(data, username, password)) {
                            typeError.valid -> {
                                /* Toast.makeText(
                                    context,
                                    "You have successfully logged-in!",
                                    Toast.LENGTH_SHORT
                                ).show() */
                                /* pass the username to the next screens */
                                navController.navigate(
                                    Screens.BeGym.route
                                        .replace(
                                            oldValue = "{username}",
                                            newValue = username,
                                        )
                                )
                            }
                            typeError.wrongUsername -> {
                                /* print message saying wrong username */
                                Toast.makeText(
                                    context,
                                    "The username you provided does not exist!\n" +
                                            "Please verify that you are using the correct username.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            typeError.wrongPassword -> {
                                /* print message saying wrong password */
                                Toast.makeText(
                                    context,
                                    "The password and username you provided do not match!\n" +
                                            "Please verify your password.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                },
            ) {
                Text(text = (stringResource(R.string.login)), fontSize = 24.sp)
            }
            Button(
                modifier = modifier.padding(
                    start = 10.dp
                ),
                onClick = { navController.navigate(
                    Screens.Signup.route
                ) },
            ) {
                Text(text = (stringResource(R.string.sign_up)), fontSize = 24.sp)
            }
        }
    }
}

/*
 * private function to check the user information
 */
private fun checkUser(data: BeGymUiState.Success, username: String, password: String): Int {
    if (checkUsernameExists(data, username)) {
        if (!checkUserInfo(data, username, password)) {
            return typeError.wrongPassword
        }
        return typeError.valid
    }
    return typeError.wrongUsername
}

/*
 * private function to check if the user exists
 */
private fun checkUsernameExists(data: BeGymUiState.Success, username: String): Boolean {
    val userQuery = data.personalInfo.get()
    while (!userQuery.isComplete) {/* do nothing --> waiting for query to finish */}
    return userQuery.result.hasChild(username)
}

/*
 * private function to check if the user's password and the password given match
 */
private fun checkUserInfo(data: BeGymUiState.Success, username: String, password: String): Boolean {
    val userQuery = data.personalInfo.child(username).child("password").get()
    while (!userQuery.isComplete) {/* do nothing --> waiting for query to finish */}
    val pass = userQuery.result.value as String
    return (pass == password)
}

object typeError {
    val wrongUsername = 0
    val wrongPassword = 1
    val valid = 2
}