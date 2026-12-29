package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.RecordedClassEntity
import com.example.data.local.StudyMaterialEntity
import com.example.data.model.BiharBoardCurriculum
import com.example.data.model.MaterialCategories
import com.example.data.model.tr
import com.example.ui.CoachingUiState
import com.example.ui.CoachingViewModel
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.formatMillis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(
    video: RecordedClassEntity,
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    BackHandler { viewModel.popOverlay() }
    val lang = state.language
    val context = LocalContext.current
    val subject = BiharBoardCurriculum.byId(video.subjectId)

    var resumePositionMs by remember { mutableStateOf(0L) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var isPlayableLocal by remember { mutableStateOf(video.videoUri.startsWith("content://") || video.videoUri.endsWith(".mp4", true)) }

    LaunchedEffect(video.id) {
        resumePositionMs = viewModel.getSavedVideoPosition(video.id)
    }

    // Periodically persist playback position so students can resume later
    LaunchedEffect(videoViewRef) {
        val vv = videoViewRef ?: return@LaunchedEffect
        while (isActive) {
            delay(4000L)
            if (vv.isPlaying && vv.duration > 0) {
                viewModel.saveVideoPosition(video.id, vv.currentPosition.toLong(), vv.duration.toLong())
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            videoViewRef?.let { vv ->
                if (vv.duration > 0) {
                    viewModel.saveVideoPosition(video.id, vv.currentPosition.toLong(), vv.duration.toLong())
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = viewModel::popOverlay) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(video.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (video.videoUri.isNotBlank() && isPlayableLocal) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Black, RoundedCornerShape(16.dp)),
                ) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                val controller = MediaController(ctx)
                                controller.setAnchorView(this)
                                setMediaController(controller)
                                setVideoURI(Uri.parse(video.videoUri))
                                setOnPreparedListener { mp ->
                                    if (resumePositionMs > 1500L && resumePositionMs < mp.duration) {
                                        seekTo(resumePositionMs.toInt())
                                    }
                                    start()
                                }
                                setOnErrorListener { _, _, _ ->
                                    isPlayableLocal = false
                                    true
                                }
                                videoViewRef = this
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                EmptyStateBox(
                    icon = Icons.Rounded.PlayCircle,
                    title = if (video.videoUri.isBlank()) {
                        tr(lang, "Recording Archived", "रिकॉर्डिंग सहेजी गई")
                    } else {
                        tr(lang, "External Video Stream", "बाहरी वीडियो लिंक")
                    },
                    description = if (video.videoUri.isBlank()) {
                        tr(
                            lang,
                            "Attach an MP4 file or HTTPS stream URL in Admin Content Manager to play inline.",
                            "वीडियो चलाने के लिए एडमिन पैनल से MP4 फ़ाइल या स्ट्रीम लिंक जोड़ें।",
                        )
                    } else {
                        video.videoUri
                    },
                )
            }

            if (video.videoUri.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.videoUri)).apply {
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(intent)
                        }.onFailure {
                            viewModel.showMessage(tr(lang, "No app available to open this video.", "वीडियो खोलने हेतु उपयुक्त ऐप नहीं मिला।"))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.OpenInNew, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr(lang, "Open in External Player / Browser", "बाहरी प्लेयर में खोलें"))
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(video.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${subject.displayName(lang)} • ${video.chapterName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (resumePositionMs > 1500L) {
                        Text(
                            tr(
                                lang,
                                "Resumed from ${formatMillis(resumePositionMs)}",
                                "${formatMillis(resumePositionMs)} से जारी रखा गया",
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    if (video.description.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(video.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerScreen(
    material: StudyMaterialEntity,
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    BackHandler { viewModel.popOverlay() }
    val lang = state.language
    val context = LocalContext.current
    val subject = BiharBoardCurriculum.byId(material.subjectId)

    var pages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var loading by remember { mutableStateOf(material.fileUri.startsWith("content://")) }
    var renderError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(material.fileUri) {
        if (material.fileUri.startsWith("content://")) {
            loading = true
            renderError = null
            withContext(Dispatchers.IO) {
                runCatching {
                    val uri = Uri.parse(material.fileUri)
                    context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            val maxPages = renderer.pageCount.coerceAtMost(15)
                            val rendered = mutableListOf<Bitmap>()
                            for (i in 0 until maxPages) {
                                renderer.openPage(i).use { page ->
                                    val targetW = 1080
                                    val targetH = ((page.height.toFloat() / page.width.toFloat()) * targetW).toInt()
                                        .coerceAtLeast(100)
                                    val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                                    bmp.eraseColor(android.graphics.Color.WHITE)
                                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    rendered.add(bmp)
                                }
                            }
                            rendered
                        }
                    } ?: emptyList()
                }.onSuccess { pages = it }
                    .onFailure { renderError = it.message ?: "Unable to render PDF" }
            }
            loading = false
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = viewModel::popOverlay) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(material.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            "${subject.displayName(lang)} • ${MaterialCategories.label(material.category, lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    if (material.fileUri.isNotBlank()) {
                        IconButton(onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, Uri.parse(material.fileUri))
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share PDF"))
                            }
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share PDF")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (pages.isNotEmpty()) {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(pages) { index, bitmap ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "PDF page ${index + 1}",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Text(
                                    tr(lang, "Page ${index + 1} / ${pages.size}", "पृष्ठ ${index + 1} / ${pages.size}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(8.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    EmptyStateBox(
                        icon = Icons.Rounded.Description,
                        title = material.title,
                        description = renderError ?: if (material.fileUri.isBlank()) {
                            tr(
                                lang,
                                "Syllabus guide entry. Upload a PDF file in Admin Content Manager to preview pages here.",
                                "पाठ्यक्रम मार्गदर्शिका। पृष्ठ देखने के लिए एडमिन पैनल से PDF अपलोड करें।",
                            )
                        } else {
                            material.fileUri
                        },
                    )
                    if (material.fileUri.isNotBlank()) {
                        Button(
                            onClick = {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(material.fileUri)).apply {
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(intent)
                                }.onFailure {
                                    viewModel.showMessage(tr(lang, "No PDF viewer app installed.", "PDF व्यूअर ऐप उपलब्ध नहीं है।"))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.OpenInNew, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr(lang, "Open / Download PDF", "PDF खोलें / डाउनलोड करें"))
                        }
                    }
                }
            }
        }
    }
}
