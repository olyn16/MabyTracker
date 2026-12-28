package com.mabytracker.app.consultation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.auth.UserSessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class ConsultationViewModel(
    private val repository: ConsultationRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    private val currentUserId: String
        get() = sessionManager.currentUserId

    private val _uiState = MutableStateFlow(ConsultationUiState())
    val uiState: StateFlow<ConsultationUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    private fun loadNotes() {
        viewModelScope.launch {
            sessionManager.activeUserId.flatMapLatest { userId ->
                if (userId.isBlank()) flowOf(emptyList())
                else repository.getNotes(userId)
            }.collect { notesList ->
                _uiState.value = ConsultationUiState(
                    isLoading = false,
                    notes = notesList
                )
            }
        }
    }

    fun addQuestion(question: String, extraNotes: String) {
        val userId = currentUserId
        if (userId.isBlank()) return
        viewModelScope.launch {
            val newNote = ConsultationEntity(
                noteId = UUID.randomUUID().toString(),
                motherId = userId,
                question = question,
                answer = null,
                extraNotes = extraNotes.ifBlank { null },
                timestamp = System.currentTimeMillis(),
                type = "QUESTION"
            )
            repository.addOrUpdateNote(newNote)
        }
    }

    fun updateQuestion(note: ConsultationEntity, question: String, extraNotes: String, answer: String?) {
        viewModelScope.launch {
            val updatedNote = note.copy(
                question = question,
                extraNotes = extraNotes.ifBlank { null },
                answer = answer?.ifBlank { null }
            )
            repository.addOrUpdateNote(updatedNote)
        }
    }

    fun addJournalEntry(content: String, title: String? = null) {
        val userId = currentUserId
        if (userId.isBlank()) return
        viewModelScope.launch {
            val newNote = ConsultationEntity(
                noteId = UUID.randomUUID().toString(),
                motherId = userId,
                question = content,
                answer = null,
                extraNotes = null,
                timestamp = System.currentTimeMillis(),
                type = "JOURNAL",
                title = title?.ifBlank { null }
            )
            repository.addOrUpdateNote(newNote)
        }
    }

    fun updateJournalEntry(note: ConsultationEntity, content: String, title: String? = null) {
        viewModelScope.launch {
            val updatedNote = note.copy(
                question = content,
                title = title?.ifBlank { null }
            )
            repository.addOrUpdateNote(updatedNote)
        }
    }

    fun updateAnswer(note: ConsultationEntity, doctorAnswer: String) {
        viewModelScope.launch {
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

data class ConsultationUiState(
    val isLoading: Boolean = true,
    val notes: List<ConsultationEntity> = emptyList()
)