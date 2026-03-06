package br.edu.ifsp.scl.sc3044653.trucoscoreboardcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrucoScoreBoardComposeApp()
        }
    }
}

@Composable
fun ScoreButtons(
    onAdd1: () -> Unit,
    onAdd3: () -> Unit,
    add3Enabled: Boolean
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
            onClick = onAdd1,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
        ) {
            Text("+1")
        }
        Button(
            onClick = onAdd3,
            enabled = add3Enabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2196F3),
                disabledContainerColor = Color(0xFF888888)
            )
        ) {
            Text("+3")
        }
    }
}


@Composable
fun TeamScore(
    teamName: String,
    score: Int,
    isMao11: Boolean,
    onAdd1: () -> Unit,
    onAdd3: () -> Unit,
    add3Enabled: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = teamName,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = score.toString(),
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFD700)
        )
        if (isMao11) {
            Text(
                text = "⚠️ MÃO DE 11!",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF4444)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        ScoreButtons(
            onAdd1 = onAdd1,
            onAdd3 = onAdd3,
            add3Enabled = add3Enabled
        )
    }
}


@Composable
fun TrucoScoreBoardComposeApp() {
    var scoreA by remember { mutableIntStateOf(0) }
    var scoreB by remember { mutableIntStateOf(0) }
    val maxScore = 12
    val mao11 = 11

    val isMao11A = scoreA == mao11
    val isMao11B = scoreB == mao11
    val maoDeOnze = isMao11A || isMao11B
    val gameOver = scoreA >= maxScore || scoreB >= maxScore

    var showWinnerDialog by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf("") }

    fun addPoints(team: String, points: Int) {
        if (team == "A") {
            scoreA = minOf(scoreA + points, maxScore)
            if (scoreA >= maxScore) { winner = "Equipe A"; showWinnerDialog = true }
        } else {
            scoreB = minOf(scoreB + points, maxScore)
            if (scoreB >= maxScore) { winner = "Equipe B"; showWinnerDialog = true }
        }
    }

    // Dialog de vencedor
    if (showWinnerDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("🏆 Fim de jogo!") },
            text = { Text("$winner venceu a partida!") },
            confirmButton = {
                TextButton(onClick = {
                    scoreA = 0
                    scoreB = 0
                    showWinnerDialog = false
                }) { Text("Nova partida") }
            },
            dismissButton = {
                TextButton(onClick = { showWinnerDialog = false }) { Text("Fechar") }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF1B1B2F)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Título
            Text(
                text = "🃏 TRUCO SCOREBOARD",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD700)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Equipe A
            TeamScore(
                teamName = "Equipe A",
                score = scoreA,
                isMao11 = isMao11A,
                onAdd1 = { if (!gameOver) addPoints("A", 1) },
                onAdd3 = { if (!gameOver) addPoints("A", 3) },
                add3Enabled = !maoDeOnze && !gameOver
            )

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color(0xFF444466))
            Spacer(modifier = Modifier.height(24.dp))

            // Equipe B
            TeamScore(
                teamName = "Equipe B",
                score = scoreB,
                isMao11 = isMao11B,
                onAdd1 = { if (!gameOver) addPoints("B", 1) },
                onAdd3 = { if (!gameOver) addPoints("B", 3) },
                add3Enabled = !maoDeOnze && !gameOver
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Reiniciar
            Button(
                onClick = { scoreA = 0; scoreB = 0 },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
            ) {
                Text("🔄 Reiniciar Partida")
            }
        }
    }
}