package com.example.tolkienquizapp.ui.menu

import com.example.domain.usecase.GetHighScoreUseCase
import com.example.domain.usecase.GetUnlockedRoundUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModelTest {

    private val getHighScoreUseCase: GetHighScoreUseCase = mockk()
    private val getUnlockedRoundUseCase: GetUnlockedRoundUseCase = mockk()
    private lateinit var viewModel: MenuViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        coEvery { getHighScoreUseCase() } returns flowOf(15)
        coEvery { getUnlockedRoundUseCase() } returns flowOf(2)

        viewModel = MenuViewModel(getHighScoreUseCase, getUnlockedRoundUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `viewModel collects highScore and unlockedRound correctly`() = runTest {
        val highScoreJob = backgroundScope.launch { viewModel.highScore.collect {} }
        val roundJob = backgroundScope.launch { viewModel.unlockedRound.collect {} }
        testDispatcher.scheduler.runCurrent()

        assertEquals(15, viewModel.highScore.value)
        assertEquals(2, viewModel.unlockedRound.value)

        highScoreJob.cancel()
        roundJob.cancel()
    }
}
