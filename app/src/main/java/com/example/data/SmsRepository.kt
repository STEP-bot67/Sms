package com.example.data

import android.content.Context
import android.util.Log

class SmsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ats_safety_sms_prefs", Context.MODE_PRIVATE)

    // In-memory lists initialized from local preferences or fallback mock items
    private val _reports = mutableListOf<SafetyReport>()
    private val _auditStates = mutableMapOf<String, Boolean?>()
    private var _quizScore = 0
    private var _quizTakenCount = 0
    private var _kpiGroundIncidents = 0
    private var _kpiQAScore = 96
    private var _kpiTrainingPct = 90
    private var _kpiResolutionDays = 5

    // Getters
    fun getReports(): List<SafetyReport> = _reports.toList()
    fun getAuditStates(): Map<String, Boolean?> = _auditStates.toMap()
    fun getQuizScore(): Int = _quizScore
    fun getQuizTakenCount(): Int = _quizTakenCount
    fun getKpis(): Map<String, Int> = mapOf(
        "ground_incidents" to _kpiGroundIncidents,
        "qa_score" to _kpiQAScore,
        "training_pct" to _kpiTrainingPct,
        "resolution_days" to _kpiResolutionDays
    )

    init {
        loadData()
    }

    // Load data from preferences
    private fun loadData() {
        try {
            _quizScore = prefs.getInt("quiz_score", 0)
            _quizTakenCount = prefs.getInt("quiz_taken_count", 0)
            _kpiGroundIncidents = prefs.getInt("kpi_ground_incidents", 0)
            _kpiQAScore = prefs.getInt("kpi_qa_score", 96)
            _kpiTrainingPct = prefs.getInt("kpi_training_pct", 90)
            _kpiResolutionDays = prefs.getInt("kpi_resolution_days", 5)

            // Load audit status
            SmsDataProvider.auditChecklistTemplates.forEach { item ->
                val key = "audit_item_${item.id}"
                if (prefs.contains(key)) {
                    _auditStates[item.id] = prefs.getBoolean(key, true)
                } else {
                    _auditStates[item.id] = null
                }
            }

            // Load reports
            val savedReportCount = prefs.getInt("report_count", -1)
            _reports.clear()
            if (savedReportCount == -1) {
                // Pre-populate with typical reports for historical authenticity!
                _reports.add(
                    SafetyReport(
                        id = "ATS-2026-001",
                        category = "Hangar Safety",
                        title = "Minor Hydraulic Fluid Spill near Bay 3",
                        description = "During aircraft towing, a minor leakage from towing tug was identified on hangar flight floor. Spill-kit was immediately deployed.",
                        severity = "Medium",
                        immediateAction = "Secured towing tug, cleaned fluid with granular oil-absorbent pads.",
                        reporterName = "Marcus Aurelius (Lead Tech)",
                        dateString = "2026-06-10",
                        isResolved = true
                    )
                )
                _reports.add(
                    SafetyReport(
                        id = "ATS-2026-002",
                        category = "Tool Control",
                        title = "Torque Wrench Calibration Warning",
                        description = "Cal-due label on torque wrench TW-089 was torn. Verified system log; calibration remains valid for 14 days, but physical label needs replacement.",
                        severity = "Low",
                        immediateAction = "Lodge cal-relabelling action sheet in Tool Crib.",
                        reporterName = "Samantha Fox (Avionics Lead)",
                        dateString = "2026-06-12",
                        isResolved = false
                    )
                )
            } else {
                for (i in 0 until savedReportCount) {
                    val id = prefs.getString("rep_${i}_id", "") ?: ""
                    val cat = prefs.getString("rep_${i}_cat", "") ?: ""
                    val tit = prefs.getString("rep_${i}_tit", "") ?: ""
                    val desc = prefs.getString("rep_${i}_desc", "") ?: ""
                    val sev = prefs.getString("rep_${i}_sev", "") ?: ""
                    val immAct = prefs.getString("rep_${i}_immAct", "") ?: ""
                    val repName = prefs.getString("rep_${i}_repName", "") ?: ""
                    val dateStr = prefs.getString("rep_${i}_dateStr", "") ?: ""
                    val isRes = prefs.getBoolean("rep_${i}_isRes", false)
                    if (id.isNotEmpty()) {
                        _reports.add(
                            SafetyReport(id, cat, tit, desc, sev, immAct, repName, dateStr, isRes)
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error loading SMS manual data", e)
        }
    }

    // Save Reports
    fun saveReports() {
        val editor = prefs.edit()
        editor.putInt("report_count", _reports.size)
        _reports.forEachIndexed { i, report ->
            editor.putString("rep_${i}_id", report.id)
            editor.putString("rep_${i}_cat", report.category)
            editor.putString("rep_${i}_tit", report.title)
            editor.putString("rep_${i}_desc", report.description)
            editor.putString("rep_${i}_sev", report.severity)
            editor.putString("rep_${i}_immAct", report.immediateAction)
            editor.putString("rep_${i}_repName", report.reporterName)
            editor.putString("rep_${i}_dateStr", report.dateString)
            editor.putBoolean("rep_${i}_isRes", report.isResolved)
        }
        editor.apply()
    }

    // Submit a safety report
    fun addReport(report: SafetyReport) {
        _reports.add(0, report)
        saveReports()
    }

    // Toggle report status
    fun toggleReportResolved(id: String) {
        val index = _reports.indexOfFirst { it.id == id }
        if (index != -1) {
            val curr = _reports[index]
            _reports[index] = curr.copy(isResolved = !curr.isResolved)
            saveReports()
        }
    }

    // Update individual audit check status
    fun setAuditItemStatus(id: String, compliant: Boolean?) {
        _auditStates[id] = compliant
        prefs.edit().apply {
            if (compliant == null) {
                remove("audit_item_$id")
            } else {
                putBoolean("audit_item_$id", compliant)
            }
            apply()
        }
    }

    // Clear Audits
    fun resetAudits() {
        SmsDataProvider.auditChecklistTemplates.forEach { item ->
            _auditStates[item.id] = null
            prefs.edit().remove("audit_item_${item.id}").apply()
        }
    }

    // Update Quiz performance
    fun saveQuizScore(score: Int) {
        _quizScore = score
        _quizTakenCount += 1
        prefs.edit()
            .putInt("quiz_score", _quizScore)
            .putInt("quiz_taken_count", _quizTakenCount)
            .apply()
    }

    // Update KPIs
    fun updateKpiValue(key: String, value: Int) {
        val editor = prefs.edit()
        when (key) {
            "ground_incidents" -> {
                _kpiGroundIncidents = value
                editor.putInt("kpi_ground_incidents", value)
            }
            "qa_score" -> {
                _kpiQAScore = value
                editor.putInt("kpi_qa_score", value)
            }
            "training_pct" -> {
                _kpiTrainingPct = value
                editor.putInt("kpi_training_pct", value)
            }
            "resolution_days" -> {
                _kpiResolutionDays = value
                editor.putInt("kpi_resolution_days", value)
            }
        }
        editor.apply()
    }
}
