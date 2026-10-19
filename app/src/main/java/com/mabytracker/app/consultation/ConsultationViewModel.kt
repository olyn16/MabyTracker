package com.mabytracker.app.consultation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ConsultationViewModel(
    private val repository: ConsultationRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConsultationUiState())
    val uiState: StateFlow<ConsultationUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    private fun loadNotes() {
        viewModelScope.launch {
            repository.getNotes(currentUserId).collect { notesList ->
                _uiState.value = ConsultationUiState(
                    isLoading = false,
                    notes = notesList
                )
            }
        }
    }

    fun addQuestion(question: String, extraNotes: String) {
        viewModelScope.launch {
            val newNote = ConsultationEntity(
                noteId = UUID.randomUUID().toString(),
                motherId = currentUserId,
                question = question,
                answer = null, // The doctor hasn't answered yet!
                extraNotes = extraNotes.ifBlank { null },
                timestamp = System.currentTimeMillis()
            )
            repository.addOrUpdateNote(newNote)
        }
    }

    fun updateAnswer(note: ConsultationEntity, doctorAnswer: String) {
        viewModelScope.launch {
            // We copy the existing note but add the doctor's answer
            val updatedNote = note.copy(answer = doctorAnswer)
            repository.addOrUpdateNote(updatedNote)
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
        }
    }
}

// State Holder for the UI
data class ConsultationUiState(
    val isLoading: Boolean = true,
    val notes: List<ConsultationEntity> = emptyList()
)