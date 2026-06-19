package com.application.postsexplorer.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.application.postsexplorer.data.model.Post
import com.application.postsexplorer.model.CreatePostUiState
import com.application.postsexplorer.model.PostDetailUiState
import com.application.postsexplorer.model.PostsUiState
import com.application.postsexplorer.viewmodel.PostViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostScreen(viewModel: PostViewModel = viewModel()){
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("All Posts", "Post Detail", "Create Post")

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Retrofit Practice") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {selectedTab = index},
                        text = {Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)}
                    )
                }
            }
            when (selectedTab) {
                0 -> PostsTab(viewModel)
                1 -> PostDetailTab(viewModel)
                2 -> CreatePostTab(viewModel)
            }
        }
    }

}



@Composable
fun PostsTab(viewModel: PostViewModel) {
    val state by viewModel.postsState.collectAsState()
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Button(onClick = {viewModel.loadPosts()}, modifier = Modifier.fillMaxWidth()) {
            Text("Fetch All Posts")
        }
        Spacer(Modifier.height(16.dp))
        when (val current = state) {
            is PostsUiState.Idle -> InfoText("Tap the button to call GET /posts")
            is PostsUiState.Loading -> LoadingBox()
            is PostsUiState.Success -> PostsList(current.posts)
            is PostsUiState.Error -> ErrorText(current.message)
        }
    }
}

@Composable
fun PostDetailTab(viewModel: PostViewModel) {
    val state by viewModel.postDetailState.collectAsState()
    var postIdText by remember { mutableStateOf("1") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = postIdText,
            onValueChange = { postIdText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Post ID") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                val id = postIdText.toIntOrNull() ?: 1
                viewModel.loadPostDetail(id)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Fetch Post by ID") }
        Spacer(Modifier.height(16.dp))
        when (val current = state) {
            is PostDetailUiState.Idle -> InfoText("Enter an ID (1–100) and fetch GET /posts/{id}")
            is PostDetailUiState.Loading -> LoadingBox()
            is PostDetailUiState.Error -> ErrorText(current.message)
            is PostDetailUiState.Success -> PostDetailCard(current.post)
        }
    }
}


@Composable
fun CreatePostTab(viewModel: PostViewModel) {
    val state by viewModel.createPostState.collectAsState()
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Body") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        Spacer(Modifier.height(12.dp))
        Button(onClick = { viewModel.createPost(title, body) }, modifier = Modifier.fillMaxWidth()) {
            Text("Create Post (POST)")
        }
        Spacer(Modifier.height(16.dp))
        when (val current = state) {
            is CreatePostUiState.Idle -> InfoText("JSONPlaceholder fakes the response — nothing is really saved.")
            is CreatePostUiState.Loading -> LoadingBox()
            is CreatePostUiState.Error -> ErrorText(current.message)
            is CreatePostUiState.Success -> Text(current.message, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun PostsList(posts: List<Post>) {
    Text("${posts.size} posts loaded", style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold )
    Spacer(modifier = Modifier.height(8.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(posts.take(20)) {post -> PostListItem(post)}
    }
    if (posts.size > 20) {
        Spacer(Modifier.height(8.dp))
        InfoText("Showing first 20 posts of ${posts.size} posts")
    }
}

@Composable
fun PostListItem(post: Post) {
    Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text("#${post.id} · User ${post.userId}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(post.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(post.body, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun PostDetailCard(post: Post) {
    Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("Post #${post.id}", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("User ID: ${post.userId}")
            Spacer(Modifier.height(8.dp))
            Text("Title", fontWeight = FontWeight.SemiBold)
            Text(post.title)
            Spacer(Modifier.height(8.dp))
            Text("Body", fontWeight = FontWeight.SemiBold)
            Text(post.body)
        }
    }
}
@Composable
fun LoadingBox() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun InfoText(message: String) {
    Text(message, style = MaterialTheme.typography.bodyMedium)
}

@Composable
fun ErrorText(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
}