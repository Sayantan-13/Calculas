package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SavedPhoto
import com.example.data.VaultDatabase
import com.example.data.VaultRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.InputStream

sealed interface VaultScreen {
    object Calculator : VaultScreen
    data class SetupConfirmation(val pendingPasscode: String) : VaultScreen
    object VaultView : VaultScreen
}

class VaultViewModel(
    private val repository: VaultRepository
) : ViewModel() {

    // Calculator values
    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _calculatedResult = MutableStateFlow("")
    val calculatedResult: StateFlow<String> = _calculatedResult.asStateFlow()

    // Passcode Configuration
    private val _savedPasscode = MutableStateFlow<String?>(null)
    val savedPasscode: StateFlow<String?> = _savedPasscode.asStateFlow()

    // Screen navigation state
    private val _currentScreen = MutableStateFlow<VaultScreen>(VaultScreen.Calculator)
    val currentScreen: StateFlow<VaultScreen> = _currentScreen.asStateFlow()

    // Photos state in Vault
    val lockedPhotos: StateFlow<List<SavedPhoto>> = repository.allPhotos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI events (e.g., toast messages, alerts)
    private val _uiEvents = MutableSharedFlow<String>()
    val uiEvents: SharedFlow<String> = _uiEvents.asSharedFlow()

    private val _isProcessingPhoto = MutableStateFlow(false)
    val isProcessingPhoto: StateFlow<Boolean> = _isProcessingPhoto.asStateFlow()

    init {
        loadPasscode()
    }

    private fun loadPasscode() {
        viewModelScope.launch {
            val pass = repository.getPasscode()
            _savedPasscode.value = pass
        }
    }

    fun onCalculatorChar(char: String) {
        val current = _expression.value
        // Limit expression size
        if (current.length >= 25) return

        when (char) {
            "C" -> {
                _expression.value = ""
                _calculatedResult.value = ""
            }
            "⌫" -> {
                if (current.isNotEmpty()) {
                    _expression.value = current.dropLast(1)
                    _calculatedResult.value = ""
                }
            }
            "=" -> {
                performEvaluationOrUnlock()
            }
            else -> {
                // Prevent consecutive operators or decimal errors where possible
                _expression.value = current + char
            }
        }
    }

    private fun performEvaluationOrUnlock() {
        val input = _expression.value.trim()
        if (input.isEmpty()) return

        val secretCode = _savedPasscode.value

        if (secretCode == null) {
            // No passcode registered. Check if input is a 4-digit setup code
            if (input.length == 4 && input.all { it.isDigit() }) {
                _currentScreen.value = VaultScreen.SetupConfirmation(input)
            } else {
                // Normal evaluation
                val result = CalculatorEngine.evaluateExpression(input)
                _calculatedResult.value = result
            }
        } else {
            // Passcode is set. Does current expression match?
            if (input == secretCode) {
                // Secret passcode matches! Slide open vault!
                _currentScreen.value = VaultScreen.VaultView
                _expression.value = ""
                _calculatedResult.value = ""
                sendUiEvent("🔓 Secret folder unlocked!")
            } else {
                // Evaluate mathematical value
                val result = CalculatorEngine.evaluateExpression(input)
                _calculatedResult.value = result
                // If it was a wrong 4-digit code attempt, show a subtle alert for feedback but work as calculator
                if (input.length == 4 && input.all { it.isDigit() }) {
                    sendUiEvent("🔒 Wrong passcode")
                }
            }
        }
    }

    fun confirmSetupPasscode(passcode: String) {
        viewModelScope.launch {
            repository.setPasscode(passcode)
            _savedPasscode.value = passcode
            _currentScreen.value = VaultScreen.VaultView
            _expression.value = ""
            _calculatedResult.value = ""
            sendUiEvent("✨ Passcode saved! Vault active.")
        }
    }

    fun resetPasscode(newPasscode: String) {
        viewModelScope.launch {
            if (newPasscode.length == 4 && newPasscode.all { it.isDigit() }) {
                repository.setPasscode(newPasscode)
                _savedPasscode.value = newPasscode
                sendUiEvent("🔑 Passcode updated successfully!")
            } else {
                sendUiEvent("⚠️ Passcode must be exactly 4 digits")
            }
        }
    }

    fun cancelSetup() {
        _currentScreen.value = VaultScreen.Calculator
        _expression.value = ""
        _calculatedResult.value = ""
    }

    fun lockVault() {
        _currentScreen.value = VaultScreen.Calculator
        _expression.value = ""
        _calculatedResult.value = ""
        sendUiEvent("🔒 Vault locked safely")
    }

    fun securePhoto(inputStream: InputStream?, title: String) {
        if (inputStream == null) {
            sendUiEvent("⚠️ Couldn't read image file")
            return
        }

        viewModelScope.launch {
            _isProcessingPhoto.value = true
            val success = repository.addPhotoFromStream(inputStream, title)
            _isProcessingPhoto.value = false
            if (success) {
                sendUiEvent("🖼️ Photo hidden beautifully inside Vault!")
            } else {
                sendUiEvent("❌ Failed to secure photo")
            }
        }
    }

    fun deletePhoto(photo: SavedPhoto) {
        viewModelScope.launch {
            val success = repository.deletePhoto(photo)
            if (success) {
                sendUiEvent("🗑️ Photo permanently removed")
            } else {
                sendUiEvent("❌ Failed to delete photo")
            }
        }
    }

    private fun sendUiEvent(message: String) {
        viewModelScope.launch {
            _uiEvents.emit(message)
        }
    }
}

class VaultViewModelFactory(private val repository: VaultRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VaultViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VaultViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
