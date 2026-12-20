package live.vitalist.poeziipentrucopii.core.audio.data

import android.media.MediaCodec
import android.media.MediaDataSource
import android.media.MediaExtractor
import android.media.MediaFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import live.vitalist.poeziipentrucopii.core.audio.domain.AudioDecoder
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmAudio

class AndroidAudioDecoder : AudioDecoder {
    override suspend fun decode(encoded: ByteArray): PcmAudio = withContext(Dispatchers.IO) {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(MemorySource(encoded))
            val track = (0 until extractor.trackCount).first {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            }
            extractor.selectTrack(track)
            val format = extractor.getTrackFormat(track)
            val codec = MediaCodec.createDecoderByType(requireNotNull(format.getString(MediaFormat.KEY_MIME)))
            try {
                codec.configure(format, null, null, 0)
                codec.start()
                codec.decodeAudio(extractor)
            } finally {
                codec.release()
            }
        } finally {
            extractor.release()
        }
    }

    private suspend fun MediaCodec.decodeAudio(extractor: MediaExtractor): PcmAudio {
        val info = MediaCodec.BufferInfo()
        val pcm = DecodedSamples()
        var inputDone = false
        while (true) {
            currentCoroutineContext().ensureActive()
            if (!inputDone) inputDone = feed(extractor)
            val index = dequeueOutputBuffer(info, 10_000L)
            if (index < 0) continue
            try {
                if (info.size > 0) pcm.append(requireNotNull(getOutputBuffer(index)), getOutputFormat(index))
            } finally {
                releaseOutputBuffer(index, false)
            }
            if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) return pcm.build()
        }
    }

    private fun MediaCodec.feed(extractor: MediaExtractor): Boolean {
        val index = dequeueInputBuffer(0)
        if (index < 0) return false
        val size = extractor.readSampleData(requireNotNull(getInputBuffer(index)), 0)
        if (size < 0) {
            queueInputBuffer(index, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
            return true
        }
        queueInputBuffer(index, 0, size, extractor.sampleTime, 0)
        extractor.advance()
        return false
    }
}

private class MemorySource(private val bytes: ByteArray) : MediaDataSource() {
    override fun getSize() = bytes.size.toLong()
    override fun close() = Unit

    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
        if (size == 0) return 0
        if (position < 0 || position >= bytes.size) return -1
        val start = position.toInt()
        val count = minOf(size, bytes.size - start)
        bytes.copyInto(buffer, offset, start, start + count)
        return count
    }
}
