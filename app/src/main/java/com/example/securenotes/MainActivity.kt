package com.example.securenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.securenotes.ui.theme.SecurenotesTheme
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    private val encryptionService = EncryptionService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SecureNotesApp(encryptionService)
        }
    }
}@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecureNotesApp(encryptionService: EncryptionService) {
    var notes by remember { mutableStateOf(listOf<Note>()) }
    var newNote by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secure Notes") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (newNote.isNotBlank()) {
                    val encrypted = encryptionService.encrypt(newNote)
                    notes = notes + Note(System.currentTimeMillis().toString(), encrypted)
                    newNote = ""
                }
            }) {
                Icon(Icons.Default.NoteAdd, contentDescription = "Add Note")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = newNote,
                onValueChange = { newNote = it },
                label = { Text("Yeni Not") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notes, key = { it.id }) { note ->
                    var isEditing by remember { mutableStateOf(false) }
                    var editText by remember { mutableStateOf(encryptionService.decrypt(note.encryptedContent)) }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize() // kart boyutu değişince animasyon
                            .padding(vertical = 4.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            AnimatedContent(targetState = isEditing) { editing ->
                                if (editing) {
                                    Column {
                                        OutlinedTextField(
                                            value = editText,
                                            onValueChange = { editText = it },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.End,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            TextButton(onClick = {
                                                val updatedEncrypted = encryptionService.encrypt(editText)
                                                notes = notes.map {
                                                    if (it.id == note.id) it.copy(encryptedContent = updatedEncrypted)
                                                    else it
                                                }
                                                isEditing = false
                                            }) {
                                                Text("Kaydet")
                                            }
                                            TextButton(onClick = { isEditing = false }) {
                                                Text("İptal")
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            editText,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Row {
                                            IconButton(onClick = { isEditing = true }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                                            }
                                            IconButton(onClick = {
                                                notes = notes.filter { it.id != note.id }
                                            }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}