package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

fun tr(lang: AppLanguage, en: String, hi: String): String =
    if (lang == AppLanguage.HINDI) hi else en

object Roles {
    const val ADMIN = "ADMIN"
    const val STUDENT = "STUDENT"
    const val AUTHORIZED_ADMIN_EMAIL = "harekrishnpyadav@gmail.com"
}

object LiveStatus {
    const val LIVE = "LIVE"
    const val ENDED = "ENDED"
}

object MaterialCategories {
    const val NOTES = "NOTES"
    const val STUDY_MATERIAL = "STUDY_MATERIAL"
    const val QUESTION_PAPER = "QUESTION_PAPER"
    const val MODEL_PAPER = "MODEL_PAPER"

    val all = listOf(NOTES, STUDY_MATERIAL, QUESTION_PAPER, MODEL_PAPER)

    fun label(cat: String, lang: AppLanguage): String = when (cat) {
        NOTES -> tr(lang, "PDF Notes", "पीडीएफ नोट्स")
        STUDY_MATERIAL -> tr(lang, "Study Material", "अध्ययन सामग्री")
        QUESTION_PAPER -> tr(lang, "Question Paper", "प्रश्न पत्र")
        MODEL_PAPER -> tr(lang, "Model Paper", "मॉडल पेपर")
        else -> cat
    }
}

object PaymentStatus {
    const val PAID = "PAID"
    const val PENDING = "PENDING"
}

data class SubjectInfo(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val shortCode: String,
    val icon: ImageVector,
    val accentColor: Color,
    val chapters: List<String>,
) {
    fun displayName(lang: AppLanguage): String = tr(lang, nameEn, nameHi)
}

object BiharBoardCurriculum {
    val subjects: List<SubjectInfo> = listOf(
        SubjectInfo(
            id = "math",
            nameEn = "Mathematics",
            nameHi = "गणित",
            shortCode = "MTH",
            icon = Icons.Rounded.Calculate,
            accentColor = Color(0xFF1D4ED8),
            chapters = listOf(
                "Real Numbers (वास्तविक संख्याएँ)",
                "Polynomials (बहुपद)",
                "Pair of Linear Equations (दो चर वाले रैखिक समीकरण)",
                "Quadratic Equations (द्विघात समीकरण)",
                "Arithmetic Progressions (समांतर श्रेढ़ी)",
                "Triangles (त्रिभुज)",
                "Coordinate Geometry (निर्देशांक ज्यामिति)",
                "Trigonometry (त्रिकोणमिति)",
                "Applications of Trigonometry (ऊँचाई और दूरी)",
                "Circles (वृत्त)",
                "Surface Areas and Volumes (पृष्ठीय क्षेत्रफल और आयतन)",
                "Statistics & Probability (सांख्यिकी और प्रायिकता)",
            ),
        ),
        SubjectInfo(
            id = "science",
            nameEn = "Science",
            nameHi = "विज्ञान",
            shortCode = "SCI",
            icon = Icons.Rounded.Science,
            accentColor = Color(0xFF0F766E),
            chapters = listOf(
                "Chemical Reactions & Equations (रासायनिक अभिक्रियाएँ)",
                "Acids, Bases and Salts (अम्ल, क्षारक एवं लवण)",
                "Metals and Non-Metals (धातु एवं अधातु)",
                "Carbon and its Compounds (कार्बन और उसके यौगिक)",
                "Life Processes (जैव प्रक्रम)",
                "Control and Coordination (नियंत्रण एवं समन्वय)",
                "Light: Reflection & Refraction (प्रकाश: परावर्तन तथा अपवर्तन)",
                "Human Eye & Colourful World (मानव नेत्र)",
                "Electricity (विद्युत)",
                "Magnetic Effects of Current (विद्युत धारा के चुंबकीय प्रभाव)",
                "Our Environment (हमारा पर्यावरण)",
            ),
        ),
        SubjectInfo(
            id = "social",
            nameEn = "Social Science",
            nameHi = "सामाजिक विज्ञान",
            shortCode = "SST",
            icon = Icons.Rounded.Public,
            accentColor = Color(0xFFC2410C),
            chapters = listOf(
                "Rise of Nationalism in Europe (यूरोप में राष्ट्रवाद)",
                "Nationalism in India (भारत में राष्ट्रवाद)",
                "Resources & Development (संसाधन एवं विकास)",
                "Agriculture (कृषि)",
                "Power Sharing & Federalism (लोकतंत्र में सत्ता की साझेदारी)",
                "Political Parties (राजनीतिक दल)",
                "Economy & Its History (अर्थव्यवस्था और इसके विकास)",
                "Money, Savings & Credit (मुद्रा, बचत एवं साख)",
                "Disaster Management (आपदा प्रबंधन)",
            ),
        ),
        SubjectInfo(
            id = "hindi",
            nameEn = "Hindi",
            nameHi = "हिन्दी",
            shortCode = "HIN",
            icon = Icons.Rounded.Translate,
            accentColor = Color(0xFF9333EA),
            chapters = listOf(
                "श्रम विभाजन और जाति प्रथा",
                "विष के दाँत",
                "भारत से हम क्या सीखें",
                "नाखून क्यों बढ़ते हैं",
                "नागरी लिपि",
                "बहादुर",
                "राम नाम बिनु बिरथे जगि जनमा",
                "स्वदेशी",
                "हिन्दी व्याकरण (संधि, समास, अलंकार)",
                "पत्र लेखन और निबंध",
            ),
        ),
        SubjectInfo(
            id = "english",
            nameEn = "English",
            nameHi = "अंग्रेज़ी",
            shortCode = "ENG",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            accentColor = Color(0xFF0369A1),
            chapters = listOf(
                "The Pace for Living",
                "Me and the Ecology Bit",
                "Gillu",
                "What is Wrong with Indian Films",
                "Acceptance Speech",
                "Ode on Solitude",
                "Polythene Bag",
                "Grammar: Tense, Voice & Narration",
                "Reading Comprehension & Essay",
            ),
        ),
        SubjectInfo(
            id = "sanskrit",
            nameEn = "Sanskrit",
            nameHi = "संस्कृत",
            shortCode = "SAN",
            icon = Icons.Rounded.HistoryEdu,
            accentColor = Color(0xFFB45309),
            chapters = listOf(
                "मङ्गलम् (Mangalam)",
                "पाटलिपुत्रवैभवम् (Pataliputra Vaibhavam)",
                "अलसकथा (Alaskatha)",
                "संस्कृतसाहित्ये लेखिकाः",
                "भारतमहिमा (Bharat Mahima)",
                "भारतीयसंस्काराः",
                "नीतिश्लोकाः",
                "संस्कृत व्याकरण और अनुवाद",
            ),
        ),
        SubjectInfo(
            id = "urdu",
            nameEn = "Urdu",
            nameHi = "उर्दू",
            shortCode = "URD",
            icon = Icons.Rounded.Language,
            accentColor = Color(0xFF047857),
            chapters = listOf(
                "Hamd Khuda-e-Azza-wa-Jall",
                "Bhabhi Jaan (Sohail Azimabadi)",
                "Faraar (Syed Mohammad Mohsin)",
                "Kati Hui Shaakh (Qamar Jahan)",
                "Aashiyana (Nigar Azeem)",
                "Global Warming & Science",
                "Urdu Qawaid (Grammar & Composition)",
            ),
        ),
        SubjectInfo(
            id = "optional",
            nameEn = "Optional Subjects",
            nameHi = "ऐच्छिक विषय",
            shortCode = "OPT",
            icon = Icons.Rounded.Extension,
            accentColor = Color(0xFF475569),
            chapters = listOf(
                "Computer Science: Basics & Hardware",
                "Computer Science: Internet & Office",
                "Economics: Development & Sectors",
                "Home Science: Nutrition & Hygiene",
                "Maithili: Gadya & Padya Khand",
                "Higher Mathematics: Foundation Set",
            ),
        ),
    )

    fun byId(id: String): SubjectInfo =
        subjects.firstOrNull { it.id == id } ?: subjects.first()
}
