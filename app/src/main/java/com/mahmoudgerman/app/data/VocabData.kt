package com.mahmoudgerman.app.data

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.Chair
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Light
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Window
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class GermanArticle(val label: String, val arabicName: String) {
    DER("der", "مذكر"),
    DIE("die", "مؤنث"),
    DAS("das", "محايد")
}

enum class VocabCategory(val arabicLabel: String) {
    HOME("المنزل"),
    FOOD("الطعام"),
    CITY("الحياة اليومية")
}

data class VocabWord(
    val id: String,
    val article: GermanArticle,
    val german: String,
    val plural: String,
    val arabic: String,
    val phoneticAr: String,
    val exampleDe: String,
    val exampleAr: String,
    val grammarTip: String,
    val category: VocabCategory,
    @DrawableRes val imageRes: Int? = null,
    val fallbackIcon: ImageVector
) {
    val withArticle: String get() = "${article.label} $german"
    val isIllustrated: Boolean get() = imageRes != null
}

enum class TestType(
    val id: String,
    val questionCount: Int
) {
    ILLUSTRATED("test_illustrated", 6),
    ARTICLES("test_articles", 8),
    MIXED("test_mixed", 12),
    REVERSE("test_reverse", 8)
}

object VocabData {
    val allWords: List<VocabWord> = listOf(
        // --- الـ 6 كلمات الأساسية المصوّرة (Featured Illustrated Deck) ---
        VocabWord(
            id = "apfel",
            article = GermanArticle.DER,
            german = "Apfel",
            plural = "die Äpfel",
            arabic = "التفاحة",
            phoneticAr = "دير أَبفِل",
            exampleDe = "Ich esse jeden Morgen einen Apfel.",
            exampleAr = "أتناول تفاحة كل صباح.",
            grammarTip = "معظم الفواكه في الألمانية مؤنثة (die)، لكن der Apfel استثناء مشهور ومذكر.",
            category = VocabCategory.FOOD,
            imageRes = R.drawable.img_vocab_apfel,
            fallbackIcon = Icons.Rounded.Eco
        ),
        VocabWord(
            id = "stuhl",
            article = GermanArticle.DER,
            german = "Stuhl",
            plural = "die Stühle",
            arabic = "الكرسي",
            phoneticAr = "دير شتول",
            exampleDe = "Der Stuhl steht neben dem Fenster.",
            exampleAr = "الكرسي موضوع بجانب النافذة.",
            grammarTip = "الحرفان st في بداية الكلمة يُنطقان «شت». والجمع يتغير u إلى ü مع -e.",
            category = VocabCategory.HOME,
            imageRes = R.drawable.img_vocab_stuhl,
            fallbackIcon = Icons.Rounded.Chair
        ),
        VocabWord(
            id = "tasse",
            article = GermanArticle.DIE,
            german = "Tasse",
            plural = "die Tassen",
            arabic = "الفنجان",
            phoneticAr = "دي تاسِه",
            exampleDe = "Möchtest du eine Tasse Kaffee?",
            exampleAr = "هل تريد فنجاناً من القهوة؟",
            grammarTip = "القاعدة الذهبية: نحو 90% من الأسماء المنتهية بـ -e تكون مؤنثة وتأخذ die.",
            category = VocabCategory.FOOD,
            imageRes = R.drawable.img_vocab_tasse,
            fallbackIcon = Icons.Rounded.LocalCafe
        ),
        VocabWord(
            id = "lampe",
            article = GermanArticle.DIE,
            german = "Lampe",
            plural = "die Lampen",
            arabic = "المصباح",
            phoneticAr = "دي لامبِه",
            exampleDe = "Die Lampe auf dem Tisch ist hell.",
            exampleAr = "المصباح فوق الطاولة ساطع.",
            grammarTip = "تنتهي بـ -e لذلك تأخذ die، وجمعها بسيط بإضافة حرف -n فقط.",
            category = VocabCategory.HOME,
            imageRes = R.drawable.img_vocab_lampe,
            fallbackIcon = Icons.Rounded.Light
        ),
        VocabWord(
            id = "buch",
            article = GermanArticle.DAS,
            german = "Buch",
            plural = "die Bücher",
            arabic = "الكتاب",
            phoneticAr = "داس بوخ",
            exampleDe = "Ich lese abends ein gutes Buch.",
            exampleAr = "أقرأ كتاباً جيداً في المساء.",
            grammarTip = "ch بعد u تُنطق كحرف «خ» في العربية. في الجمع يصبح u حرف ü مع -er.",
            category = VocabCategory.HOME,
            imageRes = R.drawable.img_vocab_buch,
            fallbackIcon = Icons.Rounded.AutoStories
        ),
        VocabWord(
            id = "haus",
            article = GermanArticle.DAS,
            german = "Haus",
            plural = "die Häuser",
            arabic = "المنزل",
            phoneticAr = "داس هاوس",
            exampleDe = "Unser Haus hat einen kleinen Garten.",
            exampleAr = "منزلنا يضم حديقة صغيرة.",
            grammarTip = "احفظ au كنطق «أو». وفي الجمع يتحول au إلى äu لتصبح die Häuser.",
            category = VocabCategory.HOME,
            imageRes = R.drawable.img_vocab_haus,
            fallbackIcon = Icons.Rounded.Home
        ),

        // --- مفردات A1 إضافية متوازنة (4 der + 4 die + 4 das) ---
        VocabWord(
            id = "tisch",
            article = GermanArticle.DER,
            german = "Tisch",
            plural = "die Tische",
            arabic = "الطاولة",
            phoneticAr = "دير تِش",
            exampleDe = "Das Essen steht auf dem Tisch.",
            exampleAr = "الطعام موضوع على الطاولة.",
            grammarTip = "الأحرف sch تُنطق معاً «ش»، وجمع الكلمة بإضافة -e فقط.",
            category = VocabCategory.HOME,
            fallbackIcon = Icons.Rounded.TableRestaurant
        ),
        VocabWord(
            id = "schluessel",
            article = GermanArticle.DER,
            german = "Schlüssel",
            plural = "die Schlüssel",
            arabic = "المفتاح",
            phoneticAr = "دير شلُوسِل",
            exampleDe = "Wo ist mein Schlüssel?",
            exampleAr = "أين مفتاحي؟",
            grammarTip = "الأسماء المنتهية بـ -el تكون مذكرة (der) في الغالب، وجمعها لا يتغير شكله.",
            category = VocabCategory.HOME,
            fallbackIcon = Icons.Rounded.Key
        ),
        VocabWord(
            id = "zug",
            article = GermanArticle.DER,
            german = "Zug",
            plural = "die Züge",
            arabic = "القطار",
            phoneticAr = "دير تسوغ",
            exampleDe = "Der Zug nach Berlin fährt pünktlich.",
            exampleAr = "القطار المتجه إلى برلين يغادر في موعده.",
            grammarTip = "حرف z في الألمانية يُنطق دائماً «تس»، وكلمة der Zug تأتي من فعل السير.",
            category = VocabCategory.CITY,
            fallbackIcon = Icons.Rounded.Train
        ),
        VocabWord(
            id = "kaffee",
            article = GermanArticle.DER,
            german = "Kaffee",
            plural = "die Kaffees",
            arabic = "القهوة",
            phoneticAr = "دير كافِيه",
            exampleDe = "Ich trinke Kaffee ohne Zucker.",
            exampleAr = "أشرب القهوة بدون سكر.",
            grammarTip = "معظم المشروبات الساخنة والباردة مذكرة (der) مثل der Kaffee و der Tee.",
            category = VocabCategory.FOOD,
            fallbackIcon = Icons.Rounded.Coffee
        ),
        VocabWord(
            id = "tuer",
            article = GermanArticle.DIE,
            german = "Tür",
            plural = "die Türen",
            arabic = "الباب",
            phoneticAr = "دي تور",
            exampleDe = "Bitte mach die Tür zu!",
            exampleAr = "من فضلك أغلق الباب!",
            grammarTip = "كلمة أساسية مؤنثة (die) وجمعها بإضافة -en: die Türen.",
            category = VocabCategory.HOME,
            fallbackIcon = Icons.Rounded.DoorFront
        ),
        VocabWord(
            id = "blume",
            article = GermanArticle.DIE,
            german = "Blume",
            plural = "die Blumen",
            arabic = "الزهرة",
            phoneticAr = "دي بلومِه",
            exampleDe = "Die Blume im Garten duftet gut.",
            exampleAr = "الزهرة في الحديقة رائحتها جميلة.",
            grammarTip = "نهاية -e علامة قوية على التأنيث (die)، والجمع بإضافة -n.",
            category = VocabCategory.CITY,
            fallbackIcon = Icons.Rounded.LocalFlorist
        ),
        VocabWord(
            id = "schule",
            article = GermanArticle.DIE,
            german = "Schule",
            plural = "die Schulen",
            arabic = "المدرسة",
            phoneticAr = "دي شولِه",
            exampleDe = "Die Schule beginnt um acht Uhr.",
            exampleAr = "تبدأ المدرسة الساعة الثامنة.",
            grammarTip = "تنتهي بـ -e فتأخذ die، وتُستخدم كثيراً في عبارة in der Schule (في المدرسة).",
            category = VocabCategory.CITY,
            fallbackIcon = Icons.Rounded.School
        ),
        VocabWord(
            id = "stadt",
            article = GermanArticle.DIE,
            german = "Stadt",
            plural = "die Städte",
            arabic = "المدينة",
            phoneticAr = "دي شتات",
            exampleDe = "Diese Stadt ist sehr modern.",
            exampleAr = "هذه المدينة حديثة جداً.",
            grammarTip = "تبدأ بـ st فتُنطق «شت»، وفي الجمع يتغير a إلى ä لتصبح die Städte.",
            category = VocabCategory.CITY,
            fallbackIcon = Icons.Rounded.LocationCity
        ),
        VocabWord(
            id = "wasser",
            article = GermanArticle.DAS,
            german = "Wasser",
            plural = "— (غير معدود)",
            arabic = "الماء",
            phoneticAr = "داس فاسَر",
            exampleDe = "Ein Glas Wasser, bitte.",
            exampleAr = "كوب ماء، من فضلك.",
            grammarTip = "حرف w في الألمانية يُنطق «ف»، وكلمة الماء محايدة (das) ولا تُجمع عادة.",
            category = VocabCategory.FOOD,
            fallbackIcon = Icons.Rounded.WaterDrop
        ),
        VocabWord(
            id = "brot",
            article = GermanArticle.DAS,
            german = "Brot",
            plural = "die Brote",
            arabic = "الخبز",
            phoneticAr = "داس بروت",
            exampleDe = "Wir kaufen frisches Brot beim Bäcker.",
            exampleAr = "نشتري خبزاً طازجاً من المخبز.",
            grammarTip = "من أشهر كلمات الطعام المحايدة (das). للمخبز نقول der Bäcker.",
            category = VocabCategory.FOOD,
            fallbackIcon = Icons.Rounded.BakeryDining
        ),
        VocabWord(
            id = "fahrrad",
            article = GermanArticle.DAS,
            german = "Fahrrad",
            plural = "die Fahrräder",
            arabic = "الدراجة",
            phoneticAr = "داس فارّاد",
            exampleDe = "Ich fahre mit dem Fahrrad zur Arbeit.",
            exampleAr = "أذهب بالدراجة إلى العمل.",
            grammarTip = "كلمة مركّبة من fahren + Rad، وتأخذ أداة الجزء الأخير (das Rad).",
            category = VocabCategory.CITY,
            fallbackIcon = Icons.Rounded.PedalBike
        ),
        VocabWord(
            id = "fenster",
            article = GermanArticle.DAS,
            german = "Fenster",
            plural = "die Fenster",
            arabic = "النافذة",
            phoneticAr = "داس فِنستَر",
            exampleDe = "Mach bitte das Fenster auf.",
            exampleAr = "افتح النافذة من فضلك.",
            grammarTip = "جمعها مطابق لمفردها تماماً (die Fenster)، وتتغير الأداة فقط للجمع.",
            category = VocabCategory.HOME,
            fallbackIcon = Icons.Rounded.Window
        )
    )

    val illustratedWords: List<VocabWord> = allWords.filter { it.isIllustrated }

    fun byId(id: String): VocabWord? = allWords.find { it.id == id }
}
