package com.example.microgoal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.microgoal.MicroGoalViewModel.UiEntry
import com.example.microgoal.ui.theme.MicroGoalTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MicroGoalViewModel by viewModels {
        MicroGoalViewModel.Factory(GoalRepository(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ResetScheduler.scheduleNext(this)
        setContent {
            MicroGoalTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                MicroGoalScreen(
                    uiState = uiState,
                    onGoalChange = viewModel::editTodayGoal,
                    onMarkDone = viewModel::markTodayDone,
                    onClearToday = viewModel::clearToday
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MicroGoalScreen(
    uiState: MicroGoalViewModel.UiState,
    onGoalChange: (String) -> Unit,
    onMarkDone: () -> Unit,
    onClearToday: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Micro Goal") },
                actions = {
                    TextButton(onClick = onClearToday) {
                        Text(text = "Clear")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = uiState.prettyDate,
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.todayGoal,
                onValueChange = onGoalChange,
                label = { Text("Today’s tiny goal") },
                placeholder = { Text("Today’s tiny goal") },
                singleLine = true
            )

            val markDoneEnabled = uiState.todayGoal.isNotBlank() && !uiState.isTodayDone
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = onMarkDone,
                enabled = markDoneEnabled
            ) {
                Text(text = if (uiState.isTodayDone) "Done" else "Mark Done")
            }

            AssistChip(
                onClick = {},
                label = { Text(text = "Streak: ${'$'}{uiState.streak}") },
                enabled = false
            )

            Text(
                text = "Recent",
                style = MaterialTheme.typography.titleMedium
            )

            uiState.recent.forEach { entry ->
                RecentEntryRow(entry = entry)
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))

            Text(
                text = "No accounts • No cloud • Offline",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun RecentEntryRow(entry: UiEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = entry.prettyDate,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = entry.goal.ifBlank { " " },
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = if (entry.isDone) "\u2713" else "•",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewMicroGoalScreen() {
    val sampleEntries = DateUtils.lastNDaysKeys(5).mapIndexed { index, key ->
        UiEntry(
            dateKey = key,
            prettyDate = DateUtils.prettyFromKey(key),
            goal = if (index == 0) "Read 5 pages" else "",
            isDone = index < 2
        )
    }
    MicroGoalTheme {
        MicroGoalScreen(
            uiState = MicroGoalViewModel.UiState(
                dateKey = DateUtils.todayKey(),
                prettyDate = DateUtils.prettyToday(),
                todayGoal = "Meditate 5 minutes",
                isTodayDone = false,
                streak = 3,
                recent = sampleEntries
            ),
            onGoalChange = {},
            onMarkDone = {},
            onClearToday = {}
        )
    }
}
