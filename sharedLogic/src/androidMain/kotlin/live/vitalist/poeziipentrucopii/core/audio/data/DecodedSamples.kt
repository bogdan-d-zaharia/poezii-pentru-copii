package live.vitalist.poeziipentrucopii.core.audio.data

import android.media.AudioFormat
import android.media.MediaFormat
import java.nio.ByteBuffer
import java.nio.ByteOrder
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmAudio

internal class DecodedSamples {
    private val chunks = mutableListOf<FloatArray>()
    private var rate = 0
    private var channels = 0

    fun append(buffer: ByteBuffer, format: MediaFormat) {
        val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
        val channelCount = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
        require(chunks.isEmpty() || (rate == sampleRate && channels == channelCount))
        rate = sampleRate
        channels = channelCount
        val encoding = if (format.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
            format.getInteger(MediaFormat.KEY_PCM_ENCODING)
        } else AudioFormat.ENCODING_PCM_16BIT

        buffer.order(ByteOrder.nativeOrder())
        chunks += when (encoding) {
            AudioFormat.ENCODING_PCM_FLOAT -> {
                val floats = buffer.asFloatBuffer()
                FloatArray(floats.remaining()).also { floats.get(it) }
            }
            AudioFormat.ENCODING_PCM_16BIT -> {
                val shorts = buffer.asShortBuffer()
                FloatArray(shorts.remaining()) { shorts.get() / 32768f }
            }
            else -> error("Unsupported PCM encoding $encoding")
        }
    }

    fun build(): PcmAudio {
        val samples = FloatArray(chunks.sumOf { it.size })
        var offset = 0
        for (chunk in chunks) {
            chunk.copyInto(samples, offset)
            offset += chunk.size
        }
        return PcmAudio(samples, rate, channels)
    }
}
