package com.example.regexentrenatzailea.engine

import com.example.regexentrenatzailea.model.Exercise
import com.example.regexentrenatzailea.model.ExerciseType
import java.util.regex.Pattern
import java.util.regex.PatternSyntaxException

data class RegexFlags(
    val global: Boolean = true,
    val multiline: Boolean = true,
    val ignoreCase: Boolean = false
) {
    fun toFlagString(): String = buildString {
        if (global) append('g')
        if (multiline) append('m')
        if (ignoreCase) append('i')
    }

    fun toJavaFlags(): Int {
        var f = 0
        if (multiline) f = f or Pattern.MULTILINE
        if (ignoreCase) f = f or Pattern.CASE_INSENSITIVE or Pattern.UNICODE_CASE
        return f
    }
}

data class MatchGroupInfo(
    val index: Int,
    val name: String?,
    val value: String?,
    val start: Int,
    val end: Int
)

data class MatchInfo(
    val matchNumber: Int,
    val value: String,
    val start: Int,
    val end: Int,
    val groups: List<MatchGroupInfo>
)

data class RegexEvalResult(
    val isValid: Boolean,
    val errorMessage: String? = null,
    val matches: List<MatchInfo> = emptyList(),
    val replacedText: String? = null
)

data class CaseResult(
    val text: String,
    val shouldMatch: Boolean,
    val didMatch: Boolean,
    val passed: Boolean,
    val matchRanges: List<IntRange>
)

data class ExerciseCheckResult(
    val isValidPattern: Boolean,
    val errorMessage: String? = null,
    val allPassed: Boolean = false,
    val statusMessage: String = "",
    val baiResults: List<CaseResult> = emptyList(),
    val ezResults: List<CaseResult> = emptyList(),
    val evalResult: RegexEvalResult? = null
)

data class TokenExplanation(
    val token: String,
    val title: String,
    val description: String
)

object RegexEngine {

    private val namedGroupRegex = Regex("""\(\?<([a-zA-Z][a-zA-Z0-9]*)>""")

    fun extractNamedGroupNames(pattern: String): List<String> {
        return namedGroupRegex.findAll(pattern).map { it.groupValues[1] }.toList()
    }

    fun evaluate(
        pattern: String,
        text: String,
        flags: RegexFlags,
        replacement: String? = null
    ): RegexEvalResult {
        if (pattern.isEmpty()) {
            return RegexEvalResult(isValid = true, matches = emptyList(), replacedText = text)
        }
        return try {
            val compiled = Pattern.compile(pattern, flags.toJavaFlags())
            val matcher = compiled.matcher(text)
            val namedNames = extractNamedGroupNames(pattern)

            // Map named group -> group index by finding opening parentheses order
            val nameByIndex = mapNamedGroupIndices(pattern, namedNames)

            val matches = mutableListOf<MatchInfo>()
            var count = 0
            while (matcher.find()) {
                count++
                val groups = mutableListOf<MatchGroupInfo>()
                for (g in 1..matcher.groupCount()) {
                    groups.add(
                        MatchGroupInfo(
                            index = g,
                            name = nameByIndex[g],
                            value = matcher.group(g),
                            start = matcher.start(g),
                            end = matcher.end(g)
                        )
                    )
                }
                matches.add(
                    MatchInfo(
                        matchNumber = count,
                        value = matcher.group(),
                        start = matcher.start(),
                        end = matcher.end(),
                        groups = groups
                    )
                )
                if (!flags.global) break
                if (count > 500) break // safety guard
            }

            val replaced = if (replacement != null) {
                try {
                    val m2 = compiled.matcher(text)
                    if (flags.global) m2.replaceAll(replacement) else m2.replaceFirst(replacement)
                } catch (e: Exception) {
                    "Errorea ordezkapenean: ${e.message}"
                }
            } else null

            RegexEvalResult(
                isValid = true,
                matches = matches,
                replacedText = replaced
            )
        } catch (e: PatternSyntaxException) {
            RegexEvalResult(
                isValid = false,
                errorMessage = e.description ?: e.message ?: "Regex sintaxi errorea"
            )
        }
    }

    private fun mapNamedGroupIndices(pattern: String, names: List<String>): Map<Int, String> {
        if (names.isEmpty()) return emptyMap()
        val result = mutableMapOf<Int, String>()
        var groupIdx = 0
        var i = 0
        var inCharClass = false
        while (i < pattern.length) {
            val c = pattern[i]
            if (c == '\\') {
                i += 2
                continue
            }
            if (c == '[') inCharClass = true
            else if (c == ']') inCharClass = false
            else if (c == '(' && !inCharClass) {
                val rest = pattern.substring(i)
                if (rest.startsWith("(?:") || rest.startsWith("(?=") || rest.startsWith("(?!") ||
                    rest.startsWith("(?<=") || rest.startsWith("(?<!") || rest.startsWith("(?#")
                ) {
                    // non-capturing
                } else {
                    groupIdx++
                    val m = namedGroupRegex.find(rest)
                    if (m != null && m.range.first == 0) {
                        result[groupIdx] = m.groupValues[1]
                    }
                }
            }
            i++
        }
        return result
    }

    fun checkExercise(
        exercise: Exercise,
        userPattern: String,
        userReplacement: String,
        flags: RegexFlags
    ): ExerciseCheckResult {
        if (userPattern.isBlank()) {
            return ExerciseCheckResult(
                isValidPattern = true,
                allPassed = false,
                statusMessage = "Idatzi zure regexa probatzeko"
            )
        }

        // Validate compilation first
        val compiled = try {
            Pattern.compile(userPattern, flags.toJavaFlags())
        } catch (e: PatternSyntaxException) {
            return ExerciseCheckResult(
                isValidPattern = false,
                errorMessage = e.description ?: e.message ?: "Sintaxi errorea"
            )
        }

        // Case 1: Bai / Ez validation exercises
        if (exercise.baiCases.isNotEmpty() || exercise.ezCases.isNotEmpty()) {
            val baiResults = exercise.baiCases.map { line ->
                val m = compiled.matcher(line)
                val ranges = mutableListOf<IntRange>()
                while (m.find()) {
                    if (m.start() < m.end()) ranges.add(m.start() until m.end())
                    if (!flags.global) break
                }
                val matched = ranges.isNotEmpty() || compiled.matcher(line).find()
                CaseResult(
                    text = line,
                    shouldMatch = true,
                    didMatch = matched,
                    passed = matched,
                    matchRanges = ranges
                )
            }
            val ezResults = exercise.ezCases.map { line ->
                val m = compiled.matcher(line)
                val ranges = mutableListOf<IntRange>()
                while (m.find()) {
                    if (m.start() < m.end()) ranges.add(m.start() until m.end())
                    if (!flags.global) break
                }
                val matched = ranges.isNotEmpty() || compiled.matcher(line).find()
                CaseResult(
                    text = line,
                    shouldMatch = false,
                    didMatch = matched,
                    passed = !matched,
                    matchRanges = ranges
                )
            }
            val allPassed = baiResults.all { it.passed } && ezResults.all { it.passed }
            val passedCount = baiResults.count { it.passed } + ezResults.count { it.passed }
            val total = baiResults.size + ezResults.size
            val msg = if (allPassed) {
                "Zuzena! Kasu guztiak ($passedCount/$total) gaindituta!"
            } else {
                "$passedCount/$total kasu zuzen. Zuzendu gorriz daudenak."
            }
            return ExerciseCheckResult(
                isValidPattern = true,
                allPassed = allPassed,
                statusMessage = msg,
                baiResults = baiResults,
                ezResults = ezResults
            )
        }

        // Case 2: Ordezkatu (Substitution)
        if (exercise.type == ExerciseType.ORDEZKATU && exercise.testText != null) {
            val eval = evaluate(userPattern, exercise.testText, flags, userReplacement)
            val expected = exercise.expectedReplacedText
            val passed = expected != null && eval.replacedText == expected
            val msg = if (passed) {
                "Zuzena! Ordezkapena bat dator: $expected"
            } else {
                "Espero den emaitza: $expected"
            }
            return ExerciseCheckResult(
                isValidPattern = eval.isValid,
                errorMessage = eval.errorMessage,
                allPassed = passed,
                statusMessage = msg,
                evalResult = eval
            )
        }

        // Case 3: Atera / Irakurri / Akatsa with testText
        if (exercise.testText != null) {
            val eval = evaluate(userPattern, exercise.testText, flags)
            val passed = when {
                exercise.expectedNamedGroups.isNotEmpty() -> {
                    val first = eval.matches.firstOrNull()
                    if (first == null) false
                    else {
                        val foundMap = first.groups.filter { it.name != null }
                            .associate { it.name!! to (it.value ?: "") }
                        exercise.expectedNamedGroups.all { (k, v) -> foundMap[k] == v }
                    }
                }
                exercise.expectedGroups.isNotEmpty() -> {
                    val first = eval.matches.firstOrNull()
                    val allGroupValues = eval.matches.flatMap { m -> m.groups.mapNotNull { it.value } }
                    val firstGroupValues = first?.groups?.mapNotNull { it.value } ?: emptyList()
                    firstGroupValues == exercise.expectedGroups || allGroupValues == exercise.expectedGroups
                }
                exercise.expectedMatches.isNotEmpty() -> {
                    val matchedValues = eval.matches.map { it.value }
                    val groupValues = eval.matches.flatMap { m -> m.groups.mapNotNull { it.value } }
                    matchedValues == exercise.expectedMatches || groupValues == exercise.expectedMatches
                }
                else -> eval.matches.isNotEmpty()
            }
            val msg = if (passed) {
                "Zuzena! Bat-etortzeak eta taldeak espero bezala atera dira!"
            } else {
                "Probatu berriro — begiratu bat-etortzeak eta taldeak behean."
            }
            return ExerciseCheckResult(
                isValidPattern = eval.isValid,
                errorMessage = eval.errorMessage,
                allPassed = passed,
                statusMessage = msg,
                evalResult = eval
            )
        }

        return ExerciseCheckResult(isValidPattern = true, allPassed = false)
    }

    /**
     * Regex101-style token-by-token explanation in Basque.
     */
    fun explainTokens(pattern: String): List<TokenExplanation> {
        if (pattern.isEmpty()) return emptyList()
        val list = mutableListOf<TokenExplanation>()
        var i = 0
        while (i < pattern.length) {
            val c = pattern[i]
            when {
                c == '^' -> {
                    list.add(TokenExplanation("^", "Hasierako aingura", "Lerroaren edo testuaren hasiera markatzen du."))
                    i++
                }
                c == '$' -> {
                    list.add(TokenExplanation("$", "Amaierako aingura", "Lerroaren edo testuaren amaiera markatzen du."))
                    i++
                }
                c == '.' -> {
                    list.add(TokenExplanation(".", "Edozein karaktere", "Edozein karaktere bakar onartzen du (lerro-jauzia ezik)."))
                    i++
                }
                c == '|' -> {
                    list.add(TokenExplanation("|", "Alternatiba (EDO)", "Ezkerreko edo eskuineko aukera hautatzen du."))
                    i++
                }
                c == '\\' && i + 1 < pattern.length -> {
                    val next = pattern[i + 1]
                    val tok = "\\$next"
                    val (title, desc) = when (next) {
                        'd' -> "Digitu bat" to "0tik 9rako digitu bat ([0-9])."
                        'D' -> "Ez-digitua" to "Digitua EZ den edozein karaktere."
                        'w' -> "Hitz-karakterea" to "Letra, digitua edo azpimarra ([A-Za-z0-9_])."
                        'W' -> "Ez hitz-karakterea" to "Hitz-karakterea EZ den edozer."
                        's' -> "Zuriunea" to "Zuriunea, tabulazioa edo lerro-jauzia."
                        'S' -> "Ez-zuriunea" to "Zuriunea EZ den edozein karaktere."
                        'b' -> "Hitz-muga" to "Hitz baten hasiera edo amaiera posizioa."
                        'B' -> "Ez hitz-muga" to "Hitz barruko posizioa."
                        in '1'..'9' -> "Atzera-erreferentzia ($tok)" to "$next. taldean harrapatutako testu bera errepikatzen du."
                        else -> "Ihes egindako literala" to "«$next» karakterea literalki bilatzen du."
                    }
                    list.add(TokenExplanation(tok, title, desc))
                    i += 2
                }
                c == '[' -> {
                    var j = i + 1
                    while (j < pattern.length) {
                        if (pattern[j] == '\\') { j += 2; continue }
                        if (pattern[j] == ']') break
                        j++
                    }
                    val endIdx = if (j < pattern.length) j + 1 else pattern.length
                    val cls = pattern.substring(i, endIdx)
                    if (cls.startsWith("[^")) {
                        list.add(TokenExplanation(cls, "Klase ukatua", "Barruko karaktereak EZ diren edozein karaktere bakar."))
                    } else {
                        list.add(TokenExplanation(cls, "Karaktere-klasea", "Barruan zerrendatutako karaktereetako BAT onartzen du."))
                    }
                    i = endIdx
                }
                c == '{' -> {
                    val endBrace = pattern.indexOf('}', i)
                    if (endBrace != -1) {
                        val q = pattern.substring(i, endBrace + 1)
                        val inner = q.removePrefix("{").removeSuffix("}")
                        val desc = when {
                            !inner.contains(',') -> "Aurrekoa zehazki $inner aldiz."
                            inner.endsWith(',') -> "Aurrekoa gutxienez ${inner.dropLast(1)} aldiz."
                            else -> {
                                val parts = inner.split(',')
                                "Aurrekoa ${parts[0]} eta ${parts[1]} aldiz artean."
                            }
                        }
                        list.add(TokenExplanation(q, "Kuantifikatzailea", desc))
                        i = endBrace + 1
                    } else {
                        list.add(TokenExplanation("{", "Literala", "«{» karakterea."))
                        i++
                    }
                }
                c == '*' || c == '+' || c == '?' -> {
                    val isLazy = (i + 1 < pattern.length && pattern[i + 1] == '?')
                    val tok = if (isLazy) "${c}?" else "$c"
                    val (title, desc) = when (tok) {
                        "*" -> "Kuantifikatzailea (gutiziatsua)" to "Aurrekoa 0 aldiz edo gehiago (ahalik eta gehien)."
                        "*?" -> "Kuantifikatzaile alferra (lazy)" to "Aurrekoa 0 aldiz edo gehiago (ahalik eta gutxien)."
                        "+" -> "Kuantifikatzailea (gutiziatsua)" to "Aurrekoa 1 aldiz edo gehiago (ahalik eta gehien)."
                        "+?" -> "Kuantifikatzaile alferra (lazy)" to "Aurrekoa 1 aldiz edo gehiago (ahalik eta gutxien)."
                        "?" -> "Aukerakoa" to "Aurrekoa 0 edo 1 aldiz."
                        "??" -> "Aukerako alferra" to "Aurrekoa 0 edo 1 aldiz (ahalik eta gutxien)."
                        else -> "Kuantifikatzailea" to ""
                    }
                    list.add(TokenExplanation(tok, title, desc))
                    i += if (isLazy) 2 else 1
                }
                c == '(' -> {
                    val rest = pattern.substring(i)
                    when {
                        rest.startsWith("(?=") -> {
                            list.add(TokenExplanation("(?=", "Aurrera begiratu positiboa", "Eskuinean barruko patroia DAGOELA egiaztatzen du (kontsumitu gabe)."))
                            i += 3
                        }
                        rest.startsWith("(?!") -> {
                            list.add(TokenExplanation("(?!", "Aurrera begiratu negatiboa", "Eskuinean barruko patroia EZ dagoela egiaztatzen du."))
                            i += 3
                        }
                        rest.startsWith("(?<=") -> {
                            list.add(TokenExplanation("(?<=", "Atzera begiratu positiboa", "Ezkerrean barruko patroia DAGOELA egiaztatzen du (kontsumitu gabe)."))
                            i += 4
                        }
                        rest.startsWith("(?<!") -> {
                            list.add(TokenExplanation("(?<!", "Atzera begiratu negatiboa", "Ezkerrean barruko patroia EZ dagoela egiaztatzen du."))
                            i += 4
                        }
                        rest.startsWith("(?:") -> {
                            list.add(TokenExplanation("(?:", "Talde ez-harrapatzailea", "Elementuak taldekatzen ditu harrapaketa-talderik sortu gabe."))
                            i += 3
                        }
                        rest.startsWith("(?<") -> {
                            val closeAngle = rest.indexOf('>')
                            if (closeAngle > 3) {
                                val name = rest.substring(3, closeAngle)
                                val tok = rest.substring(0, closeAngle + 1)
                                list.add(TokenExplanation(tok, "Izendun taldea ($name)", "Barrukoa «$name» izeneko taldean harrapatzen du."))
                                i += closeAngle + 1
                            } else {
                                list.add(TokenExplanation("(", "Talde hasiera", "Harrapaketa-talde bat irekitzen du."))
                                i++
                            }
                        }
                        else -> {
                            list.add(TokenExplanation("(", "Harrapaketa-taldea", "Talde bat irekitzen du (gero $1, $2... gisa erabiltzeko)."))
                            i++
                        }
                    }
                }
                c == ')' -> {
                    list.add(TokenExplanation(")", "Talde amaiera", "Irekitako taldea edo begiratua ixten du."))
                    i++
                }
                else -> {
                    // Group consecutive literal characters
                    var j = i + 1
                    val special = setOf('^', '$', '.', '|', '\\', '[', '{', '*', '+', '?', '(', ')')
                    while (j < pattern.length && pattern[j] !in special) {
                        j++
                    }
                    val lit = pattern.substring(i, j)
                    list.add(TokenExplanation(lit, "Testu literala", "«$lit» karaktereak literalki bilatzen ditu."))
                    i = j
                }
            }
        }
        return list
    }
}
