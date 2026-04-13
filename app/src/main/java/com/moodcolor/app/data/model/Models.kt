package com.moodcolor.app.data.model

import androidx.compose.ui.graphics.Color

data class ColorOption(
    val name: String,
    val emoji: String,
    val rgb: Triple<Int, Int, Int>
)

object ColorOptions {
    val colors = listOf(
        ColorOption("Qizil", "🔴", Triple(255, 0, 0)),
        ColorOption("Yashil", "🟢", Triple(0, 255, 0)),
        ColorOption("Ko'k", "🔵", Triple(0, 0, 255)),
        ColorOption("Sariq", "🟡", Triple(255, 255, 0)),
        ColorOption("To'q sariq", "🟠", Triple(255, 140, 0)),
        ColorOption("Binafsha", "🟣", Triple(140, 0, 255)),
        ColorOption("Jigarrang", "🟤", Triple(139, 69, 19)),
        ColorOption("Qora", "⚫", Triple(0, 0, 0)),
        ColorOption("Oq", "⚪", Triple(255, 255, 255)),
        ColorOption("Kulrang", "🩶", Triple(128, 128, 128)),
        ColorOption("Och ko'k", "🩵", Triple(173, 216, 230)),
        ColorOption("Pushti", "🩷", Triple(255, 192, 203))
    )
}

data class SceneType(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String
)

object SceneTypes {
    val types = listOf(
        SceneType("nature", "Tabiat", "🌅", "Quyosh, bulut, daraxt, tepalik"),
        SceneType("house", "Uy", "🏠", "Devor, tom, deraza, eshik"),
        SceneType("car", "Mashina", "🚗", "Kuzov, g'ildirak, oyna"),
        SceneType("animal", "Hayvon", "🐱", "Mushuk, it, quyon"),
        SceneType("flower", "Gul", "🌸", "Gullar, yaproklar"),
        SceneType("city", "Shahar", "🏙️", "Binolar, ko'cha, yorug'lik"),
        SceneType("sea", "Dengiz", "🌊", "Dengiz, qirg'oq, kemalar"),
        SceneType("food", "Ovqat", "🍕", "Pizza, tort, mevalar"),
        SceneType("space", "Koinot", "🚀", "Yulduzlar, oy, sayyora")
    )
}

data class ScenePart(
    val id: String,
    val name: String,
    val emoji: String
)

object SceneParts {
    fun getPartsForScene(sceneId: String): List<ScenePart> {
        return when (sceneId) {
            "nature" -> listOf(
                ScenePart("quyosh", "Quyosh", "☀️"),
                ScenePart("bulut", "Bulut", "☁️"),
                ScenePart("daraxt_tana", "Daraxt tanasi", "🌳"),
                ScenePart("daraxt_barg", "Daraxt barglari", "🍃"),
                ScenePart("tepalik", "Tepalik", "⛰️"),
                ScenePart("gul", "Gul", "🌼"),
                ScenePart("zamin", "Zamin", "🟫")
            )
            "house" -> listOf(
                ScenePart("tom", "Tom", "🏠"),
                ScenePart("devor", "Devor", "🧱"),
                ScenePart("deraza", "Deraza", "🪟"),
                ScenePart("eshik", "Eshik", "🚪"),
                ScenePart("balkon", "Balkon", "🌺"),
                ScenePart("jomber", "Jomber", "🌲"),
                ScenePart("yo'l", "Yo'l", "🛤️")
            )
            "car" -> listOf(
                ScenePart("kuzov", "Kuzov", "🚗"),
                ScenePart("shisha", "Old oyna", "🪟"),
                ScenePart("g_ildirak1", "G'ildirak 1", "⚫"),
                ScenePart("g_ildirak2", "G'ildirak 2", "⚫"),
                ScenePart("chiroq", "Chiroq", "💡"),
                ScenePart("bamper", "Bamper", "🔵"),
                ScenePart("xrom", "Xrom detali", "✨")
            )
            "animal" -> listOf(
                ScenePart("bosh", "Bosh", "🐱"),
                ScenePart("tan_a", "Tan a", "🐾"),
                ScenePart("dum", "Dum", "🐱"),
                ScenePart("ko_z", "Ko'z", "👀"),
                ScenePart("quloq", "Quloq", "👂"),
                ScenePart("bakenbard", "Bakenbard", "😺"),
                ScenePart("yostiq", "Yostiq", "🛋️")
            )
            "flower" -> listOf(
                ScenePart("gul1", "Gul 1", "🌸"),
                ScenePart("gul2", "Gul 2", "🌺"),
                ScenePart("gul3", "Gul 3", "🌷"),
                ScenePart("yaproq1", "Yaproq 1", "🍃"),
                ScenePart("yaproq2", "Yaproq 2", "🍂"),
                ScenePart("idish", "Idish", "🪴"),
                ScenePart("shox", "Shox", "🌿")
            )
            "city" -> listOf(
                ScenePart("bino1", "Bino 1", "🏢"),
                ScenePart("bino2", "Bino 2", "🏬"),
                ScenePart("bino3", "Bino 3", "🏨"),
                ScenePart("ko_cha", "Ko'cha", "🛣️"),
                ScenePart("yorug_lik", "Yorug'lik", "💡"),
                ScenePart("osm_ona", "Osmon", "🌃"),
                ScenePart("daraxt", "Daraxt", "🌳")
            )
            "sea" -> listOf(
                ScenePart("suv", "Suv", "🌊"),
                ScenePart("qirgoq", "Qirg'oq", "🏖️"),
                ScenePart("kema", "Kema", "⛵"),
                ScenePart("qum", "Qum", "🏝️"),
                ScenePart("osmon", "Osmon", "☁️"),
                ScenePart("quyosh_s", "Quyosh", "☀️"),
                ScenePart("bulut_s", "Bulut", "☁️")
            )
            "food" -> listOf(
                ScenePart("pizza", "Pizza", "🍕"),
                ScenePart("tort", "Tort", "🎂"),
                ScenePart("olma", "Olma", "🍎"),
                ScenePart("banan", "Banan", "🍌"),
                ScenePart("apelsin", "Apelsin", "🍊"),
                ScenePart("piyola", "Piyola", "🥣"),
                ScenePart("usti", "Sohlasi", "🍽️")
            )
            "space" -> listOf(
                ScenePart("osmon_s", "Osmon", "🌌"),
                ScenePart("oy", "Oy", "🌙"),
                ScenePart("yulduz1", "Yulduz 1", "⭐"),
                ScenePart("yulduz2", "Yulduz 2", "✨"),
                ScenePart("sayyora", "Sayyora", "🪐"),
                ScenePart("kometa", "Kometa", "☄️"),
                ScenePart("raketa", "Raketa", "🚀")
            )
            else -> listOf(
                ScenePart("qism1", "Qism 1", "🔵"),
                ScenePart("qism2", "Qism 2", "🟢"),
                ScenePart("qism3", "Qism 3", "🔴"),
                ScenePart("qism4", "Qism 4", "🟡"),
                ScenePart("qism5", "Qism 5", "🟣"),
                ScenePart("qism6", "Qism 6", "🟠"),
                ScenePart("qism7", "Qism 7", "⚪")
            )
        }
    }
}
