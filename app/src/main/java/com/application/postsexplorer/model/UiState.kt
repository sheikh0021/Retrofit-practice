package com.application.postsexplorer.model

import com.application.postsexplorer.data.model.Post


sealed class PostsUiState {
    data object Idle : PostsUiState()
    data object Loading : PostsUiState()
    data class Success(val posts : List<Post>)  : PostsUiState()
    data class Error(val message: String) : PostsUiState()
}

sealed class PostDetailUiState {
    data object Idle : PostDetailUiState()
    data object Loading  : PostDetailUiState()
    data class Success(val post : Post) : PostDetailUiState()
    data class Error(val message: String) : PostDetailUiState()
}

sealed class CreatePostUiState {
    data object Idle : CreatePostUiState()
    data object Loading : CreatePostUiState()
    data class Success(val message: String) : CreatePostUiState()
    data class Error(val message: String) : CreatePostUiState()
}