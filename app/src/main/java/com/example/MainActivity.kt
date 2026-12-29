package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.CoachingViewModel
import com.example.ui.OverlayScreen
import com.example.ui.screens.AdminShell
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.screens.PracticeQuizScreen
import com.example.ui.screens.StudentShell
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.IdealPathTheme
import com.example.util.NotificationHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.ensureChannel(this)
        enableEdgeToEdge()
        setContent {
            val viewModel: CoachingViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = state.darkModeOverride ?: isSystemInDarkTheme()
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(Unit) {
                viewModel.snackbar.collect { message ->
                    snackbarHostState.showSnackbar(message)
                }
            }

            IdealPathTheme(darkTheme = darkTheme) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!state.isReady) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (state.currentUser == null) {
                        AuthScreen(state = state, viewModel = viewModel)
                    } else {
                        val overlay = state.activeOverlay
                        Crossfade(targetState = overlay, label = "root_navigation") { screen ->
                            when (screen) {
                                is OverlayScreen.SubjectDetail -> SubjectDetailScreen(
                                    subjectId = screen.subjectId,
                                    state = state,
                                    viewModel = viewModel,
                                )
                                is OverlayScreen.LiveRoom -> LiveRoomScreen(
                                    liveClassId = screen.liveClassId,
                                    state = state,
                                    viewModel = viewModel,
                                )
                                is OverlayScreen.VideoPlayer -> VideoPlayerScreen(
                                    video = screen.recordedClass,
                                    state = state,
                                    viewModel = viewModel,
                                )
                                is OverlayScreen.PdfViewer -> PdfViewerScreen(
                                    material = screen.material,
                                    state = state,
                                    viewModel = viewModel,
                                )
                                is OverlayScreen.PracticeQuiz -> PracticeQuizScreen(
                                    subjectId = screen.subjectId,
                                    chapterName = screen.chapterName,
                                    state = state,
                                    viewModel = viewModel,
                                )
                                null -> {
                                    if (state.isAdmin) {
                                        AdminShell(state = state, viewModel = viewModel, isDarkTheme = darkTheme)
                                    } else {
                                        StudentShell(state = state, viewModel = viewModel, isDarkTheme = darkTheme)
                                    }
                                }
                            }
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 84.dp, start = 16.dp, end = 16.dp),
                    )
                }
            }
        }
    }
}
