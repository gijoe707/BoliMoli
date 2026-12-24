package com.openpaperlabs.bolimoli.core.speech

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WavDecoderTest {
    private fun wav(
        data: ByteArray,
        format: Int = 1,
        channels: Int = 1,
        bits: Int = 16,
        dataSize: Int = data.size,
        extraChunk: ByteArray = ByteArray(0)
    ): ByteArray = ByteBuffer.allocate(44 + extraChunk.size + data.size).order(ByteOrder.LITTLE_ENDIAN).apply {
        put("RIFF".toByteArray()).putInt(36 + data.size).put("WAVE".toByteArray())
        put("fmt ".toByteArray()).putInt(16).putShort(format.toShort()).putShort(channels.toShort())
        putInt(22_050).putInt(22_050 * channels * bits / 8).putShort((channels * bits / 8).toShort()).putShort(bits.toShort())
        put(extraChunk)
        put("data".toByteArray()).putInt(dataSize).put(data)
    }.array()

    private fun shorts(vararg values: Int): ByteArray = ByteBuffer.allocate(values.size * 2)
        .order(ByteOrder.LITTLE_ENDIAN).apply { values.forEach { putShort(it.toShort()) } }.array()

    @Test
    fun reads16BitMono() {
        val pcm = WavDecoder.decode(wav(shorts(0, 16384, -32768)))!!
        assertEquals(22_050, pcm.sampleRate)
        assertArrayEquals(floatArrayOf(0f, 0.5f, -1f), pcm.samples, 1e-6f)
    }

    @Test
    fun mixesStereoDownToMono() {
        val pcm = WavDecoder.decode(wav(shorts(16384, 0, -16384, -16384), channels = 2))!!
        assertArrayEquals(floatArrayOf(0.25f, -0.5f), pcm.samples, 1e-6f)
    }

    @Test
    fun reads8BitAnd24BitAndFloat() {
        assertArrayEquals(
            floatArrayOf(0f, -1f, 0.5f),
            WavDecoder.decode(wav(byteArrayOf(128.toByte(), 0, 192.toByte()), bits = 8))!!.samples, 1e-6f
        )
        assertArrayEquals(
            floatArrayOf(0.5f, -1f),
            WavDecoder.decode(wav(byteArrayOf(0, 0, 0x40, 0, 0, 0x80.toByte()), bits = 24))!!.samples, 1e-6f
        )
        val float = ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putFloat(0.25f).array()
        assertArrayEquals(floatArrayOf(0.25f), WavDecoder.decode(wav(float, format = 3, bits = 32))!!.samples, 1e-6f)
    }

    /** Some voices write the header before they know the length. */
    @Test
    fun missingLengthMeansUntilTheEnd() {
        for (size in listOf(0, -1, 9_999)) {
            assertEquals("size $size", 3, WavDecoder.decode(wav(shorts(1, 2, 3), dataSize = size))!!.samples.size)
        }
    }

    @Test
    fun skipsOtherChunks() {
        // Three bytes and one of padding: chunks start at even positions
        val list = "LIST".toByteArray() + byteArrayOf(3, 0, 0, 0) + byteArrayOf(1, 2, 3, 0)
        assertEquals(2, WavDecoder.decode(wav(shorts(1, 2), extraChunk = list))!!.samples.size)
    }

    @Test
    fun refusesWhatItCannotRead() {
        assertNull(WavDecoder.decode(ByteArray(0)))
        assertNull(WavDecoder.decode("not a sound file at all".toByteArray()))
        assertNull(WavDecoder.decode(wav(ByteArray(0))))
        assertNull("compressed", WavDecoder.decode(wav(shorts(1, 2), format = 85)))
    }
}
