package com.mabytracker.app.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.auth.UserEntity
import com.mabytracker.app.auth.UserSessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

// 1. Add the BabyProfile data class the UI expects
data class BabyProfile(
    val id: String,
    val name: String,
    val ageString: String,
    val profileImageUri: String? = null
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

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    private val repository: ProfileRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    private val currentUserId: String
        get() = sessionManager.currentUserId

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            sessionManager.activeUserId.flatMapLatest { userId ->
                if (userId.isBlank()) {
                    flowOf(ProfileUiState(isLoading = false))
                } else {
                    combine(
                        repository.getMotherFlow(userId),
                        repository.getBabies(userId)
                    ) { mother, babyList ->
                        val mName = mother?.fullName?.ifBlank { "Mother" } ?: "Mother"

                        val safeDueDate = mother?.expectedDueDate ?: 0L
                        val pStatus = if (safeDueDate > 0L) {
                            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            "Due Date: ${formatter.format(Date(safeDueDate))}"
                        } else {
                            "Tap to setup profile"
                        }

                        val mappedBabies = babyList.map { entity ->
                            BabyProfile(
                                id = entity.babyId,
                                name = entity.name,
                                ageString = formatAge(entity.dateOfBirth),
                                profileImageUri = entity.profileImageUri
                            )
                        }

                        ProfileUiState(
                            isLoading = false,
                            mother = mother,
                            motherName = mName,
                            pregnancyStatus = pStatus,
                            babies = mappedBabies,
                            babyEntities = babyList
                        )
                    }
                }
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    // baby age calculation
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
        bloodType: String,
        heightCm: Float?,
        allergies: String,
        emergencyContactName: String,
        emergencyContactPhone: String,
        profileImageUri: String?,
        dateOfBirthMillis: Long? = null
    ) {
        val userId = currentUserId
        if (userId.isBlank()) return

        val currentMother = _uiState.value.mother ?: UserEntity(
            userId = userId,
            fullName = name.ifBlank { "Mother" },
            email = "",
            passwordHash = "",
            phoneNumber = null,
            dateOfBirth = dateOfBirthMillis,
            pregnancyStartDate = null,
            expectedDueDate = eddMillis,
            babyProfile = null,
            profileImageUri = profileImageUri
        )
        viewModelScope.launch {
            val updatedMother = currentMother.copy(
                fullName = name.ifBlank { currentMother.fullName },
                icNumber = icNumber,
                dateOfBirth = dateOfBirthMillis ?: currentMother.dateOfBirth,
                lnmp = lnmpMillis,
                expectedDueDate = eddMillis,
                pregnancyCount = pregnancyCount,
                previousBirth = previousBirth,
                bloodType = bloodType,
                heightCm = heightCm,
                allergies = allergies,
                emergencyContactName = emergencyContactName,
                emergencyContactPhone = emergencyContactPhone,
                profileImageUri = profileImageUri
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
        length: Float?,
        headCircumference: Float?,
        bloodType: String,
        profileImageUri: String?
    ) {
        val userId = currentUserId
        if (userId.isBlank()) return

        viewModelScope.launch {
            val targetId = babyId ?: UUID.randomUUID().toString()
            val newBaby = BabyEntity(
                babyId = targetId,
                motherId = userId,
                name = name,
                dateOfBirth = dob,
                gender = gender,
                bloodType = bloodType.ifBlank { null },
                birthWeightKg = weight,
                birthLengthCm = length,
                birthHeadCircumferenceCm = headCircumference,
                profileImageUri = profileImageUri
            )
            repository.addBaby(newBaby)
        }
    }

    fun deleteBaby(babyId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteBaby(babyId)
            onComplete()
        }
    }
}
