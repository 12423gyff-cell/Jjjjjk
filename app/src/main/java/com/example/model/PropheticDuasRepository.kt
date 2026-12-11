package com.example.model

import android.content.Context
import com.google.gson.Gson

data class PropheticEncyclopediaRoot(
    val version: Int = 1,
    val title: String = "",
    val chapters: List<PropheticChapter> = emptyList()
)

data class PropheticChapter(
    val id: Int = 0,
    val title: String = "",
    val subtitle: String = "",
    val filterTag: String = "",
    val imageKey: String = "",
    val intro: String = "",
    val subGroups: List<PropheticSubGroup> = emptyList(),
    val items: List<PropheticDuaItem> = emptyList()
)

data class PropheticSubGroup(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val imageKey: String = "",
    val intro: String = "",
    val items: List<PropheticDuaItem> = emptyList()
)

data class PropheticDuaItem(
    val id: String = "",
    val number: Int = 0,
    val title: String = "",
    val prophetOrTopic: String = "",
    val duaText: String = "",
    val isQuran: Boolean = false,
    val story: String = "",
    val meaningAndBenefit: String = "",
    val evidenceVerseOrHadith: String = "",
    val sourceReference: String = "",
    val scholarlyNote: String = "",
    val imageKey: String = ""
)

object PropheticDuasRepository {
    @Volatile
    private var cached: PropheticEncyclopediaRoot? = null

    fun load(context: Context): PropheticEncyclopediaRoot {
        cached?.let { return it }
        val loaded = try {
            val raw = context.assets.open("prophetic_duas.json")
                .bufferedReader().use { it.readText() }
            Gson().fromJson(raw, PropheticEncyclopediaRoot::class.java)
                ?: PropheticEncyclopediaRoot()
        } catch (_: Exception) {
            PropheticEncyclopediaRoot()
        }
        cached = loaded
        return loaded
    }
}
