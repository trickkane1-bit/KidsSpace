package com.itoyu.kidsspace.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** キッズスペースの音(BGM・効果音)をプログラムで作る。すべてオリジナル。 */
internal object Synth {
    const val SR = 22050
    private const val NYQ = SR * 0.45

    private fun hz(midi: Int) = 440.0 * 2.0.pow((midi - 69) / 12.0)
    private fun len(sec: Double) = (sec * SR).toInt()
    private fun attack(t: Double, speed: Double) = min(1.0, t * speed)
    private fun partial(f: Double, t: Double) = if (f < NYQ) sin(2 * PI * f * t) else 0.0

    /** 最後の10msをフェードアウト(プチッという音を防ぐ) */
    private fun tail(i: Int, n: Int): Double {
        val r = len(0.01)
        return if (i > n - r) (n - i).toDouble() / r else 1.0
    }

    /** マリンバ風 */
    private fun marimba(midi: Int, sec: Double): FloatArray {
        val f = hz(midi)
        val n = len(sec)
        return FloatArray(n) { i ->
            val t = i.toDouble() / SR
            val v = partial(f, t) + 0.15 * partial(2 * f, t) + 0.3 * partial(4 * f, t) * exp(-t * 25)
            (v * exp(-t * 5.5) * attack(t, 500.0) * tail(i, n)).toFloat()
        }
    }

    /** 鉄琴(ベル)風 */
    private fun bell(midi: Int, sec: Double): FloatArray {
        val f = hz(midi)
        val n = len(sec)
        return FloatArray(n) { i ->
            val t = i.toDouble() / SR
            val v = partial(f, t) * exp(-t * 3) +
                0.5 * partial(2.76 * f, t) * exp(-t * 6) +
                0.25 * partial(5.4 * f, t) * exp(-t * 12)
            (v * attack(t, 800.0) * tail(i, n)).toFloat()
        }
    }

    /** やわらかいベース */
    private fun bass(midi: Int, sec: Double): FloatArray {
        val f = hz(midi)
        val n = len(sec)
        return FloatArray(n) { i ->
            val t = i.toDouble() / SR
            val v = sin(2 * PI * f * t) + 0.25 * sin(4 * PI * f * t)
            (v * attack(t, 200.0) * exp(-t * 2.5) * tail(i, n)).toFloat()
        }
    }

    private fun kick(): FloatArray {
        var phase = 0.0
        val n = len(0.22)
        return FloatArray(n) { i ->
            val t = i.toDouble() / SR
            phase += 2 * PI * (50 + 110 * exp(-t * 30)) / SR
            (sin(phase) * exp(-t * 14) * tail(i, n)).toFloat()
        }
    }

    private fun hat(rnd: Random): FloatArray {
        var prev = 0.0
        val n = len(0.05)
        return FloatArray(n) { i ->
            val t = i.toDouble() / SR
            val x = rnd.nextDouble(-1.0, 1.0)
            val v = x - prev
            prev = x
            (v * exp(-t * 90) * tail(i, n)).toFloat()
        }
    }

    /** 音の高さがすべる音(f0→f1)。buzzy=trueで少しブザーっぽく */
    private fun sweep(
        f0: Double,
        f1: Double,
        glide: Double,
        sec: Double,
        decay: Double,
        buzzy: Boolean = false,
    ): FloatArray {
        var phase = 0.0
        val n = len(sec)
        return FloatArray(n) { i ->
            val t = i.toDouble() / SR
            val f = if (t < glide) f0 * (f1 / f0).pow(t / glide) else f1
            phase += 2 * PI * f / SR
            var v = sin(phase)
            if (buzzy) v += 0.3 * sin(3 * phase) + 0.15 * sin(5 * phase)
            (v * attack(t, 300.0) * exp(-t * decay) * tail(i, n)).toFloat()
        }
    }

    /** ぽよん(ワニッピ) */
    private fun boing(): FloatArray {
        var phase = 0.0
        val n = len(0.5)
        return FloatArray(n) { i ->
            val t = i.toDouble() / SR
            val f = 260 * (1 + 0.45 * exp(-t * 6) * sin(2 * PI * 9 * t)) * (1 + 0.6 * t)
            phase += 2 * PI * f / SR
            (sin(phase) * attack(t, 300.0) * exp(-t * 5) * tail(i, n)).toFloat()
        }
    }

    /** 音を重ねる入れ物。wrap=trueだとはみ出た余韻を頭に戻す(ループBGM用) */
    private class Mix(sec: Double, private val wrap: Boolean = false) {
        val buf = FloatArray((sec * SR).toInt())

        fun add(at: Double, s: FloatArray, gain: Float) {
            val start = (at * SR).toInt()
            for (i in s.indices) {
                var j = start + i
                if (j >= buf.size) {
                    if (wrap) j -= buf.size else return
                }
                if (j in buf.indices) buf[j] += s[i] * gain
            }
        }

        fun pcm(peak: Double): ShortArray {
            val mx = buf.maxOf { abs(it) }.coerceAtLeast(1e-6f)
            val k = peak * 32767 / mx
            return ShortArray(buf.size) { (buf[it] * k).roundToInt().coerceIn(-32767, 32767).toShort() }
        }
    }

    // ── 効果音 ──
    fun se(se: Se): ShortArray = when (se) {
        Se.Tap -> Mix(0.18).apply { add(0.0, sweep(1100.0, 760.0, 0.05, 0.16, 30.0), 1f) }.pcm(0.6)

        Se.Launch -> Mix(1.3).apply {
            add(0.0, sweep(400.0, 1600.0, 0.22, 0.35, 6.0), 0.7f)
            add(0.12, bell(84, 1.0), 0.4f)
            add(0.20, bell(88, 1.0), 0.4f)
            add(0.28, bell(91, 1.0), 0.4f)
        }.pcm(0.7)

        Se.Boing -> Mix(0.5).apply { add(0.0, boing(), 1f) }.pcm(0.7)

        Se.Key -> Mix(0.1).apply { add(0.0, sweep(1320.0, 1320.0, 0.01, 0.08, 40.0, buzzy = true), 1f) }.pcm(0.5)

        Se.Success -> Mix(1.4).apply {
            listOf(84, 88, 91, 96).forEachIndexed { i, m -> add(i * 0.08, bell(m, 1.1), 0.5f) }
        }.pcm(0.7)

        Se.Error -> Mix(0.4).apply {
            add(0.0, sweep(196.0, 196.0, 0.01, 0.16, 4.0, buzzy = true), 1f)
            add(0.2, sweep(196.0, 196.0, 0.01, 0.16, 4.0, buzzy = true), 1f)
        }.pcm(0.5)

        Se.Select -> Mix(0.14).apply { add(0.0, sweep(1568.0, 2093.0, 0.03, 0.12, 35.0), 1f) }.pcm(0.55)

        Se.Unselect -> Mix(0.14).apply { add(0.0, sweep(1046.0, 700.0, 0.04, 0.12, 35.0), 1f) }.pcm(0.45)

        Se.DressUp -> Mix(1.5).apply {
            add(0.0, sweep(500.0, 2500.0, 0.3, 0.45, 5.0), 0.6f)
            add(0.25, bell(96, 1.0), 0.4f)
            add(0.32, bell(100, 1.0), 0.4f)
            add(0.39, bell(103, 1.0), 0.4f)
        }.pcm(0.7)
    }

    // ── ホームのBGM(BPM120・16小節・ループ) ──
    private val CHORDS = listOf(
        "C", "G", "Am", "F", "C", "G", "F", "G",
        "F", "G", "Em", "Am", "F", "G", "C", "C",
    )
    private val BASS_ROOT = mapOf("C" to 48, "G" to 43, "Am" to 45, "F" to 41, "Em" to 40)
    private val TRIAD = mapOf(
        "C" to intArrayOf(60, 64, 67),
        "G" to intArrayOf(59, 62, 67),
        "Am" to intArrayOf(57, 60, 64),
        "F" to intArrayOf(57, 60, 65),
        "Em" to intArrayOf(55, 59, 64),
    )

    /** メロディ(MIDI番号 to 拍数)。0は休符 */
    private val MELODY: List<Pair<Int, Double>> = listOf(
        76 to 0.5, 79 to 0.5, 84 to 1.0, 79 to 1.0, 76 to 1.0,
        74 to 1.0, 79 to 0.5, 77 to 0.5, 76 to 1.0, 74 to 1.0,
        72 to 1.0, 76 to 0.5, 81 to 0.5, 79 to 1.0, 76 to 1.0,
        77 to 1.5, 76 to 0.5, 74 to 1.0, 0 to 1.0,
        76 to 0.5, 79 to 0.5, 84 to 1.0, 86 to 0.5, 84 to 0.5, 79 to 1.0,
        83 to 1.0, 81 to 0.5, 79 to 0.5, 74 to 1.0, 79 to 1.0,
        81 to 1.0, 79 to 0.5, 77 to 0.5, 76 to 1.0, 74 to 1.0,
        74 to 1.0, 76 to 0.5, 77 to 0.5, 79 to 2.0,
        81 to 0.5, 84 to 0.5, 81 to 0.5, 77 to 0.5, 84 to 1.0, 81 to 1.0,
        83 to 0.5, 86 to 0.5, 83 to 0.5, 79 to 0.5, 86 to 1.0, 83 to 1.0,
        79 to 1.0, 83 to 1.0, 88 to 1.0, 86 to 1.0,
        84 to 1.5, 83 to 0.5, 81 to 1.0, 76 to 1.0,
        77 to 0.5, 81 to 0.5, 84 to 1.0, 81 to 0.5, 84 to 0.5, 89 to 1.0,
        88 to 1.0, 86 to 0.5, 84 to 0.5, 83 to 1.0, 79 to 1.0,
        84 to 1.0, 79 to 0.5, 76 to 0.5, 79 to 1.0, 76 to 1.0,
        72 to 1.0, 0 to 1.0, 67 to 0.5, 69 to 0.5, 71 to 1.0,
    )

    fun bgmHome(): ShortArray {
        val beat = 0.5
        val bar = beat * 4
        val m = Mix(bar * CHORDS.size, wrap = true)
        val rnd = Random(7)
        val arp = intArrayOf(0, 1, 2, 1, 0, 1, 2, 1)

        CHORDS.forEachIndexed { b, c ->
            val t0 = b * bar
            val root = BASS_ROOT.getValue(c)
            val tri = TRIAD.getValue(c)

            // ベース
            m.add(t0, bass(root, beat * 1.9), 0.5f)
            m.add(t0 + beat * 2, bass(root, beat * 0.9), 0.45f)
            m.add(t0 + beat * 3, bass(root + 7, beat * 0.9), 0.4f)
            // 和音の分散(小さめのマリンバ)
            for (k in 0 until 8) m.add(t0 + k * beat / 2, marimba(tri[arp[k]], 0.6), 0.16f)
            // リズム
            m.add(t0, kick(), 0.35f)
            m.add(t0 + beat * 2, kick(), 0.3f)
            for (k in 0 until 4) m.add(t0 + k * beat + beat / 2, hat(rnd), 0.06f)
        }

        // メロディ
        var t = 0.0
        for ((note, beats) in MELODY) {
            if (note > 0) {
                m.add(t, marimba(note, 0.9), 0.5f)
                m.add(t, bell(note, 0.9), 0.12f)
            }
            t += beats * beat
        }
        return m.pcm(0.8)
    }

    // ── おきがえのBGM(オルゴール風ワルツ・3拍子・16小節・ループ) ──
    private val DRESS_CHORDS = listOf(
        "F", "C", "Dm", "Bb", "F", "C", "Bb", "C",
        "Dm", "Bb", "F", "C", "Bb", "C", "F", "F",
    )
    private val DRESS_BASS = mapOf("F" to 41, "C" to 36, "Dm" to 38, "Bb" to 46)
    private val DRESS_TRIAD = mapOf(
        "F" to intArrayOf(65, 69, 72),
        "C" to intArrayOf(64, 67, 72),
        "Dm" to intArrayOf(62, 65, 69),
        "Bb" to intArrayOf(62, 65, 70),
    )
    private val DRESS_MELODY: List<Pair<Int, Double>> = listOf(
        77 to 1.0, 81 to 1.0, 84 to 1.0,
        84 to 2.0, 79 to 1.0,
        81 to 1.0, 77 to 1.0, 74 to 1.0,
        77 to 2.0, 0 to 1.0,
        81 to 1.0, 84 to 1.0, 89 to 1.0,
        88 to 2.0, 84 to 1.0,
        86 to 1.0, 82 to 1.0, 77 to 1.0,
        79 to 3.0,
        77 to 1.0, 81 to 1.0, 86 to 1.0,
        86 to 1.5, 84 to 0.5, 82 to 1.0,
        81 to 1.0, 84 to 1.0, 81 to 1.0,
        79 to 2.0, 76 to 1.0,
        77 to 1.0, 82 to 1.0, 86 to 1.0,
        84 to 1.0, 86 to 1.0, 88 to 1.0,
        89 to 2.0, 84 to 1.0,
        77 to 2.0, 0 to 1.0,
    )

    fun bgmDress(): ShortArray {
        val beat = 60.0 / 138
        val bar = beat * 3
        val m = Mix(bar * DRESS_CHORDS.size, wrap = true)

        DRESS_CHORDS.forEachIndexed { b, c ->
            val t0 = b * bar
            // ブン(ベース)・チャ・チャ(和音)
            m.add(t0, bass(DRESS_BASS.getValue(c), beat * 0.95), 0.5f)
            for (k in 1..2) {
                for (n in DRESS_TRIAD.getValue(c)) m.add(t0 + k * beat, marimba(n, 0.35), 0.07f)
            }
        }

        var t = 0.0
        for ((note, beats) in DRESS_MELODY) {
            if (note > 0) {
                m.add(t, bell(note, 1.2), 0.32f)
                m.add(t, marimba(note, 0.8), 0.22f)
            }
            t += beats * beat
        }
        return m.pcm(0.8)
    }
}
