package com.phireader.ui.screens.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phireader.domain.repository.ReadingRepository

@Composable
fun ReaderScreen(
    repository: ReadingRepository,
    bookId: String,
    startPage: Int,
    initialWpm: Int,
    onBack: () -> Unit
) {
    val viewModel = remember { ReaderViewModel(repository, bookId, startPage, initialWpm) }
    val currentWord by viewModel.currentWord.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val textSize by viewModel.textSize.collectAsState()
    val highlightColor by viewModel.highlightColor.collectAsState()

    LaunchedEffect(isPlaying) {
        if (!isPlaying) {
            viewModel.saveProgress()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.saveProgress()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { viewModel.togglePlayPause() }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text("", color = Color.White) },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(12.dp)
                            .clickable(enabled = !isPlaying) { onBack() }
                    )
                },
                actions = {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(12.dp)
                            .clickable(enabled = !isPlaying) { viewModel.next() }
                    )
                },
                backgroundColor = Color.Black,
                elevation = 0.dp
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val displayColor = try {
                    Color(android.graphics.Color.parseColor(highlightColor))
                } catch (_: Exception) {
                    Color.Red
                }
                Text(
                    text = highlightWord(currentWord, displayColor),
                    style = MaterialTheme.typography.h3.copy(
                        color = Color.White,
                        fontSize = textSize.sp,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(onClick = { viewModel.togglePlayPause() }, modifier = Modifier.size(96.dp)) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Start",
                        tint = Color.White
                    )
                }
                Slider(
                    value = textSize,
                    onValueChange = { if (!isPlaying) viewModel.setTextSize(it) },
                    valueRange = 24f..84f,
                    enabled = !isPlaying,
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun highlightWord(word: String, highlightColor: Color) = buildAnnotatedString {
    if (word.length <= 1) {
        withStyle(style = SpanStyle(color = highlightColor)) { append(word) }
    } else {
        append(word[0])
        withStyle(style = SpanStyle(color = highlightColor)) { append(word[1]) }
        append(word.substring(2))
    }
}
