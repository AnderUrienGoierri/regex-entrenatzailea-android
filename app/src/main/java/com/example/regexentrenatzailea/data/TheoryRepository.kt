package com.example.regexentrenatzailea.data

import com.example.regexentrenatzailea.model.TheoryRow
import com.example.regexentrenatzailea.model.TheoryTopic

object TheoryRepository {
    val topics: List<TheoryTopic> = listOf(
        TheoryTopic(
            id = "sarrera",
            number = "0",
            title = "Zer da Adierazpen Erregular bat?",
            summary = "Testu-kate multzo bat deskribatzen duen patroi bat da: ez du testu zehatz bat adierazten, testuaren forma baizik («8 digitu eta letra larri bat», «@ bat duen hitza»). 4 erabilera nagusi ditu: Balioztatu, Bilatu, Atera eta Ordezkatu.",
            rows = listOf(
                TheoryRow("Balioztatu", "Formatua betetzen du?", """^\d{8}[A-Z]$""", "NANa, posta-kodea, pasahitza"),
                TheoryRow("Bilatu", "Non agertzen da?", """ERROR""", "Log-eko ERROR lerro guztiak"),
                TheoryRow("Atera", "Datu-zatiak hartu", """(\d{4})-(\d{2})-(\d{2})""", "Urtea, hilabetea eta eguna"),
                TheoryRow("Ordezkatu", "Formatua aldatu", """$3/$2/$1""", "2026-11-06 → 06/11/2026")
            ),
            tip = "Non erabiltzen dira? Formularioetan (HTML, C#, Java), IDEetan (bilatu/ordezkatu .*), Log-etan (grep, Kibana), Web scraping-ean eta API bideetan.",
            playgroundPattern = """[\w.+-]+@[\w-]+\.\w+""",
            playgroundText = "Bezeroa: Ane Etxeberria, ane.etxe@gmail.com, 612345678\nHarremana: info@goierri.eus (bulegoa)\nOharra: spam@"
        ),
        TheoryTopic(
            id = "araua_1_2",
            number = "1–2",
            title = "Literalak, Metakaraktereak eta Ihes egitea (\\)",
            summary = "Karaktere arruntak bere horretan bilatzen dira (larriak ≠ xeheak). Metakaraktereek (. ^ $ * + ? ( ) [ ] { } \\ |) esanahi berezia dute; literalki bilatzeko aurretik \\ jarri behar zaie.",
            rows = listOf(
                TheoryRow("katu", "Bilaketa literala", "Gure katua lo dago", "Larriak ≠ xeheak (Katua ez)"),
                TheoryRow("""\.""", "Puntu literala", """3\.5""", "3.5 bai, 3x5 ez"),
                TheoryRow("""\+""", "Gehi ikur literala", """1\+1=2""", "1+1=2 bai, 11=2 ez"),
                TheoryRow("""\( \)""", "Parentesi literalak", """\(ofiziala\)""", "(ofiziala) bilatzeko"),
                TheoryRow("""\$""", "Dolar ikur literala", """\$100""", "$100 bilatzeko")
            ),
            tip = "Kortxeteen barruan ([...]) ikur gehienak literal bihurtzen dira: [.] puntu literala da, [+*?] hiru ikur horietako bat.",
            playgroundPattern = """www\.goierri\.eus""",
            playgroundText = "www.goierri.eus\nwwwXgoierriYeus"
        ),
        TheoryTopic(
            id = "araua_3_4",
            number = "3–4",
            title = "Puntua (.) eta Karaktere-klaseak [ ]",
            summary = "Puntuak (.) edozein karaktere bakar ordezkatzen du (lerro-jauzia ezik). Kortxeteek [...] barruko karaktereetako BAT onartzen dute. Barrutiak - ikurrarekin egiten dira eta hasierako ^ ikurrak ukapena adierazten du.",
            rows = listOf(
                TheoryRow(".", "Edozein karaktere bakar", "b.ta", "bata, bota, beta (ez bta)"),
                TheoryRow("[aeiou]", "Barrukoetako BAT", "k[ao]la", "kala, kola (ez kula)"),
                TheoryRow("[0-9]", "Barrutia (-)", "[A-C][1-4]", "A1, B4, C2"),
                TheoryRow("[^0-9]", "Ukapena (^ hasieran)", "[^aeiou]", "Bokala EZ den edozer"),
                TheoryRow("[-a]", "Gidoi literala", "Hasieran/amaieran", "- karakterea literalki")
            ),
            tip = "Kontuz: [a-Z] errorea da ASCII taulan Z lehenago doalako a baino. Erabili beti [a-zA-Z].",
            playgroundPattern = """k[ao]la""",
            playgroundText = "kala kola kula kela"
        ),
        TheoryTopic(
            id = "araua_5",
            number = "5",
            title = "Klase Laburtuak (\\d, \\w, \\s)",
            summary = "Karaktere-klase erabilienak laburtzeko ikurrak. Xehez idatzita klasea da; LARRIZ idatzita, aurkakoa (ukapena).",
            rows = listOf(
                TheoryRow("""\d""", "Digitu bat ≈ [0-9]", "Gela 42", "4 eta 2"),
                TheoryRow("""\D""", "Digitua EZ dena", "A-7", "A eta -"),
                TheoryRow("""\w""", "Letra, digitua edo _", "ab_1!", "a, b, _, 1"),
                TheoryRow("""\W""", "Hitz-karakterea EZ dena", "ana@goierri.eus", "@ eta ."),
                TheoryRow("""\s""", "Zuriunea, tab, \\n", "bat bi", "Erdiko zuriunea"),
                TheoryRow("""\S""", "Zuriunea EZ dena", "bat bi", "bat eta bi")
            ),
            playgroundPattern = """\d\s\w""",
            playgroundText = "3 katu eta 12 txakur"
        ),
        TheoryTopic(
            id = "araua_6",
            number = "6",
            title = "Kuantifikatzaileak (zenbat aldiz?)",
            summary = "Aurreko elementu BAKARRARI eragiten diote. Bloke oso bat errepikatzeko parentesietan bildu behar da: (ja)+.",
            rows = listOf(
                TheoryRow("*", "0 aldiz edo gehiago", "ab*c", "ac, abc, abbbc"),
                TheoryRow("+", "1 aldiz edo gehiago", "ab+c", "abc, abbbc (ez ac)"),
                TheoryRow("?", "0 edo 1 (aukerakoa)", "etxea?", "etxe, etxea"),
                TheoryRow("{n}", "Zehazki n aldiz", """\d{5}""", "20240 (ez 2024)"),
                TheoryRow("{n,m}", "n eta m artean", """\d{3,5}""", "123, 1234, 12345"),
                TheoryRow("{n,}", "n aldiz edo gehiago", "a{3,}", "aaa, aaaaa (ez aa)")
            ),
            tip = "ja+ → «jaaaa» (bakarrik a errepikatzen da). (ja)+ → «jajaja» (bloke osoa).",
            playgroundPattern = """^(ja)+$""",
            playgroundText = "ja\njaja\njajaja\njaj\njjaa"
        ),
        TheoryTopic(
            id = "araua_7",
            number = "7",
            title = "Aingurak (posizioak, ez karaktereak)",
            summary = "Aingurek ez dute karaktererik kontsumitzen; posizioak egiaztatzen dituzte. Balioztatzeko urrezko araua: beti ^...$.",
            rows = listOf(
                TheoryRow("^", "Hasiera", "^Kaixo", "Kaixo mundua (bai), Esan Kaixo (ez)"),
                TheoryRow("$", "Amaiera", """\.pdf$""", "gaia1.pdf (bai), gaia1.pdf.exe (ez)"),
                TheoryRow("""\b""", "Hitz-muga", """\bur\b""", "ur garbia (bai), urre / elurra (ez)")
            ),
            tip = "URREZKO ARAUA: Aingurarik gabe, \\d{5} patroiak «123456789» onartzen du barruan 5 digitu jarraian dituelako. Erabili beti ^\\d{5}$.",
            playgroundPattern = """\bur\b""",
            playgroundText = "ur garbia\nedan ur\nurre\nelurra"
        ),
        TheoryTopic(
            id = "araua_8",
            number = "8",
            title = "Alternatiba (| = «edo»)",
            summary = "| ikurrak aukeren arteko «EDO» adierazten du. Lehentasun baxuena du, beraz aingurekin beti parentesietan mugatu behar da.",
            rows = listOf(
                TheoryRow("a|b", "a EDO b", "katu|txakur", "katu eta txakur"),
                TheoryRow("^a|b$", "TRANPA (parentesirik gabe)", "^bai|ez$", "«baita ere» onartzen du!"),
                TheoryRow("^(a|b)$", "ZUZENA (parentesiekin)", "^(bai|ez)$", "Testu osoa «bai» EDO «ez»")
            ),
            tip = "^bai|ez$ honela ulertzen da: (^bai) EDO (ez$). Horregatik erabili beti ^(bai|ez)$.",
            playgroundPattern = """^(bai|ez)$""",
            playgroundText = "bai\nez\nbaita ere"
        ),
        TheoryTopic(
            id = "araua_9",
            number = "9",
            title = "Taldeak (...) eta Harrapaketa",
            summary = "Parentesiek bi funtzio dituzte: taldekatu (kuantifikatzaile/alternatibetarako) eta harrapatu ($1, $2... gisa datuak ateratzeko edo ordezkatzeko).",
            rows = listOf(
                TheoryRow("(...)", "Harrapaketa-taldea", """(\d{4})-(\d{2})-(\d{2})""", "$1=2026, $2=11, $3=06"),
                TheoryRow("(?<izena>...)", "Izendun taldea", """(?<urtea>\d{4})""", "C#: m.Groups[\"urtea\"]"),
                TheoryRow("(?:...)", "Harrapatu gabe", """(?:\+34 ?)?(\d{9})""", "$1 zuzenean zenbakia da"),
                TheoryRow("""\1""", "Atzera-erreferentzia", """(["']).*?\1""", "Hasierako komatxo bera errepikatu"),
                TheoryRow("$1 $2", "Ordezkapenean", """(\w+), (\w+) → $2 $1""", "Etxeberria, Ane → Ane Etxeberria")
            ),
            playgroundPattern = """(?<urtea>\d{4})-(?<hila>\d{2})-(?<eguna>\d{2})""",
            playgroundText = "2026-11-10"
        ),
        TheoryTopic(
            id = "araua_10",
            number = "10",
            title = "Gutiziatsua (Greedy) ala Alferra (Lazy)",
            summary = "Kuantifikatzaileek (*, +, {n,}) lehenespenez ahalik eta gehien hartzen dute (greedy). Atzetik ? jarrita, ahalik eta gutxien hartzen dute (lazy).",
            rows = listOf(
                TheoryRow(".*", "Gutiziatsua (greedy)", "<b>.*</b>", "«<b>bat</b> eta <b>bi</b>» (1 osoa)"),
                TheoryRow(".*?", "Alferra (lazy)", "<b>.*?</b>", "«<b>bat</b>» eta «<b>bi</b>» (2 bereiz)"),
                TheoryRow("[^<]*", "Klase ukatua", "<b>[^<]*</b>", "< ez den edozer, oso azkarra")
            ),
            tip = "? ikurrak bi esanahi ditu: karaktere/talde baten ondoren = aukerakoa (etxea?); kuantifikatzaile baten ondoren = alferra (.*?).",
            playgroundPattern = """<b>.*?</b>""",
            playgroundText = "<b>bat</b> eta <b>bi</b>"
        ),
        TheoryTopic(
            id = "araua_11",
            number = "11",
            title = "Banderak (Modifikatzaileak: g, m, i)",
            summary = "Bandera bat regex osoari aplikatzen zaio. Regex101-en eskuinaldean aukeratzen dira.",
            rows = listOf(
                TheoryRow("g", "Global (guztiak)", """/\d+/g""", "3, 12, 7 guztiak (gabe: 3 bakarrik)"),
                TheoryRow("i", "IgnoreCase", "/katu/i", "Katua, KATUA, katu berdin"),
                TheoryRow("m", "Multiline", """/^- .+$/gm""", "^ eta $ lerro bakoitzean")
            ),
            tip = "C#-n: RegexOptions.IgnoreCase (i), RegexOptions.Multiline (m), Regex.Matches() (g) vs Regex.Match().",
            playgroundPattern = """^- .+$""",
            playgroundText = "Erosketak:\n- ogia\n- esnea",
            playgroundFlags = "gm"
        ),
        TheoryTopic(
            id = "araua_12",
            number = "12",
            title = "Begiratuak (Lookarounds: aurrera eta atzera)",
            summary = "Zerbait eskuinean edo ezkerrean dagoen (edo ez dagoen) egiaztatzen dute karaktererik kontsumitu gabe: ez dira emaitzaren parte.",
            rows = listOf(
                TheoryRow("(?=...) ", "Aurrera positiboa", """\d+(?=€)""", "20€ eta 15$ → 20"),
                TheoryRow("(?!...)", "Aurrera negatiboa", """\b\d+\b(?!€)""", "20€ eta 15$ → 15"),
                TheoryRow("(?<=...)", "Atzera positiboa", """(?<=#)\w+""", "#DAM eta #FP → DAM, FP"),
                TheoryRow("(?<!...)", "Atzera negatiboa", """(?<!-)\b\d+""", "-5 eta 7 → 7")
            ),
            tip = "Pasahitz seguruetan hainbat lookahead kateatzen dira hasieran: ^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$",
            playgroundPattern = """^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$""",
            playgroundText = "Goierri2026\naB345678\ngoierri2026\nGoierri"
        ),
        TheoryTopic(
            id = "errezetak",
            number = "★",
            title = "Errezeta-liburua eta Ohiko Akatsak",
            summary = "Klaseko ariketetan gehien erabiltzen diren patroi praktikoak eta saihestu beharreko akats klasikoak.",
            rows = listOf(
                TheoryRow("Ordua 24h", "00:00–23:59", """^([01]\d|2[0-3]):[0-5]\d$""", "Alternatibak tarteetarako"),
                TheoryRow("Data", "01–31 / 01–12 / uuuu", """^(0[1-9]|[12]\d|3[01])/(0[1-9]|1[0-2])/\d{4}$""", "Egutegi muga zorrotza"),
                TheoryRow("NANa", "8 digitu + letra", """^\d{8}[A-HJ-NP-TV-Z]$""", "I, Ñ, O, U gabe"),
                TheoryRow("Mugikorra", "+34 aukeran, 6/7", """^(?:\+34 ?)?[67]\d{8}$""", "9 digitu guztira"),
                TheoryRow("Emaila", "Sinplifikatua", """^[\w.+-]+@([a-zA-Z0-9-]+\.)+[a-zA-Z]{2,}$""", "Azpidomeinuak barne"),
                TheoryRow("C# / Java / JS", "Kodetik erabiltzea", """Regex.IsMatch(s, @"^\d{5}$")""", "C#: @\"...\" | Java: \"\\\\d+\"")
            ),
            tip = "Ohiko akatsak: ^...$ ahaztea balioztapenean, puntuei ez ihes egitea (\\.), alternatibak parentesirik gabe uztea, greedy .* erabiltzea .*? beharrean."
        )
    )
}
