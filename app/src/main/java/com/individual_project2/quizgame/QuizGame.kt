package com.individual_project2.quizgame

import android.R
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map



@Composable
fun QuizGameScreen(navController: NavController, viewModel: QuizViewModel = viewModel()){
    if(viewModel.isQuizFinished()){
        QuizResultsScreen(score = viewModel.score, navController = navController)
        return
    }

    val question = sampleQuestions[viewModel.currentIndex]

    Box(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
        contentAlignment = Alignment.Center
    ){
        Column(modifier = Modifier.padding(16.dp),horizontalAlignment = Alignment.CenterHorizontally)
        {
            Text("Q${viewModel.currentIndex+1}: ${question.question}",
                style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))

            question.options.forEachIndexed { index, option ->
                val selected = viewModel.selectedAnswers.contains(index)
                Row(modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = {
                            if(question.isMultipleAnswer){
                                if(selected){
                                    viewModel.selectedAnswers.remove(index)
                                }else{
                                    viewModel.selectedAnswers.add(index)
                                }
                            }else{
                                viewModel.selectedAnswers.clear()
                                viewModel.selectedAnswers.add(index)
                            }
                        }
                    )
                    Text(option)
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick={viewModel.confirmAnswer()}){
                Text("Confirm Answer")
            }
        }
    }

}

@Composable
fun QuizRulesScreen(navController: NavController){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ){
        Column(horizontalAlignment = Alignment.CenterHorizontally)
        {
            Text("Quiz Rules", style = MaterialTheme.typography.headlineLarge)
            Text("- Answer all 5 questions.")
            Text("- Some questions have multiple correct answers")
            Text("- Confirm your answer before submitting")
            Text("- Your score will be saved")
            Spacer(Modifier.height(16.dp))
            Button(onClick = {navController.navigate("quiz_game")}) {
                Text("Start Quiz")
            }
        }
    }

}

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "quiz_data")
val SCORE_KEY_PREFIX = stringPreferencesKey("score_")
val userScoreKey = stringPreferencesKey("${SCORE_KEY_PREFIX}$EMAIL_KEY")
suspend fun saveScore(context: Context, newScore: Int){
    val prefs = context.dataStore.data.first()
    val email = prefs[EMAIL_KEY] ?: return
    val scoreHistoryKey = stringPreferencesKey("score_history_$email")
    context.dataStore.edit{ prefs ->
        val existing = prefs[scoreHistoryKey] ?: ""
        val updated = if(existing.isEmpty()) "$newScore" else "$existing,$newScore"
        prefs[scoreHistoryKey] = updated
    }
}

suspend fun getScoreHistory(context: Context): List<Int>{
    val prefs = context.dataStore.data.first()
    val email = prefs[EMAIL_KEY] ?: return emptyList()
    val scoreHistoryKey = stringPreferencesKey("score_history_$email")
    val raw = prefs[scoreHistoryKey] ?: ""
    return raw.split(",").mapNotNull {it.toIntOrNull()}
}

@Composable
fun QuizResultsScreen(score: Int, navController: NavController){
    val context = LocalContext.current
    var scoreHistory by remember {mutableStateOf<List<Int>>(emptyList())}

    LaunchedEffect(Unit) {
        saveScore(context,score)
        scoreHistory = getScoreHistory(context)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ){
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Quiz Complete!", style = MaterialTheme.typography.headlineMedium)
            Text("Your score: $score / ${sampleQuestions.size}")
            Spacer(Modifier.height(16.dp))

            if(scoreHistory.isEmpty()){
                Text("No previous scores yet.")
            }else{
                Text("Previous Scores:")
                scoreHistory.forEachIndexed { index, i ->
                    Text("Attempt ${index+1}: $i / ${sampleQuestions.size}")
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
                horizontalArrangement = Arrangement.Center) {
                Button(onClick = {navController.navigate("quiz_game")}){
                    Text("Retry")
                }
                Button(onClick = {navController.navigate("login_screen")}) {
                    Text("Quit")
                }
            }

        }

    }
}

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswer: Set<Int>,
    val isMultipleAnswer: Boolean
)

val sampleQuestions = listOf(
    QuizQuestion(
        1,
        "How many licks does it take to get to the center of a tootsie pop?",
        listOf("1", "2", "3"),
        setOf(2),
        false
    ),
    QuizQuestion(
        2,
        "Select all the prime numbers",
        listOf("2", "3", "4", "5", "6"),
        setOf(0,1,3),
        true
    ),
    QuizQuestion(
        3,
        "Why couldn't the toilet paper cross the road?",
        listOf("toilet paper can't walk", "it got stuck in a crack", "none of the above"),
        setOf(1),
        false
    ),
    QuizQuestion (
        4,
        "Select all programming languages",
        listOf("Kotlin", "Python", "Japanese", "Creole", "Java", "HTML", "CSS"),
        setOf(0,1,4),
        true
    ),
    QuizQuestion(
        5,
        "Is the Earth round or flat?",
        listOf("round", "flat", "at this point who cares"),
        setOf(2),
        false
    )
)

class QuizViewModel : ViewModel(){
    var currentIndex by mutableStateOf(0)
    var selectedAnswers = mutableStateListOf<Int>()
    var confirmedAnswers = mutableStateMapOf<Int, Set<Int>>()
    var score by mutableStateOf(0)

    fun confirmAnswer(){
        val question = sampleQuestions[currentIndex]
        confirmedAnswers[question.id] = selectedAnswers.toSet()
        if(selectedAnswers.toSet() == question.correctAnswer){
            score++
        }
        selectedAnswers.clear()
        currentIndex++
    }
    fun isQuizFinished() = currentIndex >= sampleQuestions.size
}



