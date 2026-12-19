package com.example.model

import androidx.compose.runtime.Immutable

enum class PasswordSource {
    SCREEN,
    SPOKEN
}

@Immutable
data class ExtractedPassword(
    val value: String,
    val source: PasswordSource,
    val timestamp: String,
    val context: String,
    val label: String = ""
)

@Immutable
data class TranscriptSegment(
    val timestamp: String,
    val text: String,
    val containsPassword: Boolean = false
)

@Immutable
data class VideoChapter(
    val timestamp: String,
    val title: String
)

@Immutable
data class VideoAnalysis(
    val id: Long = 0L,
    val videoUrl: String,
    val videoId: String?,
    val title: String,
    val channelName: String,
    val duration: String,
    val thumbnailUrl: String?,
    val screenPasswords: List<ExtractedPassword>,
    val spokenPasswords: List<ExtractedPassword>,
    val summaryTldr: String,
    val keyPoints: List<String>,
    val chapters: List<VideoChapter>,
    val transcript: List<TranscriptSegment>,
    val isSampleMode: Boolean = true,
    val analyzedAtMillis: Long = System.currentTimeMillis()
) {
    val totalPasswordCount: Int
        get() = screenPasswords.size + spokenPasswords.size

    val allPasswords: List<ExtractedPassword>
        get() = screenPasswords + spokenPasswords
}

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data class Scanning(
        val progress: Float,
        val stageLabel: String,
        val videoUrl: String,
        val thumbnailUrl: String?
    ) : AnalysisUiState
    data class Success(val analysis: VideoAnalysis) : AnalysisUiState
    data class Error(val message: String) : AnalysisUiState
}

enum class AppDestination {
    HOME,
    HISTORY
}

enum class ResultTab {
    PASSWORDS,
    SUMMARY,
    TRANSCRIPT
}
