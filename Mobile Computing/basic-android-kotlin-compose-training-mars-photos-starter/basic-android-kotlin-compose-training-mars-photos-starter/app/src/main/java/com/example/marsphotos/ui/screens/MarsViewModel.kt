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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marsphotos.model.MarsPhoto
import com.example.marsphotos.model.PicSumPhoto
import com.example.marsphotos.network.MarsApi
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * UI state for the Home screen
 */
sealed interface MarsUiState {

    data class Success(val photos: String, val randomPhoto : MarsPhoto) : MarsUiState
    object Error : MarsUiState
    object Loading : MarsUiState
}


class MarsViewModel : ViewModel() {
    /** The mutable State that stores the status of the most recent request */
    var marsUiState: MarsUiState by mutableStateOf(MarsUiState.Loading)
        private set

    var randomPhotoSave: MarsPhoto? = null
    private val imageUrlRef: DatabaseReference
    private var savedMarsState: MarsUiState? = null

    fun saveMarsState() {
        // Save the current PicSumUiState to a variable
        savedMarsState = marsUiState
    }

    fun loadSavedMarsState() {
        // Load the saved PicSumUiState from the variable
        savedMarsState?.let {
            marsUiState = it
        }
    }

    fun imageUrlToDataBase(){
        imageUrlRef.push().setValue(randomPhotoSave?.imgSrc)
    }
    /**
     * Call getMarsPhotos() on init so we can display status immediately.
     */
    init {
        val database = FirebaseDatabase.getInstance()
        imageUrlRef = database.getReference("imageUrls")
        imageUrlRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                val urlList = mutableListOf<String>()
                for (childSnapshot in dataSnapshot.children) {
                    val imageUrl = childSnapshot.getValue(String::class.java)
                    imageUrl?.let {
                        urlList.add(imageUrl)
                    }
                }
            }

            override fun onCancelled(databaseError: DatabaseError) {}
        })
        getMarsPhotos()
    }

    /**
     * Gets Mars photos information from the Mars API Retrofit service and updates the
     * [MarsPhoto] [List] [MutableList].
     */
    fun getMarsPhotos() {
        viewModelScope.launch {
            marsUiState = MarsUiState.Loading
            marsUiState = try {

                val listResult = MarsApi.retrofitService.getPhotos()
                val randomPhoto = listResult.random()
                randomPhotoSave =randomPhoto

                MarsUiState.Success( "Success: ${listResult.size} Mars photos retrieved", listResult.random())
            } catch (e: IOException) {
                MarsUiState.Error
            } catch (e: HttpException) {
                MarsUiState.Error
            }
        }
    }

}
