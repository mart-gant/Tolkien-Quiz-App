package com.example.tolkienquizapp.navigation

sealed class Screen(val route: String) {
    object Menu : Screen("menu")
    object Codex : Screen("codex")
    object Quiz : Screen("quiz?isSuddenDeath={isSuddenDeath}&timerSeconds={timerSeconds}&roundId={roundId}") {
        fun createRoute(isSuddenDeath: Boolean, timerSeconds: Int = 15, roundId: Int = 1) =
            "quiz?isSuddenDeath=$isSuddenDeath&timerSeconds=$timerSeconds&roundId=$roundId"
    }
}
