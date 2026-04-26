package com.phireader.ui.screens.config

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Slider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.phireader.domain.model.Book
import com.phireader.domain.repository.ReadingRepository

@Composable
fun ConfigScreen(
    repository: ReadingRepository,
    bookId: String,
    onStartReading: (startPage: Int, wpm: Int) -> Unit,
    onBack: () -> Unit
) {
    val viewModel = remember { ConfigViewModel(repository, bookId) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val book by viewModel.book.collectAsState()
    val preferences by viewModel.preferences.collectAsState()
    var wpm by remember { mutableStateOf(preferences.lastWpm.coerceIn(1, 1000)) }
    var pageText by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(preferences.highlightColor) }

    LaunchedEffect(preferences) {
        wpm = preferences.lastWpm.coerceIn(1, 1000)
        selectedColor = preferences.highlightColor
    }

    val colorOptions = listOf("#FF0000", "#00FF00", "#00B0FF", "#FFC107", "#FFFFFF")

    Surface(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            TopAppBar(title = { Text("Reading Configuration") }, navigationIcon = null)
            book?.let {
                Text("Book: ${it.fileName}", style = MaterialTheme.typography.h6)
                Text("Continue from last position or enter page number.", style = MaterialTheme.typography.body2)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("WPM", modifier = Modifier.padding(top = 8.dp))
                    Text(wpm.toString(), style = MaterialTheme.typography.subtitle1)
                }
                Slider(
                    value = wpm.toFloat(),
                    onValueChange = { wpm = it.toInt() },
                    valueRange = 1f..1000f,
                    steps = 0
                )
                TextField(
                    value = pageText,
                    onValueChange = { pageText = it.filter { char -> char.isDigit() } },
                    label = { Text("Continue (leave blank) or enter page number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Highlight color", style = MaterialTheme.typography.subtitle1)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    colorOptions.forEach { colorHex ->
                        val color = androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(colorHex))
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(color)
                                .clickable { selectedColor = colorHex }
                                .padding(4.dp)
                        ) {
                            if (selectedColor == colorHex) {
                                Text("✓", color = Color.Black, modifier = Modifier.align(Alignment.Center))
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        val pageNumber = pageText.toIntOrNull() ?: -1
                        scope.launch {
                            repository.updatePreferences(wpm, selectedColor)
                            onStartReading(pageNumber, wpm)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Next")
                }
            } ?: Text("Loading book data…", style = MaterialTheme.typography.body1)
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back")
            }
        }
    }
}
