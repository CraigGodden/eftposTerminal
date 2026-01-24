package com.linkly.idlescreen.phone.modules.help.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@SuppressLint("UnsafeOptInUsageError")
@Serializable
private data class HelpFile @SuppressLint("UnsafeOptInUsageError") constructor(
    val version: Int = 1,
    val retailer: HelpRetailer? = null,
    val topics: List<HelpTopic> = emptyList()
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
private data class HelpRetailer(
    val id: String? = null,
    val name: String? = null,
    val headerImage: String? = null   // path under assets/idle/help/
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
private data class HelpTopic(
    val id: String,
    val title: String,
    val description: String? = null,
    val questions: List<HelpQuestion> = emptyList()
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
private data class HelpQuestion(
    val id: String,
    val question: String,
    val answer: List<HelpAnswerLine> = emptyList()
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
private data class HelpAnswerLine(
    val text: String,
    val image: String? = null    // optional image path, e.g. "help/answers/step1.png"
)

private enum class HelpScreenLevel { TOPICS, QUESTIONS, ANSWER }

// Helper to build an asset URI pointing at the help-specific asset folder.
private fun helpAssetPath(rel: String?): String? {
    if (rel.isNullOrBlank()) return null
    // All help assets live under idle/ and can use their own subfolder (e.g. "help/")
    return "file:///android_asset/idle/" + rel.removePrefix("/")
}

private val json = Json { ignoreUnknownKeys = true }

@Composable
fun SettingsAppUi(onExit: () -> Unit) {
    val ctx = LocalContext.current
    var helpFile by remember { mutableStateOf<HelpFile?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }

    var level by remember { mutableStateOf(HelpScreenLevel.TOPICS) }
    var selectedTopic by remember { mutableStateOf<HelpTopic?>(null) }
    var selectedQuestion by remember { mutableStateOf<HelpQuestion?>(null) }

    LaunchedEffect(Unit) {
        try {
            // Load JSON from the help-specific asset folder under idle/help/
            ctx.assets.open("idle/help/help_retailer.json").use { input ->
                val text = input.bufferedReader().readText()
                val parsed = json.decodeFromString(HelpFile.serializer(), text)
                helpFile = parsed
            }
        } catch (e: Exception) {
            loadError = e.message ?: "Failed to load help file"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF394B6A))
            .padding(16.dp)
    ) {
        when {
            loadError != null -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Help",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = loadError ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onExit) { Text("Close") }
                }
            }
            helpFile == null -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Loading help…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
            else -> {
                val file = helpFile!!
                Column(Modifier.fillMaxSize()) {
                    // Optional header image
                    file.retailer?.headerImage?.let { relPath ->
                        val model = helpAssetPath(relPath)
                        if (model != null) {
                            AsyncImage(
                                model = model,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    // Title
                    Text(
                        text = file.retailer?.name ?: "Help",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))

                    Box(modifier = Modifier.weight(1f)) {
                        when (level) {
                            HelpScreenLevel.TOPICS -> {
                                Column(Modifier.fillMaxSize()) {
                                    Text(
                                        text = "Select a topic",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    HelpTopicsList(
                                        topics = file.topics,
                                        onTopicSelected = {
                                            selectedTopic = it
                                            selectedQuestion = null
                                            level = HelpScreenLevel.QUESTIONS
                                        }
                                    )
                                }
                            }
                            HelpScreenLevel.QUESTIONS -> {
                                val topic = selectedTopic
                                if (topic == null) {
                                    level = HelpScreenLevel.TOPICS
                                } else {
                                    Column(Modifier.fillMaxSize()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Button(onClick = { level = HelpScreenLevel.TOPICS }) {
                                                Text("Back")
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = topic.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        if (!topic.description.isNullOrBlank()) {
                                            Text(
                                                text = topic.description!!,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White
                                            )
                                            Spacer(Modifier.height(8.dp))
                                        }
                                        HelpQuestionsList(
                                            questions = topic.questions,
                                            onQuestionSelected = {
                                                selectedQuestion = it
                                                level = HelpScreenLevel.ANSWER
                                            }
                                        )
                                    }
                                }
                            }
                            HelpScreenLevel.ANSWER -> {
                                val topic = selectedTopic
                                val q = selectedQuestion
                                if (topic == null || q == null) {
                                    level = HelpScreenLevel.TOPICS
                                } else {
                                    Column(Modifier.fillMaxSize()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Button(onClick = { level = HelpScreenLevel.QUESTIONS }) {
                                                Text("Back")
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = topic.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = q.question,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(q.answer) { line ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "• ${line.text}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = Color.White
                                                    )
                                                    line.image?.let { imgRel ->
                                                        val model = helpAssetPath(imgRel)
                                                        if (model != null) {
                                                            Spacer(Modifier.height(4.dp))
                                                            AsyncImage(
                                                                model = model,
                                                                contentDescription = null,
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .height(120.dp),
                                                                contentScale = ContentScale.Fit
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(onClick = onExit) { Text("Close") }
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpTopicsList(topics: List<HelpTopic>, onTopicSelected: (HelpTopic) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        items(topics) { topic ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onTopicSelected(topic) },
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4A5D7D))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    if (!topic.description.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = topic.description!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpQuestionsList(questions: List<HelpQuestion>, onQuestionSelected: (HelpQuestion) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        items(questions) { q ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onQuestionSelected(q) },
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4A5D7D))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}
