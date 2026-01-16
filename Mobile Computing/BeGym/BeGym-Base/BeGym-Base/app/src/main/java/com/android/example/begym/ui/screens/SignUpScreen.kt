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
import com.google.firebase.database.DatabaseReference

@Composable
fun SignUpScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    data: BeGymUiState.Success
) {
    val context = LocalContext.current

    val e = stringResource(R.string.email)
    val u = stringResource(R.string.username)
    val p = stringResource(R.string.password)
    val v = stringResource(R.string.verify_password)
    var email by remember { mutableStateOf( "" ) }
    var username by remember { mutableStateOf( "" ) }
    var password by remember { mutableStateOf( "" ) }
    var verify by remember { mutableStateOf( "" ) }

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
        Text( text = e )
        TextField(
            supportingText = { e },
            value = email,
            onValueChange = { email = it },
            label = { e },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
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
        Spacer(modifier = Modifier.height(4.dp))
        Text( text = v )
        TextField(
            supportingText = { v },
            value = verify,
            onValueChange = { verify = it },
            label = { v },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
        ){
            Button(
                onClick = {
                    if (username == "") {
                        /* print message saying username is required */
                        Toast.makeText(
                            context,
                            "Username field is required!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (email == "") {
                        /* print message saying email is required */
                        Toast.makeText(context,
                            "Email field is required!",
                            Toast.LENGTH_SHORT).show()
                    } else if (password == "") {
                        /* print message saying email is required */
                        Toast.makeText(context,
                            "Password field is required!",
                            Toast.LENGTH_SHORT).show()
                    } else if (checkUsername(data.personalInfo, username)) {
                        /* print message saying username is already assigned */
                        Toast.makeText(context,
                            "The username you provided is already being used!\n" +
                                    "Please try a different one.",
                            Toast.LENGTH_SHORT).show()
                    } else if (!checkVerifyPassword(password, verify)) {
                        /* print message saying passwords don't match */
                        Toast.makeText(context,
                            "The provided passwords don't match!",
                            Toast.LENGTH_SHORT).show()
                    } else {
                        saveInfo(data.personalInfo, email, username, password)
                        Toast.makeText(context,
                            "Congrats! You have successfully signed up!",
                            Toast.LENGTH_SHORT).show()
                        navController.navigate(
                            Screens.Login.route
                        )
                    }
                },
            ) {
                Text(text = (stringResource(R.string.sign_up)), fontSize = 24.sp)
            }
            Button(
                onClick = { navController.navigate(
                    Screens.Login.route
                ) },
                modifier = modifier.padding(
                    start = 10.dp
                )
            ) {
                Text(text = (stringResource(R.string.back)), fontSize = 24.sp)
            }
        }
    }
}

/*
 * private function to save users information in the database
 */
private fun saveInfo(data: DatabaseReference, email: String, username: String, password: String) {
    val create = data.child(username)
    create.child("email").setValue(email)
    create.child("password").setValue(password)
}

/*
 * private function to check that the username is unique
 */
private fun checkUsername(data: DatabaseReference, username: String): Boolean {
    val userQuery = data.get()
    while (!userQuery.isComplete) {/* do nothing --> waiting for query to finish */}
    return userQuery.result.hasChild(username)
}

/*
 * private function to check that the verify and the password match
 */
private fun checkVerifyPassword(password: String, verify: String): Boolean {
    return verify == password
}