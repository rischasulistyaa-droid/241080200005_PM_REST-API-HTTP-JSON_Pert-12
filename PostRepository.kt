package com.example.artikelkampus.data

import retrofit2.HttpException
import java.io.IOException

class PostRepository(
    private val api: PostApiService = RetrofitClient.apiService
) {
    suspend fun ambilPosts(): Result<List<PostDto>> = runCatchingApi {
        api.getPosts()
    }

    suspend fun tambahPost(judul: String, isi: String): Result<PostDto> = runCatchingApi {
        api.createPost(CreatePostRequest(title = judul, body = isi))
    }

    suspend fun ubahPost(id: Int, judul: String, isi: String, userId: Int = 1): Result<PostDto> =
        runCatchingApi {
            api.updatePost(id, UpdatePostRequest(title = judul, body = isi, userId = userId))
        }

    suspend fun hapusPost(id: Int): Result<Unit> = runCatchingApi {
        val response = api.deletePost(id)
        if (!response.isSuccessful) {
            throw HttpException(response)
        }
        response.body()?.close()
        Unit
    }

    private suspend inline fun <T> runCatchingApi(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: IOException) {
        Result.failure(
            Exception("Tidak ada koneksi internet. Periksa Wi-Fi atau data seluler, lalu coba lagi.")
        )
    } catch (e: HttpException) {
        val detail = e.response()?.errorBody()?.string()?.takeIf { it.isNotBlank() }
        Result.failure(
            Exception("Server error HTTP ${e.code()}" + (detail?.let { ": $it" } ?: ""))
        )
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan saat memproses data."))
    }
}
