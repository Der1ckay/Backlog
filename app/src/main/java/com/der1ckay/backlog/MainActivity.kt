package com.der1ckay.backlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val statuses = listOf("Backlog", "Playing", "On Hold", "Completed", "Abandoned", "Wishlist")

class MainActivity : ComponentActivity() {
    private lateinit var store: GameStore
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = GameStore(this)
        setContent { BacklogApp(store) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BacklogApp(store: GameStore) {
    var games by remember { mutableStateOf(store.all()) }
    var selected by remember { mutableStateOf<Game?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("All") }
    val filters = listOf("All") + statuses

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFFB7C4FF),
            secondary = androidx.compose.ui.graphics.Color(0xFFB9C7C4),
            background = androidx.compose.ui.graphics.Color(0xFF101318),
            surface = androidx.compose.ui.graphics.Color(0xFF191E24)
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("BACKLOG", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text("Your games, your progress.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showAdd = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add game")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add game")
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Text("LIBRARY", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { item ->
                        FilterChip(selected = filter == item, onClick = { filter = item }, label = { Text(item) })
                    }
                }
                Spacer(Modifier.height(12.dp))
                val visible = games.filter { filter == "All" || it.status == filter }
                if (visible.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.VideogameAsset, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(if (games.isEmpty()) "Your library starts here" else "Nothing in this section", style = MaterialTheme.typography.titleMedium)
                            Text("Add a game to start tracking your collection.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                        items(visible, key = { it.id }) { game ->
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selected = game },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.size(48.dp)) {
                                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.VideogameAsset, null) }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(game.title, fontWeight = FontWeight.SemiBold)
                                        Text(if (game.platform.isBlank()) "Platform not set" else game.platform, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(game.status, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAdd) {
            var title by remember { mutableStateOf("") }
            var platform by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("Add a game") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(title, { title = it }, label = { Text("Game title") }, singleLine = true, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
                        OutlinedTextField(platform, { platform = it }, label = { Text("Platform") }, singleLine = true)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (title.isNotBlank()) {
                            store.add(title, platform)
                            games = store.all()
                            showAdd = false
                        }
                    }) { Text("Add") }
                },
                dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
            )
        }

        selected?.let { game ->
            var status by remember(game.id) { mutableStateOf(game.status) }
            var note by remember(game.id) { mutableStateOf(game.note) }
            AlertDialog(
                onDismissRequest = { selected = null },
                title = { Text(game.title) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(game.platform.ifBlank { "Platform not set" }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("STATUS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        var expanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                            OutlinedTextField(status, {}, readOnly = true, modifier = Modifier.menuAnchor().fillMaxWidth(), label = { Text("Status") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                statuses.forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { status = s; expanded = false }) }
                            }
                        }
                        OutlinedTextField(note, { note = it }, label = { Text("Personal notes") }, minLines = 3)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        store.updateStatus(game.id, status)
                        store.updateNote(game.id, note)
                        games = store.all()
                        selected = null
                    }) { Text("Save") }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = { store.delete(game.id); games = store.all(); selected = null }) { Text("Delete") }
                        TextButton(onClick = { selected = null }) { Text("Close") }
                    }
                }
            )
        }
    }
}
