package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pikselLabDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "piksel_lab_progress"
)

data class UserProgress(
    val completedChapters: Set<String> = emptySet(),
    val masteredQuestions: Set<String> = emptySet(),
    val bestQuizPercent: Int = 0
)

class ProgressRepository(private val context: Context) {
    private val completedChaptersKey = stringSetPreferencesKey("completed_chapters")
    private val masteredQuestionsKey = stringSetPreferencesKey("mastered_questions")
    private val bestQuizPercentKey = intPreferencesKey("best_quiz_percent")

    val progressFlow: Flow<UserProgress> = context.pikselLabDataStore.data.map { prefs ->
        UserProgress(
            completedChapters = prefs[completedChaptersKey] ?: emptySet(),
            masteredQuestions = prefs[masteredQuestionsKey] ?: emptySet(),
            bestQuizPercent = prefs[bestQuizPercentKey] ?: 0
        )
    }

    suspend fun toggleChapterCompleted(chapterId: String) {
        context.pikselLabDataStore.edit { prefs ->
            val current = prefs[completedChaptersKey] ?: emptySet()
            prefs[completedChaptersKey] = if (chapterId in current) {
                current - chapterId
            } else {
                current + chapterId
            }
        }
    }

    suspend fun recordQuizResult(correctIds: Set<String>, percent: Int) {
        context.pikselLabDataStore.edit { prefs ->
            val existing = prefs[masteredQuestionsKey] ?: emptySet()
            prefs[masteredQuestionsKey] = existing + correctIds
            val prevBest = prefs[bestQuizPercentKey] ?: 0
            if (percent > prevBest) {
                prefs[bestQuizPercentKey] = percent
            }
        }
    }
}
