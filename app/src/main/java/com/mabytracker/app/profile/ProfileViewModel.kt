package com.mabytracker.app.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.auth.UserEntity
// Ensure BabyEntity and ProfileRepository are imported based on your project structure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// 1. Add the BabyProfile data class the UI expects
data class BabyProfile(
    val id: String,
    val name: String,
    val ageString: String
)

// 2. Update the State Holder to include the UI-specific string fields
data class ProfileUiState(
    val isLoading: Boolean = true,
    val mother: UserEntity? = null,
    val motherName: String = "",
    val pregnancyStatus: String = "",
    val babies: List<BabyProfile> = emptyList(), // The UI expects this mapped list
    val babyEntities: List<BabyEntity> = emptyList()
)

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val mother = repository.getMother(currentUserId)

            // FIX 1: Mapped to mother?.fullName to match your UserEntity
            val mName = mother?.fullName ?: "Mother"

            // FIX 2: Safely handles the nullable Long? by providing a 0L fallback
            val safeDueDate = mother?.expectedDueDate ?: 0L
            val pStatus = if (safeDueDate > 0L) {
                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                "Due Date: ${formatter.format(Date(safeDueDate))}"
            } else {
                "Tap to setup profile"
            }

            repository.getBabies(currentUserId).collect { babyList ->
                // Map the raw BabyEntity list into the BabyProfile list the UI expects
                val mappedBabies = babyList.map { entity ->
                    BabyProfile(
                        id = entity.babyId,
                        name = entity.name,
                        ageString = formatAge(entity.dateOfBirth)
                    )
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    mother = mother,
                    motherName = mName,
                    pregnancyStatus = pStatus,
                    babies = mappedBabies,
                    babyEntities = babyList
                )
            }
        }
    }

    // Helper function to format the baby's age for the UI
    private fun formatAge(dob: Long?): String {
        val safeDob = dob ?: 0L
        if (safeDob == 0L) return "DOB unknown"
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return "DOB: ${formatter.format(Date(safeDob))}"
    }

    fun updateMotherProfile(
        name: String,
        icNumber: String,
        lnmpMillis: Long?,
        eddMillis: Long?,
        pregnancyCount: String,
        previousBirth: String,
        bloodType: String
    ) {
        val currentMother = _uiState.value.mother ?: UserEntity(
            userId = currentUserId,
            fullName = name.ifBlank { "Mother" },
            email = "",
            passwordHash = "",
            phoneNumber = null,
            dateOfBirth = null,
            pregnancyStartDate = null,
            expectedDueDate = eddMillis,
            babyProfile = null
        )
        viewModelScope.launch {
            val updatedMother = currentMother.copy(
                fullName = name.ifBlank { currentMother.fullName },
                icNumber = icNumber,
                lnmp = lnmpMillis,
                expectedDueDate = eddMillis,
                pregnancyCount = pregnancyCount,
                previousBirth = previousBirth,
                bloodType = bloodType
            )
            repository.updateMother(updatedMother)

            val safeDueDate = updatedMother.expectedDueDate ?: 0L
            val pStatus = if (safeDueDate > 0L) {
                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                "Due Date: ${formatter.format(Date(safeDueDate))}"
            } else {
                "Tap to setup profile"
            }

            _uiState.value = _uiState.value.copy(
                mother = updatedMother,
                motherName = updatedMother.fullName.ifBlank { "Mother" },
                pregnancyStatus = pStatus
            )
        }
    }

    fun saveOrUpdateBabyProfile(
        babyId: String?,
        name: String,
        gender: String,
        dob: Long,
        weight: Float?,
        length: Float?
    ) {
        viewModelScope.launch {
            val targetId = babyId ?: UUID.randomUUID().toString()
            val newBaby = BabyEntity(
                babyId = targetId,
                motherId = currentUserId,
                name = name,
                dateOfBirth = dob,
                gender = gender,
                bloodType = null,
                birthWeightKg = weight,
                birthLengthCm = length
            )
            repository.addBaby(newBaby)
        }
    }
}