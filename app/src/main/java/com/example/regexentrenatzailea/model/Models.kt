package com.example.regexentrenatzailea.model

enum class ExerciseType(val label: String) {
    IDATZI("Idatzi"),
    IRAKURRI("Irakurri"),
    ATERA("Atera"),
    ORDEZKATU("Ordezkatu"),
    AKATSA("Akatsa"),
    BAI_EZ("Bai ala Ez?"),
    GOLFA("Golfa")
}

enum class ExerciseCategory(val label: String) {
    ARIKETAK_1_35("1–35 Ariketak"),
    OINARRIZKOA("Oinarrizkoa (G1–G4)"),
    ERTAINA("Ertaina (G5–G8)"),
    AURRERATUA("Aurreratua (G9–G12)"),
    ETXERAKO("Etxerakoak (E1–E8)"),
    SAIOA_2("2. Saioa · Masters (28)")
}

data class Exercise(
    val id: String,
    val displayNumber: String,
    val sectionTitle: String,
    val category: ExerciseCategory,
    val type: ExerciseType,
    val prompt: String,
    val testText: String? = null,
    val baiCases: List<String> = emptyList(),
    val ezCases: List<String> = emptyList(),
    val initialPattern: String = "",
    val initialGlobal: Boolean = true,
    val initialMultiline: Boolean = true,
    val initialIgnoreCase: Boolean = false,
    val solutionRegex: String,
    val solutionReplacement: String? = null,
    val alternativeRegex: String? = null,
    val expectedAnswerText: String? = null,
    val expectedMatches: List<String> = emptyList(),
    val expectedGroups: List<String> = emptyList(),
    val expectedNamedGroups: Map<String, String> = emptyMap(),
    val expectedReplacedText: String? = null,
    val expectedBoolAnswer: Boolean? = null,
    val golfParLength: Int? = null,
    val hint: String,
    val theoryRule: String,
    val theoryExplanation: String
)

data class TheoryRow(
    val symbol: String,
    val meaning: String,
    val example: String,
    val note: String = ""
)

data class TheoryTopic(
    val id: String,
    val number: String,
    val title: String,
    val summary: String,
    val rows: List<TheoryRow> = emptyList(),
    val tip: String? = null,
    val playgroundPattern: String? = null,
    val playgroundText: String? = null,
    val playgroundFlags: String = "gm"
)
