package com.application.postsexplorer.repository

import com.application.postsexplorer.data.api.PostApiService
import com.application.postsexplorer.data.model.CreatePostRequest
import com.application.postsexplorer.data.model.Post
import com.application.postsexplorer.data.network.RetrofitClient


class PostRepository(
    private val api: PostApiService = RetrofitClient.postApiService
) {
    suspend fun fetchPosts(): List<Post> {
        return api.getPosts()
    }

    suspend fun fetchPostById(id:Int): Post {
        return api.getPostById(id)
    }

    suspend fun createPost(title: String, body: String): Post {
        val request = CreatePostRequest(
            userId = 1,
            title = title,
            body = body
        )
        return api.createPost(request)
    }
}