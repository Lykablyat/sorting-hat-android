package com.sortinghat.app.audio

/**
 * Represents the current stage of the chained audio playback.
 */
enum class PlaybackStage(val turkishLabel: String) {
    IDLE("Hazır"),
    SUSPENSE("Gerilim Sesi Çalınıyor..."),
    VOICE_LINE("Replik Seslendiriliyor..."),
    FANFARE("Kutlama Fanfarı Çalınıyor!")
}
