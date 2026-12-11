package com.example.prayer

import android.content.Context
import android.media.MediaPlayer
import com.example.R

object PrayerAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null

    fun playAdhan(context: Context, onComplete: () -> Unit = {}) {
        playRaw(context, R.raw.adhan, onComplete)
    }

    fun playIqamah(context: Context, onComplete: () -> Unit = {}) {
        playRaw(context, R.raw.iqamah, onComplete)
    }

    private fun playRaw(context: Context, resId: Int, onComplete: () -> Unit) {
        stop()
        try {
            val mp = MediaPlayer.create(context.applicationContext, resId) ?: return
            mediaPlayer = mp
            mp.setOnCompletionListener {
                stop()
                onComplete()
            }
            mp.start()
        } catch (_: Exception) {
            stop()
        }
    }

    fun isPlaying(): Boolean = try {
        mediaPlayer?.isPlaying == true
    } catch (_: Exception) {
        false
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
