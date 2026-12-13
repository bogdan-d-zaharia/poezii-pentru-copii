package live.vitalist.poeziipentrucopii.features.poems.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository
import live.vitalist.poeziipentrucopii.features.poems.domain.PoemDetail
import live.vitalist.poeziipentrucopii.ui.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoemScreen(
    poemId: String,
    repository: PoemRepository,
    onBack: () -> Unit,
) {
    var detail by remember(poemId) { mutableStateOf<PoemDetail?>(null) }
    var isLoading by remember(poemId) { mutableStateOf(true) }

    LaunchedEffect(poemId) {
        isLoading = true
        detail = runCatching { repository.getPoemDetail(poemId) }.getOrNull()
        isLoading = false
    }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.DarkSurface),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = AppColors.Accent)
        }
        return
    }

    val loaded = detail
    if (loaded == null) {
        PoemUnavailableScreen(onBack = onBack)
        return
    }

    val header = loaded.header
    val content = loaded.content
    val verses = remember(content.poem) {
        content.poem.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }
    var activeIndex by remember(poemId) { mutableIntStateOf(0) }
    var highlightedWordCount by remember(poemId) { mutableIntStateOf(0) }
    var playTrigger by remember(poemId) { mutableIntStateOf(0) }
    var isSpeaking by remember(poemId) { mutableStateOf(false) }
    var isListening by remember(poemId) { mutableStateOf(false) }

    val favoriteIds by repository.favoriteIds.collectAsState()
    val isFavorite = favoriteIds.contains(header.poemId)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveErrorText = stringResource(R.string.favorites_save_error)

    LaunchedEffect(activeIndex, playTrigger, verses) {
        if (activeIndex >= verses.size || isListening) {
            isSpeaking = false
            return@LaunchedEffect
        }
        val wordsCount = verses[activeIndex].split(" ").size
        highlightedWordCount = 0
        isSpeaking = true
        delay(220)
        for (w in 1..wordsCount) {
            highlightedWordCount = w
            delay(360)
        }
        delay(280)
        isSpeaking = false
    }

    val hintText = when {
        isListening -> stringResource(R.string.hint_listening_mic)
        isSpeaking -> stringResource(R.string.hint_listening_verse)
        activeIndex >= verses.size -> stringResource(R.string.hint_stanza_done)
        else -> stringResource(R.string.hint_speak_verse)
    }

    Scaffold(
        containerColor = AppColors.DarkSurface,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            PoemImage(imageKey = content.backgroundImageUrl ?: header.imageUrl)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to AppColors.DarkSurface.copy(alpha = 0.45f),
                            0.5f to AppColors.DarkSurface.copy(alpha = 0.75f),
                            1f to AppColors.DarkSurface.copy(alpha = 0.90f),
                        ),
                    ),
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(AppColors.DarkSurfaceContainerHigh.copy(alpha = 0.8f)),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back),
                            tint = AppColors.DarkOnSurface,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = header.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = AppColors.DarkOnSurface,
                            textAlign = TextAlign.Center,
                        )
                        VerseProgressDots(
                            totalVerses = verses.size.coerceAtMost(12),
                            activeIndex = activeIndex,
                        )
                    }

                    IconButton(
                        onClick = {
                            scope.launch {
                                try {
                                    if (isFavorite) {
                                        repository.removeFavorite(header.poemId)
                                    } else {
                                        repository.addFavorite(header.poemId)
                                    }
                                } catch (_: Exception) {
                                    snackbarHostState.showSnackbar(saveErrorText)
                                }
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(AppColors.DarkSurfaceContainerHigh.copy(alpha = 0.8f)),
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline,
                            ),
                            contentDescription = stringResource(
                                if (isFavorite) R.string.remove_from_favorites else R.string.add_to_favorites,
                            ),
                            tint = if (isFavorite) AppColors.Accent else AppColors.DarkOnSurface,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 448.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        verses.forEachIndexed { idx, line ->
                            VerseText(
                                line = line,
                                index = idx,
                                activeIndex = activeIndex,
                                highlightedWordCount = highlightedWordCount,
                            )
                        }
                    }
                }

                PoemPracticeDock(
                    hintText = hintText,
                    isSpeaking = isSpeaking,
                    isListening = isListening,
                    onRepeat = {
                        if (activeIndex >= verses.size) activeIndex = 0
                        playTrigger += 1
                    },
                    onMicClick = {
                        if (isListening) return@PoemPracticeDock
                        scope.launch {
                            isSpeaking = false
                            isListening = true
                            delay(1100)
                            isListening = false
                            if (activeIndex < verses.size - 1) {
                                activeIndex += 1
                            } else {
                                activeIndex = verses.size
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun VerseText(
    line: String,
    index: Int,
    activeIndex: Int,
    highlightedWordCount: Int,
) {
    val baseStyle = MaterialTheme.typography.bodyLarge
    if (index < activeIndex) {
        Text(
            text = line,
            style = baseStyle,
            color = AppColors.VerseRead,
            textAlign = TextAlign.Center,
        )
        return
    }
    if (index > activeIndex) {
        Text(
            text = line,
            style = baseStyle,
            color = AppColors.VerseUnread,
            textAlign = TextAlign.Center,
        )
        return
    }
    val words = line.split(" ")
    val annotated = buildAnnotatedString {
        words.forEachIndexed { wIdx, word ->
            val isLit = wIdx < highlightedWordCount
            val style = SpanStyle(
                color = if (isLit) AppColors.VerseActive else AppColors.VerseUnread,
                shadow = if (isLit) Shadow(AppColors.Accent.copy(alpha = 0.55f), blurRadius = 18f) else null,
            )
            withStyle(style) {
                append(if (wIdx < words.lastIndex) "$word " else word)
            }
        }
    }
    Text(
        text = annotated,
        style = baseStyle,
        textAlign = TextAlign.Center,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PoemUnavailableScreen(onBack: () -> Unit) {
    Scaffold(
        containerColor = AppColors.DarkSurface,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.poem_unavailable)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringResource(R.string.poem_content_error))
        }
    }
}
