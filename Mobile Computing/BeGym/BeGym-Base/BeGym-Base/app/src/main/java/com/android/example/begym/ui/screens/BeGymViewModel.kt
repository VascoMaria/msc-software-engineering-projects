package com.android.example.begym.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.database
import kotlinx.coroutines.launch
import java.io.IOException

sealed interface BeGymUiState {
    data class Success(
        val personalInfo: DatabaseReference, val streak: DatabaseReference,
        val friends: DatabaseReference, val latestAccess: DatabaseReference,
        val usersMemories: DatabaseReference,
        val records: DatabaseReference , val topRecords: DatabaseReference,
        val following: DatabaseReference
    ) : BeGymUiState
    object Error : BeGymUiState
    object Loading : BeGymUiState
}

class BeGymViewModel : ViewModel() {
    /** The mutable State that stores the status of the most recent request */
    var beGymUiState: BeGymUiState by mutableStateOf(BeGymUiState.Loading)
        private set

    /**
     * Call getInfo() on init so we can display status immediately.
     */
    init {
        getInfo()
    }

    private fun getInfo() {
        viewModelScope.launch {
            try {
                val db = Firebase.database
                val personalInfo = getUsersInfo(db)
                val streak = getUsersStreaks(db)
                val latestAccess = getUsersLatestAccesses(db)
                val usersMemories = getUsersMemories(db)
                val friends = getUsersFriends(db)
                val records =createUserRecordReference(db)
                val topRecords = createTopRecords(db)
                val following = createUserFollowingReference(db)
                beGymUiState = BeGymUiState.Success(personalInfo, streak, friends, latestAccess,
                    usersMemories, records ,topRecords,following)
            } catch (e: IOException) {
                BeGymUiState.Error
            }
        }
    }

    private fun createUserFollowingReference(db: FirebaseDatabase): DatabaseReference {
        return db.reference.child("user_following")
    }

    private fun createUserRecordReference(db: FirebaseDatabase): DatabaseReference {
        return db.reference.child("user_records")
    }

    private fun createTopRecords(db: FirebaseDatabase): DatabaseReference {
        return db.reference.child("topRecords")
    }

    private fun getUsersInfo(db: FirebaseDatabase): DatabaseReference {
        return db.reference.child("user_info")
    }

    private fun getUsersStreaks(db: FirebaseDatabase): DatabaseReference {
        return db.reference.child("user_streak")
    }

    private fun getUsersLatestAccesses(db: FirebaseDatabase): DatabaseReference {
        return db.reference.child("user_last_login")
    }

    private fun getUsersMemories(db: FirebaseDatabase): DatabaseReference {
        return db.reference.child("user_memories")
    }

    private fun getUsersFriends(db: FirebaseDatabase): DatabaseReference {
        return db.reference.child("user_friends")
    }
}