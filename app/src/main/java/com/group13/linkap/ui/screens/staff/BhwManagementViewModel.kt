package com.group13.linkap.ui.screens.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.group13.linkap.data.model.UserProfile
import com.group13.linkap.data.repository.BhwManagementRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BhwManagementViewModel(
    private val repository: BhwManagementRepository
) : ViewModel() {

    private val _bhwProfiles = MutableStateFlow<List<UserProfile>>(emptyList())
    val bhwProfiles: StateFlow<List<UserProfile>> = _bhwProfiles.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadBhwProfiles(barangayId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            repository.getBhwProfiles(barangayId) { result ->
                _isLoading.value = false
                result.onSuccess { list ->
                    _bhwProfiles.value = list
                }.onFailure { exception ->
                    val userMsg = if (exception.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true ||
                        exception.message?.contains("permissions", ignoreCase = true) == true) {
                        "Permission Denied: Cloud Firestore security rules in Firebase Console must be updated to allow Staff users to read and update BHW profiles in their barangay."
                    } else {
                        exception.localizedMessage ?: "Failed to load BHW profiles."
                    }
                    _errorMessage.value = userMsg
                }
            }
        }
    }

    fun updateBhwStatus(
        uid: String,
        isActive: Boolean,
        barangayId: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            repository.updateBhwStatus(uid, isActive) { result ->
                result.onSuccess {
                    loadBhwProfiles(barangayId)
                    onResult(true, if (isActive) "BHW account activated successfully." else "BHW account deactivated successfully.")
                }.onFailure { exception ->
                    val userMsg = if (exception.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true ||
                        exception.message?.contains("permissions", ignoreCase = true) == true) {
                        "Permission Denied: Please update Cloud Firestore Security Rules in Firebase Console to allow Staff to change BHW active status."
                    } else {
                        exception.localizedMessage ?: "Failed to update BHW status."
                    }
                    onResult(false, userMsg)
                }
            }
        }
    }
}

class BhwManagementViewModelFactory(
    private val repository: BhwManagementRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BhwManagementViewModel::class.java)) {
            return BhwManagementViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
