package com.unicounter

import android.media.AudioManager
import android.media.ToneGenerator
import com.unicounter.data.SoundEffect

class SoundPlayer {
    private var toneGenerator: ToneGenerator? = ToneGenerator(AudioManager.STREAM_MUSIC, 65)

    fun play(effect: SoundEffect) {
        val tone = when (effect) {
            SoundEffect.NONE -> return
            SoundEffect.CHIME -> ToneGenerator.TONE_DTMF_1
            SoundEffect.POP -> ToneGenerator.TONE_PROP_BEEP
            SoundEffect.SUCCESS -> ToneGenerator.TONE_PROP_ACK
        }
        toneGenerator?.startTone(tone, if (effect == SoundEffect.SUCCESS) 240 else 130)
    }

    fun release() {
        toneGenerator?.release()
        toneGenerator = null
    }
}
