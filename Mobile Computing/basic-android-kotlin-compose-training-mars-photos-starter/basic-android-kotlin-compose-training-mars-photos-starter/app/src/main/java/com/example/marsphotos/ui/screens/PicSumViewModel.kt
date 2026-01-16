package com.example.marsphotos.ui.screens

import com.example.marsphotos.model.PicSumPhoto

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marsphotos.network.PicSumApi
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
sealed interface PicSumUiState {

    data class Success(var photos: String, var randomPhoto : PicSumPhoto) : PicSumUiState

    object Error : PicSumUiState
    object Loading : PicSumUiState
}


class PicSumViewModel : ViewModel() {
    /** The mutable State that stores the status of the most recent request */
    var picSumUiState: PicSumUiState by mutableStateOf(PicSumUiState.Loading)
        private set

    var randomPhotoSave: PicSumPhoto? = null
    private val rollCountRef: DatabaseReference
    private var rollCount: Int by mutableStateOf(0)
    private val imageUrlRef: DatabaseReference
    private var savedPicSumState: PicSumUiState? = null

    fun savePicSumState() {
        // Save the current PicSumUiState to a variable
        savedPicSumState = picSumUiState
    }

    fun loadSavedPicSumState() {
        // Load the saved PicSumUiState from the variable
        savedPicSumState?.let {
            picSumUiState = it
        }
    }
    /**
     * Call getMarsPhotos() on init so we can display status immediately.
     */
    init {
        val database = FirebaseDatabase.getInstance()
        imageUrlRef = database.getReference("imageUrls")
        rollCountRef = database.getReference("rollCount")
        rollCountRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                rollCount = dataSnapshot.getValue(Int::class.java) ?: 0
            }
            override fun onCancelled(databaseError: DatabaseError) {}
        })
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

        getPicSumPhotos()
    }

    fun incrementRollCount() {
        rollCount++
        rollCountRef.setValue(rollCount)
    }

    fun imageUrlToDataBase(){
        imageUrlRef.push().setValue(randomPhotoSave?.url)
    }

    fun retrieveRollCount(): Int {
        return rollCount
    }

    /**
     * Gets Mars photos information from the Mars API Retrofit service and updates the
     * [MarsPhoto] [List] [MutableList].
     */
    fun getPicSumPhotos() {
        viewModelScope.launch {
            picSumUiState = PicSumUiState.Loading
            picSumUiState = try {
                val listResult = PicSumApi.retrofitService.getPhotos()
                val randomPhoto = listResult.random()

                randomPhotoSave =randomPhoto

                PicSumUiState.Success("Success: ${listResult.size} Pic Sum photos retrieved", randomPhoto)
            } catch (e: IOException) {
                PicSumUiState.Error
            } catch (e: HttpException) {
                PicSumUiState.Error
            }
        }
    }


}
