package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ExtractedPassword
import com.example.model.PasswordSource
import com.example.model.TranscriptSegment
import com.example.model.VideoAnalysis
import com.example.model.VideoChapter
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "video_analyses")
data class AnalysisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val videoUrl: String,
    val videoId: String?,
    val title: String,
    val channelName: String,
    val duration: String,
    val thumbnailUrl: String?,
    val screenPasswordsJson: String,
    val spokenPasswordsJson: String,
    val summaryTldr: String,
    val keyPointsJson: String,
    val chaptersJson: String,
    val transcriptJson: String,
    val isSampleMode: Boolean,
    val analyzedAtMillis: Long
) {
    fun toDomain(): VideoAnalysis = VideoAnalysis(
        id = id,
        videoUrl = videoUrl,
        videoId = videoId,
        title = title,
        channelName = channelName,
        duration = duration,
        thumbnailUrl = thumbnailUrl,
        screenPasswords = decodePasswords(screenPasswordsJson),
        spokenPasswords = decodePasswords(spokenPasswordsJson),
        summaryTldr = summaryTldr,
        keyPoints = decodeStringList(keyPointsJson),
        chapters = decodeChapters(chaptersJson),
        transcript = decodeTranscript(transcriptJson),
        isSampleMode = isSampleMode,
        analyzedAtMillis = analyzedAtMillis
    )

    companion object {
        fun fromDomain(model: VideoAnalysis): AnalysisEntity = AnalysisEntity(
            id = model.id,
            videoUrl = model.videoUrl,
            videoId = model.videoId,
            title = model.title,
            channelName = model.channelName,
            duration = model.duration,
            thumbnailUrl = model.thumbnailUrl,
            screenPasswordsJson = encodePasswords(model.screenPasswords),
            spokenPasswordsJson = encodePasswords(model.spokenPasswords),
            summaryTldr = model.summaryTldr,
            keyPointsJson = encodeStringList(model.keyPoints),
            chaptersJson = encodeChapters(model.chapters),
            transcriptJson = encodeTranscript(model.transcript),
            isSampleMode = model.isSampleMode,
            analyzedAtMillis = model.analyzedAtMillis
        )

        private fun encodePasswords(list: List<ExtractedPassword>): String {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("value", item.value)
                        put("source", item.source.name)
                        put("timestamp", item.timestamp)
                        put("context", item.context)
                        put("label", item.label)
                    }
                )
            }
            return arr.toString()
        }

        private fun decodePasswords(raw: String): List<ExtractedPassword> {
            return runCatching {
                val arr = JSONArray(raw)
                (0 until arr.length()).map { i ->
                    val obj = arr.getJSONObject(i)
                    ExtractedPassword(
                        value = obj.optString("value"),
                        source = runCatching { PasswordSource.valueOf(obj.optString("source")) }
                            .getOrDefault(PasswordSource.SCREEN),
                        timestamp = obj.optString("timestamp"),
                        context = obj.optString("context"),
                        label = obj.optString("label")
                    )
                }
            }.getOrDefault(emptyList())
        }

        private fun encodeStringList(list: List<String>): String {
            val arr = JSONArray()
            list.forEach { arr.put(it) }
            return arr.toString()
        }

        private fun decodeStringList(raw: String): List<String> {
            return runCatching {
                val arr = JSONArray(raw)
                (0 until arr.length()).map { arr.optString(it) }
            }.getOrDefault(emptyList())
        }

        private fun encodeChapters(list: List<VideoChapter>): String {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("timestamp", item.timestamp)
                        put("title", item.title)
                    }
                )
            }
            return arr.toString()
        }

        private fun decodeChapters(raw: String): List<VideoChapter> {
            return runCatching {
                val arr = JSONArray(raw)
                (0 until arr.length()).map { i ->
                    val obj = arr.getJSONObject(i)
                    VideoChapter(
                        timestamp = obj.optString("timestamp"),
                        title = obj.optString("title")
                    )
                }
            }.getOrDefault(emptyList())
        }

        private fun encodeTranscript(list: List<TranscriptSegment>): String {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("timestamp", item.timestamp)
                        put("text", item.text)
                        put("containsPassword", item.containsPassword)
                    }
                )
            }
            return arr.toString()
        }

        private fun decodeTranscript(raw: String): List<TranscriptSegment> {
            return runCatching {
                val arr = JSONArray(raw)
                (0 until arr.length()).map { i ->
                    val obj = arr.getJSONObject(i)
                    TranscriptSegment(
                        timestamp = obj.optString("timestamp"),
                        text = obj.optString("text"),
                        containsPassword = obj.optBoolean("containsPassword", false)
                    )
                }
            }.getOrDefault(emptyList())
        }
    }
}
