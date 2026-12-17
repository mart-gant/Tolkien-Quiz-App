package com.example.domain.usecase

import com.example.domain.repository.QuizRepository
import javax.inject.Inject

class UnlockNextRoundUseCase @Inject constructor(
    private val repository: QuizRepository
) {
    suspend operator fun invoke(currentRound: Int) = repository.unlockNextRound(currentRound)
}
