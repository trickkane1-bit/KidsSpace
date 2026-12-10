package com.itoyu.kidsspace.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/** BGMの種類 */
enum class Bgm(val fileName: String) {
    Home("bgm_home.wav"),
    Dress("bgm_dress.wav"),
}

/** BGMと効果音を鳴らす(アプリ全体で1つ) */
class SoundEngine private constructor(private val context: Context) : SoundPlayer {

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
    private val bgmFiles = ConcurrentHashMap<Bgm, File>()
    private val players = HashMap<Bgm, MediaPlayer>()
    private val prepareLock = Mutex()

    /** いま表示中の画面が流したいBGM(null = 流さない) */
    private var wanted: Bgm? = null

    var seEnabled = true

    var bgmEnabled = true
        set(value) {
            field = value
            updateBgm()
        }

    /** 音を作って読み込む(初回だけ少し時間がかかる) */
    suspend fun prepare() {
        prepareLock.withLock {
            if (bgmFiles.size == Bgm.entries.size) return@withLock
            withContext(Dispatchers.IO) {
                val dir = File(context.cacheDir, "sounds_v2").apply { mkdirs() }
                if (ids.isEmpty()) {
                    for (se in Se.entries) {
                        val f = File(dir, "se_${se.name}.wav")
                        if (!f.exists()) Wav.write(f, Synth.se(se), Synth.SR)
                        ids[se] = pool.load(f.path, 1)
                    }
                }
                for (b in Bgm.entries) {
                    val f = File(dir, b.fileName)
                    if (!f.exists()) {
                        val pcm = when (b) {
                            Bgm.Home -> Synth.bgmHome()
                            Bgm.Dress -> Synth.bgmDress()
                        }
                        Wav.write(f, pcm, Synth.SR)
                    }
                    bgmFiles[b] = f
                }
            }
            updateBgm()
        }
    }

    override fun play(se: Se) {
        if (!seEnabled) return
        val id = ids[se] ?: return
        pool.play(id, SE_VOLUME, SE_VOLUME, 1, 0, 1f)
    }

    /** 画面が表に出たらその画面のBGMを、裏に回ったら null を渡す */
    fun request(track: Bgm?) {
        wanted = track
        updateBgm()
    }

    private fun updateBgm() {
        for ((b, p) in players) {
            if (b != wanted || !bgmEnabled) runCatching { if (p.isPlaying) p.pause() }
        }
        val track = wanted ?: return
        if (!bgmEnabled) return
        val file = bgmFiles[track] ?: return
        val player = players[track] ?: runCatching {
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
        }.getOrNull()?.also { players[track] = it } ?: return
        runCatching { if (!player.isPlaying) player.start() }
    }

    companion object {
        private const val SE_VOLUME = 0.9f
        private const val BGM_VOLUME = 0.45f

        @Volatile
        private var instance: SoundEngine? = null

        fun get(context: Context): SoundEngine =
            instance ?: synchronized(this) {
                instance ?: SoundEngine(context.applicationContext).also { instance = it }
            }
    }
}
