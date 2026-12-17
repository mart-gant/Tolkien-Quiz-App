package com.example.tolkienquizapp.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.usecase.GetHighScoreUseCase
import com.example.domain.usecase.GetUnlockedRoundUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    getHighScoreUseCase: GetHighScoreUseCase,
    getUnlockedRoundUseCase: GetUnlockedRoundUseCase
) : ViewModel() {

    val highScore: StateFlow<Int> = getHighScoreUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val unlockedRound: StateFlow<Int> = getUnlockedRoundUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 1
        )
}
