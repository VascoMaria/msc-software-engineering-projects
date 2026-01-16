package com.android.example.begym.ui.screens

import android.content.Intent
import android.provider.MediaStore
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.android.example.begym.R
import com.android.example.begym.navigation.Screens

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    data: BeGymUiState.Success,
    username: String
) {
    val context = LocalContext.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.padding(
                top = 150.dp
            )
        ) {
            Image(
                painter = painterResource(R.drawable.default_begym_image),
                contentDescription = stringResource(R.string.begym_photo),
                modifier = modifier.fillMaxWidth(),
                alignment = Alignment.Center
            )
            /* AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(1) // TODO
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(R.string.begym_photo),
                modifier = modifier.fillMaxWidth()
            ) */
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.padding(
                top = 200.dp
            )
        ) {
            Button(
                onClick = { navController.navigate(
                    Screens.Profile.route.replace(
                        oldValue = "{username}",
                        newValue = username
                    )
                ) },
            ) {
                Text(stringResource(R.string.profile))
            }
            Button(
                onClick =
                {   // launch smartphone's camera
                    val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                    ContextCompat.startActivity(context, cameraIntent, null)
                },
                modifier = modifier.padding(
                    start = 10.dp
                )
            ) {
                Text(stringResource(R.string.camera))
            }
        }
    }
}