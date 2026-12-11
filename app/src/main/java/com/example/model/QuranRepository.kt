package com.example.model

import android.content.Context
import com.google.gson.Gson
import com.google.gson.stream.JsonReader
import java.io.StringReader

data class QuranAyah(
    val number: Int = 0,
    val text: String = "",
    val numberInSurah: Int = 0,
    val juz: Int = 1,
    val page: Int = 1
)

data class QuranSurah(
    val number: Int = 0,
    val name: String = "",
    val englishName: String = "",
    val revelationType: String = "",
    val ayahs: List<QuranAyah> = emptyList()
)

object QuranRepository {
    @Volatile
    private var cachedSurahs: List<QuranSurah>? = null

    /**
     * Resilient streaming parser that extracts all intact surahs from assets/quran.json
     * even if the trailing byte of the JSON asset was truncated.
     */
    fun loadSurahs(context: Context): List<QuranSurah> {
        cachedSurahs?.let { return it }
        val result = mutableListOf<QuranSurah>()
        val gson = Gson()
        try {
            val raw = context.assets.open("quran.json").bufferedReader().use { it.readText() }
            val reader = JsonReader(StringReader(raw))
            reader.isLenient = true
            reader.beginObject()
            while (reader.hasNext()) {
                val topName = reader.nextName()
                if (topName == "data") {
                    reader.beginObject()
                    while (reader.hasNext()) {
                        val dataKey = reader.nextName()
                        if (dataKey == "surahs") {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                try {
                                    val surah: QuranSurah = gson.fromJson(reader, QuranSurah::class.java)
                                    if (surah.name.isNotBlank() && surah.ayahs.isNotEmpty()) {
                                        result.add(surah)
                                    }
                                } catch (_: Exception) {
                                    break
                                }
                            }
                            break
                        } else {
                            reader.skipValue()
                        }
                    }
                    break
                } else {
                    reader.skipValue()
                }
            }
        } catch (_: Exception) {
            // Return all intact surahs read prior to any EOF truncation
        }
        cachedSurahs = result
        return result
    }

    fun toArabicDigits(number: Int): String {
        val map = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') map[ch - '0'] else ch
        }.joinToString("")
    }
}
