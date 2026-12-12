package live.vitalist.poeziipentrucopii.features.poems.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import live.vitalist.poeziipentrucopii.R
import live.vitalist.poeziipentrucopii.features.poems.data.PoemRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoemScreen(
    poemId: String,
    repository: PoemRepository,
    onBack: () -> Unit,
) {
    val poemData = remember(poemId) {
        runCatching {
            repository.getHeader(poemId) to repository.getContent(poemId)
        }.getOrNull()
    }

    if (poemData == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = stringResource(R.string.poem_unavailable)) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.back),
                                tint = MaterialTheme.colorScheme.onSurface,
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
        return
    }

    val (header, content) = poemData
    val favoriteIds by repository.favoriteIds.collectAsState()
    val isFavorite = favoriteIds.contains(header.poemId)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    val saveErrorText = stringResource(R.string.favorites_save_error)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val coverHeight = (maxWidth * 0.85f).coerceIn(280.dp, 420.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(coverHeight),
                ) {
                    PoemCover(header = header, expanded = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.background(Color(0x59000000), CircleShape),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.back),
                                tint = Color.White,
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(
                            enabled = !saving,
                            onClick = {
                                scope.launch {
                                    saving = true
                                    try {
                                        if (isFavorite) {
                                            repository.removeFavorite(header.poemId)
                                        } else {
                                            repository.addFavorite(header.poemId)
                                        }
                                    } catch (_: Exception) {
                                        snackbarHostState.showSnackbar(saveErrorText)
                                    } finally {
                                        saving = false
                                    }
                                }
                            },
                            modifier = Modifier.background(Color(0x59000000), CircleShape),
                        ) {
                            if (saving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White,
                                )
                            } else {
                                Icon(
                                    painter = painterResource(
                                        id = if (isFavorite) {
                                            R.drawable.ic_star_filled
                                        } else {
                                            R.drawable.ic_star_outline
                                        },
                                    ),
                                    contentDescription = stringResource(
                                        if (isFavorite) {
                                            R.string.remove_from_favorites
                                        } else {
                                            R.string.add_to_favorites
                                        },
                                    ),
                                    tint = Color.White,
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp),
                ) {
                    SelectionContainer {
                        Text(
                            text = content.poem,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 20.sp,
                                lineHeight = 34.sp,
                            ),
                        )
                    }
                    val source = header.source?.trim()
                    if (!source.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = stringResource(R.string.source_label, source),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}
