package com.example.regexentrenatzailea.data

import android.content.Context
import android.content.SharedPreferences
import com.example.regexentrenatzailea.engine.RegexFlags
import org.json.JSONArray
import org.json.JSONObject

data class ExamStats(
    val examsTaken: Int,
    val bestScoreTen: Float,
    val totalCorrect: Int,
    val totalAnswered: Int,
    val failedIds: Set<String>,
    val masteredIds: Set<String>
) {
    val accuracyPercent: Int
        get() = if (totalAnswered == 0) 0 else ((totalCorrect * 100f) / totalAnswered).toInt()

    val levelTitle: String
        get() = when {
            examsTaken == 0 && totalAnswered == 0 -> "Hasiberria"
            masteredIds.size >= 50 && failedIds.isEmpty() -> "Maisua (Azterketarako guztiz prest!)"
            bestScoreTen >= 9.0f && failedIds.isEmpty() -> "Maisua (Azterketarako prest!)"
            bestScoreTen >= 8.0f || masteredIds.size >= 30 -> "Aurreratua"
            bestScoreTen >= 6.0f || masteredIds.size >= 15 -> "Ertaina"
            else -> "Oinarrizkoa"
        }
}

data class SavedExamAnswer(
    val exerciseId: String,
    val userPattern: String,
    val passed: Boolean
)

data class ActiveExamSession(
    val examTitle: String,
    val questionIds: List<String>,
    val currentIndex: Int,
    val answers: List<SavedExamAnswer>,
    val draftPattern: String = "",
    val draftReplacement: String = ""
) {
    val currentScore: Int get() = answers.count { it.passed }
}

data class SavedPlaygroundState(
    val pattern: String,
    val text: String,
    val flags: RegexFlags
)

class ProgressStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("regex_entrenatzailea_prefs", Context.MODE_PRIVATE)

    // ==================== EXERCISES PROGRESS ====================

    fun getCompletedIds(): Set<String> {
        return prefs.getStringSet(KEY_COMPLETED, emptySet())?.toSet() ?: emptySet()
    }

    fun markCompleted(exerciseId: String, completed: Boolean = true): Set<String> {
        val current = getCompletedIds().toMutableSet()
        if (completed) current.add(exerciseId) else current.remove(exerciseId)
        prefs.edit().putStringSet(KEY_COMPLETED, current).apply()
        return current
    }

    fun saveUserPattern(exerciseId: String, pattern: String) {
        prefs.edit().putString("pat_$exerciseId", pattern).apply()
    }

    fun getUserPattern(exerciseId: String): String? {
        return prefs.getString("pat_$exerciseId", null)
    }

    // ==================== THEME & NAVIGATION MEMORY ====================

    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, true)

    fun setDarkTheme(dark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, dark).apply()
    }

    fun saveLastTab(tabName: String) {
        prefs.edit().putString(KEY_LAST_TAB, tabName).apply()
    }

    fun getLastTab(): String? = prefs.getString(KEY_LAST_TAB, null)

    fun saveActiveExerciseId(exerciseId: String?) {
        prefs.edit().putString(KEY_ACTIVE_EXERCISE, exerciseId).apply()
    }

    fun getActiveExerciseId(): String? = prefs.getString(KEY_ACTIVE_EXERCISE, null)

    // ==================== PLAYGROUND MEMORY ====================

    fun savePlayground(pattern: String, text: String, flags: RegexFlags) {
        prefs.edit()
            .putString(KEY_PG_PATTERN, pattern)
            .putString(KEY_PG_TEXT, text)
            .putString(KEY_PG_FLAGS, flags.toFlagString())
            .apply()
    }

    fun getPlayground(): SavedPlaygroundState {
        val pat = prefs.getString(KEY_PG_PATTERN, """[\w.+-]+@[\w-]+\.\w+""") ?: """[\w.+-]+@[\w-]+\.\w+"""
        val txt = prefs.getString(
            KEY_PG_TEXT,
            "Bezeroa: Ane Etxeberria, ane.etxe@gmail.com\nHarremana: info@goierri.eus\nOharra: spam@"
        ) ?: ""
        val fl = prefs.getString(KEY_PG_FLAGS, "gm") ?: "gm"
        return SavedPlaygroundState(
            pattern = pat,
            text = txt,
            flags = RegexFlags(
                global = 'g' in fl,
                multiline = 'm' in fl,
                ignoreCase = 'i' in fl
            )
        )
    }

    // ==================== EXAM STATS, MASTERY & MISTAKE QUEUE ====================

    fun getExamStats(): ExamStats {
        return ExamStats(
            examsTaken = prefs.getInt(KEY_EXAMS_TAKEN, 0),
            bestScoreTen = prefs.getFloat(KEY_BEST_SCORE, 0f),
            totalCorrect = prefs.getInt(KEY_TOTAL_CORRECT, 0),
            totalAnswered = prefs.getInt(KEY_TOTAL_ANSWERED, 0),
            failedIds = prefs.getStringSet(KEY_FAILED_IDS, emptySet())?.toSet() ?: emptySet(),
            masteredIds = prefs.getStringSet(KEY_MASTERED_IDS, emptySet())?.toSet() ?: emptySet()
        )
    }

    fun recordExamAnswer(exerciseId: String, passed: Boolean): ExamStats {
        val failed = (prefs.getStringSet(KEY_FAILED_IDS, emptySet()) ?: emptySet()).toMutableSet()
        val mastered = (prefs.getStringSet(KEY_MASTERED_IDS, emptySet()) ?: emptySet()).toMutableSet()
        if (passed) {
            failed.remove(exerciseId)
            mastered.add(exerciseId)
        } else {
            failed.add(exerciseId)
        }
        val totalCorrect = prefs.getInt(KEY_TOTAL_CORRECT, 0) + if (passed) 1 else 0
        val totalAnswered = prefs.getInt(KEY_TOTAL_ANSWERED, 0) + 1
        prefs.edit()
            .putStringSet(KEY_FAILED_IDS, failed)
            .putStringSet(KEY_MASTERED_IDS, mastered)
            .putInt(KEY_TOTAL_CORRECT, totalCorrect)
            .putInt(KEY_TOTAL_ANSWERED, totalAnswered)
            .apply()
        return getExamStats()
    }

    fun recordExamFinished(scoreTen: Float): ExamStats {
        val taken = prefs.getInt(KEY_EXAMS_TAKEN, 0) + 1
        val best = maxOf(prefs.getFloat(KEY_BEST_SCORE, 0f), scoreTen)
        prefs.edit()
            .putInt(KEY_EXAMS_TAKEN, taken)
            .putFloat(KEY_BEST_SCORE, best)
            .apply()
        return getExamStats()
    }

    // ==================== ACTIVE EXAM SESSION PERSISTENCE ====================

    fun saveActiveExamSession(session: ActiveExamSession) {
        try {
            val root = JSONObject().apply {
                put("examTitle", session.examTitle)
                put("currentIndex", session.currentIndex)
                put("draftPattern", session.draftPattern)
                put("draftReplacement", session.draftReplacement)
                put("questionIds", JSONArray(session.questionIds))
                val ansArr = JSONArray()
                session.answers.forEach { a ->
                    ansArr.put(
                        JSONObject().apply {
                            put("exerciseId", a.exerciseId)
                            put("userPattern", a.userPattern)
                            put("passed", a.passed)
                        }
                    )
                }
                put("answers", ansArr)
            }
            prefs.edit().putString(KEY_ACTIVE_EXAM_JSON, root.toString()).apply()
        } catch (_: Exception) {
            // ignore serialization failure
        }
    }

    fun getActiveExamSession(): ActiveExamSession? {
        val raw = prefs.getString(KEY_ACTIVE_EXAM_JSON, null) ?: return null
        return try {
            val root = JSONObject(raw)
            val title = root.getString("examTitle")
            val idx = root.getInt("currentIndex")
            val draftPat = root.optString("draftPattern", "")
            val draftRep = root.optString("draftReplacement", "")
            val qArr = root.getJSONArray("questionIds")
            val qIds = (0 until qArr.length()).map { qArr.getString(it) }
            val aArr = root.getJSONArray("answers")
            val ans = (0 until aArr.length()).map {
                val obj = aArr.getJSONObject(it)
                SavedExamAnswer(
                    exerciseId = obj.getString("exerciseId"),
                    userPattern = obj.optString("userPattern", ""),
                    passed = obj.getBoolean("passed")
                )
            }
            if (qIds.isEmpty() || idx >= qIds.size) null
            else ActiveExamSession(title, qIds, idx, ans, draftPat, draftRep)
        } catch (_: Exception) {
            null
        }
    }

    fun clearActiveExamSession() {
        prefs.edit().remove(KEY_ACTIVE_EXAM_JSON).apply()
    }

    companion object {
        private const val KEY_COMPLETED = "completed_exercises"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_LAST_TAB = "last_tab"
        private const val KEY_ACTIVE_EXERCISE = "active_exercise_id"
        private const val KEY_PG_PATTERN = "pg_pattern"
        private const val KEY_PG_TEXT = "pg_text"
        private const val KEY_PG_FLAGS = "pg_flags"
        private const val KEY_EXAMS_TAKEN = "exams_taken"
        private const val KEY_BEST_SCORE = "exam_best_score"
        private const val KEY_TOTAL_CORRECT = "exam_total_correct"
        private const val KEY_TOTAL_ANSWERED = "exam_total_answered"
        private const val KEY_FAILED_IDS = "exam_failed_ids"
        private const val KEY_MASTERED_IDS = "exam_mastered_ids"
        private const val KEY_ACTIVE_EXAM_JSON = "active_exam_session_json"
    }
}
