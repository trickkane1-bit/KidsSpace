package com.itoyu.kidsspace.audio

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** 16bitモノラルのWAVファイルを書く */
internal object Wav {
    fun write(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataLen = pcm.size * 2
        val bb = ByteBuffer.allocate(44 + dataLen).order(ByteOrder.LITTLE_ENDIAN)
        bb.put("RIFF".toByteArray(Charsets.US_ASCII))
        bb.putInt(36 + dataLen)
        bb.put("WAVE".toByteArray(Charsets.US_ASCII))
        bb.put("fmt ".toByteArray(Charsets.US_ASCII))
        bb.putInt(16)
        bb.putShort(1.toShort())          // PCM
        bb.putShort(1.toShort())          // モノラル
        bb.putInt(sampleRate)
        bb.putInt(sampleRate * 2)
        bb.putShort(2.toShort())
        bb.putShort(16.toShort())
        bb.put("data".toByteArray(Charsets.US_ASCII))
        bb.putInt(dataLen)
        for (s in pcm) bb.putShort(s)

        val tmp = File(file.path + ".tmp")
        tmp.writeBytes(bb.array())
        tmp.renameTo(file)
    }
}
