package com.mahmoudgerman.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TestBestScore(
    val score: Int,
    val total: Int
) {
    val percent: Int get() = if (total == 0) 0 else ((score * 100f) / total).toInt()
    val stars: Int
        get() = when {
            percent >= 90 -> 3
            percent >= 70 -> 2
            percent >= 40 -> 1
            else -> 0
        }
}

data class LearningProgress(
    val masteredIds: Set<String> = emptySet(),
    val reviewIds: Set<String> = emptySet(),
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalXp: Int = 0,
    val bestQuizPercent: Int = 0,
    val articleAttempts: Int = 0,
    val articleCorrect: Int = 0,
    val testScores: Map<String, TestBestScore> = emptyMap()
) {
    val articleAccuracyPercent: Int
        get() = if (articleAttempts == 0) 0 else ((articleCorrect * 100f) / articleAttempts).toInt()
}

class ProgressStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _progress = MutableStateFlow(load())
    val progress: StateFlow<LearningProgress> = _progress.asStateFlow()

    private fun load(): LearningProgress {
        val mastered = prefs.getStringSet(KEY_MASTERED, emptySet())?.toSet() ?: emptySet()
        val review = prefs.getStringSet(KEY_REVIEW, emptySet())?.toSet() ?: emptySet()
        val scores = buildMap {
            TestType.entries.forEach { type ->
                val raw = prefs.getString("${KEY_TEST_PREFIX}${type.id}", null)
                if (!raw.isNullOrBlank()) {
                    val parts = raw.split("/")
                    val s = parts.getOrNull(0)?.toIntOrNull()
                    val t = parts.getOrNull(1)?.toIntOrNull()
                    if (s != null && t != null && t > 0) {
                        put(type.id, TestBestScore(s, t))
                    }
                }
            }
        }
        return LearningProgress(
            masteredIds = mastered,
            reviewIds = review,
            currentStreak = prefs.getInt(KEY_STREAK, 0),
            bestStreak = prefs.getInt(KEY_BEST_STREAK, 0),
            totalXp = prefs.getInt(KEY_XP, 0),
            bestQuizPercent = prefs.getInt(KEY_BEST_QUIZ, 0),
            articleAttempts = prefs.getInt(KEY_ARTICLE_ATTEMPTS, 0),
            articleCorrect = prefs.getInt(KEY_ARTICLE_CORRECT, 0),
            testScores = scores
        )
    }

    fun markMastered(wordId: String) {
        val cur = _progress.value
        val alreadyMastered = wordId in cur.masteredIds
        val updatedMastered = cur.masteredIds + wordId
        val updatedReview = cur.reviewIds - wordId
        val xpGain = if (alreadyMastered) 0 else 10
        val newXp = cur.totalXp + xpGain
        prefs.edit()
            .putStringSet(KEY_MASTERED, updatedMastered)
            .putStringSet(KEY_REVIEW, updatedReview)
            .putInt(KEY_XP, newXp)
            .apply()
        _progress.value = cur.copy(
            masteredIds = updatedMastered,
            reviewIds = updatedReview,
            totalXp = newXp
        )
    }

    fun toggleMastered(wordId: String) {
        val cur = _progress.value
        if (wordId in cur.masteredIds) {
            val updated = cur.masteredIds - wordId
            prefs.edit().putStringSet(KEY_MASTERED, updated).apply()
            _progress.value = cur.copy(masteredIds = updated)
        } else {
            markMastered(wordId)
        }
    }

    fun markNeedsReview(wordId: String) {
        val cur = _progress.value
        val updatedMastered = cur.masteredIds - wordId
        val updatedReview = cur.reviewIds + wordId
        prefs.edit()
            .putStringSet(KEY_MASTERED, updatedMastered)
            .putStringSet(KEY_REVIEW, updatedReview)
            .apply()
        _progress.value = cur.copy(
            masteredIds = updatedMastered,
            reviewIds = updatedReview
        )
    }

    fun recordAnswerStreak(isCorrect: Boolean, xpReward: Int = 5) {
        val cur = _progress.value
        val newStreak = if (isCorrect) cur.currentStreak + 1 else 0
        val newBest = maxOf(cur.bestStreak, newStreak)
        val newXp = if (isCorrect) cur.totalXp + xpReward else cur.totalXp
        prefs.edit()
            .putInt(KEY_STREAK, newStreak)
            .putInt(KEY_BEST_STREAK, newBest)
            .putInt(KEY_XP, newXp)
            .apply()
        _progress.value = cur.copy(
            currentStreak = newStreak,
            bestStreak = newBest,
            totalXp = newXp
        )
    }

    fun recordArticleAttempt(isCorrect: Boolean) {
        val cur = _progress.value
        val attempts = cur.articleAttempts + 1
        val correct = cur.articleCorrect + if (isCorrect) 1 else 0
        val newStreak = if (isCorrect) cur.currentStreak + 1 else 0
        val newBest = maxOf(cur.bestStreak, newStreak)
        val newXp = if (isCorrect) cur.totalXp + 6 else cur.totalXp
        prefs.edit()
            .putInt(KEY_ARTICLE_ATTEMPTS, attempts)
            .putInt(KEY_ARTICLE_CORRECT, correct)
            .putInt(KEY_STREAK, newStreak)
            .putInt(KEY_BEST_STREAK, newBest)
            .putInt(KEY_XP, newXp)
            .apply()
        _progress.value = cur.copy(
            articleAttempts = attempts,
            articleCorrect = correct,
            currentStreak = newStreak,
            bestStreak = newBest,
            totalXp = newXp
        )
    }

    fun recordQuizResult(percent: Int) {
        val cur = _progress.value
        val best = maxOf(cur.bestQuizPercent, percent)
        val bonusXp = if (percent >= 80) 20 else 10
        val newXp = cur.totalXp + bonusXp
        prefs.edit()
            .putInt(KEY_BEST_QUIZ, best)
            .putInt(KEY_XP, newXp)
            .apply()
        _progress.value = cur.copy(bestQuizPercent = best, totalXp = newXp)
    }

    fun recordTestScore(testType: TestType, score: Int, total: Int) {
        val cur = _progress.value
        val existing = cur.testScores[testType.id]
        val candidate = TestBestScore(score, total)
        val shouldReplace = existing == null || candidate.percent >= existing.percent
        val updatedScores = cur.testScores.toMutableMap()
        if (shouldReplace) {
            updatedScores[testType.id] = candidate
            prefs.edit().putString("${KEY_TEST_PREFIX}${testType.id}", "$score/$total").apply()
        }
        val bonusXp = score * 8
        val newXp = cur.totalXp + bonusXp
        prefs.edit().putInt(KEY_XP, newXp).apply()
        _progress.value = cur.copy(testScores = updatedScores, totalXp = newXp)
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        _progress.value = LearningProgress()
    }

    companion object {
        private const val PREFS_NAME = "mahmoud_german_progress"
        private const val KEY_MASTERED = "mastered_ids"
        private const val KEY_REVIEW = "review_ids"
        private const val KEY_STREAK = "current_streak"
        private const val KEY_BEST_STREAK = "best_streak"
        private const val KEY_XP = "total_xp"
        private const val KEY_BEST_QUIZ = "best_quiz_percent"
        private const val KEY_ARTICLE_ATTEMPTS = "article_attempts"
        private const val KEY_ARTICLE_CORRECT = "article_correct"
        private const val KEY_TEST_PREFIX = "test_best_"
    }
}
