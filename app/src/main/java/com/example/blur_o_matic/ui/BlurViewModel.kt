package com.example.blur_o_matic.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.blur_o_matic.data.BlurAmount
import com.example.blur_o_matic.data.BlurRepository
import com.example.blur_o_matic.data.WorkManagerBlurRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BlurViewModel(private val blurRepository: BlurRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(BlurUiState())
    val uiState: StateFlow<BlurUiState> = _uiState.asStateFlow()

    val outputWorkInfo = blurRepository.outputWorkInfo

    fun applyBlur(blurLevel: Int) {
        blurRepository.applyBlur(blurLevel)
    }

    fun cancelWork() {
        blurRepository.cancelWork()
    }

    fun updateBlurAmount(blurAmount: BlurAmount) {
        _uiState.update { it.copy(blurAmount = blurAmount) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val context = this[APPLICATION_KEY]!!.applicationContext
                BlurViewModel(blurRepository = WorkManagerBlurRepository(context))
            }
        }
    }
}

data class BlurUiState(
    val blurAmount: BlurAmount = BlurAmount.Low
)
