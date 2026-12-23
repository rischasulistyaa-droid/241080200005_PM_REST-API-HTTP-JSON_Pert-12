package com.example.artikelkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.artikelkampus.data.PostDto

@Composable
fun PostScreen(vm: PostViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var judul by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }
    var postDiedit by remember { mutableStateOf<PostDto?>(null) }

    LaunchedEffect(Unit) {
        vm.pesan.collect { pesan ->
            snackbarHostState.showSnackbar(pesan)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("Artikel Kampus", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Artikel dari REST API JSONPlaceholder",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = judul,
                onValueChange = { judul = it },
                label = { Text("Judul Artikel") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = isi,
                onValueChange = { isi = it },
                label = { Text("Isi Singkat") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    vm.tambahPost(judul, isi)
                    judul = ""
                    isi = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tambah Artikel (POST)")
            }
            Spacer(Modifier.height(12.dp))

            when (val s = state) {
                is PostUiState.Loading -> LoadingBox()
                is PostUiState.Error -> ErrorBox(pesan = s.pesan, onRetry = vm::muatPosts)
                is PostUiState.Success -> {
                    if (s.daftar.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada artikel.")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(s.daftar, key = { it.id }) { post ->
                                PostCard(
                                    post = post,
                                    onUbah = { postDiedit = post },
                                    onHapus = { vm.hapusPost(post.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    postDiedit?.let { post ->
        EditPostDialog(
            post = post,
            onDismiss = { postDiedit = null },
            onSimpan = { judulBaru, isiBaru ->
                vm.ubahPost(post, judulBaru, isiBaru)
                postDiedit = null
            }
        )
    }
}

@Composable
private fun EditPostDialog(
    post: PostDto,
    onDismiss: () -> Unit,
    onSimpan: (String, String) -> Unit
) {
    var judul by remember(post.id) { mutableStateOf(post.title) }
    var isi by remember(post.id) { mutableStateOf(post.body) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Artikel #${post.id}") },
        text = {
            Column {
                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text("Judul") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = isi,
                    onValueChange = { isi = it },
                    label = { Text("Isi") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSimpan(judul, isi) }) { Text("Simpan (PUT)") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
private fun LoadingBox() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorBox(pesan: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(pesan, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onRetry) { Text("Coba Lagi") }
    }
}

@Composable
private fun PostCard(
    post: PostDto,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
            Text(post.title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(post.body, maxLines = 3, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            Text(
                "ID ${post.id} · user ${post.userId}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onUbah) { Text("Ubah") }
                TextButton(onClick = onHapus) { Text("Hapus") }
            }
        }
    }
}
