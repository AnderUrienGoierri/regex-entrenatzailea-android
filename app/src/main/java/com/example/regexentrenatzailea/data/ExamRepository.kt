package com.example.regexentrenatzailea.data

import com.example.regexentrenatzailea.model.Exercise
import com.example.regexentrenatzailea.model.ExerciseCategory
import com.example.regexentrenatzailea.model.ExerciseType

object ExamRepository {

    /**
     * 15 brand-new exam exercises covering all 12 rules of REGEXP.pdf
     * (in addition to the 47 class exercises in ExerciseRepository).
     */
    val extraExamExercises: List<Exercise> = listOf(
        Exercise(
            id = "exam_1",
            displayNumber = "A1",
            sectionTitle = "Azterketa · Klaseak",
            category = ExerciseCategory.AURRERATUA,
            type = ExerciseType.IDATZI,
            prompt = "Kolore hamaseitarra (HEX): `#` ikurra + zehazki 6 digitu hamaseitar (0-9, A-F, a-f).",
            baiCases = listOf("#FF5733", "#00ff88", "#1a2B3c"),
            ezCases = listOf("FF5733", "#FFF", "#GG1234", "#1234567"),
            solutionRegex = "^#[0-9A-Fa-f]{6}$",
            hint = "Hasieran # literala, gero [0-9A-Fa-f] klasea zehazki {6} aldiz, ^ eta $ artean.",
            theoryRule = "4., 6. eta 7. arauak",
            theoryExplanation = "^#[0-9A-Fa-f]{6}$ patroiak # derrigortzen du, 6 karaktere hamaseitar zehatz eskatzen ditu eta G letra edo luzera okerrak baztertzen ditu."
        ),
        Exercise(
            id = "exam_2",
            displayNumber = "A2",
            sectionTitle = "Azterketa · Klaseak",
            category = ExerciseCategory.ERTAINA,
            type = ExerciseType.IDATZI,
            prompt = "NIE zenbakia: `X`, `Y` edo `Z` letra larria + 7 digitu + amaierako letra larria (I, Ñ, O, U gabe).",
            baiCases = listOf("X1234567L", "Y7654321Z", "Z0000001A"),
            ezCases = listOf("A1234567L", "x1234567L", "X123456L", "X1234567O"),
            solutionRegex = """^[XYZ]\d{7}[A-HJ-NP-TV-Z]$""",
            hint = "[XYZ] lehen letrarako, \\d{7} zazpi digiturako, eta NANeko klase bera amaierarako.",
            theoryRule = "4., 5., 6. eta 7. arauak",
            theoryExplanation = "NIEak X/Y/Z larriz hasten dira, 7 digitu dituzte eta amaieran kontrol-letra larria (I, Ñ, O, U gabe)."
        ),
        Exercise(
            id = "exam_3",
            displayNumber = "A3",
            sectionTitle = "Azterketa · Alternatiba",
            category = ExerciseCategory.ERTAINA,
            type = ExerciseType.IDATZI,
            prompt = "Euskadiko telefono finkoa: `943`, `944` edo `945`-ez hasten diren 9 digitu (zuriunerik gabe).",
            baiCases = listOf("943123456", "944654321", "945000111"),
            ezCases = listOf("946123456", "94312345", "643123456", "943 123456"),
            solutionRegex = """^94[345]\d{6}$""",
            alternativeRegex = """^(943|944|945)\d{6}$""",
            hint = "Hasieran 94[345] (edo 943|944|945) eta ondoren 6 digitu (\\d{6}).",
            theoryRule = "4., 5., 6. eta 7. arauak",
            theoryExplanation = "94[345] zatiak 943/944/945 aurrizkiak soilik onartzen ditu, eta \\d{6}-k gainerako 6 digituak (guztira 9)."
        ),
        Exercise(
            id = "exam_4",
            displayNumber = "A4",
            sectionTitle = "Azterketa · Ihes egitea",
            category = ExerciseCategory.ERTAINA,
            type = ExerciseType.IDATZI,
            prompt = "Bertsio semantikoa (`X.Y.Z`): hiru zenbaki oso (1+ digitu bakoitza) puntuz bereizita, `v` aukerakoa hasieran.",
            baiCases = listOf("1.0.0", "v2.14.3", "10.2.99"),
            ezCases = listOf("1.0", "v1.0.0.1", "1-0-0", "V1.0.0"),
            solutionRegex = """^v?\d+\.\d+\.\d+$""",
            hint = "Hasieran v? aukerakoa, eta puntuei ihes egin (\\.) zenbakien (\\d+) artean.",
            theoryRule = "2., 5., 6. eta 7. arauak",
            theoryExplanation = "v? aukerakoa da (xehea bakarrik), \\d+ zenbaki bakoitzerako eta \\. puntu literalerako."
        ),
        Exercise(
            id = "exam_5",
            displayNumber = "A5",
            sectionTitle = "Azterketa · Alternatiba",
            category = ExerciseCategory.ERTAINA,
            type = ExerciseType.IDATZI,
            prompt = "Web helbide segurua: `http://` edo `https://`-rekin hasi, domeinua eta gutxienez puntu bat (zuriunerik ez).",
            baiCases = listOf("https://goierri.eus", "http://www.kaixo.com", "https://api.dam.org"),
            ezCases = listOf("ftp://goierri.eus", "https://localhost", "goierri.eus", "https://a b.eus"),
            solutionRegex = """^https?://[\w.-]+\.[a-zA-Z]{2,}$""",
            hint = "Erabili https?:// hasieran, domeinuan puntu literala \\. eta TLDa [a-zA-Z]{2,}.",
            theoryRule = "2., 4., 6. eta 7. arauak",
            theoryExplanation = "https?:// zatiak http:// eta https:// onartzen ditu (s aukerakoa), eta puntu+TLDak localhost nahiz zuriuneak baztertzen ditu."
        ),
        Exercise(
            id = "exam_6",
            displayNumber = "A6",
            sectionTitle = "Azterketa · Klaseak",
            category = ExerciseCategory.AURRERATUA,
            type = ExerciseType.IDATZI,
            prompt = "MAC helbidea: bi karaktereko 6 bloke hamaseitar (0-9, A-F larriak), `:` ikurraz bereizita.",
            baiCases = listOf("00:1A:2B:3C:4D:5E", "FF:FF:FF:00:00:01"),
            ezCases = listOf("00:1a:2b:3c:4d:5e", "00:1A:2B:3C:4D", "00-1A-2B-3C-4D-5E", "00:1G:2B:3C:4D:5E"),
            solutionRegex = "^([0-9A-F]{2}:){5}[0-9A-F]{2}$",
            hint = "Errepikatu ([0-9A-F]{2}:) blokea 5 aldiz eta amaitu [0-9A-F]{2} seigarren blokearekin.",
            theoryRule = "4., 6., 7. eta 9. arauak",
            theoryExplanation = "([0-9A-F]{2}:){5} lehen 5 blokeak bi punturekin, eta [0-9A-F]{2}$ azken blokea. Xeheak, gidoiak eta G baztertzen ditu."
        ),
        Exercise(
            id = "exam_7",
            displayNumber = "A7",
            sectionTitle = "Azterketa · Kuantifikatzaileak",
            category = ExerciseCategory.OINARRIZKOA,
            type = ExerciseType.IDATZI,
            prompt = "Erabiltzaile-izena: letra xehez hasi, ondoren letra xeheak, digituak edo `_`; guztira 4 eta 12 karaktere artean.",
            baiCases = listOf("ander", "ikasle_2026", "a123"),
            ezCases = listOf("1ander", "Ander", "ab1", "oso_luzea_da_izen_hau", "an-der"),
            solutionRegex = "^[a-z][a-z0-9_]{3,11}$",
            hint = "Lehen karakterea [a-z] da; beraz, gainerakoak {3,11} izan behar dira (1+3=4 eta 1+11=12).",
            theoryRule = "4., 6. eta 7. arauak",
            theoryExplanation = "Lehenengo karakterea [a-z] denez (1ander eta Ander baztertuz), atzetik [a-z0-9_]{3,11} jartzen da 4–12 luzera lortzeko."
        ),
        Exercise(
            id = "exam_8",
            displayNumber = "A8",
            sectionTitle = "Azterketa · Aingurak",
            category = ExerciseCategory.OINARRIZKOA,
            type = ExerciseType.IDATZI,
            prompt = "«sql» hitza hitz oso gisa, letra larri edo xeheen edozein konbinaziorekin (`i` bandera erabili).",
            baiCases = listOf("SQL ikasten", "nire sql kontsulta", "Sql"),
            ezCases = listOf("MySQL", "sqlite", "NoSQL"),
            initialIgnoreCase = false,
            solutionRegex = """\bsql\b""",
            hint = "Aktibatu `i` bandera eskuinaldean eta jarri \\b hitz-mugak bi aldeetan.",
            theoryRule = "7. araua (\\b) + 11. araua (i bandera)",
            theoryExplanation = "\\bsql\\b + i banderak SQL/sql/Sql onartzen ditu baina MySQL, sqlite eta NoSQL baztertzen ditu."
        ),
        Exercise(
            id = "exam_9",
            displayNumber = "A9",
            sectionTitle = "Azterketa · Taldeak",
            category = ExerciseCategory.AURRERATUA,
            type = ExerciseType.ATERA,
            prompt = "Atera erabiltzailea eta IP helbidea talde banatan SSH log honetatik.",
            testText = "Failed password for root from 192.168.1.45 port 22",
            solutionRegex = """for (\w+) from (\d+\.\d+\.\d+\.\d+)""",
            expectedGroups = listOf("root", "192.168.1.45"),
            hint = "Erabili «for (\\w+) from (\\d+\\.\\d+\\.\\d+\\.\\d+)» bi talde harrapatzeko.",
            theoryRule = "2., 5. eta 9. arauak",
            theoryExplanation = "1. taldeak erabiltzailea (root) eta 2. taldeak IPa (192.168.1.45) harrapatzen ditu."
        ),
        Exercise(
            id = "exam_10",
            displayNumber = "A10",
            sectionTitle = "Azterketa · Ordezkapena",
            category = ExerciseCategory.AURRERATUA,
            type = ExerciseType.ORDEZKATU,
            prompt = "Ezkutatu txartelaren lehen 12 digituak: `1234-5678-9012-3456` → `****-****-****-3456`.",
            testText = "1234-5678-9012-3456",
            solutionRegex = """\d{4}-\d{4}-\d{4}-(\d{4})""",
            solutionReplacement = "****-****-****-$1",
            expectedReplacedText = "****-****-****-3456",
            hint = "Harrapatu azken 4 digituak talde batean (\\d{4}) eta ordezkatu ****-****-****-$1 jarrita.",
            theoryRule = "6. eta 9. arauak (Ordezkapena)",
            theoryExplanation = "Azken 4 digituak 1. taldean ($1) gordetzen dira eta lehen 12 digituak izartxoekin ordezkatzen dira."
        ),
        Exercise(
            id = "exam_11",
            displayNumber = "A11",
            sectionTitle = "Azterketa · Gutiziatsua vs Alferra",
            category = ExerciseCategory.AURRERATUA,
            type = ExerciseType.ATERA,
            prompt = "Atera HTML `href` atributu bakoitzaren URLa (komatxorik gabe, talde batean).",
            testText = """<a href="https://a.eus">A</a> eta <a href="https://b.eus">B</a>""",
            solutionRegex = """href="(.*?)"""",
            alternativeRegex = """href="([^"]+)"""",
            expectedMatches = listOf("https://a.eus", "https://b.eus"),
            hint = "Erabili alferra (.*?) edo ukatua ([^\"]+) komatxoen barruan.",
            theoryRule = "9. eta 10. arauak (Lazy *?)",
            theoryExplanation = ".*? alferrak lehenengo itxiera-komatxoan gelditzen da, bi URLak bereiz ateraz."
        ),
        Exercise(
            id = "exam_12",
            displayNumber = "A12",
            sectionTitle = "Azterketa · Begiratuak",
            category = ExerciseCategory.AURRERATUA,
            type = ExerciseType.ATERA,
            prompt = "Atera zenbaki positiboak bakarrik (aurretik `-` ikurra duten zenbaki negatiboak baztertuz).",
            testText = "-12 eta 45 eta -7 eta 8",
            solutionRegex = """(?<!-)\b\d+""",
            expectedMatches = listOf("45", "8"),
            hint = "Erabili atzera begiratu negatiboa (?<!-) eta hitz-muga \\b zenbakiaren aurretik.",
            theoryRule = "12. araua · Atzera begiratu negatiboa (?<!...)",
            theoryExplanation = "(?<!-)\\b\\d+ patroiak ezkerrean - ez duten zenbaki osoak bakarrik hartzen ditu (45 eta 8; -12 barruko 2 saihestuz \\b-ri esker)."
        ),
        Exercise(
            id = "exam_13",
            displayNumber = "A13",
            sectionTitle = "Azterketa · Begiratuak",
            category = ExerciseCategory.AURRERATUA,
            type = ExerciseType.IDATZI,
            prompt = "Pasahitz ultra-segurua: 8+ karaktere, larri 1, xehe 1, digitu 1 eta ikur berezi 1 (`@#$%&*!`).",
            baiCases = listOf("Goierri@2026", "aB1!xxxx"),
            ezCases = listOf("Goierri2026", "goierri@2026", "GOIERRI@2026", "Ab1@567"),
            solutionRegex = """^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@#$%&*!]).{8,}$""",
            hint = "Gehitu 4. lookahead bat ikur berezietarako: (?=.*[@#$%&*!]).",
            theoryRule = "12. araua · Hainbat Lookahead kateatzea",
            theoryExplanation = "Lau aurrera-begiratu positiboek 4 baldintzak egiaztatzen dituzte kontsumitu gabe, eta .{8,}$ luzera kontrolatzen du."
        ),
        Exercise(
            id = "exam_14",
            displayNumber = "A14",
            sectionTitle = "Azterketa · Akatsa",
            category = ExerciseCategory.ERTAINA,
            type = ExerciseType.AKATSA,
            prompt = "^\\d{2}/\\d{2}/\\d{4}\$ regexak 99/99/2026 onartzen du. Zuzendu eguna (01-31) eta hila (01-12) mugatuz.",
            baiCases = listOf("01/01/2026", "31/12/2026", "15/06/2025"),
            ezCases = listOf("99/99/2026", "00/05/2026", "32/01/2026", "10/13/2026"),
            initialPattern = """^\d{2}/\d{2}/\d{4}$""",
            solutionRegex = """^(0[1-9]|[12]\d|3[01])/(0[1-9]|1[0-2])/\d{4}$""",
            hint = "Mugatu egunak (0[1-9]|[12]\\d|3[01]) eta hilabeteak (0[1-9]|1[0-2]).",
            theoryRule = "4., 7. eta 8. arauak",
            theoryExplanation = "Alternatibekin egutegi-balio errealak soilik onartzen dira, 00, 32 eta 13 baztertuz."
        ),
        Exercise(
            id = "exam_15",
            displayNumber = "A15",
            sectionTitle = "Azterketa · Izendun taldeak",
            category = ExerciseCategory.AURRERATUA,
            type = ExerciseType.ATERA,
            prompt = "Atera izendun taldeekin: `protokoloa` eta `domeinua` helbide honetatik.",
            testText = "https://regex101.com",
            solutionRegex = """^(?<protokoloa>https?)://(?<domeinua>[\w.-]+)$""",
            expectedNamedGroups = mapOf("protokoloa" to "https", "domeinua" to "regex101.com"),
            hint = "Erabili (?<protokoloa>...) eta (?<domeinua>...) izendun taldeak.",
            theoryRule = "9. araua · Izendun taldeak (?<izena>...)",
            theoryExplanation = "Izendun taldeek kodean argiago atzitzeko aukera ematen dute: protokoloa=https, domeinua=regex101.com."
        )
    )

    val allPool: List<Exercise> by lazy {
        ExerciseRepository.allExercises + extraExamExercises
    }

    fun getAnyById(id: String): Exercise? = allPool.find { it.id == id }

    /**
     * Only the 15 new exam exercises (shuffled, picking up to count).
     */
    fun generateNewExam(count: Int = 10): List<Exercise> =
        extraExamExercises.shuffled().take(count)

    /**
     * "Azterketa Klasean": interactive class exercises (excluding pure read-only Irakurri)
     * mixed from 1-35 and G1-G12.
     */
    fun generateClassExam(count: Int = 12): List<Exercise> =
        ExerciseRepository.allExercises
            .filter { it.type != ExerciseType.IRAKURRI }
            .shuffled()
            .take(count)

    /**
     * Full mixed exam: combines new exam exercises + class exercises.
     */
    fun generateMixedExam(count: Int = 15): List<Exercise> =
        allPool
            .filter { it.type != ExerciseType.IRAKURRI }
            .shuffled()
            .take(count)

    /**
     * Regex Masters (2. Saioa): interactive questions from Session 2 (Bai/Ez, Eraiki, Golfa, Akatsa, Finala).
     */
    fun generateSession2Exam(count: Int = 12): List<Exercise> =
        ExerciseRepository.allExercises
            .filter { it.category == ExerciseCategory.SAIOA_2 && it.type != ExerciseType.IRAKURRI }
            .shuffled()
            .take(count)

    /**
     * Mistake retry exam: only the questions the user previously failed!
     */
    fun generateRetryExam(failedIds: Set<String>): List<Exercise> =
        allPool.filter { it.id in failedIds }.shuffled()
}
