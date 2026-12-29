package com.example.tolkienquizapp.ui.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Question
import com.example.domain.usecase.GetQuestionsUseCase
import com.example.domain.usecase.SaveHighScoreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuizUiState(
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val isFinished: Boolean = false,
    val selectedOptionIndex: Int? = null,
    val showAnswerResult: Boolean = false,
    val timeLeft: Int = 15,
    val isTimeUp: Boolean = false,
    val isSuddenDeath: Boolean = false,
    val wasSuddenDeathFailed: Boolean = false,
    val isLoading: Boolean = true,
    val loadingQuote: String = "",
    val hiddenOptionIndices: Set<Int> = emptySet(),
    val is5050UsedForCurrentQuestion: Boolean = false,
    val isExtraLifeUsed: Boolean = false,
)

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuestionsUseCase: GetQuestionsUseCase,
    private val saveHighScoreUseCase: SaveHighScoreUseCase,
    private val unlockNextRoundUseCase: com.example.domain.usecase.UnlockNextRoundUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val isSuddenDeathMode: Boolean = savedStateHandle["isSuddenDeath"] ?: false
    private val defaultTimerSeconds: Int = savedStateHandle["timerSeconds"] ?: 15
    private val currentRound: Int = savedStateHandle["roundId"] ?: 1

    // State restoration constants
    private companion object {
        const val KEY_SCORE = "quiz_score"
        const val KEY_INDEX = "quiz_index"
    }

    private val _uiState = MutableStateFlow(
        QuizUiState(
            isSuddenDeath = isSuddenDeathMode,
            score = savedStateHandle[KEY_SCORE] ?: 0,
            currentQuestionIndex = savedStateHandle[KEY_INDEX] ?: 0,
            loadingQuote = getRandomQuote()
        )
    )
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            getQuestionsUseCase().collect { allQuestions ->
                if (allQuestions.isNotEmpty()) {
                    val startIndex = ((currentRound - 1) * 10).coerceAtMost(allQuestions.size - 1)
                    val roundQuestions = allQuestions.drop(startIndex).take(10).ifEmpty { allQuestions.take(10) }

                    _uiState.update { it.copy(
                        questions = roundQuestions,
                        isLoading = false
                    ) }
                    
                    if (!_uiState.value.isFinished) {
                        startTimer()
                    }
                }
            }
        }
    }

    private fun getRandomQuote(): String {
        val quotes = listOf(
            "Not all those who wander are lost.",
            "Even the smallest person can change the course of the future.",
            "All we have to decide is what to do with the time that is given us.",
            "The world is indeed full of peril, and in it there are many dark places.",
            "Faithless is he that says farewell when the road darkens.",
            "Home is behind, the world ahead."
        )
        return quotes.random()
    }

    private fun startTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(timeLeft = defaultTimerSeconds, isTimeUp = false) }
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeLeft > 0) {
                delay(1000L)
                _uiState.update { it.copy(timeLeft = it.timeLeft - 1) }
            }
            onTimeUp()
        }
    }

    private fun onTimeUp() {
        _uiState.update { it.copy(isTimeUp = true) }
        if (isSuddenDeathMode) {
            finishQuiz(failedSuddenDeath = true)
        } else {
            viewModelScope.launch {
                delay(1500L)
                onNextClicked()
            }
        }
    }

    fun onOptionSelected(index: Int) {
        val state = _uiState.value
        if (state.isTimeUp || state.isFinished || state.isLoading || state.showAnswerResult) return
        
        timerJob?.cancel()
        val currentQuestion = state.questions.getOrNull(state.currentQuestionIndex) ?: return
        val isCorrect = index == currentQuestion.correctAnswerIndex

        _uiState.update { 
            it.copy(
                selectedOptionIndex = index,
                showAnswerResult = true
            ) 
        }

        if (isSuddenDeathMode && !isCorrect) {
            viewModelScope.launch {
                delay(1200L)
                finishQuiz(failedSuddenDeath = true)
            }
        }
    }

    fun use5050Hint() {
        val state = _uiState.value
        if (state.isTimeUp || state.isFinished || state.isLoading || state.showAnswerResult || state.is5050UsedForCurrentQuestion) return
        val currentQuestion = state.questions.getOrNull(state.currentQuestionIndex) ?: return

        val incorrectIndices = currentQuestion.options.indices.filter { it != currentQuestion.correctAnswerIndex }
        val toHide = incorrectIndices.shuffled().take(2).toSet()

        _uiState.update {
            it.copy(
                hiddenOptionIndices = toHide,
                is5050UsedForCurrentQuestion = true
            )
        }
    }

    fun useExtraLife() {
        val state = _uiState.value
        if (state.isExtraLifeUsed) return

        _uiState.update {
            it.copy(
                isFinished = false,
                wasSuddenDeathFailed = false,
                selectedOptionIndex = null,
                showAnswerResult = false,
                hiddenOptionIndices = emptySet(),
                is5050UsedForCurrentQuestion = false,
                isExtraLifeUsed = true,
                timeLeft = defaultTimerSeconds,
                isTimeUp = false
            )
        }
        startTimer()
    }

    fun onNextClicked() {
        timerJob?.cancel()
        val state = _uiState.value
        if (state.isFinished || state.isLoading) return

        val currentQuestion = state.questions.getOrNull(state.currentQuestionIndex) ?: return
        val isCorrect = state.selectedOptionIndex == currentQuestion.correctAnswerIndex
        
        if (isSuddenDeathMode && !isCorrect && state.showAnswerResult) {
            finishQuiz(failedSuddenDeath = true)
            return
        }

        val nextIndex = state.currentQuestionIndex + 1
        val isFinished = nextIndex >= state.questions.size
        val newScore = if (isCorrect) state.score + 1 else state.score

        // Save progress for Process Death
        savedStateHandle[KEY_SCORE] = newScore
        savedStateHandle[KEY_INDEX] = if (isFinished) state.currentQuestionIndex else nextIndex

        if (isFinished) {
            finishQuiz(finalScore = newScore)
        } else {
            _uiState.update { 
                it.copy(
                    score = newScore,
                    currentQuestionIndex = nextIndex,
                    selectedOptionIndex = null,
                    showAnswerResult = false,
                    hiddenOptionIndices = emptySet(),
                    is5050UsedForCurrentQuestion = false,
                    timeLeft = defaultTimerSeconds,
                    isTimeUp = false
                )
            }
            startTimer()
        }
    }

    private fun finishQuiz(finalScore: Int? = null, failedSuddenDeath: Boolean = false) {
        val scoreToSave = finalScore ?: _uiState.value.score
        val totalQuestions = _uiState.value.questions.size
        val percentage = if (totalQuestions > 0) (scoreToSave.toFloat() / totalQuestions * 100).toInt() else 0

        viewModelScope.launch {
            saveHighScoreUseCase(scoreToSave)
            if (percentage >= 70 && !failedSuddenDeath) {
                unlockNextRoundUseCase(currentRound)
            }
        }
        _uiState.update { 
            it.copy(
                score = scoreToSave,
                isFinished = true,
                wasSuddenDeathFailed = failedSuddenDeath
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
