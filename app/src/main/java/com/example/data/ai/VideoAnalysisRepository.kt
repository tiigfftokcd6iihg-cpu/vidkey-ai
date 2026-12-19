package com.example.data.ai

import com.example.model.ExtractedPassword
import com.example.model.PasswordSource
import com.example.model.TranscriptSegment
import com.example.model.VideoAnalysis
import com.example.model.VideoChapter
import com.example.util.VideoUrlParser
import kotlinx.coroutines.delay

/**
 * Single AI gateway interface for extracting on-screen passwords, spoken passwords,
 * transcripts, and summaries from a video link.
 *
 * When Firebase AI Logic is enabled, provide a Firebase-backed implementation here
 * without changing ViewModel or UI code.
 */
interface VideoAnalysisRepository {
    val isSampleMode: Boolean

    suspend fun analyzeVideo(
        rawUrl: String,
        onProgress: (progress: Float, stageLabel: String) -> Unit
    ): VideoAnalysis
}

/**
 * Placeholder implementation used while Firebase AI Logic setup is declined.
 * Returns clearly labeled sample/demo results so the complete user flow remains testable.
 */
class PlaceholderVideoAnalysisRepository : VideoAnalysisRepository {

    override val isSampleMode: Boolean = true

    override suspend fun analyzeVideo(
        rawUrl: String,
        onProgress: (progress: Float, stageLabel: String) -> Unit
    ): VideoAnalysis {
        val cleanUrl = VideoUrlParser.canonicalUrl(rawUrl)
        val videoId = VideoUrlParser.extractYouTubeVideoId(cleanUrl)
        val thumbnailUrl = VideoUrlParser.thumbnailUrlFor(videoId)

        onProgress(0.22f, "ভিডিও লিংক যাচাই ও ফ্রেম সংগ্রহ হচ্ছে…")
        delay(450L)
        onProgress(0.54f, "স্ক্রিনে দেখানো পাসওয়ার্ড খোঁজা হচ্ছে…")
        delay(550L)
        onProgress(0.80f, "মুখে বলা পাসওয়ার্ড ও অডিও ট্রান্সক্রাইব হচ্ছে…")
        delay(500L)
        onProgress(0.95f, "সারাংশ ও টাইমস্ট্যাম্প তৈরি হচ্ছে…")
        delay(350L)

        // Pick a deterministic sample template based on the URL hash so different links feel responsive.
        val variant = kotlin.math.abs((videoId ?: cleanUrl).hashCode()) % 3

        return when (variant) {
            0 -> sampleAndroidPreset(cleanUrl, videoId, thumbnailUrl)
            1 -> sampleCapCutPack(cleanUrl, videoId, thumbnailUrl)
            else -> samplePhotoshopBundle(cleanUrl, videoId, thumbnailUrl)
        }
    }

    private fun sampleAndroidPreset(
        url: String,
        videoId: String?,
        thumbnailUrl: String?
    ): VideoAnalysis = VideoAnalysis(
        videoUrl = url,
        videoId = videoId,
        title = "[স্যাম্পল] প্রো মোবাইল এডিটিং প্যাক ও পাসওয়ার্ড গাইড",
        channelName = "Demo Channel • Sample Data",
        duration = "04:18",
        thumbnailUrl = thumbnailUrl,
        screenPasswords = listOf(
            ExtractedPassword(
                value = "VK-2026#",
                source = PasswordSource.SCREEN,
                timestamp = "01:12",
                label = "ZIP ফাইল পাসওয়ার্ড",
                context = "ভিডিওর নিচে ডানদিকে সাদা টেক্সট বক্সে দেখানো হয়েছে (স্যাম্পল)"
            ),
            ExtractedPassword(
                value = "9482",
                source = PasswordSource.SCREEN,
                timestamp = "02:39",
                label = "বোনাস প্রিসেট কোড",
                context = "স্ক্রিনে ZArchiver আনজিপ করার সময় কোডটি দেখানো হয়েছে (স্যাম্পল)"
            )
        ),
        spokenPasswords = listOf(
            ExtractedPassword(
                value = "TECHBANGLA",
                source = PasswordSource.SPOKEN,
                timestamp = "03:05",
                label = "দ্বিতীয় অংশের পাসওয়ার্ড",
                context = "\"পুরো ফোল্ডার খুলতে বড় হাতের অক্ষরে TECHBANGLA লিখুন\" (স্যাম্পল)"
            )
        ),
        summaryTldr = "এটি একটি নমুনা (sample) সারাংশ। ভিডিওতে মোবাইল এডিটিং প্রিসেট ডাউনলোড ও আনজিপ করার নিয়ম দেখানো হয়েছে। এতে স্ক্রিনে দেখানো ২টি পাসওয়ার্ড এবং মুখে বলা ১টি পাসওয়ার্ড পাওয়া গেছে।",
        keyPoints = listOf(
            "পাসওয়ার্ডের প্রথম অংশ ০১:১২ মিনিটে স্ক্রিনের নিচে দেখানো হয়েছে: VK-2026#।",
            "বোনাস ফোল্ডারের ৪ সংখ্যার পিন ০২:৩৯ মিনিটে ফ্রেমে ভেসে উঠেছে: 9482।",
            "শেষ অংশে (০৩:০৫) উপস্থাপক মুখে বড় হাতের কোড বলেছেন: TECHBANGLA।",
            "লাইভ YouTube ভিডিও বিশ্লেষণ করতে Firebase AI Logic চালু করা প্রয়োজন।"
        ),
        chapters = listOf(
            VideoChapter("00:00", "ভূমিকা ও ফাইল পরিচিতি"),
            VideoChapter("01:05", "স্ক্রিনে প্রথম পাসওয়ার্ড দেখানো"),
            VideoChapter("02:30", "বোনাস প্যাক আনজিপ প্রক্রিয়া"),
            VideoChapter("03:00", "মুখে বলা মূল পাসওয়ার্ড ও শেষ টিপস")
        ),
        transcript = listOf(
            TranscriptSegment("00:00", "আসসালামু আলাইকুম সবাইকে, আজকের ভিডিওতে আমি আপনাদের সাথে শেয়ার করছি নতুন এডিটিং প্যাক।"),
            TranscriptSegment("00:34", "ডাউনলোড করার পর ফাইলটি আনজিপ করতে পাসওয়ার্ড লাগবে, তাই ভিডিওটি মনোযোগ দিয়ে দেখুন।"),
            TranscriptSegment("01:12", "[স্ক্রিন টেক্সট] এখানে স্ক্রিনের নিচে প্রথম পাসওয়ার্ড দেওয়া আছে: VK-2026#", containsPassword = true),
            TranscriptSegment("01:58", "এরপর ZArchiver অ্যাপটি খুলে Extract Here অপশনে ক্লিক করুন।"),
            TranscriptSegment("02:39", "[স্ক্রিন টেক্সট] বোনাস প্রিসেট আনলক পিন স্ক্রিনে দেখানো হয়েছে: 9482", containsPassword = true),
            TranscriptSegment("03:05", "আর যারা পুরো ফোল্ডারটি খুলবেন, তাদের জন্য মুখে বলে দিচ্ছি — পাসওয়ার্ড হবে TECHBANGLA।", containsPassword = true),
            TranscriptSegment("03:52", "এটি নমুনা ট্রান্সক্রিপ্ট। লাইভ ভিডিও ট্রান্সক্রাইব করতে Firebase AI Logic সংযুক্ত করুন।")
        ),
        isSampleMode = true
    )

    private fun sampleCapCutPack(
        url: String,
        videoId: String?,
        thumbnailUrl: String?
    ): VideoAnalysis = VideoAnalysis(
        videoUrl = url,
        videoId = videoId,
        title = "[স্যাম্পল] ৪কে টেমপ্লেট বান্ডেল ও সাউন্ড ইফেক্ট",
        channelName = "Demo Studio • Sample Data",
        duration = "03:42",
        thumbnailUrl = thumbnailUrl,
        screenPasswords = listOf(
            ExtractedPassword(
                value = "407712",
                source = PasswordSource.SCREEN,
                timestamp = "00:54",
                label = "পার্ট-১ পাসওয়ার্ড",
                context = "সাবটাইটেল ব্যানারে নীল রঙে হাইলাইট করা (স্যাম্পল)"
            )
        ),
        spokenPasswords = listOf(
            ExtractedPassword(
                value = "FX2026",
                source = PasswordSource.SPOKEN,
                timestamp = "01:48",
                label = "পার্ট-২ পাসওয়ার্ড",
                context = "\"দ্বিতীয় ধাপের কোডটা মুখে বলছি, FX এবং সাল ২০২৬\" (স্যাম্পল)"
            ),
            ExtractedPassword(
                value = "STAR88",
                source = PasswordSource.SPOKEN,
                timestamp = "02:56",
                label = "চূড়ান্ত আনলক কোড",
                context = "\"সবশেষে স্টার দিয়ে ৮৮ লিখলেই আনলক হবে\" (স্যাম্পল)"
            )
        ),
        summaryTldr = "এটি একটি নমুনা (sample) ফলাফল। ভিডিওটিতে ৪কে টেমপ্লেট বান্ডেল ও সাউন্ড প্যাক সেটআপের ধাপ দেখানো হয়েছে এবং মোট ৩টি পাসওয়ার্ড শনাক্ত করা হয়েছে।",
        keyPoints = listOf(
            "স্ক্রিনের সাবটাইটেল থেকে পাওয়া প্রথম ৬ সংখ্যার কোড: 407712 (00:54)।",
            "অডিও বিশ্লেষণ থেকে পাওয়া দ্বিতীয় কোড: FX2026 (01:48)।",
            "শেষের চূড়ান্ত কোডটি মুখে বলা হয়েছে: STAR88 (02:56)।",
            "রিয়েল-টাইম AI ফলাফলের জন্য Firebase AI Logic অনুমোদন প্রয়োজন।"
        ),
        chapters = listOf(
            VideoChapter("00:00", "টেমপ্লেট বান্ডেল প্রিভিউ"),
            VideoChapter("00:50", "প্রথম পাসওয়ার্ড (স্ক্রিন)"),
            VideoChapter("01:42", "দ্বিতীয় পাসওয়ার্ড (অডিও)"),
            VideoChapter("02:50", "চূড়ান্ত কোড ও এক্সট্র্যাক্ট")
        ),
        transcript = listOf(
            TranscriptSegment("00:00", "হ্যালো বন্ধুরা, আজকে নিয়ে এলাম ৫০টি নতুন ৪কে ভিডিও টেমপ্লেট এবং সাউন্ড প্যাক।"),
            TranscriptSegment("00:54", "[স্ক্রিন টেক্সট] পার্ট-১ আনজিপ কোড: 407712", containsPassword = true),
            TranscriptSegment("01:22", "সবগুলো ফাইল একই ফোল্ডারে রাখলে ইমপোর্ট করতে সুবিধা হবে।"),
            TranscriptSegment("01:48", "মনোযোগ দিয়ে শুনুন, দ্বিতীয় পাসওয়ার্ডটা হলো FX2026 — কোনো স্পেস দেবেন না।", containsPassword = true),
            TranscriptSegment("02:56", "আর সবার শেষে ফাইনাল আনলক কোড মুখে বলে দিচ্ছি: STAR88।", containsPassword = true),
            TranscriptSegment("03:20", "নমুনা ডেটা সমাপ্ত — আসল ভিডিও স্ক্যান করতে Firebase চালু করুন।")
        ),
        isSampleMode = true
    )

    private fun samplePhotoshopBundle(
        url: String,
        videoId: String?,
        thumbnailUrl: String?
    ): VideoAnalysis = VideoAnalysis(
        videoUrl = url,
        videoId = videoId,
        title = "[স্যাম্পল] থাম্বনেইল ফন্ট ও গ্রাফিক রিসোর্স প্যাক",
        channelName = "Demo Creative • Sample Data",
        duration = "05:11",
        thumbnailUrl = thumbnailUrl,
        screenPasswords = listOf(
            ExtractedPassword(
                value = "FONT-BD",
                source = PasswordSource.SCREEN,
                timestamp = "01:36",
                label = "বাংলা ফন্ট পাসওয়ার্ড",
                context = "ডানদিকের কোণায় ফ্ল্যাশ কার্ডে দেখানো হয়েছে (স্যাম্পল)"
            ),
            ExtractedPassword(
                value = "PSD@99",
                source = PasswordSource.SCREEN,
                timestamp = "03:22",
                label = "PSD ফাইল পাসওয়ার্ড",
                context = "স্ক্রিনে ডাউনলোড পেজের নিচে প্রদর্শিত (স্যাম্পল)"
            )
        ),
        spokenPasswords = listOf(
            ExtractedPassword(
                value = "CREATIVE55",
                source = PasswordSource.SPOKEN,
                timestamp = "04:15",
                label = "ভয়েস আনলক কোড",
                context = "\"পুরো বান্ডেল একবারে খুলতে CREATIVE55 ব্যবহার করুন\" (স্যাম্পল)"
            )
        ),
        summaryTldr = "নমুনা (sample) সারাংশ: এই ভিডিওতে বাংলা ফন্ট ও থাম্বনেইল PSD রিসোর্স প্যাক ইনস্টল করার নির্দেশনা রয়েছে। এতে স্ক্রিনে ২টি ও মুখে বলা ১টি পাসওয়ার্ড শনাক্ত হয়েছে।",
        keyPoints = listOf(
            "ফন্ট প্যাকের পাসওয়ার্ড ০১:৩৬ মিনিটে স্ক্রিনে এসেছে: FONT-BD।",
            "PSD টেমপ্লেট পাসওয়ার্ড ০৩:২২ মিনিটে দেখানো হয়েছে: PSD@99।",
            "ভয়েস নির্দেশনায় ০৪:১৫ মিনিটে বলা হয়েছে: CREATIVE55।",
            "প্রকৃত YouTube ভিডিও থেকে ডেটা আনতে Firebase AI Logic প্রয়োজন।"
        ),
        chapters = listOf(
            VideoChapter("00:00", "রিসোর্স প্যাক পরিচিতি"),
            VideoChapter("01:30", "ফন্ট ফাইল পাসওয়ার্ড"),
            VideoChapter("03:15", "PSD আনজিপ টিউটোরিয়াল"),
            VideoChapter("04:10", "মাস্টার কোড (মুখে বলা)")
        ),
        transcript = listOf(
            TranscriptSegment("00:00", "স্বাগতম! আজ আপনাদের জন্য থাকছে প্রফেশনাল বাংলা ফন্ট ও থাম্বনেইল PSD প্যাক।"),
            TranscriptSegment("01:36", "[স্ক্রিন টেক্সট] বাংলা ফন্ট ZIP পাসওয়ার্ড: FONT-BD", containsPassword = true),
            TranscriptSegment("02:45", "ফন্টগুলো কপি করে সিস্টেম ফন্ট ফোল্ডারে পেস্ট করে দিন।"),
            TranscriptSegment("03:22", "[স্ক্রিন টেক্সট] PSD ফাইল এক্সট্র্যাক্ট কোড: PSD@99", containsPassword = true),
            TranscriptSegment("04:15", "একবারে সব ফাইল আনলক করতে চাইলে মুখে বলা কোডটি দিন: CREATIVE55।", containsPassword = true),
            TranscriptSegment("04:55", "এটি নমুনা ফলাফল। Firebase সংযোগ থাকলে এটি আসল ভিডিও বিশ্লেষণ করবে।")
        ),
        isSampleMode = true
    )

    companion object {
        val SAMPLE_QUICK_LINKS = listOf(
            "https://youtu.be/dQw4w9WgXcQ",
            "https://youtu.be/jNQXAC9IVRw",
            "https://youtu.be/aqz-KE-bpKQ"
        )
    }
}
