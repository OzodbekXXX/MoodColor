package com.moodcolor.app.data.repository

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object MoodRepository {

    // Gemini API kalit
    private const val API_KEY = "AIzaSyDJA6qlKz5_Nc2KEyI-dZVxHk1fk17Izs8"
    
    private var generativeModel: GenerativeModel? = null

    init {
        initializeGemini()
    }

    private fun initializeGemini() {
        try {
            generativeModel = GenerativeModel(
                modelName = "gemini-pro",
                apiKey = API_KEY,
                generationConfig = generationConfig {
                    temperature = 0.8f
                    topK = 50
                    topP = 0.95f
                    maxOutputTokens = 2048
                }
            )
        } catch (e: Exception) {
            generativeModel = null
        }
    }

    suspend fun analyzeMood(colors: Map<String, Triple<Int, Int, Int>>): MoodAnalysisResult {
        return withContext(Dispatchers.IO) {
            if (generativeModel != null) {
                try {
                    val result = analyzeWithGemini(colors)
                    return@withContext MoodAnalysisResult(
                        success = true,
                        isGemini = true,
                        result = result
                    )
                } catch (e: Exception) {
                    val offlineResult = analyzeMoodAdvanced(colors)
                    return@withContext MoodAnalysisResult(
                        success = true,
                        isGemini = false,
                        result = offlineResult,
                        error = e.message
                    )
                }
            } else {
                return@withContext MoodAnalysisResult(
                    success = true,
                    isGemini = false,
                    result = analyzeMoodAdvanced(colors)
                )
            }
        }
    }

    private suspend fun analyzeWithGemini(colors: Map<String, Triple<Int, Int, Int>>): String {
        if (generativeModel == null) {
            return analyzeMoodAdvanced(colors)
        }

        val colorList = colors.entries.joinToString("\n") { (part, rgb) ->
            val (r, g, b) = rgb
            val colorName = getColorName(rgb)
            "- $part: $colorName (RGB: $r, $g, $b)"
        }

        val prompt = """
            Siz psixologiyachi va rang eksperti. Quyidagi ranglarni chuqur tahlil qiling.
            
            Tanlangan ranglar:
            $colorList
            
            Tahlliy qoidalar:
            1. Har bir rangning psixologik ahamiyatini hisobga oling
            2. Ranglar orasidagi uyg'unlikni baholang
            3. Dominant rangni aniqlang
            4. Kamchilik va kuchli tomonlarni ko'rsating
            
            Quyidagi formatda javob bering:
            
            🔮 <b>Dominant kayfiyat:</b> [aniq nom]
            
            📊 <b>Rang tahlili:</b>
            • Dominant: [rang va sababi]
            • Iqlim: [hang sozlanmasi]
            • Uyg'unlik: [foizda]
            
            💪 <b>Kuchli tomonlaringiz:</b>
            1. [kuch]
            2. [kuch]
            3. [kuch]
            
            🎯 <b>Rivojlanish uchun:</b>
            1. [tavsiya]
            2. [tavsiya]
            3. [tavsiya]
            
            🌟 <b>Umumiy xulosa:</b> [2-3 jumla]
            
            Javobni O'zbek tilida, sizga shaxsan yo'naltirilgan qilib yozing.
        """.trimIndent()

        val response = generativeModel!!.generateContent(content { text(prompt) })
        return response.text ?: analyzeMoodAdvanced(colors)
    }

    private fun getColorName(rgb: Triple<Int, Int, Int>): String {
        val (r, g, b) = rgb
        
        // Oq
        if (r > 230 && g > 230 && b > 230) return "Oq"
        // Qora
        if (r < 40 && g < 40 && b < 40) return "Qora"
        // Kulrang
        if (r > 150 && r < 200 && g > 150 && g < 200 && b > 150 && b < 200) return "Kulrang"
        
        // Asosiy ranglar
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        
        when {
            r == max && g < 100 && b < 100 -> return "Qizil"
            g == max && r < 100 && b < 100 -> return "Yashil"
            b == max && r < 100 && g < 100 -> return "Ko'k"
            r == max && g == max && b < 100 -> return "Sariq"
            r == max && g < 100 && b > 150 -> return "Pushti"
            r < 100 && g > 150 && b > 150 -> return "Cyan"
            r > 150 && g < 100 && b > 150 -> return "Binafsha"
            r > 150 && g > 100 && b < 100 -> return "To'q sariq"
            r > 100 && g > 50 && b < 50 -> return "Jigarrang"
            else -> return "Aralash"
        }
    }

    fun analyzeMoodAdvanced(colors: Map<String, Triple<Int, Int, Int>>): String {
        if (colors.isEmpty()) {
            return "😕 Siz hali rang tanlamadingiz.\n\nIltimos, rasmdagi qismlarni bo'yab, kayfiyatingizni bilib oling."
        }

        // Ranglar statistikasi
        val totalColors = colors.size
        val avgR = colors.values.map { it.first }.average()
        val avgG = colors.values.map { it.second }.average()
        val avgB = colors.values.map { it.third }.average()
        
        // Ranglar ro'yxati
        val colorNames = colors.map { (name, rgb) ->
            getColorName(rgb) to rgb
        }
        
        // Dominant rang
        val dominantInfo = getDominantColor(avgR, avgG, avgB, colorNames)
        
        // Iqlim (rang harorati)
        val climate = getColorClimate(avgR, avgG, avgB)
        
        // Uyg'unlik
        val harmony = calculateHarmony(colors)
        
        // Kuchli tomonlar
        val strengths = getStrengths(dominantInfo, harmony)
        
        // Tavsiyalar
        val recommendations = getRecommendations(dominantInfo, climate)
        
        // Xulosa
        val conclusion = getConclusion(dominantInfo, harmony, climate)

        return """
            🔮 <b>Dominant kayfiyat:</b> ${dominantInfo.first}
            
            📊 <b>Rang tahlili:</b>
            • Dominant: ${dominantInfo.second}
            • Iqlim: $climate
            • Uyg'unlik: $harmony%
            
            💪 <b>Kuchli tomonlaringiz:</b>
            1. ${strengths[0]}
            2. ${strengths[1]}
            3. ${strengths[2]}
            
            🎯 <b>Rivojlanish uchun:</b>
            1. ${recommendations[0]}
            2. ${recommendations[1]}
            3. ${recommendations[2]}
            
            🌟 <b>Umumiy xulosa:</b> $conclusion
        """.trimIndent()
    }

    private fun getDominantColor(r: Double, g: Double, b: Double, colors: List<Pair<String, Triple<Int, Int, Int>>>): Pair<String, String> {
        val dominantName = colors.groupingBy { it.first }.eachCount().maxByOrNull { it.value }?.key ?: "Nomalum"
        
        val (mood, desc) = when {
            r > g && r > b && r > 150 -> "Energiyalik va irodali" to "$dominantName rang sizning kuchli irodangizni bildiradi"
            g > r && g > b -> "Tinch va muvozanatli" to "$dominantName rang sizning ichki tinchligingizni ko'rsatadi"
            b > r && b > g -> "Xotirjam va chuqur fikrlovchi" to "$dominantName rang sizning chuqur analitik qobiliyatingizni bildiradi"
            r < 50 && g < 50 && b < 50 -> "Jiddiy va kuchli" to "$dominantName rang sizning kuchli xarakteringizni ko'rsatadi"
            r > 220 && g > 220 && b > 220 -> "Sodda va pokiza" to "$dominantName rang sizning tozalik va soddalikka intilishingizni bildiradi"
            r > 150 && b > 150 -> "Ijodkor va orijinal" to "$dominantName rang sizning ijodiy qobiliyatingizni ko'rsatadi"
            r > 200 && g > 200 -> "Quvnoq va ijobiy" to "$dominantName rang sizning optimistik qarashlaringizni bildiradi"
            r > 150 && g > 100 && b < 100 -> "Issiq va do'stona" to "$dominantName rang sizning ochiq ko'nglingizni ko'rsatadi"
            else -> "Moslashuvchan va garmoniyali" to "$dominantName ranglar sizning muvozanatli shaxsiyatingizni bildiradi"
        }
        
        return mood to desc
    }

    private fun getColorClimate(r: Double, g: Double, b: Double): String {
        val warmth = (r + 50) - (b + g)
        return when {
            warmth > 100 -> "🔥 Issiq (faol)"
            warmth > 30 -> "☀️ Yumshoq (issiq)"
            warmth > -30 -> "🌿 Muvozanatli (neodtral)"
            warmth > -100 -> "❄️ Sovuq (tinik)"
            else -> "💎 Kristall (sovuq)"
        }
    }

    private fun calculateHarmony(colors: Map<String, Triple<Int, Int, Int>>): Int {
        if (colors.size < 2) return 100
        
        val values = colors.values.toList()
        var totalDiff = 0
        var count = 0
        
        for (i in values.indices) {
            for (j in i + 1 until values.size) {
                val diff = kotlin.math.abs(values[i].first - values[j].first) +
                          kotlin.math.abs(values[i].second - values[j].second) +
                          kotlin.math.abs(values[i].third - values[j].third)
                totalDiff += diff
                count++
            }
        }
        
        val avgDiff = totalDiff.toDouble() / count
        return when {
            avgDiff < 50 -> 95
            avgDiff < 100 -> 85
            avgDiff < 150 -> 75
            avgDiff < 200 -> 60
            avgDiff < 300 -> 45
            else -> 30
        }
    }

    private fun getStrengths(dominant: Pair<String, String>, harmony: Int): List<String> {
        val mood = dominant.first
        val base = when {
            mood.contains("Energiyalik") -> listOf(
                "Kuchli motivatsiya va iroda",
                "Tez qaror qabul qilish qobiliyati",
                "Boshqalarni ilhomlantirish"
            )
            mood.contains("Tinch") -> listOf(
                "Sabr va mulohazakorlik",
                "Atmosferani tinchlantirish",
                "Muvozanatli fikrlash"
            )
            mood.contains("Xotirjam") -> listOf(
                "Chuqur tahlil qilish",
                "Vazmin va puxta yondashuv",
                "O'ylab ish ko'rish"
            )
            mood.contains("Ijodkor") -> listOf(
                "O'ziga xos g'oyalar",
                "Noodatiy yondashuv",
                "Yaratuvchan fikrlash"
            )
            mood.contains("Quvnoq") -> listOf(
                "Ijobiy muhit yaratish",
                "Boshqalar bilan bog'lanish",
                "Quvnoq va zavqli"
            )
            mood.contains("Jiddiy") -> listOf(
                "Mas'uliyatli yondashuv",
                "Mustaqil fikrlash",
                "Chuqur manfaat"
            )
            else -> listOf(
                "Moslashuvchanlik",
                "Turli vaziyatlarga tayyorgarlik",
                "O'rganishga ochiqlik"
            )
        }
        
        if (harmony > 80) {
            return base + listOf("Uyg'un rang tanlash - siz muvozanatli insonsiz")
        }
        
        return base
    }

    private fun getRecommendations(dominant: Pair<String, String>, climate: String): List<String> {
        val mood = dominant.first
        
        val recommendations = when {
            mood.contains("Energiyalik") -> listOf(
                "Jismoniy mashq qiling - ortiqcha energiyani sarf qiling",
                "Yangi maqsadlar belgilang va ularga intiling",
                "Dam olish vaqitini ham belgilang"
            )
            mood.contains("Tinch") -> listOf(
                "Tabiat bilan bog'lanish uchun vaqt ajrating",
                "Meditatsiya yoki yoga qiling",
                "Sokin muhitda o'qishga vaqt qolding"
            )
            mood.contains("Xotirjam") -> listOf(
                "Kunduzi yorug'likda ko'proq vaqt o'tkazing",
                "Fikrlaringizni yozib boring - bu tahlilga yordam beradi",
                "Chuqur mavzularni o'rganishga vaqt ajrating"
            )
            mood.contains("Ijodkor") -> listOf(
                "Yangi narsalarni sinab ko'rishga vaqt qolding",
                "Ijodiy loyihalar bilan shug'ullaning",
                "O'ziga xos yondashuvlardan qo'rqmang"
            )
            mood.contains("Quvnoq") -> listOf(
                "Ijtimoiy aloqalarni saqlang",
                "Boshqalar bilan tajriba almashish",
                "Optimistik qarashlaringizni saqlang"
            )
            mood.contains("Jiddiy") -> listOf(
                "O'zingizga ishonch hosil qiling",
                "Qarorlaringizni himoya qiling",
                "O'zingizga dam bering"
            )
            else -> listOf(
                "Turli ranglarni sinab ko'ring - bu yangi tajriba",
                "O'zingizni rivojlantirish uchun vaqt qolding",
                "Do'stlar bilan fikr almashish foydali"
            )
        }
        
        if (climate.contains("Issiq")) {
            return listOf("Sovutish uchun ko'k yoki yashil rangli muhit yarating") + recommendations.take(2)
        }
        if (climate.contains("Sovuq")) {
            return listOf("Isitish uchun sariq yoki qizil rangli elementlar qo'shing") + recommendations.take(2)
        }
        
        return recommendations
    }

    private fun getConclusion(dominant: Pair<String, String>, harmony: Int, climate: String): String {
        val mood = dominant.first
        val harmonyText = when {
            harmony > 85 -> "Siz muvozanatli va uyg'un insonsiz"
            harmony > 70 -> "Siz o'ziga xos va ijodkor insonsiz"
            harmony > 50 -> "Siz turli qirralaringizni rivojlantiryapsiz"
            else -> "Siz eksperimental va izlanuvchan insonsiz"
        }
        
        val climateText = when {
            climate.contains("Issiq") -> "Issiq energiyangizni ijobiy yo'naltiring"
            climate.contains("Sovuq") -> "Ichki kuchingizni boshqalar bilan ulashing"
            else -> "Muvozanatingizni saqlang"
        }
        
        return "$harmonyText. $climateText."
    }
}

data class MoodAnalysisResult(
    val success: Boolean,
    val isGemini: Boolean,
    val result: String,
    val error: String? = null
)
