package com.example.englishapp

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.util.concurrent.ConcurrentHashMap

object SoundManager {

    private var soundPool: SoundPool? = null
    private var correctId: Int = 0
    private var wrongId: Int = 0
    private var victoryId: Int = 0
    private var defeatId: Int = 0
    private var chestId: Int = 0
    private var claimId: Int = 0
    private var clickId: Int = 0

    private val readySoundIds = ConcurrentHashMap.newKeySet<Int>()
    private var isInitialized = false

    fun init(context: Context) {
        if (isInitialized) return

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val sp = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attrs)
            .build()

        sp.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                readySoundIds.add(sampleId)
            }
        }

        val appContext = context.applicationContext
        correctId = sp.load(appContext, R.raw.sound_correct, 1)
        wrongId = sp.load(appContext, R.raw.sound_wrong, 1)
        victoryId = sp.load(appContext, R.raw.sound_victory, 1)
        defeatId = sp.load(appContext, R.raw.sound_defeat, 1)
        chestId = sp.load(appContext, R.raw.sound_chest, 1)
        claimId = sp.load(appContext, R.raw.sound_claim, 1)
        clickId = sp.load(appContext, R.raw.sound_click, 1)

        soundPool = sp
        isInitialized = true
    }

    private fun play(context: Context, soundId: Int, volume: Float = 1.0f) {
        if (!Storage.isSoundEnabled(context)) return

        if (!isInitialized) {
            init(context.applicationContext)
        }

        val sp = soundPool ?: return
        if (soundId != 0 && readySoundIds.contains(soundId)) {
            sp.play(soundId, volume, volume, 1, 0, 1.0f)
        }
    }

    fun playCorrect(context: Context) = play(context, correctId, 0.95f)
    fun playWrong(context: Context) = play(context, wrongId, 0.9f)
    fun playVictory(context: Context) = play(context, victoryId, 1.0f)
    fun playDefeat(context: Context) = play(context, defeatId, 0.85f)
    fun playChest(context: Context) = play(context, chestId, 1.0f)
    fun playClaim(context: Context) = play(context, claimId, 0.95f)
    fun playClick(context: Context) = play(context, clickId, 0.7f)

    fun release() {
        soundPool?.release()
        soundPool = null
        readySoundIds.clear()
        isInitialized = false
    }
}
