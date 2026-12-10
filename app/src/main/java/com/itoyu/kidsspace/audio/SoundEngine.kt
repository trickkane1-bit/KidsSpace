package com.itoyu.kidsspace.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** BGMと効果音を鳴らす */
class SoundEngine(private val context: Context) : SoundPlayer {

    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val ids = ConcurrentHashMap<Se, Int>()
    private var bgmFile: File? = null
    private var bgm: MediaPlayer? = null
    private var foreground = false

    var seEnabled = true

    var bgmEnabled = true
        set(value) {
            field = value
            updateBgm()
        }

    /** 音を作って読み込む(初回だけ少し時間がかかる) */
    suspend fun prepare() {
        val file = withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "sounds_v1").apply { mkdirs() }
            for (se in Se.entries) {
                val f = File(dir, "se_${se.name}.wav")
                if (!f.exists()) Wav.write(f, Synth.se(se), Synth.SR)
                ids[se] = pool.load(f.path, 1)
            }
            File(dir, "bgm_home.wav").also {
                if (!it.exists()) Wav.write(it, Synth.bgmHome(), Synth.SR)
            }
        }
        bgmFile = file
        updateBgm()
    }

    override fun play(se: Se) {
        if (!seEnabled) return
        val id = ids[se] ?: return
        pool.play(id, SE_VOLUME, SE_VOLUME, 1, 0, 1f)
    }

    fun onForeground() {
        foreground = true
        updateBgm()
    }

    fun onBackground() {
        foreground = false
        updateBgm()
    }

    private fun updateBgm() {
        val file = bgmFile ?: return
        if (foreground && bgmEnabled) {
            val player = bgm ?: runCatching {
                MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    setDataSource(file.path)
                    isLooping = true
                    prepare()
                    setVolume(BGM_VOLUME, BGM_VOLUME)
                }
            }.getOrNull()?.also { bgm = it } ?: return
            if (!player.isPlaying) player.start()
        } else {
            bgm?.let { if (it.isPlaying) it.pause() }
        }
    }

    fun release() {
        pool.release()
        bgm?.release()
        bgm = null
    }

    companion object {
        private const val SE_VOLUME = 0.9f
        private const val BGM_VOLUME = 0.45f
    }
}
