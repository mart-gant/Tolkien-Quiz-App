package com.example.tolkienquizapp.ui.menu

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tolkienquizapp.R

data class QuizRoundInfo(
    val id: Int,
    val title: String,
    val description: String,
    val timerSeconds: Int,
    val icon: String
)

@Composable
fun MenuScreen(
    onStartQuiz: (isSuddenDeath: Boolean, timerSeconds: Int, roundId: Int) -> Unit,
    onOpenCodex: () -> Unit = {},
    onShowLeaderboard: () -> Unit = {},
    viewModel: MenuViewModel = hiltViewModel()
) {
    val highScore by viewModel.highScore.collectAsState()
    val unlockedRound by viewModel.unlockedRound.collectAsState()
    var isSuddenDeath by remember { mutableStateOf(false) }
    var selectedRoundId by remember { mutableIntStateOf(1) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val rounds = listOf(
        QuizRoundInfo(1, "Runda 1: Shire & Bree", "🌱 Łatwy (20s / pytanie)", 20, "🌱"),
        QuizRoundInfo(2, "Runda 2: Rivendell & Lothlórien", "🗡️ Średni (15s / pytanie)", 15, "🗡️"),
        QuizRoundInfo(3, "Runda 3: Gondor & Rohan", "🏰 Trudny (12s / pytanie)", 12, "🏰"),
        QuizRoundInfo(4, "Runda 4: Mordor & Góra Przeznaczenia", "🌋 Mistrz (10s / pytanie)", 10, "🌋")
    )

    val currentRound = rounds.find { it.id == selectedRoundId } ?: rounds.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(bottom = 12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.tolkien_quiz_banner),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Image(
            painter = painterResource(id = R.drawable.tolkien_quiz_logo),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier
                .size(70.dp)
                .clip(CircleShape)
                .padding(bottom = 6.dp)
        )

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary
        )
        
        if (highScore > 0) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = stringResource(R.string.high_score, highScore),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Wybierz Krainę i Rundę:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        rounds.forEach { round ->
            val isUnlocked = round.id <= unlockedRound
            val isSelected = round.id == selectedRoundId

            OutlinedCard(
                onClick = { if (isUnlocked) selectedRoundId = round.id },
                enabled = isUnlocked,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUnlocked) round.title else "${round.title} 🔒",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = round.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isUnlocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline
                        )
                    }

                    RadioButton(
                        selected = isSelected,
                        onClick = null,
                        enabled = isUnlocked
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            Checkbox(
                checked = isSuddenDeath,
                onCheckedChange = { isSuddenDeath = it }
            )
            Text(
                text = stringResource(R.string.sudden_death_mode),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = { onStartQuiz(isSuddenDeath, currentRound.timerSeconds, currentRound.id) },
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("Rozpocznij: ${currentRound.title}")
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedButton(
            onClick = { onStartQuiz(true, 15, currentRound.id) },
            modifier = Modifier.fillMaxWidth(0.8f),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
        ) {
            Text("🗡️ Dzienne Wyzwanie")
        }

        Spacer(modifier = Modifier.height(6.dp))

        ElevatedButton(
            onClick = onShowLeaderboard,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("🏆 Tabela Wyników")
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedButton(
            onClick = onOpenCodex,
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("📜 Księga Wiedzy Śródziemia")
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { showAboutDialog = true }) {
            Text(stringResource(R.string.about))
        }

        Spacer(modifier = Modifier.height(48.dp))
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(stringResource(R.string.about)) },
            text = { Text(stringResource(R.string.legal_disclaimer)) },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
