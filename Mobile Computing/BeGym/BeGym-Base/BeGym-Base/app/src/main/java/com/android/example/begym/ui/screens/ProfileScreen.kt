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
fun ProfileScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    data: BeGymUiState.Success,
    username: String
) {
    /* refresh streak --> TODO */
    var streakQuery = data.streak.get()
    while (!streakQuery.isComplete) {/* do nothing --> waiting for query to finish */}
    if (!streakQuery.result.hasChild(username)) {
        /* create child and set value to 1 */
        data.streak.child(username).setValue(1)
    }
    streakQuery = data.streak.child(username).get()
    while (!streakQuery.isComplete) {/* do nothing --> waiting for query to finish */}
    val streakValue = streakQuery.result.value as Long

    var days = " day "
    if (streakValue > 1) {
        days = " days "
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.padding(
                top = 50.dp
            )
        ) {
            Image(
                painter = painterResource(R.drawable.default_profile_image),
                contentDescription = stringResource(R.string.profile_photo),
                modifier = modifier.size(200.dp),
                alignment = Alignment.Center
            )
            /* AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data((data.personalInfo.child("user0").get().result as Profile).profileImg)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(R.string.profile_photo),
                modifier = modifier.size(100.dp)
            ) */
        }
        Row(
            modifier = modifier.align(
                alignment = Alignment.CenterHorizontally
            )
        ) {
            Text(text = username)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.padding(
                top = 100.dp
            )
        ) {
            Button(
                onClick = { /* go to friends --> TODO */ },
            ) {
                Text(stringResource(R.string.friends))
            }

            Button(
                onClick = { navController.navigate(
                    Screens.Records.route.replace(
                        oldValue = "{username}",
                        newValue = username
                    )
                ) },
                modifier = modifier.padding(
                    start = 10.dp
                )
            ) {
                Text(stringResource(R.string.records))
            }
            Button(
                onClick = { /* go to memories --> TODO */ },
                modifier = modifier.padding(
                    start = 10.dp
                )
            ) {
                Text(stringResource(R.string.memories))
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.padding(
                top = 100.dp
            )
        ) {
            Text(
                text = "Keep pushing, you are on a " + streakValue + days + "streak"
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.padding(
                top = 100.dp
            )
        ) {
            Button(
                onClick = { navController.navigate(
                    Screens.Login.route
                ) },
            ) {
                Text(stringResource(R.string.logout))
            }
            Button(
                onClick = { navController.navigate(
                    Screens.BeGym.route.replace(
                        oldValue = "{username}",
                        newValue = username
                    )
                ) },
                modifier = modifier.padding(
                    start = 10.dp
                )
            ) {
                Text(stringResource(R.string.back))
            }

        }
    }
}