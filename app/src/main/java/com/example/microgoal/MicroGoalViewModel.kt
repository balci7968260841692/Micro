package com.example.microgoal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MicroGoalViewModel(private val repository: GoalRepository) : ViewModel() {

    data class UiEntry(
        val dateKey: String,
        val prettyDate: String,
        val goal: String,
        val isDone: Boolean
    )

    data class UiState(
        val dateKey: String,
        val prettyDate: String,
        val todayGoal: String,
        val isTodayDone: Boolean,
        val streak: Int,
        val recent: List<UiEntry>
    ) {
        companion object {
            val Empty = UiState(
                dateKey = DateUtils.todayKey(),
                prettyDate = DateUtils.prettyToday(),
                todayGoal = "",
                isTodayDone = false,
                streak = 0,
                recent = emptyList()
            )
        }
    }

    val uiState: StateFlow<UiState> = repository
        .observeAll()
        .map { entries ->
            val todayKey = DateUtils.todayKey()
            val todayEntry = entries[todayKey] ?: GoalRepository.GoalEntry(goal = "", done = false)
            val streak = DateUtils.computeStreak(entries.filterValues { it.done }.keys)
            val recent = DateUtils.lastNDaysKeys(14).map { key ->
                val entry = entries[key]
                UiEntry(
                    dateKey = key,
                    prettyDate = DateUtils.prettyFromKey(key),
                    goal = entry?.goal.orEmpty(),
                    isDone = entry?.done == true
                )
            }
            UiState(
                dateKey = todayKey,
                prettyDate = DateUtils.prettyToday(),
                todayGoal = todayEntry.goal,
                isTodayDone = todayEntry.done,
                streak = streak,
                recent = recent
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UiState.Empty
        )

    init {
        viewModelScope.launch {
            repository.ensureDayInitialized(DateUtils.todayKey())
        }
    }

    fun editTodayGoal(text: String) {
        viewModelScope.launch {
            repository.updateGoal(DateUtils.todayKey(), text)
        }
    }

    fun markTodayDone() {
        viewModelScope.launch {
            repository.setDone(DateUtils.todayKey(), true)
        }
    }

    fun clearToday() {
        viewModelScope.launch {
            repository.clear(DateUtils.todayKey())
        }
    }

    class Factory(private val repository: GoalRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MicroGoalViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MicroGoalViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class ${'$'}{modelClass.name}")
        }
    }
}
