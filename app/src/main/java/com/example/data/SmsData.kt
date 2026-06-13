package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

// Core Data structure for an SMS Manual Section
data class SmsSection(
    val id: Int,
    val title: String,
    val subtitle: String,
    val number: String,
    val icon: ImageVector,
    val description: String,
    val policyStatement: String,
    val lists: List<SmsSubSection> = emptyList(),
    val quickChecklists: List<String> = emptyList()
)

data class SmsSubSection(
    val title: String,
    val content: String
)

data class ManualRevisionRequest(
    val id: String,
    val proposer: String,
    val affectedSection: String,
    val description: String,
    val reason: String,
    val dateString: String,
    val isApproved: Boolean? = null // null = pending, true = approved, false = rejected
)

data class CopyholderStatus(
    val name: String,
    val role: String,
    val acknowledged: Boolean,
    val timestamp: String = ""
)

// Active Safety Report Entity
data class SafetyReport(
    val id: String,
    val category: String, // Hangar, Airside, Workshop, Avionics, Office
    val title: String,
    val description: String,
    val severity: String, // Low, Medium, High, Critical
    val immediateAction: String,
    val reporterName: String,
    val dateString: String,
    val isResolved: Boolean = false
)

// Audit Session state
data class AuditItem(
    val id: String,
    val category: String,
    val checkText: String,
    val isCompliant: Boolean? = null // null means un-evaluated
)

// Standard Safety Quiz Question
data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

// Static Provider for the comprehensive SMS Manual content
object SmsDataProvider {
    
    val safetyQuiz = listOf(
        QuizQuestion(
            id = 1,
            question = "What are the four pillars of a Safety Management System (ICAO standard)?",
            options = listOf(
                "Compliance, Finance, Scheduling, Operations",
                "Policy, Risk Management, Assurance, Promotion",
                "Investigation, Discipline, Record Keeping, Training",
                "Airworthiness, Maintenance, Inspections, Logbooks"
            ),
            correctAnswerIndex = 1,
            explanation = "Under ICAO Doc 9859, the four pillars of SMS are Safety Policy, Safety Risk Management, Safety Assurance, and Safety Promotion."
        ),
        QuizQuestion(
            id = 2,
            question = "In a non-punitive 'Just Culture' reporting system, when can disciplinary action still be taken?",
            options = listOf(
                "Whenever an incident causes damage worth over $10,000",
                "In cases of deliberate negligence, willful misconduct, or substance abuse",
                "Only if the regulatory authority demands it",
                "Never; Just Culture guarantees complete immunity in all cases"
            ),
            correctAnswerIndex = 1,
            explanation = "Just Culture distinguishes between honest human mistakes (which are non-punitive to encourage reporting) and deliberate negligence or willful violations (which remain subject to disciplinary actions)."
        ),
        QuizQuestion(
            id = 3,
            question = "What does a 5A classification in the standard aviation Risk Matrix represent?",
            options = listOf(
                "Low risk; acceptable without mitigation",
                "Medium risk; acceptable with quarterly review",
                "Extremely Improbable / Catastrophic, requiring immediate manager notification",
                "High risk (Frequent / Catastrophic), which is strictly unacceptable"
            ),
            correctAnswerIndex = 3,
            explanation = "A '5A' code means maximum Severity (5 - Catastrophic) and maximum Likelihood (A - Frequent), denoting an unacceptable safety hazard that must immediately stop operations."
        ),
        QuizQuestion(
            id = 4,
            question = "When initiating Management of Change (MOC), what is the primary objective?",
            options = listOf(
                "To speed up the introduction of new hangar tools",
                "To systematically evaluate how changes might introduce new, unintended safety hazards",
                "To bypass standard civil aviation audits",
                "To reduce the visual clutter of standard technician rosters"
            ),
            correctAnswerIndex = 1,
            explanation = "Management of Change evaluates changes (layout, staff, tooling, or aircraft fleet) prior to deployment to identify and mitigate newly introduced hazards."
        ),
         QuizQuestion(
            id = 5,
            question = "What is the primary action in the event of an active hangar fuel chemical spill?",
            options = listOf(
                "Notify the marketing department for press briefing",
                "Activate the Emergency Response Plan (ERP), isolate ignition sources, and evacuate the direct danger zone",
                "Wait for the annual safety plan review board to discuss it",
                "Attempt to wash the fuel into standard county drainage grids"
            ),
            correctAnswerIndex = 1,
            explanation = "Under ATSL ERP guidelines, hazardous chemical spill response requires immediate ERP activation, securing ignition vectors, and isolated zone evacuation."
        )
    )

    val auditChecklistTemplates = listOf(
        AuditItem("H1", "Hangar Safety", "Fire extinguishers are inspected, unobstructed, and fully charged"),
        AuditItem("H2", "Hangar Safety", "FOD (Foreign Object Debris) bins are available and cleared daily"),
        AuditItem("H3", "Hangar Safety", "Hangar floor is clear of oil, hydraulic fluid spills, and trip hazards"),
        AuditItem("T1", "Tool Control", "All precision tooling and torque wrenches are calibrated within current date bounds"),
        AuditItem("T2", "Tool Control", "Lockout/Tagout (LOTO) tags are active on un-airworthy equipment"),
        AuditItem("P1", "Personal Safety", "Technicians are wearing correct PPE (steel-toe boots, ear protection, goggles)"),
        AuditItem("P2", "Personal Safety", "Respiratory protection stations are maintained with clear ventilation"),
        AuditItem("M1", "Hazmat Control", "Chemical safety data sheets (MSDS) are unobstructed and readable"),
        AuditItem("M2", "Hazmat Control", "Flammable solvent cans are returned to self-closing steel storage lockers")
    )

    val sections = listOf(
        SmsSection(
            id = 1,
            title = "Administration and Control",
            subtitle = "Document Tracking & Manual Revision Authority",
            number = "01",
            icon = Icons.Default.Settings,
            description = "Defines how the SMS manual is maintained, authorized, and distributed to ensure accurate compliance records.",
            policyStatement = "Aviation Technical Services Limited (ATSL) is committed to keeping this SMS Manual up-to-date and highly reflective of current regulations. The manual is controlled and approved by the Quality Assurance Department.",
            lists = listOf(
                SmsSubSection("1.1 Document Identification", "Document Reference: ATSL-SMS-MAN-2026. Version: 4.2. Release Date: June 2026. This document supersedes all previous revisions."),
                SmsSubSection("1.2 Accountable Manager Authorization", "Signing authority resides with Captain Arthur Vance, Chief Executive and Accountable Manager. Revisions require written sign-offs before physical or digital deployment."),
                SmsSubSection("1.3 Controlled Distribution", "Controlled copies of this manual are distributed to Captain Arthur Vance (Accountable Manager), Roger Sterling (Director of Safety), Helen Croft (Director of Engineering), and Harold Holt (Regulatory Authority Compliance Lead)."),
                SmsSubSection("1.4 Amendment Procedures", "Amendments can be proposed by any technician or safety lead. The proposal must outline the specific safety objective or administrative clarification to be addressed. All amendments undergo rigorous QA evaluation prior to Accountable Manager signature sign-off."),
                SmsSubSection("1.5 Copyholder Acknowledgement & Tracking", "To prevent outdated revisions from leading to procedural errors in flight and hangar operations, distributees must acknowledge receipt of any newly issued revisions within 48 hours of release."),
                SmsSubSection("1.6 List of Effective Pages & Regulatory Audit", "A complete list of effective chapters, revision logs, and dates is maintained in the digital safety hub repository. It is compiled to withstand regular regulatory audits by Civil Aviation authority inspectors.")
            )
        ),
        SmsSection(
            id = 2,
            title = "Introduction to Safety",
            subtitle = "Core Framework & Cultural Alignment",
            number = "02",
            icon = Icons.Default.Info,
            description = "Establish the ATSL safety philosophy, safety culture standards, and core policy outlines.",
            policyStatement = "ATSL's core safety directive is: 'Safety First, Quality Secured, Reliability Delivered'. All employees, from interns to the Accountable Manager, are committed to ensuring safety risk is reduced to the lowest acceptable level.",
            lists = listOf(
                SmsSubSection("2.1 The ICAO Four Pillars", "ATSL SMS is built strictly around the four ICAO pillars: (1) Safety Policy and Objectives, (2) Safety Risk Management, (3) Safety Assurance, and (4) Safety Promotion."),
                SmsSubSection("2.2 Chief Safety Office Accountability", "The Director of Safety is independently empowered to stop operations immediately if unsafe conditions are verified, bypassed, or left pending resolution."),
                SmsSubSection("2.3 Safety Culture Indicators", "We measure culture actively. Open feedback loops, active voluntary incident reporting, and continuous dialogue define our standard day-to-day work.")
            )
        ),
        SmsSection(
            id = 3,
            title = "Reporting System",
            subtitle = "Non-Punitive Incident Reporting",
            number = "03",
            icon = Icons.Default.Feedback,
            description = "Provides confidential lines for employees to report hazards. Outlines standard reporting rules and the Non-Punitive policy.",
            policyStatement = "ATSL maintains a non-punitive 'Just Culture' policy. Honest human mistakes reported promptly will not result in punitive actions. Reporting is a protective mechanism that strengthens our active system.",
            lists = listOf(
                SmsSubSection("3.1 Reporting Thresholds", "Any hazard, damage, error, tool defect, near-miss, or procedural misalignment must be reported within 24 hours of standard shift completion."),
                SmsSubSection("3.2 Submission Channels", "Employees can report via: (A) This integrated mobile application, (B) Direct contact with the Safety Office group, or (C) Confidential physical dropboxes located in Hangars A & B.")
            ),
            quickChecklists = listOf(
                "Immediate safety threat secured",
                "Incident location and aircraft tail isolated",
                "Open SMS application to Reporting tab",
                "Input comprehensive details and save",
                "Lodge report with Duty Safety Supervisor"
            )
        ),
        SmsSection(
            id = 4,
            title = "Investigation & Procedures",
            subtitle = "Incident Siting & Root Cause Analysis",
            number = "04",
            icon = Icons.Default.Search,
            description = "Outlines active procedures when safety limits are breached. How investigation panels determine incident causes.",
            policyStatement = "Investigations at ATSL serve exclusively to establish the truth of root causes, not to assign blame. Determining why system defenses failed is our prime corrective directive.",
            lists = listOf(
                SmsSubSection("4.1 Scene Preservation Protocols", "In the event of an incident during towing, tooling, or repair, the surrounding hangar area must be immediately barricaded and operations paused to isolate evidence."),
                SmsSubSection("4.2 Investigation Panel Matrix", "The Safety Office must initiate interviews with involved technicians within 12 hours. Written and recorded records are managed confidentially."),
                SmsSubSection("4.3 Root Cause Analysis (RCA)", "We apply standard ICAO Root Cause Analysis. This typically involves using the 5-Whys framework and Ishikawa (Fishbone) diagrams to determine system-level issues.")
            )
        ),
        SmsSection(
            id = 5,
            title = "Audit Policy & Procedures",
            subtitle = "Internal Inspections & Quality Operations",
            number = "05",
            icon = Icons.Default.AssignmentTurnedIn,
            description = "Details our quality management system audits, schedule intervals, and how compliance scores are catalogued.",
            policyStatement = "Regular audits maintain an independent eye on safety practices. Continuous verification ensures our procedures remain alive, followed, and functional on the ground.",
            lists = listOf(
                SmsSubSection("5.1 Audit Schedules", "Section audits are run monthly by department heads. Complete facility-level QA assessments are executed every six months, with independent regulator audits yearly."),
                SmsSubSection("5.2 Findings Resolution Actions", "Non-compliances (Level 1: Critical; Level 2: Marginal) require written corrective actions within 7 and 30 days respectively, monitored via the dashboard.")
            ),
            quickChecklists = listOf(
                "Verify calibration tags on torque wrenches",
                "Inspect fire lanes in Hangar floor areas",
                "Ensure Hazmat MSDS charts are easily accessible",
                "Empty and clean specialized FOD canisters"
            )
        ),
        SmsSection(
            id = 6,
            title = "Safety Management Training",
            subtitle = "Curriculum, Human Factors & Performance",
            number = "06",
            icon = Icons.Default.School,
            description = "Outlines training requirements, recurrent training periods, human factors, and competence evaluation guides.",
            policyStatement = "No technician shall yield tool access to a production floor without completing core SMS introductory qualification training modules.",
            lists = listOf(
                SmsSubSection("6.1 Induction Curriculum", "New hires must undergo an 8-hour core safety review. Covers Hazard Identification, Fire safety, FOD management, and active Reporting rules."),
                SmsSubSection("6.2 Recurrent Frequency", "Technicians must complete 2-hour recurrent briefing sessions every 12 months to refresh core principles and examine recent investigation updates.")
            )
        ),
        SmsSection(
            id = 7,
            title = "Risk Management",
            subtitle = "Hazard Matrix & Mitigation Criteria",
            number = "07",
            icon = Icons.Default.Warning,
            description = "Explains the hazard-to-risk mitigation loop, employing the standard ICAO 5x5 Risk Severity and Likelihood matrix.",
            policyStatement = "Whenever a hazard is identified, a technical risk assessment must be performed. Hazards with unacceptable risk values are grounded from operations until mitigation actions are approved.",
            lists = listOf(
                SmsSubSection("7.1 Standard ICAO 5x5 Matrix", "Severity ranks from 1 (Negligible) to 5 (Catastrophic). Likelihood ranks from A (Frequent/Repeated) to E (Extremely Improbable)."),
                SmsSubSection("7.2 Mitigation Hierarchy", "1st Priority: Elimination of risk. 2nd: Safety guarding. 3rd: Safety procedures. 4th: Training & Personal Protective Equipment (Hearing/Airway/Impact).")
            )
        ),
        SmsSection(
            id = 8,
            title = "Emergency Response Plan",
            subtitle = "Hangar Spills & Command Structure",
            number = "08",
            icon = Icons.Default.LocalPhone,
            description = "The absolute directory and hierarchy during critical events. Direct action card lists for safety teams.",
            policyStatement = "In emergencies, immediate lives, hangar structures, and third-party airworthiness take pre-emptive priority over routine delivery timelines.",
            lists = listOf(
                SmsSubSection("8.1 Incident Command System", "Emergency Commander: Accountable Manager. Communications: Safety Director. Operations Commander: Hangar Duty Supervisor."),
                SmsSubSection("8.2 Safe Area Assembly", "Hangar assembly primary site is Assembly Alpha (North grass apron area). Hangar secondary site is Assembly Beta (Parking adjacent to administration building).")
            ),
            quickChecklists = listOf(
                "Sound local fire horn (Three consecutive 5-second tones)",
                "Isolate electrical breakers and mechanical hangar bay door systems",
                "Evacuate all personnel to Safety Assembly Point Alpha (North Apron)",
                "Count technician badges to verify zero entrapment logs",
                "Place call to ATC and local Civil Fire Department"
            )
        ),
        SmsSection(
            id = 9,
            title = "Safety Management Reviews",
            subtitle = "Safety Board (SRB) Performance Evaluation",
            number = "09",
            icon = Icons.Default.TrendingUp,
            description = "Defines how executive leaders review historical reports, key metrics, and allocate financial safety buffers.",
            policyStatement = "ATSL Safety Review Board meets quarterly to review system health, identify patterns in safety logs, and approve revisions to annual safety targets.",
            lists = listOf(
                SmsSubSection("9.1 Performance Indicators", "The board actively inspects incident reporting curves, outstanding audit non-compliances, and training compliance rates across all hangars."),
                SmsSubSection("9.2 Resource Allocation", "The board holds the authority to release financial capital for structural upgrades (ventilation, tool calibration rigs, protective barriers) based on safety trends.")
            )
        ),
        SmsSection(
            id = 10,
            title = "Record Keeping",
            subtitle = "Data Protection, Retention & Secure Storage",
            number = "10",
            icon = Icons.Default.Folder,
            description = "Strict preservation guidelines for safety report indexes, audit forms, and team certification documents.",
            policyStatement = "Safety records are managed with strict confidentiality controls in line with general AS9100 aviation maintenance standards.",
            lists = listOf(
                SmsSubSection("10.1 Safety Incident Retention", "All submitted safety report logs and findings sheets must be held in secure digital databases for a minimum duration of 5 calendar years."),
                SmsSubSection("10.2 Training Certifications", "Employee qualification logs and annual recurrent brief records must be preserved for the duration of the employee's active tenure plus 3 years.")
            )
        ),
        SmsSection(
            id = 11,
            title = "Management of Change",
            subtitle = "Procurement & Modernization Assurances",
            number = "11",
            icon = Icons.Default.SwapHoriz,
            description = "SOPs for assessing risks before introducing new tooling, machinery, hangar adjustments, or major shifts.",
            policyStatement = "Changes in aviation present unique, unpredictable safety vectors. The Management of Change standard ensures those threats are identified and countered early.",
            lists = listOf(
                SmsSubSection("11.1 When Active?", "MoC evaluates: (1) Purchase of new test scaffolds or high-power tools, (2) Layout changes to Hangar machinery, (3) Introduction of unfamiliar aircraft maintenance contracts."),
                SmsSubSection("11.2 Risk Appraisal Loop", "A technical evaluation subcommittee is appointed to map and report how the dynamic change changes surrounding workflow risks.")
            )
        ),
        SmsSection(
            id = 12,
            title = "Annual Safety Plan",
            subtitle = "Year 2026 Key Milestones & Targets",
            number = "12",
            icon = Icons.Default.CheckCircle,
            description = "Details our explicit, measurable targets for the current calendar year. Track and gauge status.",
            policyStatement = "ATSL publishes measurable safety milestones annually to align team goals and motivate collective vigilance.",
            lists = listOf(
                SmsSubSection("12.1 Target Safety Metrics", "Target (1) Ground incidents: 0. Target (2) Hangar QA score: >95%. Target (3) Training compliance: 100%. Target (4) Mean incident resolution time: <7 business days."),
                SmsSubSection("12.2 Progress Reporting", "Live status markers are highlighted inside this app to help team leads trace milestones, ensuring full accountability at all levels.")
            )
        )
    )
}
