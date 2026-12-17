package com.example.tolkienquizapp.games

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.games.LeaderboardsClient
import com.google.android.gms.games.PlayGames
import com.google.android.gms.games.PlayGamesSdk

object PlayGamesHelper {

    private const val TAG = "PlayGamesHelper"
    // Placeholder Leaderboard ID - In Google Play Console under Play Games Services,
    // developers can copy the Leaderboard ID created for Tolkien Quiz
    private const val LEADERBOARD_ID = "CgkI_tolkien_quiz_leaderboard"

    fun initialize(context: Context) {
        try {
            PlayGamesSdk.initialize(context)
        } catch (e: Exception) {
            Log.e(TAG, "PlayGamesSdk initialization failed: ${e.message}")
        }
    }

    fun submitScore(activity: Activity, score: Int) {
        try {
            val leaderboardsClient: LeaderboardsClient = PlayGames.getLeaderboardsClient(activity)
            leaderboardsClient.submitScore(LEADERBOARD_ID, score.toLong())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to submit score: ${e.message}")
        }
    }

    fun showLeaderboard(activity: Activity) {
        try {
            val leaderboardsClient: LeaderboardsClient = PlayGames.getLeaderboardsClient(activity)
            leaderboardsClient.getLeaderboardIntent(LEADERBOARD_ID)
                .addOnSuccessListener { intent ->
                    activity.startActivityForResult(intent, 9002)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to open leaderboard: ${e.message}")
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error opening leaderboard: ${e.message}")
        }
    }
}
