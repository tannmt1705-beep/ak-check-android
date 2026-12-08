package vn.gdqpan.akcheck

import android.content.Context
import android.media.MediaPlayer

class SoundManager(private val context: Context) {
    private var shotPlayer: MediaPlayer? = null
    private var voicePlayer: MediaPlayer? = null

    fun playShotAndScore(score: Int) {
        releasePlayers()
        shotPlayer = MediaPlayer.create(context, R.raw.shot)?.apply {
            setOnCompletionListener {
                playScoreVoice(score)
            }
            start()
        }
    }

    private fun playScoreVoice(score: Int) {
        val resId = when (score) {
            10 -> R.raw.score_10
            9 -> R.raw.score_9
            8 -> R.raw.score_8
            7 -> R.raw.score_7
            6 -> R.raw.score_6
            5 -> R.raw.score_5
            4 -> R.raw.score_4
            3 -> R.raw.score_3
            2 -> R.raw.score_2
            1 -> R.raw.score_1
            else -> R.raw.miss
        }
        voicePlayer?.release()
        voicePlayer = MediaPlayer.create(context, resId)?.apply {
            setOnCompletionListener { mp -> mp.release() }
            start()
        }
    }

    fun releasePlayers() {
        try {
            shotPlayer?.stop()
            shotPlayer?.release()
        } catch (_: Exception) {}
        shotPlayer = null
        try {
            voicePlayer?.stop()
            voicePlayer?.release()
        } catch (_: Exception) {}
        voicePlayer = null
    }
}
