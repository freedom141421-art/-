package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.MomentPostDisplay
import com.example.data.UserAccount
import com.example.ui.components.GlassAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.SampleMomentScenicCard
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.GlassCoral
import com.example.ui.theme.GlassRose
import com.example.ui.theme.LocalGlassPalette

@Composable
fun MomentsScreen(
    currentUser: UserAccount?,
    posts: List<MomentPostDisplay>,
    onPublish: (content: String, imageUris: List<String>, visibility: String) -> Unit,
    onDeletePost: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onAddComment: (postId: String, content: String) -> Unit,
) {
    val palette = LocalGlassPalette.current
    var showPublishDialog by remember { mutableStateOf(false) }
    var commentTargetId by remember { mutableStateOf<String?>(null) }
    var previewPhotoUri by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Full-bleed Moments Cover Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(248.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_moments_cover),
                        contentDescription = "朋友圈封面",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.48f),
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "朋友圈 · 动态",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.24f))
                                .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                .clickable { showPublishDialog = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("moments_publish_button"),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AddAPhoto, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("发动态", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // User profile overlapping corner
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = currentUser?.nickname ?: "我",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = currentUser?.bio ?: "",
                                color = Color.White.copy(alpha = 0.85f),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        GlassAvatar(
                            name = currentUser?.nickname ?: "我",
                            avatarIndex = currentUser?.avatarIndex ?: 0,
                            size = 64.dp,
                        )
                    }
                }
            }

            // Moment Feed Cards
            items(posts, key = { it.post.id }) { item ->
                val isMine = item.post.authorUid == currentUser?.uid
                val photoUris = remember(item.post.imageUrisCsv) {
                    item.post.imageUrisCsv.split("|").filter { it.isNotBlank() }
                }
                val heartScale by animateFloatAsState(
                    targetValue = if (item.isLikedByMe) 1.2f else 1f,
                    animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
                    label = "like_heart_scale",
                )

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlassAvatar(
                                name = item.author.nickname,
                                avatarIndex = item.author.avatarIndex,
                                size = 44.dp,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.author.nickname,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    text = "${formatRelativeTime(item.post.createdAt)} · ${item.post.visibility}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                            }
                            if (isMine) {
                                IconButton(onClick = { onDeletePost(item.post.id) }) {
                                    Icon(Icons.Rounded.Delete, "删除动态", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        if (item.post.content.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = item.post.content,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.textPrimary,
                            )
                        }

                        if (item.post.sampleCardStyle >= 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            SampleMomentScenicCard(style = item.post.sampleCardStyle)
                        } else if (photoUris.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(photoUris) { uri ->
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "动态图片",
                                        modifier = Modifier
                                            .size(if (photoUris.size == 1) 220.dp else 132.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { previewPhotoUri = uri },
                                        contentScale = ContentScale.Crop,
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                        ) {
                            GlassPill(
                                selected = item.isLikedByMe,
                                onClick = { onToggleLike(item.post.id) },
                                modifier = Modifier.height(34.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (item.isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "点赞",
                                        tint = if (item.isLikedByMe) GlassRose else palette.textSecondary,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .scale(heartScale),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (item.likes.isEmpty()) "赞" else item.likes.size.toString(),
                                        fontSize = 12.sp,
                                        color = if (item.isLikedByMe) GlassRose else palette.textSecondary,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            GlassPill(
                                onClick = { commentTargetId = item.post.id },
                                modifier = Modifier.height(34.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChatBubbleOutline,
                                        contentDescription = "评论",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (item.comments.isEmpty()) "评论" else item.comments.size.toString(),
                                        fontSize = 12.sp,
                                        color = palette.textSecondary,
                                    )
                                }
                            }
                        }

                        // Likes & Comments Box
                        if (item.likes.isNotEmpty() || item.comments.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.glassSubtleFill)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (item.likes.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Favorite, null, tint = GlassRose, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = item.likes.joinToString("、") { it.nickname },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = palette.accent,
                                        )
                                    }
                                }
                                item.comments.forEach { (cmt, author) ->
                                    Text(
                                        text = "${author.nickname}：${cmt.content}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPublishDialog) {
        PublishMomentDialog(
            onDismiss = { showPublishDialog = false },
            onPublish = { text, uris, vis ->
                onPublish(text, uris, vis)
                showPublishDialog = false
            },
        )
    }

    commentTargetId?.let { postId ->
        var commentText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { commentTargetId = null },
            title = { Text("发表评论", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("说点什么...") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (commentText.isNotBlank()) onAddComment(postId, commentText)
                        commentTargetId = null
                    },
                    shape = CircleShape,
                ) { Text("发送") }
            },
            dismissButton = { TextButton(onClick = { commentTargetId = null }) { Text("取消") } },
        )
    }

    if (previewPhotoUri != null) {
        Dialog(
            onDismissRequest = { previewPhotoUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { previewPhotoUri = null },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = previewPhotoUri,
                    contentDescription = "图片大图",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                )
                IconButton(
                    onClick = { previewPhotoUri = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp),
                ) {
                    Icon(Icons.Rounded.Close, "关闭", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun PublishMomentDialog(
    onDismiss: () -> Unit,
    onPublish: (text: String, imageUris: List<String>, visibility: String) -> Unit,
) {
    val context = LocalContext.current
    val palette = LocalGlassPalette.current
    var text by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf("公开") }
    val selectedUris = remember { mutableStateListOf<String>() }
    var errorText by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (uri.toString() !in selectedUris) selectedUris.add(uri.toString())
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("发布新动态", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it; errorText = null },
                    placeholder = { Text("分享此刻的心情与风景...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("moment_content_input"),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassPill(
                        onClick = {
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.height(36.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("添加照片 (${selectedUris.size}/4)", fontSize = 12.sp, color = palette.accent)
                        }
                    }
                }
                if (selectedUris.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(selectedUris) { uri ->
                            Box {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "已选照片",
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .clickable { selectedUris.remove(uri) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Rounded.Close, "移除", tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("公开", "仅好友", "仅自己").forEach { opt ->
                        GlassPill(
                            selected = visibility == opt,
                            onClick = { visibility = opt },
                            modifier = Modifier.height(32.dp),
                        ) {
                            Text(opt, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp), color = palette.textPrimary)
                        }
                    }
                }
                if (errorText != null) {
                    Text(errorText.orEmpty(), color = GlassCoral, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (text.isBlank() && selectedUris.isEmpty()) {
                        errorText = "请输入内容或选择照片"
                    } else {
                        onPublish(text, selectedUris.toList(), visibility)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                shape = CircleShape,
            ) { Text("发布", color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}
