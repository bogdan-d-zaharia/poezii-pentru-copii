package live.vitalist.poeziipentrucopii.features.poems.presentation

import live.vitalist.poeziipentrucopii.core.audio.AudioPlayer
import live.vitalist.poeziipentrucopii.core.audio.data.AndroidAudioDecoder
import live.vitalist.poeziipentrucopii.core.audio.data.AndroidAudioOutput
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository
import live.vitalist.poeziipentrucopii.features.poems.domain.AudioInterval
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemAudio

internal class VersePlayback(
    private val audio: PoemAudio,
    private val repository: PoemRepository,
) {
    private val player = AudioPlayer(
        decoder = AndroidAudioDecoder(),
        output = AndroidAudioOutput(),
    )
    private var prepared = false

    suspend fun play(interval: AudioInterval?) {
        if (!prepared) {
            player.prepare { repository.downloadAudio(audio) }
            prepared = true
        }
        player.playSegment(interval?.startMs ?: 0, interval?.endMs)
    }

    fun release() {
        prepared = false
        player.release()
    }
}
