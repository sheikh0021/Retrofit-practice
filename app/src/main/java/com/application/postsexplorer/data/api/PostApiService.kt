package com.application.postsexplorer.data.api

import com.application.postsexplorer.data.model.CreatePostRequest
import com.application.postsexplorer.data.model.Post
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface PostApiService {
    @GET("posts")
    suspend fun getPosts(): List<Post>

    @GET("posts/{id}")
    suspend fun getPostById(@Path("id") postId: Int): Post

    @POST("posts")
    suspend fun createPost(@Body request: CreatePostRequest): Post
}