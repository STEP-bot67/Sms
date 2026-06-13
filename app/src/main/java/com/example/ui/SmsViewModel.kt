package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SmsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SmsRepository(application)

    // UI exposed states
    private val _sectionsState = MutableStateFlow<List<SmsSection>>(SmsDataProvider.sections)
    val sectionsState: StateFlow<List<SmsSection>> = _sectionsState.asStateFlow()

    private val _selectedSectionId = MutableStateFlow<Int?>(null)
    val selectedSectionId: StateFlow<Int?> = _selectedSectionId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _reportsState = MutableStateFlow<List<SafetyReport>>(repository.getReports())
    val reportsState: StateFlow<List<SafetyReport>> = _reportsState.asStateFlow()

    private val _auditStates = MutableStateFlow<Map<String, Boolean?>>(repository.getAuditStates())
    val auditStates: StateFlow<Map<String, Boolean?>> = _auditStates.asStateFlow()

    private val _quizHighScore = MutableStateFlow(repository.getQuizScore())
    val quizHighScore: StateFlow<Int> = _quizHighScore.asStateFlow()

    private val _quizTakenCount = MutableStateFlow(repository.getQuizTakenCount())
    val quizTakenCount: StateFlow<Int> = _quizTakenCount.asStateFlow()

    private val _kpiState = MutableStateFlow<Map<String, Int>>(repository.getKpis())
    val kpiState: StateFlow<Map<String, Int>> = _kpiState.asStateFlow()

    // Section 1: Administration and Control States
    private val _revisionRequests = MutableStateFlow<List<ManualRevisionRequest>>(listOf(
        ManualRevisionRequest(
            id = "REV-REQ-001",
            proposer = "Helen Croft (Dir. Engineering)",
            affectedSection = "Section 5 - Audit Schedule",
            description = "Adjust monthly check of calibration certifications to every 45 days during off-peak scheduling seasons.",
            reason = "Aligns resource workloads without degrading ground equipment safety matrices.",
            dateString = "2026-06-08",
            isApproved = true
        ),
        ManualRevisionRequest(
            id = "REV-REQ-002",
            proposer = "Roger Sterling (Dir. Safety)",
            affectedSection = "Section 8 - ERP Assembly",
            description = "Redesignate Assembly Site Beta to Hangar C parking bay due to upcoming runway paving works.",
            reason = "Ensures safe egress path away from active heavy machinery.",
            dateString = "2026-06-11",
            isApproved = null // Pending
        )
    ))
    val revisionRequests: StateFlow<List<ManualRevisionRequest>> = _revisionRequests.asStateFlow()

    private val _copyholderStatuses = MutableStateFlow<List<CopyholderStatus>>(listOf(
        CopyholderStatus("Captain Arthur Vance", "Accountable Manager", true, "2026-06-05 08:30 UTC"),
        CopyholderStatus("Roger Sterling", "Director of Safety", true, "2026-06-06 14:15 UTC"),
        CopyholderStatus("Helen Croft", "Director of Engineering", false, ""),
        CopyholderStatus("Harold Holt", "Regulatory Compliance Lead", false, "")
    ))
    val copyholderStatuses: StateFlow<List<CopyholderStatus>> = _copyholderStatuses.asStateFlow()

    // Interactive quiz active state
    private val _currentQuizIndex = MutableStateFlow(0)
    val currentQuizIndex: StateFlow<Int> = _currentQuizIndex.asStateFlow()

    private val _quizAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap()) // QuestionId -> SelectedOptionIndex
    val quizAnswers: StateFlow<Map<Int, Int>> = _quizAnswers.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    private val _lastQuizScore = MutableStateFlow(0)
    val lastQuizScore: StateFlow<Int> = _lastQuizScore.asStateFlow()

    // Navigation and searches
    fun selectSection(id: Int?) {
        _selectedSectionId.value = id
        // Reset sub-interactives if switching
        if (id == 6) {
            resetQuizState()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _sectionsState.value = SmsDataProvider.sections
        } else {
            _sectionsState.value = SmsDataProvider.sections.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.subtitle.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.number.contains(query)
            }
        }
    }

    // Reports Actions
    fun submitReport(category: String, title: String, description: String, severity: String, immediateAction: String, reporter: String) {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStr = formatter.format(Date())
        val serial = (100 + _reportsState.value.size).toString().takeLast(3)
        val reportId = "ATS-${formatter.format(Date()).substring(0, 4)}-$serial"

        val report = SafetyReport(
            id = reportId,
            category = category,
            title = title,
            description = description,
            severity = severity,
            immediateAction = immediateAction,
            reporterName = reporter.ifBlank { "Voluntary Report (Confidential)" },
            dateString = dateStr,
            isResolved = false
        )

        repository.addReport(report)
        _reportsState.value = repository.getReports()
    }

    fun toggleReport(id: String) {
        repository.toggleReportResolved(id)
        _reportsState.value = repository.getReports()
    }

    // Audit Actions
    fun setAuditStatus(itemId: String, compliant: Boolean?) {
        repository.setAuditItemStatus(itemId, compliant)
        _auditStates.value = repository.getAuditStates()
    }

    fun resetAudits() {
        repository.resetAudits()
        _auditStates.value = repository.getAuditStates()
    }

    // Quiz Actions
    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val updated = _quizAnswers.value.toMutableMap()
        updated[questionIndex] = optionIndex
        _quizAnswers.value = updated
    }

    fun advanceQuiz() {
        if (_currentQuizIndex.value < SmsDataProvider.safetyQuiz.size - 1) {
            _currentQuizIndex.value += 1
        } else {
            // End quiz, tally score
            tallyQuizScore()
        }
    }

    fun previousQuiz() {
        if (_currentQuizIndex.value > 0) {
            _currentQuizIndex.value -= 1
        }
    }

    private fun tallyQuizScore() {
        var correctCount = 0
        SmsDataProvider.safetyQuiz.forEachIndexed { i, q ->
            if (_quizAnswers.value[i] == q.correctAnswerIndex) {
                correctCount++
            }
        }
        _lastQuizScore.value = correctCount
        _quizFinished.value = true
        
        // Save to highscore if higher
        val currentHighscore = repository.getQuizScore()
        if (correctCount > currentHighscore) {
            repository.saveQuizScore(correctCount)
            _quizHighScore.value = correctCount
        } else {
            repository.saveQuizScore(currentHighscore)
        }
        _quizTakenCount.value = repository.getQuizTakenCount()
    }

    fun resetQuizState() {
        _currentQuizIndex.value = 0
        _quizAnswers.value = emptyMap()
        _quizFinished.value = false
        _lastQuizScore.value = 0
    }

    // KPI Slider updates
    fun updateKpi(key: String, value: Int) {
        repository.updateKpiValue(key, value)
        _kpiState.value = repository.getKpis()
    }

    // Section 1: Administration Actions
    fun submitRevisionRequest(proposer: String, affectedSection: String, description: String, reason: String) {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStr = formatter.format(Date())
        val serial = (100 + _revisionRequests.value.size).toString().takeLast(3)
        val id = "REV-REQ-$serial"
        
        val newRequest = ManualRevisionRequest(
            id = id,
            proposer = proposer.ifBlank { "Anonymous Safety Proposer" },
            affectedSection = affectedSection.ifBlank { "General Manual Clause" },
            description = description,
            reason = reason,
            dateString = dateStr,
            isApproved = null
        )
        
        _revisionRequests.update { listOf(newRequest) + it }
    }

    fun setRevisionApprovalStatus(id: String, approved: Boolean) {
        _revisionRequests.update { list ->
            list.map { req ->
                if (req.id == id) {
                    req.copy(isApproved = approved)
                } else {
                    req
                }
            }
        }
    }

    fun toggleCopyholderAcknowledgement(name: String) {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val timeStr = "${formatter.format(Date())} UTC"
        _copyholderStatuses.update { list ->
            list.map { status ->
                if (status.name == name) {
                    val newAck = !status.acknowledged
                    status.copy(
                        acknowledged = newAck,
                        timestamp = if (newAck) timeStr else ""
                    )
                } else {
                    status
                }
            }
        }
    }
}
