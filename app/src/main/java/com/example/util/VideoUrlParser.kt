package com.example.util

import java.net.URI

object VideoUrlParser {

    private val URL_REGEX = Regex("""https?://[^\s"'<>]+""", RegexOption.IGNORE_CASE)

    private val YOUTUBE_PATTERNS = listOf(
        Regex("""(?:youtube\.com/watch\?.*?v=|youtube\.com/watch\?v=)([A-Za-z0-9_-]{11})"""),
        Regex("""youtu\.be/([A-Za-z0-9_-]{11})"""),
        Regex("""youtube\.com/shorts/([A-Za-z0-9_-]{11})"""),
        Regex("""youtube\.com/embed/([A-Za-z0-9_-]{11})"""),
        Regex("""youtube\.com/live/([A-Za-z0-9_-]{11})"""),
        Regex("""m\.youtube\.com/watch\?.*?v=([A-Za-z0-9_-]{11})""")
    )

    /**
     * Extracts the first valid HTTP/HTTPS URL from raw pasted or shared text
     * (e.g., YouTube share messages often include a video title before the URL).
     */
    fun extractUrlFromText(rawText: String?): String {
        if (rawText.isNullOrBlank()) return ""
        val trimmed = rawText.trim()
        val match = URL_REGEX.find(trimmed)
        return match?.value?.trimEnd('.', ',', ';', ')') ?: trimmed
    }

    fun isValidVideoUrl(rawUrl: String): Boolean {
        val candidate = extractUrlFromText(rawUrl)
        if (candidate.isBlank()) return false
        return try {
            val uri = URI(candidate)
            val scheme = uri.scheme?.lowercase()
            val host = uri.host?.lowercase()
            (scheme == "http" || scheme == "https") && !host.isNullOrBlank() && host.contains(".")
        } catch (_: Exception) {
            false
        }
    }

    fun extractYouTubeVideoId(rawUrl: String): String? {
        val clean = extractUrlFromText(rawUrl)
        for (pattern in YOUTUBE_PATTERNS) {
            val match = pattern.find(clean)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1]
            }
        }
        return null
    }

    fun isYouTubeUrl(rawUrl: String): Boolean {
        val clean = extractUrlFromText(rawUrl).lowercase()
        return clean.contains("youtube.com") || clean.contains("youtu.be")
    }

    fun thumbnailUrlFor(videoId: String?): String? {
        if (videoId.isNullOrBlank()) return null
        return "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
    }

    fun canonicalUrl(rawUrl: String): String {
        val clean = extractUrlFromText(rawUrl)
        val videoId = extractYouTubeVideoId(clean)
        return if (videoId != null) {
            "https://youtu.be/$videoId"
        } else {
            clean
        }
    }

    fun displayHost(rawUrl: String): String {
        return try {
            val host = URI(extractUrlFromText(rawUrl)).host.orEmpty()
            host.removePrefix("www.").removePrefix("m.")
        } catch (_: Exception) {
            "Video"
        }
    }
}
