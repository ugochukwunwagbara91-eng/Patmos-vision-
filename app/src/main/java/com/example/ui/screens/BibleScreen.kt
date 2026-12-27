package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.BibleVerseEntity
import com.example.data.db.SceneEntity
import com.example.data.model.ContentLabel
import com.example.ui.PatmosViewModel
import com.example.ui.components.ContentTypeBadge

@Composable
fun BibleScreen(
    viewModel: PatmosViewModel,
    onEditNewScene: (Long) -> Unit
) {
    val context = LocalContext.current
    val books by viewModel.books.collectAsStateWithLifecycle()
    val meta by viewModel.journeyMeta.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()

    var testamentFilter by rememberSaveable { mutableStateOf("NT") }
    var selectedBookName by rememberSaveable { mutableStateOf("Revelation") }
    var selectedChapter by rememberSaveable { mutableIntStateOf(1) }
    var showBookMenu by remember { mutableStateOf(false) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var verses by remember { mutableStateOf<List<BibleVerseEntity>>(emptyList()) }
    var searchResults by remember { mutableStateOf<List<BibleVerseEntity>>(emptyList()) }

    val filteredBooks = remember(books, testamentFilter) {
        books.filter { testamentFilter == "ALL" || it.testament == testamentFilter }
    }
    val currentBook = remember(books, selectedBookName) {
        books.firstOrNull { it.name == selectedBookName } ?: books.lastOrNull()
    }

    LaunchedEffect(selectedBookName, selectedChapter, books.size) {
        if (books.isNotEmpty()) {
            verses = viewModel.loadChapter(selectedBookName, selectedChapter)
        }
    }

    LaunchedEffect(searchQuery) {
        if (searchQuery.trim().length >= 2) {
            isSearching = true
            searchResults = viewModel.searchScripture(searchQuery)
        } else {
            isSearching = false
            searchResults = emptyList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "KJV SCRIPTURES",
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.4.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${meta?.bibleBooksCount ?: 0} books • ${meta?.bibleChaptersCount ?: 0} chapters • ${meta?.bibleVersesCount ?: 0} verses offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            ContentTypeBadge(ContentLabel.SCRIPTURE)
        }

        // Live full-text search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search all 31,102 verses (e.g. Patmos, rainbow, river)") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Close, "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("bible_search_input")
        )

        Spacer(Modifier.height(8.dp))

        if (!isSearching) {
            // Testament filter + Book selector + Chapter picker
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("OT", "NT", "ALL").forEach { t ->
                    FilterChip(
                        selected = testamentFilter == t,
                        onClick = {
                            testamentFilter = t
                            val first = books.firstOrNull { t == "ALL" || it.testament == t }
                            if (first != null && (t != "ALL" && currentBook?.testament != t)) {
                                selectedBookName = first.name
                                selectedChapter = 1
                            }
                        },
                        label = { Text(t) }
                    )
                }
                Spacer(Modifier.weight(1f))
                Surface(
                    onClick = { showBookMenu = true },
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.testTag("bible_book_selector")
                ) {
                    Text(
                        text = "$selectedBookName  ▾",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                    DropdownMenu(
                        expanded = showBookMenu,
                        onDismissRequest = { showBookMenu = false },
                        modifier = Modifier.height(360.dp)
                    ) {
                        filteredBooks.forEach { b ->
                            DropdownMenuItem(
                                text = { Text("${b.name} (${b.chapterCount} ch)") },
                                onClick = {
                                    selectedBookName = b.name
                                    selectedChapter = 1
                                    showBookMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Chapter chips
            val chCount = currentBook?.chapterCount ?: 1
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items((1..chCount).toList()) { ch ->
                    FilterChip(
                        selected = selectedChapter == ch,
                        onClick = { selectedChapter = ch },
                        label = { Text("$ch") }
                    )
                }
            }

            // Creator shortcut: Turn current chapter into a Scene
            if (prefs.creatorModeEnabled && verses.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        val draft = SceneEntity(
                            orderIndex = 999,
                            title = "$selectedBookName $selectedChapter Vision",
                            stageNumber = 17,
                            stageLabel = selectedBookName,
                            bookName = selectedBookName,
                            startChapter = selectedChapter,
                            startVerse = 1,
                            endChapter = selectedChapter,
                            endVerse = verses.size,
                            summary = "Created from offline Bible reader.",
                            status = "Draft",
                            mapLabel = "$selectedBookName $selectedChapter"
                        )
                        viewModel.saveScene(draft, "Created from Bible Reader") { id -> onEditNewScene(id) }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp).fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AddCircleOutline, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Create Scene from $selectedBookName $selectedChapter")
                }
            }
        }

        // Verse list or search results
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isSearching) {
                item {
                    Text(
                        "${searchResults.size} match(es) for \"$searchQuery\"" + if (searchResults.size >= 120) " (showing first 120)" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(searchResults, key = { it.id }) { v ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedBookName = v.bookName
                            selectedChapter = v.chapter
                            searchQuery = ""
                        }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${v.bookName} ${v.chapter}:${v.verse} (KJV)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            Text(v.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                items(verses, key = { it.id }) { v ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (12 * prefs.fontScale).sp
                                    )
                                ) {
                                    append("${v.verse}  ")
                                }
                                append(v.text)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                viewModel.toggleBookmark(
                                    sceneId = null,
                                    detourId = null,
                                    refLabel = "${v.bookName} ${v.chapter}:${v.verse}",
                                    title = "${v.bookName} ${v.chapter}:${v.verse}",
                                    excerpt = v.text.take(100)
                                )
                            }
                        ) {
                            Icon(Icons.Filled.BookmarkAdd, "Bookmark verse", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "\"${v.text}\" — ${v.bookName} ${v.chapter}:${v.verse} (KJV, Patmos Vision)")
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Scripture"))
                            }
                        ) {
                            Icon(Icons.Filled.Share, "Share verse", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
