package com.example.artikelkampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artikelkampus.data.PostDto
import com.example.artikelkampus.data.PostRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostViewModel : ViewModel() {
    private val repository = PostRepository()

    private val _uiState = MutableStateFlow<PostUiState>(PostUiState.Loading)
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    private val _pesan = MutableSharedFlow<String>()
    val pesan: SharedFlow<String> = _pesan.asSharedFlow()

    init {
        muatPosts()
    }

    fun muatPosts() {
        _uiState.value = PostUiState.Loading
        viewModelScope.launch {
            repository.ambilPosts()
                .onSuccess { _uiState.value = PostUiState.Success(it) }
                .onFailure { _uiState.value = PostUiState.Error(it.message ?: "Terjadi kesalahan") }
        }
    }

    fun tambahPost(judul: String, isi: String) {
        if (judul.isBlank()) {
            viewModelScope.launch { _pesan.emit("Judul tidak boleh kosong") }
            return
        }
        viewModelScope.launch {
            repository.tambahPost(judul.trim(), isi.trim())
                .onSuccess { baru ->
                    val lama = (_uiState.value as? PostUiState.Success)?.daftar ?: emptyList()
                    _uiState.value = PostUiState.Success(listOf(baru) + lama)
                    _pesan.emit("Artikel berhasil ditambah")
                }
                .onFailure { _pesan.emit(it.message ?: "Gagal menambah artikel") }
        }
    }

    fun ubahPost(post: PostDto, judul: String, isi: String) {
        if (judul.isBlank()) {
            viewModelScope.launch { _pesan.emit("Judul tidak boleh kosong") }
            return
        }
        viewModelScope.launch {
            repository.ubahPost(post.id, judul.trim(), isi.trim(), post.userId)
                .onSuccess { updated ->
                    val lama = (_uiState.value as? PostUiState.Success)?.daftar ?: emptyList()
                    _uiState.value = PostUiState.Success(
                        lama.map { if (it.id == updated.id) updated else it }
                    )
                    _pesan.emit("Artikel berhasil diubah")
                }
                .onFailure { _pesan.emit(it.message ?: "Gagal mengubah artikel") }
        }
    }

    fun hapusPost(id: Int) {
        viewModelScope.launch {
            repository.hapusPost(id)
                .onSuccess {
                    val lama = (_uiState.value as? PostUiState.Success)?.daftar ?: emptyList()
                    _uiState.value = PostUiState.Success(lama.filterNot { it.id == id })
                    _pesan.emit("Artikel dihapus")
                }
                .onFailure { _pesan.emit(it.message ?: "Gagal menghapus artikel") }
        }
    }
}
