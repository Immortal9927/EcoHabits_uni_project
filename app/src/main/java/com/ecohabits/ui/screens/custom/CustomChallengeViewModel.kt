package com.ecohabits.ui.screens.custom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecohabits.data.repository.ChallengeRepository
import com.ecohabits.domain.model.Category
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CustomChallengeViewModel(
    private val challengeRepository: ChallengeRepository
) : ViewModel() {

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private val _saveFailed = MutableStateFlow(false)
    val saveFailed: StateFlow<Boolean> = _saveFailed.asStateFlow()

    fun create(
        title: String,
        description: String,
        category: Category,
        points: Int,
        onCreated: (Long) -> Unit
    ) {
        viewModelScope.launch {
            _saving.value = true
            runCatching {
                challengeRepository.addCustomChallenge(
                    title = title,
                    description = description,
                    category = category,
                    points = points
                )
            }.onSuccess(onCreated)
                .onFailure { _saveFailed.value = true }
            _saving.value = false
        }
    }

    fun clearError() {
        _saveFailed.value = false
    }
}
