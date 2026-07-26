package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.JobEntity
import com.example.data.JobTraqRepository
import com.example.data.UserEntity
import com.example.ui.components.JobTraqBottomNav
import com.example.ui.components.JobTraqTab
import com.example.ui.components.JobTraqTopBar
import com.example.ui.components.HeadsUpNotificationBanner
import kotlinx.coroutines.launch

import com.example.data.AppEnvironment

@Composable
fun JobTraqMainContainer(
    user: UserEntity,
    darkThemeOverride: Boolean,
    isEditModalOpen: Boolean,
    onLogout: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenEditModal: () -> Unit,
    onCloseEditModal: () -> Unit,
    onSaveProfile: (String, String, Int) -> Unit,
    onReplayOnboarding: (() -> Unit)? = null,
    initialTenant: String = "platform",
    activeEnvironment: AppEnvironment = AppEnvironment.DEV,
    onEnvironmentSelected: (AppEnvironment) -> Unit = {},
    baseUrl: String = AppEnvironment.DEV.defaultBaseUrl,
    repository: JobTraqRepository = remember { JobTraqRepository() }
) {
    var selectedTab by remember { mutableStateOf(JobTraqTab.PIPELINE) }
    var isQuizActive by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(initialTenant, baseUrl, activeEnvironment) {
        if (initialTenant.isNotBlank()) {
            repository.setTenant(initialTenant)
        }
        repository.setEnvironment(activeEnvironment)
        if (baseUrl.isNotBlank()) {
            repository.setBaseUrl(baseUrl)
            if (activeEnvironment != AppEnvironment.TEST) {
                repository.syncAllDataFromApi(baseUrl)
            }
        }
    }

    val currentTenant by repository.currentTenant.collectAsStateWithLifecycle()
    val currentRole by repository.currentRole.collectAsStateWithLifecycle()
    val currentLanguage by repository.currentLanguage.collectAsStateWithLifecycle()

    val jobs by repository.jobs.collectAsStateWithLifecycle()
    val questions by repository.questions.collectAsStateWithLifecycle()
    val quizzes by repository.quizzes.collectAsStateWithLifecycle()
    val recentQuizResults by repository.recentQuizResults.collectAsStateWithLifecycle()
    val feedPosts by repository.feedPosts.collectAsStateWithLifecycle()
    val walletState by repository.walletState.collectAsStateWithLifecycle()
    val resumes by repository.resumes.collectAsStateWithLifecycle()
    val offers by repository.offers.collectAsStateWithLifecycle()
    val alumniMentors by repository.alumniMentors.collectAsStateWithLifecycle()
    val coverLetters by repository.coverLetters.collectAsStateWithLifecycle()
    val challenges by repository.challenges.collectAsStateWithLifecycle()
    val attempts by repository.attempts.collectAsStateWithLifecycle()
    val dailyStreakState by repository.dailyStreakState.collectAsStateWithLifecycle()
    val resumeScanHistory by repository.resumeScanHistory.collectAsStateWithLifecycle()
    val referrals by repository.referrals.collectAsStateWithLifecycle()
    val referralLeaderboard by repository.referralLeaderboard.collectAsStateWithLifecycle()
    val referralActivityLogs by repository.referralActivityLogs.collectAsStateWithLifecycle()

    var isSettingsScreenOpen by remember { mutableStateOf(false) }
    var isReferralsScreenOpen by remember { mutableStateOf(false) }

    LaunchedEffect(selectedTab) {
        if (selectedTab != JobTraqTab.PREP_HUB) {
            isQuizActive = false
        }
    }

    fun showToast(msg: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (!isQuizActive && !isSettingsScreenOpen && !isReferralsScreenOpen) {
                JobTraqTopBar(
                    currentLanguage = currentLanguage,
                    activeEnvironment = activeEnvironment,
                    onOpenSettings = { isSettingsScreenOpen = true }
                )
            }
        },
        bottomBar = {
            if (!isQuizActive && !isSettingsScreenOpen && !isReferralsScreenOpen) {
                JobTraqBottomNav(
                    selectedTab = selectedTab,
                    currentLanguage = currentLanguage,
                    onTabSelected = { selectedTab = it }
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isQuizActive || isSettingsScreenOpen || isReferralsScreenOpen) PaddingValues(0.dp) else innerPadding)
        ) {
            if (isSettingsScreenOpen) {
                SettingsScreen(
                    currentTenant = currentTenant,
                    currentRole = currentRole,
                    currentLanguage = currentLanguage,
                    currentEnvironment = activeEnvironment,
                    onTenantSelected = { repository.setTenant(it) },
                    onRoleSelected = { repository.setRole(it) },
                    onLanguageSelected = { repository.setLanguage(it) },
                    onEnvironmentSelected = {
                        onEnvironmentSelected(it)
                        repository.setEnvironment(it)
                    },
                    darkThemeOverride = darkThemeOverride,
                    onToggleTheme = onToggleTheme,
                    onReplayOnboarding = onReplayOnboarding,
                    onBack = { isSettingsScreenOpen = false }
                )
            } else if (isReferralsScreenOpen) {
                Phase5ReferralsScreen(
                    referrals = referrals,
                    leaderboard = referralLeaderboard,
                    activityLogs = referralActivityLogs,
                    walletState = walletState,
                    onCreateReferral = { email, code, dept ->
                        repository.createReferral(email, code, dept)
                    },
                    onActivateReferral = { id ->
                        repository.activateReferral(id)
                    },
                    onMarkReferralHired = { id, dept ->
                        repository.markReferralHired(id, dept)
                    },
                    onNudgeReferralFriend = { id ->
                        repository.nudgeReferralFriend(id)
                    },
                    onGiftStreakFreeze = { id ->
                        repository.giftStreakFreeze(id)
                    },
                    onShowToast = { showToast(it) },
                    onBack = { isReferralsScreenOpen = false }
                )
            } else {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "JobTraqTabTransition"
                ) { tab ->
                    when (tab) {
                        JobTraqTab.PIPELINE -> {
                            Phase1JobTrackerScreen(
                                jobs = jobs,
                                offers = offers,
                                currentTenant = currentTenant,
                                currentLanguage = currentLanguage,
                                recentQuizResults = recentQuizResults,
                                onAddJob = { newJob ->
                                    repository.addJob(newJob)
                                    showToast("Job application saved!")
                                },
                                onUpdateStatus = { id, status ->
                                    repository.updateJobStatus(id, status)
                                    showToast("Status updated to '$status'")
                                },
                                onDeleteJob = { id ->
                                    repository.deleteJob(id)
                                    showToast("Job deleted from pipeline.")
                                },
                                onScheduleReminder = { company ->
                                    showToast("Reminder scheduled for $company interview!")
                                },
                                onAddOffer = { offer ->
                                    repository.addOffer(offer)
                                    showToast("Offer for ${offer.companyName} added!")
                                },
                                onDeleteOffer = { id ->
                                    repository.deleteOffer(id)
                                    showToast("Offer removed.")
                                }
                            )
                        }

                        JobTraqTab.PREP_HUB -> {
                            Phase2InterviewPrepScreen(
                                questions = questions,
                                quizzes = quizzes,
                                currentLanguage = currentLanguage,
                                recentQuizResults = recentQuizResults,
                                challenges = challenges,
                                attempts = attempts,
                                dailyStreakState = dailyStreakState,
                                onCompleteDailyChallenge = { xp -> repository.completeDailyChallenge(xp) },
                                onUpdateNotificationSettings = { enabled, time, freq, sound, vibrate ->
                                    repository.updateNotificationSettings(enabled, time, freq, sound, vibrate)
                                },
                                onTriggerTestNotification = { repository.triggerTestNotification() },
                                onSaveQuizResult = { repository.saveQuizResult(it) },
                                onToggleBookmark = { id -> repository.toggleBookmark(id) },
                                onCreateQuiz = { title, desc, qList ->
                                    repository.createQuiz(title, desc, qList)
                                    showToast("Custom quiz '$title' created!")
                                },
                                onCreateChallenge = { result, creator, friends ->
                                    val chal = repository.createQuizChallenge(result, creator, friends)
                                    showToast("Multiplayer Challenge code ${chal.code} generated!")
                                    chal
                                },
                                onSubmitAttempt = { code, participant, score, correct, total, duration ->
                                    val att = repository.submitQuizAttempt(code, participant, score, correct, total, duration)
                                    att
                                },
                                onAnalyzeAnswerWithAI = { qText, aText ->
                                    repository.analyzeAnswerWithAI(qText, aText)
                                },
                                onQuizStateChanged = { active -> isQuizActive = active },
                                onShareToCommunity = { text -> repository.addFeedPost(text, user.fullName) },
                                onShowToast = { showToast(it) }
                            )
                        }

                        JobTraqTab.COMMUNITY -> {
                            Phase3CommunityScreen(
                                feedPosts = feedPosts,
                                walletState = walletState,
                                alumniMentors = alumniMentors,
                                currentTenant = currentTenant,
                                onAddPost = { text -> repository.addFeedPost(text, user.fullName) },
                                onToggleLike = { id -> repository.toggleLikePost(id) },
                                onAddComment = { id, comment -> repository.addCommentToPost(id, comment) },
                                onShowToast = { showToast(it) }
                            )
                        }

                        JobTraqTab.TOOLS -> {
                            Phase4AdvancedToolsScreen(
                                resumes = resumes,
                                scanHistory = resumeScanHistory,
                                coverLetters = coverLetters,
                                onAddResume = { title, role, content ->
                                    repository.addResume(title, role, content)
                                    showToast("Resume '$title' saved!")
                                },
                                onAnalyzeResume = { resId, jd ->
                                    repository.analyzeResumeWithAI(resId, jd)
                                },
                                onGenerateCoverLetter = { comp, title, jd, resText ->
                                    repository.generateCoverLetterWithAI(comp, title, jd, resText)
                                },
                                onShowToast = { showToast(it) }
                            )
                        }

                        JobTraqTab.REFERRALS -> {
                            Phase5ReferralsScreen(
                                referrals = referrals,
                                leaderboard = referralLeaderboard,
                                activityLogs = referralActivityLogs,
                                walletState = walletState,
                                onCreateReferral = { email, code, dept ->
                                    repository.createReferral(email, code, dept)
                                },
                                onActivateReferral = { id ->
                                    repository.activateReferral(id)
                                },
                                onMarkReferralHired = { id, dept ->
                                    repository.markReferralHired(id, dept)
                                },
                                onNudgeReferralFriend = { id ->
                                    repository.nudgeReferralFriend(id)
                                },
                                onGiftStreakFreeze = { id ->
                                    repository.giftStreakFreeze(id)
                                },
                                onShowToast = { showToast(it) }
                            )
                        }


                        JobTraqTab.PROFILE -> {
                            ProfileDashboardScreen(
                                user = user,
                                darkThemeOverride = darkThemeOverride,
                                isEditModalOpen = isEditModalOpen,
                                onLogout = onLogout,
                                onToggleTheme = onToggleTheme,
                                onOpenEditModal = onOpenEditModal,
                                onCloseEditModal = onCloseEditModal,
                                onSaveProfile = onSaveProfile,
                                currentTenant = currentTenant,
                                currentRole = currentRole,
                                currentLanguage = currentLanguage,
                                onTenantSelected = { repository.setTenant(it) },
                                onRoleSelected = { repository.setRole(it) },
                                onLanguageSelected = { repository.setLanguage(it) },
                                onOpenSettings = { isSettingsScreenOpen = true },
                                onOpenReferrals = { isReferralsScreenOpen = true },
                                onReplayOnboarding = onReplayOnboarding
                            )
                        }
                    }
                }
            }

            if (dailyStreakState.showSystemNotificationBanner) {
                HeadsUpNotificationBanner(
                    text = dailyStreakState.notificationBannerText,
                    onActionClick = {
                        selectedTab = JobTraqTab.PREP_HUB
                    },
                    onDismiss = {
                        repository.dismissNotificationBanner()
                    }
                )
            }
        }
    }
}
