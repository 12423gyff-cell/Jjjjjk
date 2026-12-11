package com.example.model

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken

data class Zikr(
    val id: Int,
    val category: String,
    val text: String,
    val count: Int,
    val description: String = "",
    val reference: String = "",
    val hadithSource: String = "",
    val hadithGrading: String = "",
    val hadithContext: String = ""
)

data class Category(
    val id: Int,
    val title: String,
    val azkar: List<Zikr>
)

data class SearchResult(
    val category: Category,
    val zikr: Zikr,
    val indexInCategory: Int
)

enum class BeadStyle(val id: String, val arabicName: String) {
    AMBER("amber", "كهرمان ملكي"),
    GALAXY_CYAN("galaxy_cyan", "المجرة السماوية"),
    GALAXY_GOLD("galaxy_gold", "المجرة الذهبية");

    companion object {
        fun fromId(id: String): BeadStyle = entries.firstOrNull { it.id == id } ?: AMBER
    }
}

object HisnRepository {
    @Volatile
    private var cachedCategories: List<Category>? = null

    fun loadCategories(context: Context): List<Category> {
        cachedCategories?.let { return it }
        val categories = mutableListOf<Category>()
        try {
            val raw = context.assets.open("hisn_sorted.json").bufferedReader().use { it.readText() }
            val root = JsonParser.parseString(raw).asJsonObject
            var catIndex = 1
            for ((title, elem) in root.entrySet()) {
                if (!elem.isJsonArray) continue
                val items = mutableListOf<Zikr>()
                for (entry in elem.asJsonArray) {
                    if (!entry.isJsonObject) continue
                    val obj = entry.asJsonObject
                    val id = obj.safeInt("Id", catIndex * 1000 + items.size)
                    val zekr = obj.safeString("zekr").trim()
                    if (zekr.isBlank()) continue
                    val count = parseCount(obj.safeString("count"))
                    val desc = extractDescription(obj.get("description"))
                    val ref = obj.safeString("reference")
                    val source = obj.safeString("hadith_source")
                    val grading = obj.safeString("hadith_grading")
                    val hContext = obj.safeString("hadith_context")
                    items.add(
                        Zikr(
                            id = id,
                            category = title,
                            text = zekr,
                            count = count,
                            description = desc,
                            reference = ref,
                            hadithSource = source,
                            hadithGrading = grading,
                            hadithContext = hContext
                        )
                    )
                }
                if (items.isNotEmpty()) {
                    categories.add(Category(id = catIndex++, title = title, azkar = items))
                }
            }
        } catch (_: Exception) {
            // Fallback to hisn.json if needed
        }
        cachedCategories = categories
        return categories
    }

    private fun parseCount(raw: String): Int {
        val cleaned = raw.trim()
        if (cleaned.isEmpty()) return 1
        val digits = cleaned
            .replace('٠', '0').replace('١', '1').replace('٢', '2')
            .replace('٣', '3').replace('٤', '4').replace('٥', '5')
            .replace('٦', '6').replace('٧', '7').replace('٨', '8')
            .replace('٩', '9')
            .filter { it.isDigit() }
        return digits.toIntOrNull()?.coerceAtLeast(1) ?: 1
    }

    private fun extractDescription(element: JsonElement?): String {
        if (element == null || element.isJsonNull) return ""
        return when {
            element.isJsonPrimitive -> element.asString
            element.isJsonObject -> {
                val o = element.asJsonObject
                o.safeString("arabic").ifBlank { o.safeString("ar") }
            }
            else -> ""
        }
    }

    private fun JsonObject.safeString(key: String): String {
        val el = get(key) ?: return ""
        return if (el.isJsonPrimitive) el.asString else ""
    }

    private fun JsonObject.safeInt(key: String, fallback: Int): Int {
        val el = get(key) ?: return fallback
        return if (el.isJsonPrimitive) el.asString.toIntOrNull() ?: fallback else fallback
    }
}
