package com.example.tolkienquizapp.ui.codex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Question
import com.example.domain.usecase.GetQuestionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CodexCategoryGroup(
    val categoryName: String,
    val questions: List<Question>
)

@HiltViewModel
class CodexViewModel @Inject constructor(
    getQuestionsUseCase: GetQuestionsUseCase
) : ViewModel() {

    val codexGroups: StateFlow<List<CodexCategoryGroup>> = getQuestionsUseCase()
        .map { questions ->
            questions.filter { it.loreNote.isNotEmpty() }
                .groupBy { it.category }
                .map { (category, list) -> CodexCategoryGroup(category, list) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
