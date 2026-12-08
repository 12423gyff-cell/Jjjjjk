package com.example.model

import android.content.Context
import android.util.Log
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class PropheticDuaItem(
    val id: String,
    val number: Int,
    val title: String,
    val prophetOrTopic: String,
    val duaText: String,
    val isQuran: Boolean,
    val story: String,
    val evidenceVerseOrHadith: String,
    val sourceReference: String,
    val meaningAndBenefit: String,
    val scholarlyNote: String = "",
    val imageKey: String = "madinah_arch"
)

data class PropheticChapter(
    val id: Int,
    val title: String,
    val subtitle: String,
    val filterTag: String,
    val imageKey: String,
    val intro: String,
    val items: List<PropheticDuaItem>
)

object PropheticDuasRepository {
    private const val TAG = "PropheticDuasRepository"
    private const val PREFS_NAME = "prophetic_duas_prefs"
    private const val KEY_FAVORITES = "favorite_dua_ids"

    private val _chaptersFlow = MutableStateFlow<List<PropheticChapter>>(emptyList())
    val chaptersFlow: StateFlow<List<PropheticChapter>> = _chaptersFlow.asStateFlow()

    private val _favoritesFlow = MutableStateFlow<Set<String>>(emptySet())
    val favoritesFlow: StateFlow<Set<String>> = _favoritesFlow.asStateFlow()

    private val _isLoadedFlow = MutableStateFlow(false)
    val isLoadedFlow: StateFlow<Boolean> = _isLoadedFlow.asStateFlow()

    suspend fun loadIfNeeded(context: Context) {
        loadFavorites(context)
        if (_isLoadedFlow.value && _chaptersFlow.value.isNotEmpty()) return

        withContext(Dispatchers.IO) {
            try {
                val jsonString = context.assets
                    .open("prophetic_duas.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }

                val root = JSONObject(jsonString)
                val chaptersArray = root.getJSONArray("chapters")
                val chapters = mutableListOf<PropheticChapter>()

                for (i in 0 until chaptersArray.length()) {
                    val chObj = chaptersArray.getJSONObject(i)
                    val itemsArray = chObj.getJSONArray("items")
                    val items = mutableListOf<PropheticDuaItem>()

                    for (j in 0 until itemsArray.length()) {
                        val itemObj = itemsArray.getJSONObject(j)
                        items.add(
                            PropheticDuaItem(
                                id = itemObj.getString("id"),
                                number = itemObj.optInt("number", j + 1),
                                title = itemObj.getString("title"),
                                prophetOrTopic = itemObj.optString("prophetOrTopic", ""),
                                duaText = itemObj.getString("duaText"),
                                isQuran = itemObj.optBoolean("isQuran", false),
                                story = itemObj.optString("story", ""),
                                evidenceVerseOrHadith = itemObj.optString("evidenceVerseOrHadith", ""),
                                sourceReference = itemObj.optString("sourceReference", ""),
                                meaningAndBenefit = itemObj.optString("meaningAndBenefit", ""),
                                scholarlyNote = itemObj.optString("scholarlyNote", ""),
                                imageKey = itemObj.optString("imageKey", "madinah_arch")
                            )
                        )
                    }

                    chapters.add(
                        PropheticChapter(
                            id = chObj.getInt("id"),
                            title = chObj.getString("title"),
                            subtitle = chObj.optString("subtitle", ""),
                            filterTag = chObj.optString("filterTag", ""),
                            imageKey = chObj.optString("imageKey", "madinah_arch"),
                            intro = chObj.optString("intro", ""),
                            items = items
                        )
                    )
                }

                _chaptersFlow.value = chapters
                _isLoadedFlow.value = true
            } catch (e: Exception) {
                Log.e(TAG, "Error loading prophetic_duas.json", e)
            }
        }
    }

    fun loadFavorites(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
        if (_favoritesFlow.value != saved) {
            _favoritesFlow.value = saved
        }
    }

    fun toggleFavorite(context: Context, duaId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val updated = _favoritesFlow.value.toMutableSet()
        if (updated.contains(duaId)) {
            updated.remove(duaId)
        } else {
            updated.add(duaId)
        }
        _favoritesFlow.value = updated
        prefs.edit().putStringSet(KEY_FAVORITES, updated).apply()
    }

    fun resolveDrawableRes(imageKey: String): Int {
        return when (imageKey) {
            "adam_eden" -> R.drawable.img_prophet_adam_eden_1796719447791
            "nuh_sea" -> R.drawable.img_prophet_nuh_sea_1796719677659
            "musa_sinai" -> R.drawable.img_prophet_musa_sinai_1796719679005
            "yunus_ocean" -> R.drawable.img_prophet_yunus_ocean_1796719676335
            "madinah_arch" -> R.drawable.img_prophet_madinah_arch_1796719677180
            "ayyub_oasis" -> R.drawable.img_prophet_ayyub_oasis_1796719756316
            "sulayman_palace" -> R.drawable.img_prophet_sulayman_palace_1796719756653
            "zakariyya_mihrab" -> R.drawable.img_prophet_zakariyya_mihrab_1796719757919
            "kaaba_lanterns" -> R.drawable.bg_kaaba_lanterns_1789062289146
            "makkah_clock" -> R.drawable.bg_makkah_clock_1789062274864
            "isfahan_dome" -> R.drawable.bg_isfahan_dome_1789062251088
            "arch_calligraphy" -> R.drawable.bg_arch_calligraphy_1789062262942
            "dawn_mosque" -> R.drawable.img_scenic_dawn_mosque_1788734857007
            "garden_fountain" -> R.drawable.img_scenic_garden_fountain_1788734882391
            "bg_prayer_1" -> R.drawable.bg_prayer_1
            "bg_prayer_2" -> R.drawable.bg_prayer_2
            "bg_prayer_3" -> R.drawable.bg_prayer_3
            else -> R.drawable.img_prophet_madinah_arch_1796719677180
        }
    }

    fun formatForShareOrCopy(dua: PropheticDuaItem): String {
        return buildString {
            appendLine("✦ ${dua.title} (${dua.prophetOrTopic})")
            appendLine()
            if (dua.isQuran) {
                appendLine("﴿ ${dua.duaText} ﴾")
            } else {
                appendLine("«${dua.duaText}»")
            }
            if (dua.story.isNotBlank()) {
                appendLine()
                appendLine("📖 قصة الدعاء:")
                appendLine(dua.story)
            }
            if (dua.evidenceVerseOrHadith.isNotBlank()) {
                appendLine()
                appendLine("🕌 الدليل والتوثيق:")
                appendLine(dua.evidenceVerseOrHadith)
            }
            if (dua.sourceReference.isNotBlank()) {
                appendLine("المصدر: ${dua.sourceReference}")
            }
            if (dua.meaningAndBenefit.isNotBlank()) {
                appendLine()
                appendLine("✨ المعنى والفائدة:")
                appendLine(dua.meaningAndBenefit)
            }
        }.trim()
    }
}
