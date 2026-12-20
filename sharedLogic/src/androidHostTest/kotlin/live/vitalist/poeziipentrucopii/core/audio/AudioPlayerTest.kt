package live.vitalist.poeziipentrucopii.core.audio

import kotlinx.coroutines.runBlocking
import live.vitalist.poeziipentrucopii.core.audio.domain.AudioDecoder
import live.vitalist.poeziipentrucopii.core.audio.domain.AudioOutput
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmAudio
import live.vitalist.poeziipentrucopii.core.audio.domain.PcmCache
import kotlin.test.Test
import kotlin.test.assertEquals

class AudioPlayerTest {
    @Test
    fun reusesOriginalAcrossPlaysAndRedownloadsOnlyForNewHash() = runBlocking {
        val entries = mutableMapOf<String, PcmAudio>()
        val cache = object : PcmCache {
            override suspend fun read(sha256: String) = entries[sha256]
            override suspend fun write(sha256: String, audio: PcmAudio) {
                entries[sha256] = audio
            }
        }
        val clips = mutableListOf<PcmAudio>()
        val output = object : AudioOutput {
            override suspend fun play(audio: PcmAudio) { clips += audio }
            override fun stop() = Unit
        }
        val decoder = AudioDecoder { bytes ->
            PcmAudio(FloatArray(100) { bytes.first().toFloat() }, 1000, 1)
        }
        val player = AudioPlayer(decoder, output, cache)
        player.prepare("first") { byteArrayOf(1) }
        player.playSegment(0, 60)
        player.release()
        player.prepare("first") { error("Unexpected download") }
        player.playSegment(0, 75, 0, 0)
        player.prepare("second") { byteArrayOf(0) }
        player.playSegment()
        assertEquals(listOf(60, 75, 100), clips.map { it.frames })
        assertEquals(listOf(0f, 1f, 0f), clips.map { it.samples.last() })
        assertEquals(2, entries.size)
    }
}
