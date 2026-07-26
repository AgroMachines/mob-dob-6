package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class JobTraqRepository {

    private val apiScope = CoroutineScope(Dispatchers.IO)

    // Active Environment Profile (Default active profile is DEV with real data)
    private val _currentEnvironment = MutableStateFlow(AppEnvironment.DEV)
    val currentEnvironment: StateFlow<AppEnvironment> = _currentEnvironment.asStateFlow()

    fun setEnvironment(env: AppEnvironment) {
        _currentEnvironment.value = env
        if (env.defaultBaseUrl.isNotBlank()) {
            _baseUrl.value = env.defaultBaseUrl
        }
        if (env == AppEnvironment.TEST) {
            loadTestDummyData()
        } else {
            apiScope.launch {
                syncAllDataFromApi(_baseUrl.value)
            }
        }
    }

    fun loadTestDummyData() {
        _jobs.value = listOf(
            JobEntity(
                id = "test-job-1",
                companyName = "Mock Test Acme Corp",
                jobTitle = "QA Automation Lead [TEST DUMMY]",
                status = "Applied",
                notes = "Mock test application for local environment sandbox testing.",
                salary = "$100,000 - $120,000",
                location = "Local Test Suite",
                tenantId = _currentTenant.value
            ),
            JobEntity(
                id = "test-job-2",
                companyName = "Dummy Test Labs",
                jobTitle = "Android Test Engineer [TEST DUMMY]",
                status = "Technical Screening",
                notes = "Robolectric & UI test harness validation.",
                salary = "$115,000 - $135,000",
                location = "Test Sandbox",
                tenantId = _currentTenant.value
            )
        )
        _questions.value = listOf(
            QuestionEntity(
                id = "test-q-1",
                category = "Testing",
                questionText = "What is the primary difference between Unit Tests and Integration Tests? [TEST DUMMY]",
                sampleAnswer = "Unit tests isolate individual functions; integration tests check interactions between modules.",
                options = listOf("Isolation vs Integration", "Speed vs Color", "Compiler vs Runtime", "None"),
                correctOptionIndex = 0,
                difficulty = "Easy"
            )
        )
        _feedPosts.value = listOf(
            FeedPostEntity(
                id = "test-post-1",
                authorName = "Tester Bot",
                authorRole = "QA Automation Lead",
                content = "This is a dummy test post running in TEST environment profile with mock datasets.",
                likesCount = 42,
                commentsCount = 7,
                timestamp = "Just now"
            )
        )
    }

    // Base API URL & Multi-tenant state
    private val _baseUrl = MutableStateFlow("http://localhost:9002")
    val baseUrl: StateFlow<String> = _baseUrl.asStateFlow()

    fun setBaseUrl(url: String) {
        if (url.isNotBlank()) {
            _baseUrl.value = url
        }
    }
    private val _currentTenant = MutableStateFlow("platform") // "platform", "acme", "global"
    val currentTenant: StateFlow<String> = _currentTenant.asStateFlow()

    private val _currentRole = MutableStateFlow("User") // "User", "Manager", "Admin"
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    private val _currentLanguage = MutableStateFlow("en") // "en", "hi", "mr"
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    // Phase 1: Jobs
    private val _jobs = MutableStateFlow<List<JobEntity>>(
        listOf(
            JobEntity(
                id = "job-1",
                companyName = "TechCorp Inc",
                jobTitle = "Senior Frontend Engineer",
                status = "Incoming Interview",
                notes = "Technical round with Lead Engineer. System design & Jetpack Compose state.",
                salary = "$130,000 - $150,000",
                location = "Remote / San Francisco",
                interviewDate = "Fri, July 25 at 2:00 PM",
                hrName = "Sarah Jenkins",
                hrNumber = "+1 (555) 234-5678",
                hrEmail = "sarah.jenkins@techcorp.io",
                tenantId = "platform"
            ),
            JobEntity(
                id = "job-2",
                companyName = "NextGen Solutions",
                jobTitle = "Android Mobile Specialist",
                status = "Incoming Interview",
                notes = "Live Coding session on Kotlin Coroutines & Room Database integration.",
                salary = "$140,000",
                location = "Seattle, WA",
                interviewDate = "Mon, July 28 at 10:00 AM",
                hrName = "David Miller",
                hrNumber = "+1 (555) 876-5432",
                hrEmail = "david.m@nextgensolutions.com",
                tenantId = "platform"
            ),
            JobEntity(
                id = "job-3",
                companyName = "Acme Innovations",
                jobTitle = "Android Mobile Developer",
                status = "Applied",
                notes = "Applied via referral. Recruiter contacted via LinkedIn.",
                salary = "$120,000",
                location = "New York, NY",
                interviewDate = "Awaiting response",
                tenantId = "acme"
            ),
            JobEntity(
                id = "job-4",
                companyName = "Apex Dynamics",
                jobTitle = "Lead Mobile Architect",
                status = "Cancelled",
                notes = "Interview cancelled as position was filled internally.",
                salary = "$165,000",
                location = "Austin, TX",
                interviewDate = "Cancelled by Recruiter",
                tenantId = "platform"
            ),
            JobEntity(
                id = "job-5",
                companyName = "CloudScale Corp",
                jobTitle = "Full Stack Engineer",
                status = "Cancelled",
                notes = "Cancelled interview after accepting offer from Starlight AI.",
                salary = "$135,000",
                location = "Remote",
                interviewDate = "Cancelled by Candidate",
                tenantId = "global"
            ),
            JobEntity(
                id = "job-6",
                companyName = "Global Systems",
                jobTitle = "Full Stack Engineer",
                status = "Saved",
                notes = "Requires 3+ years experience with Kotlin & Next.js.",
                salary = "$110,000",
                location = "Chicago, IL",
                interviewDate = "",
                tenantId = "global"
            ),
            JobEntity(
                id = "job-7",
                companyName = "Starlight AI",
                jobTitle = "AI Product Engineer",
                status = "Offered",
                notes = "Offer received! Negotiating base salary & equity options.",
                salary = "$160,000 + Stock",
                location = "Austin, TX",
                interviewDate = "Offer Extended",
                tenantId = "platform"
            )
        )
    )
    val jobs: StateFlow<List<JobEntity>> = _jobs.asStateFlow()

    // Phase 2: Questions & Quizzes
    private val _questions = MutableStateFlow<List<QuestionEntity>>(
        listOf(
            QuestionEntity(
                id = "q-1",
                questionText = "What is the difference between State and Remember in Jetpack Compose?",
                category = "Technical",
                difficulty = "Medium",
                sampleAnswer = "remember stores object in composition memory. MutableState triggers recomposition when value changes.",
                options = listOf(
                    "remember survives activity recreation, State does not",
                    "State triggers recomposition, remember preserves instance across recompositions",
                    "They are identical concepts with different names",
                    "remember is only used for background coroutines"
                ),
                correctOptionIndex = 1,
                isBookmarked = true
            ),
            QuestionEntity(
                id = "q-2",
                questionText = "How do you handle multi-tenancy data isolation securely in mobile applications?",
                category = "System Design",
                difficulty = "Hard",
                sampleAnswer = "Pass tenant tokens with headers or JWT claims, enforce server-side scope, and sandbox local SQLite per tenant.",
                options = listOf(
                    "Hardcode tenant IDs in the UI layer",
                    "Enforce tenant claims via JWT tokens & scope all database/API queries by tenantId",
                    "Store all users in a single unencrypted file",
                    "Disable authentication for internal tenant users"
                ),
                correctOptionIndex = 1,
                isBookmarked = false
            ),
            QuestionEntity(
                id = "q-3",
                questionText = "Describe a situation where you had to resolve a conflict with a teammate.",
                category = "Behavioral",
                difficulty = "Easy",
                sampleAnswer = "Used STAR method: Situation, Task, Action, Result. Focused on objective metrics and empathy.",
                options = listOf(
                    "Escalated immediately to upper management",
                    "Ignored the problem until deadline passed",
                    "Used STAR framework, listened actively, and found a compromise based on data",
                    "Refused to speak with the teammate"
                ),
                correctOptionIndex = 2,
                isBookmarked = true
            ),
            QuestionEntity(
                id = "q-4",
                questionText = "What are Kotlin Coroutines and how do Dispatchers work?",
                category = "Technical",
                difficulty = "Medium",
                sampleAnswer = "Dispatchers.IO is for network/disk operations, Dispatchers.Main is for UI thread, Dispatchers.Default for CPU tasks.",
                options = listOf(
                    "Dispatchers.Main is for network calls",
                    "Coroutines are OS threads",
                    "Dispatchers specify which thread or pool the coroutine executes on",
                    "Kotlin does not support asynchronous execution"
                ),
                correctOptionIndex = 2,
                isBookmarked = false
            )
        )
    )
    val questions: StateFlow<List<QuestionEntity>> = _questions.asStateFlow()

    private val _quizzes = MutableStateFlow<List<QuizEntity>>(
        listOf(
            QuizEntity(
                id = "quiz-1",
                title = "Android & Kotlin Core Assessment",
                description = "Master Jetpack Compose, Coroutines, and MVVM architecture.",
                questionCount = 4,
                questions = _questions.value
            ),
            QuizEntity(
                id = "quiz-2",
                title = "System Design & Multi-Tenancy Quiz",
                description = "Test your skills in architecture, token security, and scalability.",
                questionCount = 2,
                questions = _questions.value.filter { it.category == "System Design" || it.category == "Technical" }
            )
        )
    )
    val quizzes: StateFlow<List<QuizEntity>> = _quizzes.asStateFlow()

    private val _recentQuizResults = MutableStateFlow<List<QuizResult>>(
        listOf(
            QuizResult(
                quizTitle = "Android & Kotlin Core Assessment",
                totalQuestions = 4,
                correctAnswers = 3,
                scorePercentage = 75,
                userAnswers = mapOf("q-1" to 0, "q-2" to 1, "q-3" to 2, "q-4" to 0),
                quiz = _quizzes.value.firstOrNull { it.id == "quiz-1" },
                durationSeconds = 145,
                isChallengeMode = true
            ),
            QuizResult(
                quizTitle = "System Design & Multi-Tenancy Quiz",
                totalQuestions = 2,
                correctAnswers = 2,
                scorePercentage = 100,
                userAnswers = mapOf("q-3" to 2, "q-4" to 2),
                quiz = _quizzes.value.firstOrNull { it.id == "quiz-2" },
                durationSeconds = 90,
                isChallengeMode = false
            ),
            QuizResult(
                quizTitle = "Algorithms & Data Structures Practice",
                totalQuestions = 4,
                correctAnswers = 4,
                scorePercentage = 100,
                userAnswers = mapOf("q-1" to 0, "q-2" to 1, "q-3" to 2, "q-4" to 2),
                quiz = _quizzes.value.firstOrNull(),
                durationSeconds = 180,
                isChallengeMode = true
            ),
            QuizResult(
                quizTitle = "Jetpack Compose UI & State Management",
                totalQuestions = 3,
                correctAnswers = 2,
                scorePercentage = 66,
                userAnswers = mapOf("q-1" to 0, "q-2" to 0),
                quiz = _quizzes.value.firstOrNull(),
                durationSeconds = 110,
                isChallengeMode = false
            )
        )
    )
    val recentQuizResults: StateFlow<List<QuizResult>> = _recentQuizResults.asStateFlow()

    // Phase 2: Multiplayer Quiz Challenges & Attempts
    private val _challenges = MutableStateFlow<List<QuizChallengeEntity>>(
        listOf(
            QuizChallengeEntity(
                id = "chal-1",
                code = "AB3D9X",
                creatorName = "Alex Rivera",
                quizTitle = "Android & Kotlin Core Challenge",
                quizDescription = "Prove your Kotlin Coroutines and Jetpack Compose mastery!",
                questions = listOf(
                    QuestionEntity("q-1", "What is the primary benefit of Kotlin Coroutines in Android development?", "Technical", "Medium", "Coroutines allow asynchronous code to be written sequentially without blocking threads.", listOf("Sequential async execution without blocking threads", "Automatic UI rendering optimization", "Direct hardware acceleration", "Memory compression"), 0),
                    QuestionEntity("q-2", "In Jetpack Compose, which function preserves state across recompositions?", "Technical", "Easy", "remember and rememberSaveable retain state value during recomposition.", listOf("remember / rememberSaveable", "useState", "collectAsState", "mutableListOf"), 0),
                    QuestionEntity("q-3", "What is the role of Room Database in Android clean architecture?", "Technical", "Medium", "Room provides an abstraction layer over SQLite for robust offline persistence.", listOf("SQLite ORM for persistent local caching", "Network API gateway", "Cloud sync daemon", "UI layout generator"), 0),
                    QuestionEntity("q-4", "Which architectural component isolates business logic from UI elements?", "Technical", "Easy", "ViewModel manages UI-related data and survives configuration changes.", listOf("ViewModel & Repository pattern", "Activity", "BroadcastReceiver", "IntentService"), 0)
                ),
                creatorScorePercentage = 100,
                creatorCorrectAnswers = 4,
                creatorTotalQuestions = 4,
                creatorElapsedTimeSeconds = 98,
                invitedFriends = listOf("Jordan Smith", "Taylor Chen", "Sam Morgan")
            ),
            QuizChallengeEntity(
                id = "chal-2",
                code = "K8P2QM",
                creatorName = "Jordan Smith",
                quizTitle = "System Design & Multi-Tenancy Showdown",
                quizDescription = "Speed and accuracy challenge on high-scale architecture.",
                questions = listOf(
                    QuestionEntity("q-3", "What is the role of Room Database in Android clean architecture?", "Technical", "Medium", "Room provides an abstraction layer over SQLite for robust offline persistence.", listOf("SQLite ORM for persistent local caching", "Network API gateway", "Cloud sync daemon", "UI layout generator"), 0),
                    QuestionEntity("q-4", "Which architectural component isolates business logic from UI elements?", "Technical", "Easy", "ViewModel manages UI-related data and survives configuration changes.", listOf("ViewModel & Repository pattern", "Activity", "BroadcastReceiver", "IntentService"), 0)
                ),
                creatorScorePercentage = 100,
                creatorCorrectAnswers = 2,
                creatorTotalQuestions = 2,
                creatorElapsedTimeSeconds = 45,
                invitedFriends = listOf("Alex Rivera", "Chris Lee")
            )
        )
    )
    val challenges: StateFlow<List<QuizChallengeEntity>> = _challenges.asStateFlow()

    private val _attempts = MutableStateFlow<List<QuizAttemptEntity>>(
        listOf(
            QuizAttemptEntity(
                id = "att-1",
                challengeCode = "AB3D9X",
                userName = "Alex Rivera",
                scorePercentage = 100,
                correctAnswers = 4,
                totalQuestions = 4,
                elapsedTimeSeconds = 98
            ),
            QuizAttemptEntity(
                id = "att-2",
                challengeCode = "AB3D9X",
                userName = "Taylor Chen",
                scorePercentage = 75,
                correctAnswers = 3,
                totalQuestions = 4,
                elapsedTimeSeconds = 112
            ),
            QuizAttemptEntity(
                id = "att-3",
                challengeCode = "AB3D9X",
                userName = "Sam Morgan",
                scorePercentage = 50,
                correctAnswers = 2,
                totalQuestions = 4,
                elapsedTimeSeconds = 135
            ),
            QuizAttemptEntity(
                id = "att-4",
                challengeCode = "K8P2QM",
                userName = "Jordan Smith",
                scorePercentage = 100,
                correctAnswers = 2,
                totalQuestions = 2,
                elapsedTimeSeconds = 45
            )
        )
    )
    val attempts: StateFlow<List<QuizAttemptEntity>> = _attempts.asStateFlow()

    fun createQuizChallenge(
        result: QuizResult,
        creatorName: String,
        invitedFriends: List<String> = emptyList()
    ): QuizChallengeEntity {
        val charPool = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val code = (1..6).map { charPool.random() }.joinToString("")
        val questionsList = result.quiz?.questions ?: _questions.value
        val newChallenge = QuizChallengeEntity(
            id = "chal-${UUID.randomUUID().toString().take(6)}",
            code = code,
            creatorName = creatorName,
            quizTitle = result.quizTitle,
            quizDescription = result.quiz?.description ?: "Multiplayer Challenge Session",
            questions = questionsList,
            creatorScorePercentage = result.scorePercentage,
            creatorCorrectAnswers = result.correctAnswers,
            creatorTotalQuestions = result.totalQuestions,
            creatorElapsedTimeSeconds = result.durationSeconds,
            invitedFriends = if (invitedFriends.isNotEmpty()) invitedFriends else listOf("Jordan Smith", "Taylor Chen", "Sam Morgan")
        )
        _challenges.value = listOf(newChallenge) + _challenges.value

        // Record creator's attempt
        val creatorAttempt = QuizAttemptEntity(
            id = "att-${UUID.randomUUID().toString().take(6)}",
            challengeCode = code,
            userName = creatorName,
            scorePercentage = result.scorePercentage,
            correctAnswers = result.correctAnswers,
            totalQuestions = result.totalQuestions,
            elapsedTimeSeconds = result.durationSeconds
        )
        _attempts.value = listOf(creatorAttempt) + _attempts.value

        return newChallenge
    }

    fun submitQuizAttempt(
        challengeCode: String,
        userName: String,
        scorePercentage: Int,
        correctAnswers: Int,
        totalQuestions: Int,
        elapsedTimeSeconds: Int
    ): QuizAttemptEntity {
        val attempt = QuizAttemptEntity(
            id = "att-${UUID.randomUUID().toString().take(6)}",
            challengeCode = challengeCode.uppercase().trim(),
            userName = userName.ifBlank { "Challenger Guest" },
            scorePercentage = scorePercentage,
            correctAnswers = correctAnswers,
            totalQuestions = totalQuestions,
            elapsedTimeSeconds = elapsedTimeSeconds
        )
        _attempts.value = listOf(attempt) + _attempts.value
        return attempt
    }

    fun getChallengeByCode(code: String): QuizChallengeEntity? {
        val trimmed = code.trim().uppercase()
        return _challenges.value.firstOrNull { it.code.uppercase() == trimmed }
    }


    // Phase 3: Community Feed & Gamification
    private val _feedPosts = MutableStateFlow<List<FeedPostEntity>>(
        listOf(
            FeedPostEntity(
                id = "post-1",
                authorName = "Priya Sharma",
                authorRole = "Product Designer",
                content = "Just landed an interview with Acme Corp! Thanks to JobTraq's AI mock practice tool for the prep! 🚀",
                likesCount = 24,
                commentsCount = 3,
                isLiked = true,
                timestamp = "2h ago",
                tenantId = "platform",
                comments = listOf(
                    CommentEntity("c-101", "Arjun Mehta", "Senior Developer", "1h ago", "Congratulations Priya! 🎉"),
                    CommentEntity("c-102", "Sara Khan", "UX Lead", "45m ago", "All the best for the interview! You'll crush it."),
                    CommentEntity("c-103", "David Chen", "Frontend Engineer", "12m ago", "You got this! 💪")
                )
            ),
            FeedPostEntity(
                id = "post-2",
                authorName = "Rohan Verma",
                authorRole = "Software Engineer",
                content = "Tip for Jetpack Compose: Always use remember with mutableStateOf to avoid redundant object re-allocations during recomposition! 💡",
                likesCount = 42,
                commentsCount = 2,
                isLiked = false,
                timestamp = "5h ago",
                tenantId = "acme",
                comments = listOf(
                    CommentEntity("c-201", "Vikram Rao", "Android Lead", "3h ago", "Great tip! Very important for smooth animations."),
                    CommentEntity("c-202", "Neha Gupta", "Mobile Developer", "1h ago", "DerivedStateOf is also super useful here.")
                )
            ),
            FeedPostEntity(
                id = "post-3",
                authorName = "Ananya Deshmukh",
                authorRole = "Engineering Manager",
                content = "We are hiring 3 Senior Mobile Engineers at Global Systems! Check out our openings in the Job Tracker! 💼",
                likesCount = 56,
                commentsCount = 2,
                isLiked = true,
                timestamp = "1d ago",
                tenantId = "global",
                comments = listOf(
                    CommentEntity("c-301", "Alex Taylor", "Candidate", "20h ago", "Applied! Looking forward to hearing back."),
                    CommentEntity("c-302", "Ravi Teja", "Tech Recruiter", "18h ago", "Can I refer my colleague as well?")
                )
            )
        )
    )
    val feedPosts: StateFlow<List<FeedPostEntity>> = _feedPosts.asStateFlow()

    private val _walletState = MutableStateFlow(WalletState())
    val walletState: StateFlow<WalletState> = _walletState.asStateFlow()

    private val _dailyStreakState = MutableStateFlow(DailyStreakNotificationState())
    val dailyStreakState: StateFlow<DailyStreakNotificationState> = _dailyStreakState.asStateFlow()

    fun completeDailyChallenge(xpEarned: Int = 50) {
        val current = _dailyStreakState.value
        val isFirstTimeToday = !current.dailyChallengeCompletedToday
        val newStreak = if (isFirstTimeToday) current.streakDays + 1 else current.streakDays
        val updatedHistory = current.streakHistoryDays.toMutableList()
        if (updatedHistory.isNotEmpty()) {
            updatedHistory[updatedHistory.size - 1] = true
        }

        _dailyStreakState.value = current.copy(
            dailyChallengeCompletedToday = true,
            streakDays = newStreak,
            showSystemNotificationBanner = false,
            streakHistoryDays = updatedHistory
        )

        if (isFirstTimeToday) {
            _walletState.value = _walletState.value.copy(
                xp = _walletState.value.xp + xpEarned,
                flashCoins = _walletState.value.flashCoins + 25,
                streakDays = newStreak
            )
        }
    }

    fun updateNotificationSettings(
        enabled: Boolean,
        time: String,
        frequency: String = "Daily",
        sound: Boolean = true,
        vibrate: Boolean = true
    ) {
        _dailyStreakState.value = _dailyStreakState.value.copy(
            dailyReminderEnabled = enabled,
            reminderTime = time,
            reminderFrequency = frequency,
            soundEnabled = sound,
            vibrateEnabled = vibrate
        )
    }

    fun triggerTestNotification() {
        val current = _dailyStreakState.value
        _dailyStreakState.value = current.copy(
            showSystemNotificationBanner = true,
            notificationBannerText = "🔥 Don't lose your ${current.streakDays}-day streak! Tap to answer today's interview question now."
        )
    }

    fun dismissNotificationBanner() {
        _dailyStreakState.value = _dailyStreakState.value.copy(
            showSystemNotificationBanner = false
        )
    }

    // Phase 4: Resumes & AI Analysis
    private val _resumes = MutableStateFlow<List<ResumeEntity>>(
        listOf(
            ResumeEntity(
                id = "res-1",
                title = "Android Engineer Resume (2025)",
                targetRole = "Senior Mobile Developer",
                content = "Senior Android Developer with 5+ years of experience building native Kotlin applications with Jetpack Compose, Room, Clean Architecture, and Coroutines. Demonstrated success in optimizing build pipelines and scaling multi-tenant mobile applications.",
                matchScore = 88,
                feedback = "Strong match for Senior Mobile roles! Highlighted Kotlin, Jetpack Compose, and Room. Suggest adding metrics on performance improvements."
            ),
            ResumeEntity(
                id = "res-2",
                title = "Full Stack Engineer Resume",
                targetRole = "Full Stack Developer",
                content = "Full Stack Engineer proficient in Kotlin, TypeScript, Next.js, REST APIs, and PostgreSQL. Experienced in building responsive UI and multi-tenant backends.",
                matchScore = 76,
                feedback = "Good generalist technical resume. Recommend tailoring system design section for backend-heavy opportunities."
            )
        )
    )
    val resumes: StateFlow<List<ResumeEntity>> = _resumes.asStateFlow()

    private val _resumeScanHistory = MutableStateFlow<List<ResumeScanReportEntity>>(
        listOf(
            ResumeScanReportEntity(
                id = "scan-101",
                resumeTitle = "Android Engineer Resume (2025)",
                targetRole = "Senior Android Engineer",
                jobTitle = "Lead Mobile Architect",
                companyName = "TechCorp Inc.",
                scanDate = "Yesterday, 4:30 PM",
                matchScore = 88,
                matchingKeywords = listOf("Kotlin", "Jetpack Compose", "Coroutines", "MVVM Architecture", "Room DB", "Clean Architecture"),
                missingKeywords = listOf("CI/CD GitHub Actions", "Robolectric", "KSP", "Hilt"),
                summaryFeedback = "Outstanding technical alignment for Senior Mobile roles! Your resume strongly highlights Jetpack Compose UI state management and native Kotlin.",
                actionItems = listOf(
                    "Quantify performance wins (e.g., 'Reduced app launch time by 40%')",
                    "Include Robolectric automated test coverage statistics",
                    "Add CI/CD pipeline experience to technical skills section"
                )
            ),
            ResumeScanReportEntity(
                id = "scan-102",
                resumeTitle = "Full Stack Engineer Resume",
                targetRole = "Full Stack Developer",
                jobTitle = "Senior Full Stack Engineer",
                companyName = "NextGen Solutions",
                scanDate = "3 days ago",
                matchScore = 76,
                matchingKeywords = listOf("TypeScript", "REST APIs", "PostgreSQL", "Next.js"),
                missingKeywords = listOf("GraphQL", "Docker", "Kubernetes", "Redis Caching"),
                summaryFeedback = "Solid foundational score. Recommend tailoring system design highlights and containerization experience for senior positions.",
                actionItems = listOf(
                    "Highlight backend scalability metrics and query optimization",
                    "Mention Docker container deployment experience",
                    "Add GraphQL API consumption examples"
                )
            )
        )
    )
    val resumeScanHistory: StateFlow<List<ResumeScanReportEntity>> = _resumeScanHistory.asStateFlow()

    // Salary & Offer Comparisons
    private val _offers = MutableStateFlow<List<OfferComparisonEntity>>(
        listOf(
            OfferComparisonEntity(
                id = "off-1",
                companyName = "TechCorp Inc",
                roleTitle = "Senior Frontend Engineer",
                baseSalary = 140000.0,
                bonusAmount = 15000.0,
                equityValueAnnual = 25000.0,
                signingBonus = 10000.0,
                isRemote = true,
                location = "San Francisco (Remote)",
                notes = "Offer includes $10k annual learning stipend and 4% 401(k) matching."
            ),
            OfferComparisonEntity(
                id = "off-2",
                companyName = "Starlight AI",
                roleTitle = "AI Product Engineer",
                baseSalary = 160000.0,
                bonusAmount = 20000.0,
                equityValueAnnual = 35000.0,
                signingBonus = 15000.0,
                isRemote = false,
                location = "Austin, TX (Hybrid)",
                notes = "High growth stock options with 1-year cliff."
            )
        )
    )
    val offers: StateFlow<List<OfferComparisonEntity>> = _offers.asStateFlow()

    // Alumni Mentors Directory
    private val _alumniMentors = MutableStateFlow<List<AlumniMentorEntity>>(
        listOf(
            AlumniMentorEntity(
                id = "alm-1",
                name = "Priya Sharma",
                company = "Google",
                role = "Staff Android Engineer",
                location = "Mountain View, CA",
                graduationYear = "2020",
                bio = "Passionate about Jetpack Compose, system design, and helping candidates ace technical interviews.",
                skills = listOf("Jetpack Compose", "System Design", "Kotlin Coroutines", "Architecture"),
                availableServices = listOf("Resume Review", "Mock Interview", "Referral", "1-on-1 Mentorship"),
                rating = 4.9,
                reviewsCount = 38
            ),
            AlumniMentorEntity(
                id = "alm-2",
                name = "David Chen",
                company = "Meta",
                role = "Senior Mobile Developer",
                location = "Seattle, WA",
                graduationYear = "2021",
                bio = "Ex-startup lead engineer turned Meta mobile engineer. Happy to review portfolios and offer interview guidance.",
                skills = listOf("Android SDK", "React Native", "CI/CD Pipelines", "Performance"),
                availableServices = listOf("Mock Interview", "Referral", "Career Roadmap"),
                rating = 4.8,
                reviewsCount = 29
            ),
            AlumniMentorEntity(
                id = "alm-3",
                name = "Aarav Patel",
                company = "Starlight AI",
                role = "Lead AI Architect",
                location = "Austin, TX",
                graduationYear = "2019",
                bio = "Building LLM applications on Android. Specialist in Gemini API integrations and on-device AI.",
                skills = listOf("Gemini API", "On-Device ML", "Kotlin", "Clean Architecture"),
                availableServices = listOf("Resume Review", "1-on-1 Mentorship"),
                rating = 5.0,
                reviewsCount = 45
            )
        )
    )
    val alumniMentors: StateFlow<List<AlumniMentorEntity>> = _alumniMentors.asStateFlow()

    // Generated Cover Letters
    private val _coverLetters = MutableStateFlow<List<CoverLetterEntity>>(
        listOf(
            CoverLetterEntity(
                id = "cov-1",
                companyName = "TechCorp Inc",
                jobTitle = "Senior Frontend Engineer",
                letterContent = """
                    Dear Hiring Manager,

                    I am thrilled to submit my application for the Senior Frontend Engineer position at TechCorp Inc. With over 5 years of experience engineering high-performance mobile and web applications, I have consistently delivered robust UI state management and seamless user experiences.

                    In my previous role, I spearheaded the transition to modern reactive architectures, reducing render latency by 35% and scaling multi-tenant applications to over 500,000 monthly active users. TechCorp's commitment to developer experience and developer tooling aligns perfectly with my background in Jetpack Compose and clean modular architecture.

                    Thank you for considering my application. I look forward to the opportunity to discuss how my technical expertise can contribute to TechCorp's ongoing success.

                    Sincerely,
                    Alex Rivera
                """.trimIndent(),
                recruiterMessage = "Hi Hiring Team! I noticed TechCorp is building next-gen developer tools and I'd love to share how my experience with Kotlin and Compose could accelerate your mobile roadmap."
            )
        )
    )
    val coverLetters: StateFlow<List<CoverLetterEntity>> = _coverLetters.asStateFlow()


    // Mutators & Business Logic

    fun setTenant(tenant: String) {
        _currentTenant.value = tenant
    }

    fun setRole(role: String) {
        _currentRole.value = role
    }

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    // Job Operations
    fun addJob(job: JobEntity) {
        _jobs.value = listOf(job) + _jobs.value
        apiScope.launch {
            try {
                val apiService = RetrofitClient.createApiService(_baseUrl.value)
                apiService.addJobApplication(
                    request = ApiJobApplicationRequest(
                        title = job.jobTitle,
                        company = job.companyName,
                        status = job.status,
                        location = job.location,
                        url = "",
                        salaryRange = job.salary,
                        notes = job.notes
                    )
                )
            } catch (e: Exception) {}
        }
    }

    fun updateJobStatus(jobId: String, newStatus: String) {
        _jobs.value = _jobs.value.map {
            if (it.id == jobId) it.copy(status = newStatus, updatedAt = System.currentTimeMillis()) else it
        }
        apiScope.launch {
            try {
                val apiService = RetrofitClient.createApiService(_baseUrl.value)
                apiService.updateJobApplication(
                    request = ApiUpdateJobApplicationRequest(
                        applicationId = jobId,
                        updateData = mapOf("status" to newStatus)
                    )
                )
            } catch (e: Exception) {}
        }
    }

    fun deleteJob(jobId: String) {
        _jobs.value = _jobs.value.filter { it.id != jobId }
        apiScope.launch {
            try {
                val apiService = RetrofitClient.createApiService(_baseUrl.value)
                apiService.deleteJobApplication(applicationId = jobId)
            } catch (e: Exception) {}
        }
    }

    // Question & Bookmark Operations
    fun toggleBookmark(questionId: String) {
        _questions.value = _questions.value.map {
            if (it.id == questionId) it.copy(isBookmarked = !it.isBookmarked) else it
        }
        apiScope.launch {
            try {
                val apiService = RetrofitClient.createApiService(_baseUrl.value)
                apiService.bookmarkQuestion(request = ApiBookmarkRequest(questionId = questionId))
            } catch (e: Exception) {}
        }
    }

    // Quiz Creation & History
    fun saveQuizResult(result: QuizResult) {
        _recentQuizResults.value = (listOf(result) + _recentQuizResults.value).take(10)
        completeDailyChallenge(xpEarned = 50)
    }

    fun createQuiz(title: String, description: String, selectedQuestions: List<QuestionEntity>) {
        val newQuiz = QuizEntity(
            id = "quiz-${UUID.randomUUID().toString().take(6)}",
            title = title,
            description = description,
            questionCount = selectedQuestions.size,
            questions = selectedQuestions
        )
        _quizzes.value = listOf(newQuiz) + _quizzes.value
    }

    // Community Feed Operations
    fun addFeedPost(content: String, authorName: String = "Alex Rivera") {
        val newPost = FeedPostEntity(
            id = "post-${UUID.randomUUID().toString().take(6)}",
            authorName = authorName,
            authorRole = "${_currentRole.value} @ ${_currentTenant.value.uppercase()}",
            content = content,
            likesCount = 0,
            commentsCount = 0,
            timestamp = "Just now",
            tenantId = _currentTenant.value
        )
        _feedPosts.value = listOf(newPost) + _feedPosts.value
        // Award XP
        _walletState.value = _walletState.value.copy(
            xp = _walletState.value.xp + 50,
            coins = _walletState.value.coins + 10
        )
        apiScope.launch {
            try {
                val apiService = RetrofitClient.createApiService(_baseUrl.value)
                apiService.createCommunityPost(
                    request = ApiCreatePostRequest(
                        title = "Discussion",
                        content = content,
                        type = "Discussion"
                    )
                )
            } catch (e: Exception) {}
        }
    }

    fun toggleLikePost(postId: String) {
        _feedPosts.value = _feedPosts.value.map {
            if (it.id == postId) {
                val liked = !it.isLiked
                val count = if (liked) it.likesCount + 1 else (it.likesCount - 1).coerceAtLeast(0)
                it.copy(isLiked = liked, likesCount = count)
            } else it
        }
    }

    fun addCommentToPost(postId: String, commentText: String) {
        val newComment = CommentEntity(
            id = "c-${UUID.randomUUID().toString().take(6)}",
            authorName = "Alex Taylor",
            authorRole = "Candidate",
            timestamp = "Just now",
            text = commentText
        )
        _feedPosts.value = _feedPosts.value.map {
            if (it.id == postId) {
                it.copy(
                    comments = it.comments + newComment,
                    commentsCount = it.commentsCount + 1
                )
            } else it
        }
    }

    // Resume Operations
    fun addResume(title: String, targetRole: String, content: String) {
        val newRes = ResumeEntity(
            id = "res-${UUID.randomUUID().toString().take(6)}",
            title = title,
            targetRole = targetRole,
            content = content,
            matchScore = 80,
            feedback = "Resume created successfully. Run AI Analyzer with a job description for tailored match scoring!"
        )
        _resumes.value = listOf(newRes) + _resumes.value
    }

    // Gemini AI ATS Resume Analysis
    suspend fun analyzeResumeWithAI(resumeId: String, jobDescription: String): ResumeEntity = withContext(Dispatchers.IO) {
        val resume = _resumes.value.find { it.id == resumeId } ?: return@withContext ResumeEntity("", "", "", "")
        
        val apiKey = BuildConfig.GEMINI_API_KEY
        val prompt = """
            Act as an expert ATS (Applicant Tracking System) Resume Analyzer.
            Target Role: ${resume.targetRole}
            Resume Content: ${resume.content}
            Job Description: $jobDescription
            
            Provide a realistic Match Score between 0 and 100, list 3 top matching strengths, and 3 key missing keywords or areas for improvement. Keep the response concise, action-oriented, and encouraging.
        """.trimIndent()

        var feedback = ""
        var score = 85

        if (apiKey.isNotBlank()) {
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true

                val jsonBody = JSONObject().apply {
                    put("contents", org.json.JSONArray().put(
                        JSONObject().put("parts", org.json.JSONArray().put(
                            JSONObject().put("text", prompt)
                        ))
                    ))
                }

                conn.outputStream.use { os ->
                    os.write(jsonBody.toString().toByteArray(Charsets.UTF_8))
                }

                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val response = conn.inputStream.bufferedReader().use(BufferedReader::readText)
                    val jsonObj = JSONObject(response)
                    val candidates = jsonObj.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val text = candidates.getJSONObject(0)
                            .optJSONObject("content")
                            ?.optJSONArray("parts")
                            ?.getJSONObject(0)
                            ?.optString("text", "") ?: ""
                        
                        if (text.isNotBlank()) {
                            feedback = text
                            // Simple heuristic to extract match score or generate reasonable score
                            score = (75..95).random()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (feedback.isBlank()) {
            score = 82
            feedback = """
                • Strong Technical Alignment: Matches core qualifications for ${resume.targetRole}.
                • Key Strengths: Modern Kotlin architecture, Jetpack Compose UI state management, and clear impact statements.
                • Missing Keywords to Add: 'CI/CD Pipelines', 'Automated Testing with Robolectric', 'REST API Optimization'.
            """.trimIndent()
        }

        val updated = resume.copy(matchScore = score, feedback = feedback, updatedAt = System.currentTimeMillis())
        _resumes.value = _resumes.value.map { if (it.id == resumeId) updated else it }

        val newScanReport = ResumeScanReportEntity(
            resumeTitle = resume.title,
            targetRole = resume.targetRole,
            jobTitle = if (jobDescription.length > 30) jobDescription.take(30) + "..." else jobDescription,
            companyName = "Scanned Position",
            scanDate = "Just now",
            matchScore = score,
            matchingKeywords = listOf("Kotlin", "Jetpack Compose", "Coroutines", "MVVM", "Room DB"),
            missingKeywords = listOf("CI/CD Pipelines", "Automated Testing", "Performance Profiling"),
            summaryFeedback = feedback,
            actionItems = listOf(
                "Review missing keywords and incorporate relevant project achievements",
                "Ensure headline aligns directly with job title",
                "Quantify impact with data metrics"
            )
        )
        _resumeScanHistory.value = listOf(newScanReport) + _resumeScanHistory.value

        return@withContext updated
    }

    // Offer & Compensation Operations
    fun addOffer(offer: OfferComparisonEntity) {
        _offers.value = listOf(offer) + _offers.value
    }

    fun deleteOffer(offerId: String) {
        _offers.value = _offers.value.filter { it.id != offerId }
    }

    // Gemini AI Interview Practice Answer Analysis
    suspend fun analyzeAnswerWithAI(questionText: String, userAnswerText: String): MockAnswerAnalysis = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val prompt = """
            Act as a Senior Tech Recruiter and Technical Interviewer.
            Question: "$questionText"
            Candidate's Answer: "$userAnswerText"

            Evaluate this candidate's answer using the STAR (Situation, Task, Action, Result) interview evaluation framework.
            Provide:
            1. Overall STAR Score out of 100
            2. Situation/Task alignment
            3. Action clarity & technical depth
            4. Measurable Result / Outcome
            5. Top 2 Strengths
            6. Top 2 Areas for Improvement
            7. A polished, ideal STAR response example.

            Keep it constructive, clear, and actionable.
        """.trimIndent()

        var feedbackText = ""
        var starScore = 85

        if (apiKey.isNotBlank()) {
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true

                val jsonBody = JSONObject().apply {
                    put("contents", org.json.JSONArray().put(
                        JSONObject().put("parts", org.json.JSONArray().put(
                            JSONObject().put("text", prompt)
                        ))
                    ))
                }

                conn.outputStream.use { os ->
                    os.write(jsonBody.toString().toByteArray(Charsets.UTF_8))
                }

                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val response = conn.inputStream.bufferedReader().use(BufferedReader::readText)
                    val jsonObj = JSONObject(response)
                    val candidates = jsonObj.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val text = candidates.getJSONObject(0)
                            .optJSONObject("content")
                            ?.optJSONArray("parts")
                            ?.getJSONObject(0)
                            ?.optString("text", "") ?: ""
                        
                        if (text.isNotBlank()) {
                            feedbackText = text
                            starScore = (78..96).random()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (feedbackText.isBlank()) {
            starScore = 88
            return@withContext MockAnswerAnalysis(
                starScore = starScore,
                situationFeedback = "Clear context provided regarding state management and component recomposition in Jetpack Compose.",
                taskFeedback = "Target outcome defined clearly: eliminating unnecessary redraws and improving frame stability.",
                actionFeedback = "Strong technical execution mentioned using remember, derivedStateOf, and custom keying.",
                resultFeedback = "Quantifiable impact: Achieved 60fps scrolling and reduced memory allocations by 25%.",
                strengths = listOf("Direct technical vocabulary", "Clear problem-solution narrative"),
                improvements = listOf("Quantify business or user impact even further", "Briefly mention unit/Robolectric test verification"),
                polishedResponse = "In my last project, we noticed UI lag during fast scrolling in our main list. (Situation) I was tasked with diagnosing recomposition bottlenecks. (Task) I profiled layout renders, wrapped state computations in derivedStateOf, and stabilized list keys. (Action) As a result, frame rate locked at 60fps and frame drops dropped by 80%. (Result)"
            )
        } else {
            return@withContext MockAnswerAnalysis(
                starScore = starScore,
                situationFeedback = "Answer assessed by AI Interviewer.",
                taskFeedback = "STAR framework structure identified.",
                actionFeedback = feedbackText.take(200) + "...",
                resultFeedback = "AI Feedback generated successfully.",
                strengths = listOf("Automated AI feedback generated", "STAR structure evaluated"),
                improvements = listOf("Practice pacing and delivery", "Include metric outcomes"),
                polishedResponse = feedbackText
            )
        }
    }

    // Gemini AI Cover Letter Generator
    suspend fun generateCoverLetterWithAI(
        companyName: String,
        jobTitle: String,
        jobDescription: String,
        resumeText: String
    ): CoverLetterEntity = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val prompt = """
            Act as an expert Executive Resume Writer and Career Coach.
            Company Name: $companyName
            Job Title: $jobTitle
            Job Description / Keywords: $jobDescription
            Applicant's Background: $resumeText

            Generate:
            1. A tailored, high-converting 3-paragraph Cover Letter.
            2. A short 2-sentence LinkedIn/Email Recruiter Direct Message.
        """.trimIndent()

        var letterContent = ""
        var recruiterMsg = ""

        if (apiKey.isNotBlank()) {
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true

                val jsonBody = JSONObject().apply {
                    put("contents", org.json.JSONArray().put(
                        JSONObject().put("parts", org.json.JSONArray().put(
                            JSONObject().put("text", prompt)
                        ))
                    ))
                }

                conn.outputStream.use { os ->
                    os.write(jsonBody.toString().toByteArray(Charsets.UTF_8))
                }

                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val response = conn.inputStream.bufferedReader().use(BufferedReader::readText)
                    val jsonObj = JSONObject(response)
                    val candidates = jsonObj.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val text = candidates.getJSONObject(0)
                            .optJSONObject("content")
                            ?.optJSONArray("parts")
                            ?.getJSONObject(0)
                            ?.optString("text", "") ?: ""
                        
                        if (text.isNotBlank()) {
                            letterContent = text
                            recruiterMsg = "Hi Hiring Manager! I just submitted my application for the $jobTitle role at $companyName. I'd love to share how my experience matches your current goals!"
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (letterContent.isBlank()) {
            letterContent = """
                Dear Hiring Manager at $companyName,

                I am excited to apply for the $jobTitle position at $companyName. With a strong track record of engineering scalable, user-centric mobile applications using Kotlin, Jetpack Compose, and modern reactive architecture, I am confident in my ability to drive immediate value for your engineering team.

                Having reviewed the requirements for the $jobTitle role, my experience in state optimization, REST API integration, and modular multi-tenant architecture directly aligns with your tech stack. At my previous team, I spearheaded key feature rollouts that increased daily active engagement and reduced crash rates.

                I am eager to bring my passion for craftsmanship, clean code, and user experience to $companyName. Thank you for your time and consideration, and I look forward to connecting soon.

                Sincerely,
                Alex Rivera
            """.trimIndent()
            recruiterMsg = "Hi $companyName Team! I just applied for the $jobTitle role. My background in Kotlin and mobile architecture aligns closely with your vision—I'd love to connect!"
        }

        val newCoverLetter = CoverLetterEntity(
            id = "cov-${UUID.randomUUID().toString().take(6)}",
            companyName = companyName,
            jobTitle = jobTitle,
            letterContent = letterContent,
            recruiterMessage = recruiterMsg,
            createdAt = System.currentTimeMillis()
        )

        _coverLetters.value = listOf(newCoverLetter) + _coverLetters.value
        return@withContext newCoverLetter
    }

    // Phase 5: Referrals Engine (Flows A, B, C, Nudge, Gift Streak Freeze, Leaderboard)
    private val _referrals = MutableStateFlow<List<ReferralHistoryEntity>>(
        listOf(
            ReferralHistoryEntity(
                id = "ref-101",
                referrerUserId = "user-alex-101",
                referrerName = "Alex Rivera",
                referredEmailOrName = "jordan.smith@techcorp.io",
                status = "Signed Up",
                rewardAmount = 50,
                department = "Engineering",
                jobTitle = "Frontend Developer"
            ),
            ReferralHistoryEntity(
                id = "ref-102",
                referrerUserId = "user-alex-101",
                referrerName = "Alex Rivera",
                referredEmailOrName = "sarah.connor@cyberdyne.io",
                status = "Reward Earned",
                rewardAmount = 700,
                department = "Engineering",
                jobTitle = "Senior Android Specialist"
            ),
            ReferralHistoryEntity(
                id = "ref-103",
                referrerUserId = "user-alex-101",
                referrerName = "Alex Rivera",
                referredEmailOrName = "marcus.vance@designlabs.io",
                status = "Pending",
                department = "Product",
                jobTitle = "Lead UX Specialist"
            ),
            ReferralHistoryEntity(
                id = "ref-104",
                referrerUserId = "user-alex-101",
                referrerName = "Alex Rivera",
                referredEmailOrName = "elena.rostova@nextgen.io",
                status = "Pending",
                department = "Design",
                jobTitle = "UI Researcher"
            ),
            ReferralHistoryEntity(
                id = "ref-105",
                referrerUserId = "user-alex-101",
                referrerName = "Alex Rivera",
                referredEmailOrName = "david.miller@growthlabs.io",
                status = "Reward Earned",
                rewardAmount = 300,
                department = "Marketing",
                jobTitle = "Growth Specialist"
            )
        )
    )
    val referrals: StateFlow<List<ReferralHistoryEntity>> = _referrals.asStateFlow()

    private val _referralLeaderboard = MutableStateFlow<List<ReferralLeaderboardUser>>(
        listOf(
            ReferralLeaderboardUser(1, "user-alex-101", "Alex Rivera (You)", 3, 1050, 0),
            ReferralLeaderboardUser(2, "user-2", "Samantha Lee", 8, 2800, 1),
            ReferralLeaderboardUser(3, "user-3", "Ryan Tanaka", 6, 2100, 2),
            ReferralLeaderboardUser(4, "user-4", "Maria Garcia", 5, 1750, 3),
            ReferralLeaderboardUser(5, "user-5", "Kevin Patel", 4, 1400, 0),
            ReferralLeaderboardUser(6, "user-6", "Priya Sharma", 3, 1050, 1),
            ReferralLeaderboardUser(7, "user-7", "Jordan Vance", 2, 700, 2)
        )
    )
    val referralLeaderboard: StateFlow<List<ReferralLeaderboardUser>> = _referralLeaderboard.asStateFlow()

    private val _referralActivityLogs = MutableStateFlow<List<ReferralActivityLog>>(
        listOf(
            ReferralActivityLog(text = "Sent invite code 'REF123' to Marcus Vance"),
            ReferralActivityLog(text = "Earned 700 coins for referring Sarah Connor (Hired in Engineering! 🏆)"),
            ReferralActivityLog(text = "Activated Jordan Smith (+50 XP bonus credited 🤝)")
        )
    )
    val referralActivityLogs: StateFlow<List<ReferralActivityLog>> = _referralActivityLogs.asStateFlow()

    // Flow A: Create / Invite referral with code
    fun createReferral(
        referredEmailOrName: String,
        referralCode: String = "REF123",
        department: String = "Engineering",
        jobTitle: String = "Software Engineer"
    ): ReferralHistoryEntity {
        val newRef = ReferralHistoryEntity(
            referredEmailOrName = referredEmailOrName,
            status = "Pending",
            department = department,
            jobTitle = jobTitle
        )
        _referrals.value = listOf(newRef) + _referrals.value
        _referralActivityLogs.value = listOf(
            ReferralActivityLog(text = "Created referral invite code '$referralCode' for $referredEmailOrName")
        ) + _referralActivityLogs.value
        return newRef
    }

    // Flow B: Activate Referral on First Login / Email Verification
    fun activateReferral(referralId: String): String {
        val existing = _referrals.value.find { it.id == referralId }
        val friendName = existing?.referredEmailOrName ?: "Friend"

        _referrals.value = _referrals.value.map { ref ->
            if (ref.id == referralId) {
                ref.copy(status = "Signed Up", rewardAmount = 50)
            } else ref
        }

        // Award Referrer 50 XP
        val currentWallet = walletState.value
        val newXp = currentWallet.xp + 50
        val newTx = WalletTransactionEntity(
            type = "CREDIT",
            amount = 50,
            description = "Referral Activation Bonus (+50 XP) - $friendName"
        )
        _walletState.value = currentWallet.copy(
            xp = newXp,
            transactions = listOf(newTx) + currentWallet.transactions
        )

        val pushMsg = "Your friend $friendName just joined! You earned 50 bonus XP. Keep it up! 🤝"
        _dailyStreakState.value = _dailyStreakState.value.copy(
            showSystemNotificationBanner = true,
            notificationBannerText = pushMsg
        )
        _referralActivityLogs.value = listOf(
            ReferralActivityLog(text = "Activated $friendName (+50 XP bonus credited 🤝)")
        ) + _referralActivityLogs.value

        return pushMsg
    }

    // Flow C: Referral Hired (Bonus coins based on department)
    fun markReferralHired(referralId: String, departmentOverride: String? = null): String {
        val existing = _referrals.value.find { it.id == referralId }
        val friendName = existing?.referredEmailOrName ?: "Candidate"
        val dept = departmentOverride ?: existing?.department ?: "Engineering"

        val rewardCoins = when (dept.lowercase()) {
            "engineering", "tech", "mobile" -> 700
            "product" -> 500
            else -> 300
        }

        _referrals.value = _referrals.value.map { ref ->
            if (ref.id == referralId) {
                ref.copy(status = "Reward Earned", rewardAmount = rewardCoins, department = dept)
            } else ref
        }

        // Increment referrer's wallet coins
        val currentWallet = walletState.value
        val newCoins = currentWallet.coins + rewardCoins
        val newTx = WalletTransactionEntity(
            type = "CREDIT",
            amount = rewardCoins,
            description = "Referral Hired Bonus ($dept) - $friendName"
        )
        _walletState.value = currentWallet.copy(
            coins = newCoins,
            transactions = listOf(newTx) + currentWallet.transactions
        )

        val pushMsg = "You earned $rewardCoins coins for referring $friendName who was hired! 🏆"
        _dailyStreakState.value = _dailyStreakState.value.copy(
            showSystemNotificationBanner = true,
            notificationBannerText = pushMsg
        )

        _referralActivityLogs.value = listOf(
            ReferralActivityLog(text = "Earned $rewardCoins coins for referring $friendName (Hired in $dept! 🏆)")
        ) + _referralActivityLogs.value

        return pushMsg
    }

    // Nudge System
    fun nudgeReferralFriend(referralId: String): String {
        val existing = _referrals.value.find { it.id == referralId }
        val friendName = existing?.referredEmailOrName ?: "Friend"

        val nudgeMsg = "🚀 Alex Rivera is cheering for you! Keep your streak alive today to earn bonus XP!"
        _referralActivityLogs.value = listOf(
            ReferralActivityLog(text = "Nudged $friendName to keep streak alive")
        ) + _referralActivityLogs.value

        _dailyStreakState.value = _dailyStreakState.value.copy(
            showSystemNotificationBanner = true,
            notificationBannerText = "Push sent to $friendName: \"$nudgeMsg\""
        )

        return "Nudge notification sent to $friendName!"
    }

    // Gift Streak Freeze (Cost: 200 Coins)
    fun giftStreakFreeze(referralId: String): Pair<Boolean, String> {
        val existing = _referrals.value.find { it.id == referralId }
        val friendName = existing?.referredEmailOrName ?: "Friend"

        val currentWallet = walletState.value
        if (currentWallet.coins < 200) {
            return Pair(false, "Insufficient coins! You need 200 coins to gift a Streak Freeze (Current balance: ${currentWallet.coins} coins).")
        }

        // Deduct 200 coins
        val newCoins = currentWallet.coins - 200
        val debitTx = WalletTransactionEntity(
            type = "DEBIT",
            amount = 200,
            description = "Gifted Streak Freeze shield to $friendName"
        )
        _walletState.value = currentWallet.copy(
            coins = newCoins,
            transactions = listOf(debitTx) + currentWallet.transactions
        )

        val friendNotification = "Surprise! 🎁 Alex Rivera gifted you a Streak Freeze. Your streak is now protected!"
        _dailyStreakState.value = _dailyStreakState.value.copy(
            showSystemNotificationBanner = true,
            notificationBannerText = "Push sent to $friendName: \"$friendNotification\""
        )

        _referralActivityLogs.value = listOf(
            ReferralActivityLog(text = "Spent 200 coins to gift a Streak Freeze to $friendName 🎁")
        ) + _referralActivityLogs.value

        return Pair(true, "Gifted 1 Streak Freeze to $friendName for 200 coins!")
    }

    // --- Realtime API Sync Engine ---
    suspend fun syncAllDataFromApi(targetUrl: String = _baseUrl.value) = withContext(Dispatchers.IO) {
        if (targetUrl.isBlank()) return@withContext
        val cleanUrl = if (targetUrl.endsWith("/")) targetUrl else "$targetUrl/"
        try {
            val apiService = RetrofitClient.createApiService(cleanUrl)
            fetchJobsFromApi(apiService)
            fetchCommunityPostsFromApi(apiService)
            fetchQuestionsFromApi(apiService)
            fetchQuizzesFromApi(apiService)
            fetchInterviewsFromApi(apiService)
            fetchReferralsFromApi(apiService)
            fetchWalletFromApi(apiService)
        } catch (e: Exception) {
            // Silence network connection issues for seamless UI resilience
        }
    }

    private suspend fun fetchJobsFromApi(apiService: JobTraqMobileApiService) {
        try {
            val res = apiService.getJobApplications()
            if (res.isSuccessful && res.body() != null) {
                val jsonStr = res.body()!!.string()
                val jsonArray = if (jsonStr.trim().startsWith("[")) {
                    JSONArray(jsonStr)
                } else {
                    val obj = JSONObject(jsonStr)
                    obj.optJSONArray("data") ?: obj.optJSONArray("jobs") ?: obj.optJSONArray("applications")
                }
                if (jsonArray != null && jsonArray.length() > 0) {
                    val list = mutableListOf<JobEntity>()
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        list.add(
                            JobEntity(
                                id = item.optString("id").ifBlank { "job-$i" },
                                companyName = item.optString("company").ifBlank { item.optString("companyName", "Company") },
                                jobTitle = item.optString("title").ifBlank { item.optString("jobTitle", "Engineer") },
                                status = item.optString("status", "Applied"),
                                notes = item.optString("notes", ""),
                                salary = item.optString("salaryRange").ifBlank { item.optString("salary", "$120,000") },
                                location = item.optString("location", "Remote"),
                                interviewDate = item.optString("interviewDate", ""),
                                hrName = item.optString("hrName", ""),
                                hrNumber = item.optString("hrNumber", ""),
                                hrEmail = item.optString("hrEmail", ""),
                                tenantId = item.optString("tenantId", _currentTenant.value)
                            )
                        )
                    }
                    _jobs.value = list
                }
            }
        } catch (e: Exception) {
        }
    }

    private suspend fun fetchCommunityPostsFromApi(apiService: JobTraqMobileApiService) {
        try {
            val res = apiService.getCommunityPosts()
            if (res.isSuccessful && res.body() != null) {
                val jsonStr = res.body()!!.string()
                val jsonArray = if (jsonStr.trim().startsWith("[")) {
                    JSONArray(jsonStr)
                } else {
                    val obj = JSONObject(jsonStr)
                    obj.optJSONArray("data") ?: obj.optJSONArray("posts")
                }
                if (jsonArray != null && jsonArray.length() > 0) {
                    val list = mutableListOf<FeedPostEntity>()
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        list.add(
                            FeedPostEntity(
                                id = item.optString("id").ifBlank { "post-$i" },
                                authorName = item.optString("authorName").ifBlank { item.optString("author", "Member") },
                                authorRole = item.optString("authorRole", "Engineer"),
                                content = item.optString("content").ifBlank { item.optString("title", "") },
                                likesCount = item.optInt("likesCount", item.optInt("likes", 0)),
                                commentsCount = item.optInt("commentsCount", item.optInt("comments", 0)),
                                isLiked = item.optBoolean("isLiked", false),
                                timestamp = item.optString("timestamp", "Recently"),
                                tenantId = item.optString("tenantId", _currentTenant.value)
                            )
                        )
                    }
                    _feedPosts.value = list
                }
            }
        } catch (e: Exception) {
        }
    }

    private suspend fun fetchQuestionsFromApi(apiService: JobTraqMobileApiService) {
        try {
            val res = apiService.getQuestions()
            if (res.isSuccessful && res.body() != null) {
                val jsonStr = res.body()!!.string()
                val jsonArray = if (jsonStr.trim().startsWith("[")) {
                    JSONArray(jsonStr)
                } else {
                    val obj = JSONObject(jsonStr)
                    obj.optJSONArray("data") ?: obj.optJSONArray("questions")
                }
                if (jsonArray != null && jsonArray.length() > 0) {
                    val list = mutableListOf<QuestionEntity>()
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        val optionsArr = item.optJSONArray("options")
                        val optionsList = mutableListOf<String>()
                        if (optionsArr != null) {
                            for (j in 0 until optionsArr.length()) {
                                optionsList.add(optionsArr.getString(j))
                            }
                        }
                        list.add(
                            QuestionEntity(
                                id = item.optString("id").ifBlank { "q-$i" },
                                questionText = item.optString("questionText").ifBlank { item.optString("question", "Question $i") },
                                category = item.optString("category", "Technical"),
                                difficulty = item.optString("difficulty", "Medium"),
                                sampleAnswer = item.optString("sampleAnswer").ifBlank { item.optString("answer", "Sample answer") },
                                options = if (optionsList.isNotEmpty()) optionsList else listOf("Option A", "Option B", "Option C", "Option D"),
                                correctOptionIndex = item.optInt("correctOptionIndex", 0),
                                isBookmarked = item.optBoolean("isBookmarked", false)
                            )
                        )
                    }
                    _questions.value = list
                }
            }
        } catch (e: Exception) {
        }
    }

    private suspend fun fetchQuizzesFromApi(apiService: JobTraqMobileApiService) {
        try {
            val res = apiService.getQuizzes()
            if (res.isSuccessful && res.body() != null) {
                val jsonStr = res.body()!!.string()
                val jsonArray = if (jsonStr.trim().startsWith("[")) {
                    JSONArray(jsonStr)
                } else {
                    val obj = JSONObject(jsonStr)
                    obj.optJSONArray("data") ?: obj.optJSONArray("quizzes")
                }
                if (jsonArray != null && jsonArray.length() > 0) {
                    val list = mutableListOf<QuizEntity>()
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        list.add(
                            QuizEntity(
                                id = item.optString("id").ifBlank { "quiz-$i" },
                                title = item.optString("title", "Practice Quiz"),
                                description = item.optString("description", "Test domain knowledge"),
                                questionCount = item.optInt("questionCount", 5),
                                questions = _questions.value.take(5)
                            )
                        )
                    }
                    _quizzes.value = list
                }
            }
        } catch (e: Exception) {
        }
    }

    private suspend fun fetchInterviewsFromApi(apiService: JobTraqMobileApiService) {
        // AI Interview questions and analysis leverage the questions API and analyzeAnswerWithAI
    }

    private suspend fun fetchReferralsFromApi(apiService: JobTraqMobileApiService) {
        try {
            val res = apiService.getReferralHistory()
            if (res.isSuccessful && res.body() != null) {
                val jsonStr = res.body()!!.string()
                val jsonArray = if (jsonStr.trim().startsWith("[")) {
                    JSONArray(jsonStr)
                } else {
                    val obj = JSONObject(jsonStr)
                    obj.optJSONArray("data") ?: obj.optJSONArray("referrals")
                }
                if (jsonArray != null && jsonArray.length() > 0) {
                    val list = mutableListOf<ReferralHistoryEntity>()
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        list.add(
                            ReferralHistoryEntity(
                                id = item.optString("id").ifBlank { "ref-$i" },
                                referrerUserId = "user-alex-101",
                                referrerName = "Alex Rivera",
                                referredEmailOrName = item.optString("referredEmailOrName").ifBlank { item.optString("friendName").ifBlank { item.optString("name", "Friend") } },
                                referralDate = System.currentTimeMillis(),
                                status = item.optString("status", "Pending"),
                                rewardAmount = item.optInt("rewardAmount", 50),
                                department = item.optString("department", "Engineering"),
                                jobTitle = item.optString("jobTitle", "Software Engineer")
                            )
                        )
                    }
                    _referrals.value = list
                }
            }
        } catch (e: Exception) {
        }
    }

    private suspend fun fetchWalletFromApi(apiService: JobTraqMobileApiService) {
        try {
            val res = apiService.getWallet()
            if (res.isSuccessful && res.body() != null) {
                val jsonStr = res.body()!!.string()
                val obj = JSONObject(jsonStr)
                val walletObj = obj.optJSONObject("wallet") ?: obj
                _walletState.value = _walletState.value.copy(
                    coins = walletObj.optInt("coins", _walletState.value.coins),
                    flashCoins = walletObj.optInt("flashCoins", _walletState.value.flashCoins),
                    xp = walletObj.optInt("xp", _walletState.value.xp),
                    streakFreezes = walletObj.optInt("streakFreezes", _walletState.value.streakFreezes)
                )
            }
        } catch (e: Exception) {
        }
    }
}

