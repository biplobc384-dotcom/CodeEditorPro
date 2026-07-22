package com.arifur.codeeditorpro.utils

import android.util.Base64
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// Data Models
data class RepoRequest(
    val name: String,
    val description: String? = null,
    val private: Boolean = false,
    @SerializedName("auto_init") val autoInit: Boolean = true
)

data class FileRequest(
    val message: String,
    val content: String,
    val sha: String? = null
)

data class RepoResponse(
    val name: String,
    val owner: Owner,
    @SerializedName("html_url") val htmlUrl: String
)

data class Owner(val login: String)

data class GitHubUser(
    val login: String,
    @SerializedName("avatar_url") val avatarUrl: String,
    val name: String?
)

interface GitHubService {
    @GET("user")
    suspend fun getUser(@Header("Authorization") token: String): GitHubUser

    @POST("user/repos")
    suspend fun createRepo(
        @Header("Authorization") token: String,
        @Body repoRequest: RepoRequest
    ): RepoResponse

    @PUT("repos/{owner}/{repo}/contents/{path}")
    suspend fun uploadFile(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String,
        @Body fileRequest: FileRequest
    ): retrofit2.Response<Unit>

    @GET("repos/{owner}/{repo}/contents/{path}")
    suspend fun getFileContent(
        @Header("Authorization") token: String,
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Path("path") path: String
    ): retrofit2.Response<FileContentResponse>
}

data class FileContentResponse(val sha: String)

object GitHubManager {
    private const val BASE_URL = "https://api.github.com/"
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val service: GitHubService = retrofit.create(GitHubService::class.java)

    fun encodeToBase64(text: String): String {
        return Base64.encodeToString(text.toByteArray(), Base64.NO_WRAP)
    }
}
