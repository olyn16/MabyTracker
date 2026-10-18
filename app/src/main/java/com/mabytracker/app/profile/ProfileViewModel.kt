package com.mabytracker.app.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.auth.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val currentUserId: String // We need to know which mother is logged in
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        // As soon as this ViewModel is created, fetch the data
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val mother = repository.getMother(currentUserId)

            // Collect the Flow. Anytime a baby is added to the database, this block runs automatically and updates the UI!
            repository.getBabies(currentUserId).collect { babyList ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    mother = mother,
                    babies = babyList
                )
            }
        }
    }

    // Function to handle the "Save Profile" button on the Mother Profile screen
    fun updateMotherProfile(dueDate: Long, bloodType: String) {
        val currentMother = _uiState.value.mother ?: return
        viewModelScope.launch {
            // Using .copy() is the best practice for updating immutable data classes
            val updatedMother = currentMother.copy(
                expectedDueDate = dueDate
                // Note: You can add bloodType to UserEntity later if needed, we will stick to your scope for now.
            )
            repository.updateMother(updatedMother)
        }
    }

    // Function to handle the "Save Profile" button on the Baby Profile screen
    fun saveBabyProfile(name: String, gender: String, dob: Long) {
        viewModelScope.launch {
            val newBaby = BabyEntity(
                babyId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                name = name,
                dateOfBirth = dob,
                gender = gender,
                bloodType = null
            )
            repository.addBaby(newBaby)
        }
    }
}

// The State Holder
data class ProfileUiState(
    val isLoading: Boolean = true,
    val mother: UserEntity? = null,
    val babies: List<BabyEntity> = emptyList()
)