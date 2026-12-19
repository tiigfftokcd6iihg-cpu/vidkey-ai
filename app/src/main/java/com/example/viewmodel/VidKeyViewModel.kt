package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ai.PlaceholderVideoAnalysisRepository
import com.example.data.ai.VideoAnalysisRepository
import com.example.data.local.AppDatabase
import com.example.data.local.HistoryRepository
import com.example.model.AnalysisUiState
import com.example.model.AppDestination
import com.example.model.ResultTab
import com.example.model.VideoAnalysis
import com.example.util.VideoUrlParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VidKeyViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val aiRepository: VideoAnalysisRepository = PlaceholderVideoAnalysisRepository()
    private val historyRepository: HistoryRepository = HistoryRepository(
        AppDatabase.getInstance(application).analysisDao()
    )

    val isSampleMode: Boolean = aiRepository.isSampleMode

    private val _urlInput = MutableStateFlow("")
    val urlInput: StateFlow<String> = _urlInput.asStateFlow()

    private val _uiState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val uiState: StateFlow<AnalysisUiState> = _uiState.asStateFlow()

    private val _activeDestination = MutableStateFlow(AppDestination.HOME)
    val activeDestination: StateFlow<AppDestination> = _activeDestination.asStateFlow()

    private val _selectedAnalysis = MutableStateFlow<VideoAnalysis?>(null)
    val selectedAnalysis: StateFlow<VideoAnalysis?> = _selectedAnalysis.asStateFlow()

    private val _resultTab = MutableStateFlow(ResultTab.PASSWORDS)
    val resultTab: StateFlow<ResultTab> = _resultTab.asStateFlow()

    private val _transcriptQuery = MutableStateFlow("")
    val transcriptQuery: StateFlow<String> = _transcriptQuery.asStateFlow()

    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    val historyItems: StateFlow<List<VideoAnalysis>> = historyRepository.allAnalyses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private var activeScanJob: Job? = null

    fun onUrlInputChanged(value: String) {
        _urlInput.value = value
        if (_uiState.value is AnalysisUiState.Error) {
            _uiState.value = AnalysisUiState.Idle
        }
    }

    fun clearUrlInput() {
        _urlInput.value = ""
        if (_uiState.value is AnalysisUiState.Error) {
            _uiState.value = AnalysisUiState.Idle
        }
    }

    fun selectDestination(destination: AppDestination) {
        _activeDestination.value = destination
        _selectedAnalysis.value = null
    }

    fun selectResultTab(tab: ResultTab) {
        _resultTab.value = tab
    }

    fun onTranscriptQueryChanged(query: String) {
        _transcriptQuery.value = query
    }

    fun onHistoryQueryChanged(query: String) {
        _historyQuery.value = query
    }

    fun openAnalysis(analysis: VideoAnalysis) {
        _selectedAnalysis.value = analysis
        _resultTab.value = ResultTab.PASSWORDS
        _transcriptQuery.value = ""
    }

    fun closeAnalysis() {
        _selectedAnalysis.value = null
        _transcriptQuery.value = ""
        if (_uiState.value is AnalysisUiState.Success) {
            _uiState.value = AnalysisUiState.Idle
        }
    }

    fun handleIncomingSharedText(sharedText: String?) {
        val extracted = VideoUrlParser.extractUrlFromText(sharedText)
        if (extracted.isNotBlank() && VideoUrlParser.isValidVideoUrl(extracted)) {
            _urlInput.value = extracted
            _activeDestination.value = AppDestination.HOME
            _selectedAnalysis.value = null
            analyzeUrl(extracted)
        }
    }

    fun analyzeCurrentUrl() {
        analyzeUrl(_urlInput.value)
    }

    fun analyzeUrl(rawInput: String) {
        val cleaned = VideoUrlParser.extractUrlFromText(rawInput)
        val context = getApplication<Application>()

        if (cleaned.isBlank()) {
            _uiState.value = AnalysisUiState.Error(context.getString(R.string.error_empty_url))
            return
        }
        if (!VideoUrlParser.isValidVideoUrl(cleaned)) {
            _uiState.value = AnalysisUiState.Error(context.getString(R.string.error_invalid_url))
            return
        }

        _urlInput.value = cleaned
        activeScanJob?.cancel()

        val videoId = VideoUrlParser.extractYouTubeVideoId(cleaned)
        val thumbnailUrl = VideoUrlParser.thumbnailUrlFor(videoId)

        activeScanJob = viewModelScope.launch {
            _uiState.value = AnalysisUiState.Scanning(
                progress = 0.08f,
                stageLabel = "লিংক বিশ্লেষণ শুরু হচ্ছে…",
                videoUrl = cleaned,
                thumbnailUrl = thumbnailUrl
            )
            try {
                val result = aiRepository.analyzeVideo(cleaned) { progress, stage ->
                    _uiState.value = AnalysisUiState.Scanning(
                        progress = progress,
                        stageLabel = stage,
                        videoUrl = cleaned,
                        thumbnailUrl = thumbnailUrl
                    )
                }
                val savedId = historyRepository.saveAnalysis(result)
                val persisted = result.copy(id = savedId)
                _uiState.value = AnalysisUiState.Success(persisted)
                _selectedAnalysis.value = persisted
                _resultTab.value = ResultTab.PASSWORDS
                _transcriptQuery.value = ""
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = AnalysisUiState.Error(
                    e.localizedMessage ?: context.getString(R.string.error_invalid_url)
                )
            }
        }
    }

    fun deleteAnalysis(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteById(id)
            if (_selectedAnalysis.value?.id == id) {
                _selectedAnalysis.value = null
            }
        }
    }

    fun buildShareSummary(analysis: VideoAnalysis): String {
        val sb = StringBuilder()
        if (analysis.isSampleMode) {
            sb.appendLine("[নমুনা ফলাফল - লাইভ AI বিশ্লেষণের জন্য Firebase AI Logic প্রয়োজন]")
            sb.appendLine()
        }
        sb.appendLine(analysis.title)
        sb.appendLine(analysis.videoUrl)
        sb.appendLine()
        if (analysis.screenPasswords.isNotEmpty()) {
            sb.appendLine("স্ক্রিনে দেখানো পাসওয়ার্ড:")
            analysis.screenPasswords.forEach {
                sb.appendLine("• ${it.value} (${it.timestamp}) - ${it.label}")
            }
            sb.appendLine()
        }
        if (analysis.spokenPasswords.isNotEmpty()) {
            sb.appendLine("মুখে বলা পাসওয়ার্ড:")
            analysis.spokenPasswords.forEach {
                sb.appendLine("• ${it.value} (${it.timestamp}) - ${it.label}")
            }
            sb.appendLine()
        }
        sb.appendLine("সারাংশ:")
        sb.appendLine(analysis.summaryTldr)
        return sb.toString().trim()
    }
}
