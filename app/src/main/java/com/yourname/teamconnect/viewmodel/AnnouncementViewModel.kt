package com.yourname.teamconnect.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yourname.teamconnect.data.model.Announcement
import com.yourname.teamconnect.repository.AnnouncementRepository
import com.yourname.teamconnect.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class AnnouncementViewModel @Inject constructor(
    private val repository: AnnouncementRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val announcements: StateFlow<List<Announcement>> = repository.getAnnouncements()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _operationStatus = MutableStateFlow<String?>(null)
    val operationStatus: StateFlow<String?> = _operationStatus

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    init {
        authRepository.currentUser
            .onEach { user ->
                _currentUserId.value = user?.uid
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            authRepository.signInAnonymously()
        }
    }

    fun createAnnouncement(title: String, content: String) {
        _operationStatus.value = "Posting announcement..."
        viewModelScope.launch {
            try {
                val authorId = _currentUserId.value

                if (authorId.isNullOrEmpty()) {
                    _operationStatus.value = "Error: User status unknown. Please wait or check connection."
                    return@launch
                }
                repository.createAnnouncement(title, content)
                _operationStatus.value = "Announcement posted successfully!"
            } catch (e: Exception) {
                val message = if (e.message?.contains("User not authenticated") == true)
                    "Error: Must be signed in to post."
                else
                    "Error posting: ${e.message}"

                _operationStatus.value = message
            }
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            try {
                repository.deleteAnnouncement(announcementId)
                _operationStatus.value = "Announcement deleted."
            } catch (e: Exception) {
                _operationStatus.value = "Error deleting: ${e.message}"
            }
        }
    }

    fun updateAnnouncement(announcementId: String, newTitle: String, newContent: String) {
        viewModelScope.launch {
            try {
                repository.updateAnnouncement(announcementId, newTitle, newContent)
                _operationStatus.emit("Announcement updated successfully!")
            } catch (e: Exception) {
                _operationStatus.emit("Error updating announcement: ${e.message}")
            }
        }
    }
}