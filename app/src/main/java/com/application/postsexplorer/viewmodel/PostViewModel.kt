package com.application.postsexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.application.postsexplorer.model.CreatePostUiState
import com.application.postsexplorer.model.PostDetailUiState
import com.application.postsexplorer.model.PostsUiState
import com.application.postsexplorer.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class PostViewModel(
    private val repository: PostRepository = PostRepository()
): ViewModel() {
    private val _postsState = MutableStateFlow<PostsUiState>(PostsUiState.Idle)
    val postsState: StateFlow<PostsUiState> = _postsState

    private val _postDetailState = MutableStateFlow<PostDetailUiState>(PostDetailUiState.Idle)
    val postDetailState: StateFlow<PostDetailUiState> = _postDetailState

    private val _createPostState = MutableStateFlow<CreatePostUiState>(CreatePostUiState.Idle)
    val createPostState: StateFlow<CreatePostUiState> = _createPostState

    fun loadPosts() {
        viewModelScope.launch {
            _postsState.value = PostsUiState.Loading
            try {
                val posts = repository.fetchPosts()
                _postsState.value = PostsUiState.Success(posts)
            }catch (e: Exception) {
                _postsState.value = PostsUiState.Error(e.message ?: "Failed to load posts.")
            }
        }
    }

    fun loadPostDetail(postId: Int) {
        viewModelScope.launch {
            _postDetailState.value = PostDetailUiState.Loading
            try {
                val post = repository.fetchPostById(postId)
                _postDetailState.value = PostDetailUiState.Success(post)
            }catch (e: Exception) {
                _postDetailState.value = PostDetailUiState.Error(e.message ?: "Failed to load post")
            }
        }
    }

    fun createPost(title: String, body: String) {
        if (title.isBlank() || body.isBlank()) {
            _createPostState.value = CreatePostUiState.Error("Title and body cannot be empty")
            return
        }
        viewModelScope.launch {
            _createPostState.value = CreatePostUiState.Loading
            try {
                val created = repository.createPost(title, body)
                _createPostState.value = CreatePostUiState.Success(
                    "Post Created! ID: ${created.id}, Title: ${created.title}"
                )
            }catch (e: Exception) {
                _createPostState.value = CreatePostUiState.Error(e.message ?: "Failed to create post.")
            }
        }
    }
}