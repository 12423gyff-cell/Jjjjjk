package com.example.model

import android.content.Context
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

data class TasbeehSunnahCount(
    val value: Int?,
    val whenText: String,
    val status: String
)

data class TasbeehItem(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val title: String,
    val text: String,
    val context: String,
    val note: String,
    val grade: String,
    val sourceReferences: List<String>,
    val sunnahCount: TasbeehSunnahCount?,
    val tags: List<String>
) {
    val recommendedCount: Int?
        get() = sunnahCount?.value?.takeIf { it > 0 }
}

data class TasbeehCategory(
    val id: String,
    val name: String,
    val description: String,
    val items: List<TasbeehItem>
)

data class ParsedTasbeehLibrary(
    val title: String,
    val categories: List<TasbeehCategory>,
    val allItems: List<TasbeehItem>
)

object TasbeehRepository {
    @Volatile
    private var cached: ParsedTasbeehLibrary? = null

    fun loadLibrary(context: Context): ParsedTasbeehLibrary {
        cached?.let { return it }
        try {
            val raw = context.assets.open("adhkar_tasbih_library.json")
                .bufferedReader().use { it.readText() }
            val root = JsonParser.parseString(raw).asJsonObject
            val libTitle = root.safeString("title").ifBlank { "مكتبة الأذكار والتسابيح" }

            val sourceMap = mutableMapOf<String, String>()
            root.get("sources")?.takeIf { it.isJsonObject }?.asJsonObject?.entrySet()
                ?.forEach { (k, v) ->
                    if (v.isJsonObject) {
                        val ref = v.asJsonObject.safeString("reference")
                        if (ref.isNotBlank()) sourceMap[k] = ref
                    }
                }

            val categories = mutableListOf<TasbeehCategory>()
            val allItems = mutableListOf<TasbeehItem>()

            root.getAsJsonArray("categories")?.forEach { catElem ->
                if (!catElem.isJsonObject) return@forEach
                val cObj = catElem.asJsonObject
                val catId = cObj.safeString("id")
                val catName = cObj.safeString("name")
                val catDesc = cObj.safeString("description")
                val items = mutableListOf<TasbeehItem>()

                cObj.getAsJsonArray("entries")?.forEach { entryElem ->
                    if (!entryElem.isJsonObject) return@forEach
                    val eObj = entryElem.asJsonObject
                    val id = eObj.safeString("id")
                    val title = eObj.safeString("title")
                    val text = eObj.safeString("text").ifBlank { buildSequenceText(eObj) }
                    if (text.isBlank()) return@forEach

                    val ctx = eObj.safeString("context")
                    val note = eObj.safeString("note")
                    val grade = eObj.safeString("grade")

                    val refs = mutableListOf<String>()
                    eObj.getAsJsonArray("source_refs")?.forEach { r ->
                        if (r.isJsonPrimitive) {
                            val key = r.asString
                            refs.add(sourceMap[key] ?: key)
                        }
                    }

                    val sunnah = parseSunnahCount(eObj.get("sunnah_count"))
                    val tags = mutableListOf<String>()
                    eObj.getAsJsonArray("tags")?.forEach { t ->
                        if (t.isJsonPrimitive) tags.add(t.asString)
                    }

                    val item = TasbeehItem(
                        id = id,
                        categoryId = catId,
                        categoryName = catName,
                        title = title,
                        text = text,
                        context = ctx,
                        note = note,
                        grade = grade,
                        sourceReferences = refs,
                        sunnahCount = sunnah,
                        tags = tags
                    )
                    items.add(item)
                    allItems.add(item)
                }

                if (items.isNotEmpty()) {
                    categories.add(
                        TasbeehCategory(
                            id = catId,
                            name = catName,
                            description = catDesc,
                            items = items
                        )
                    )
                }
            }

            if (allItems.isNotEmpty()) {
                val parsed = ParsedTasbeehLibrary(libTitle, categories, allItems)
                cached = parsed
                return parsed
            }
        } catch (_: Exception) {
            // Fall through to tasbeeh_list.json fallback
        }

        val fallbackItem = TasbeehItem(
            id = "fallback_subhan",
            categoryId = "tasbih",
            categoryName = "التسبيح",
            title = "سبحان الله وبحمده",
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            context = "أحب الكلام إلى الله",
            note = "من قالها في يوم مائة مرة حطت خطاياه وإن كانت مثل زبد البحر.",
            grade = "متفق عليه",
            sourceReferences = listOf("صحيح البخاري ومسلم"),
            sunnahCount = TasbeehSunnahCount(100, "في اليوم", "متفق عليه"),
            tags = listOf("تسبيح")
        )
        return ParsedTasbeehLibrary(
            title = "مكتبة التسابيح",
            categories = listOf(TasbeehCategory("tasbih", "التسبيح", "", listOf(fallbackItem))),
            allItems = listOf(fallbackItem)
        )
    }

    private fun buildSequenceText(obj: JsonObject): String {
        val arr = obj.getAsJsonArray("sequence") ?: return ""
        return arr.mapNotNull { el ->
            if (!el.isJsonObject) return@mapNotNull null
            val o = el.asJsonObject
            val phrase = o.safeString("text").ifBlank { o.safeString("phrase") }
            val cnt = o.safeIntOrNull("count")
            if (phrase.isBlank()) null else if (cnt != null) "$phrase ($cnt)" else phrase
        }.joinToString("  •  ")
    }

    private fun parseSunnahCount(el: JsonElement?): TasbeehSunnahCount? {
        if (el == null || el.isJsonNull || !el.isJsonObject) return null
        val obj = el.asJsonObject
        val v = obj.safeIntOrNull("value")
        val whenStr = obj.safeString("when")
        val status = obj.safeString("status")
        return if (v != null || whenStr.isNotBlank() || status.isNotBlank()) {
            TasbeehSunnahCount(v, whenStr, status)
        } else null
    }

    private fun JsonObject.safeString(key: String): String {
        val el = get(key) ?: return ""
        return if (el.isJsonPrimitive) el.asString else ""
    }

    private fun JsonObject.safeIntOrNull(key: String): Int? {
        val el = get(key) ?: return null
        return if (el.isJsonPrimitive) el.asString.toIntOrNull() else null
    }
}
