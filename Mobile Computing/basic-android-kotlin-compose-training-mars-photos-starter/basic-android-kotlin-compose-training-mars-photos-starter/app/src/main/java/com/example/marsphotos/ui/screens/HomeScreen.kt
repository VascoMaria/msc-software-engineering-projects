/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.marsphotos.ui.screens
import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.marsphotos.R
import com.example.marsphotos.model.MarsPhoto
import com.example.marsphotos.model.PicSumPhoto
import com.example.marsphotos.ui.theme.MarsPhotosTheme
import com.google.firebase.database.FirebaseDatabase
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.android.example.cameraxapp.CameraXScreen
import android.Manifest
import android.content.pm.PackageManager
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.net.Uri
import androidx.compose.foundation.layout.aspectRatio
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter


private lateinit var db: FirebaseDatabase


@Composable
fun HomeScreen(
    marsViewModel: MarsViewModel,
    picSumViewModel: PicSumViewModel,
    picSumUiState: PicSumUiState,
    marsUiState: MarsUiState,
    cameraXScreen: CameraXScreen,
    modifier: Modifier = Modifier
) {

    var isCameraPermissionGranted by remember { mutableStateOf(false) }

    val rollCount = picSumViewModel.retrieveRollCount()
    val context = LocalContext.current

    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    val startCameraActivity: ActivityResultLauncher<Intent> = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
        }
    }


    val cameraPermissionLauncher: ActivityResultLauncher<String> = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            isCameraPermissionGranted = true
            val intent = Intent(context, CameraXScreen::class.java)
            startCameraActivity.launch(intent)

        } else {
        }
    }



    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)


    ) {


        val capturedPhotoUri = cameraXScreen.getCapturedPhotoUri()
        if (capturedPhotoUri != null) {
            Image(
                painter = rememberAsyncImagePainter(model = capturedPhotoUri),
                contentDescription = "Captured Photo",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
        }
        when (picSumUiState) {
            is PicSumUiState.Loading -> LoadingScreen(modifier = Modifier.fillMaxWidth())
            is PicSumUiState.Success -> ResultScreen(
                picSumUiState.photos, picSumUiState.randomPhoto, modifier = Modifier.fillMaxWidth()
            )
            is PicSumUiState.Error -> ErrorScreen(modifier = Modifier.fillMaxWidth())
        }
        when (marsUiState) {
            is MarsUiState.Loading -> LoadingScreen(modifier = Modifier.fillMaxWidth())
            is MarsUiState.Success -> ResultScreen(
                marsUiState.photos, marsUiState.randomPhoto, modifier = Modifier.fillMaxWidth()
            )
            is MarsUiState.Error -> ErrorScreen(modifier = Modifier.fillMaxWidth())
        }

        var test: Int = 0
        Text(text = "$rollCount Rolls")

        Row (modifier = Modifier.fillMaxWidth()
        ){
            Button(
                onClick = {
                    marsViewModel.getMarsPhotos()
                    picSumViewModel.getPicSumPhotos()
                    picSumViewModel.incrementRollCount()
                }
            ) {
                Text(text = "Roll")
            }

            Button(
                onClick = {
                    picSumViewModel.savePicSumState()
                    marsViewModel.saveMarsState()
                    picSumViewModel.imageUrlToDataBase()
                    marsViewModel.imageUrlToDataBase()

                }
            ) {
                Text(text = "Save")
            }
            Button(
                onClick = {
                    picSumViewModel.loadSavedPicSumState()
                    marsViewModel.loadSavedMarsState()
                }
            ) {
                Text(text = "Load")
            }
            Button(
                onClick = {
                    test = 1
                    if (isCameraPermissionGranted) {
                        cameraXScreen.takePhoto()
                        test = 1
                    } else {
                        // Request the CAMERA permission
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            ) {
                Text(text = "Go to CameraX")
            }


        }
        if (test>0){
            CameraPhoto(modifier = Modifier.fillMaxWidth(), cameraXScreen = cameraXScreen)
        }
    }
}


/**
 * The home screen displaying the loading message.
 */
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Image(
        modifier = modifier.size(200.dp),
        painter = painterResource(R.drawable.loading_img),
        contentDescription = stringResource(R.string.loading)
    )
}
/**
 * The home screen displaying error message with re-attempt button.
 */
@Composable
fun ErrorScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {        Image(
            painter = painterResource(id = R.drawable.ic_connection_error), contentDescription = ""
        )
        Text(text = stringResource(R.string.loading_failed), modifier = Modifier.padding(16.dp))
    }
}

/**
 * ResultScreen displaying number of photos retrieved.
 */



@Preview(showBackground = true)
@Composable
fun LoadingScreenPreview() {
    MarsPhotosTheme {
        LoadingScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun ErrorScreenPreview() {
    MarsPhotosTheme {
        ErrorScreen()
    }
}
@Composable
fun CameraPhoto (modifier: Modifier = Modifier, cameraXScreen: CameraXScreen)
{
// Check if cameraXScreen is not null before displaying the captured photo
    if (cameraXScreen != null) {
        val capturedPhotoUri = cameraXScreen.getCapturedPhotoUri()

        if (capturedPhotoUri != null) {
            // Display the captured photo
            Image(
                painter = rememberAsyncImagePainter(model = capturedPhotoUri),
                contentDescription = "Captured Photo",
                modifier = Modifier
                    .fillMaxWidth()
            )
        } else {
            // Handle the case where there's no captured photo
            Text("No photo captured.")
        }
    }
    else{
        Text("null")
    }

}

@Composable
fun ResultScreen(
    photos: String,
    randomPhoto: Any,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = if (randomPhoto is MarsPhoto) Arrangement.Center else Arrangement.Top,
    ) {
        Text(text = photos)

        // Display the random photo as before
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(if (randomPhoto is MarsPhoto) randomPhoto.imgSrc else (randomPhoto as PicSumPhoto).imgSrc)
                .crossfade(true)
                .build(),
            contentDescription = "A photo"
        )
    }
}



