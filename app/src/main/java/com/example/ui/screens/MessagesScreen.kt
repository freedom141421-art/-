package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Conversation
import com.example.data.ConversationType
import com.example.data.FriendListItem
import com.example.data.OnlineStatus
import com.example.data.UserAccount
import com.example.ui.components.GlassAvatar
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.color
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.GlassCoral
import com.example.ui.theme.LocalGlassPalette

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessagesScreen(
    currentUser: UserAccount?,
    conversations: List<Conversation>,
    friends: List<FriendListItem>,
    allUsers: List<UserAccount>,
    onOpenChat: (String) -> Unit,
    onOpenPrivateChat: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleMute: (String) -> Unit,
    onMarkRead: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onOpenCreateGroup: () -> Unit,
    onOpenFriendRequests: () -> Unit,
    onStatusChange: (OnlineStatus) -> Unit,
) {
    val palette = LocalGlassPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var showAddMenu by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var contextTarget by remember { mutableStateOf<Conversation?>(null) }

    val usersByUid = remember(allUsers) { allUsers.associateBy { it.uid } }
    val filteredConversations = remember(conversations, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) conversations
        else conversations.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.lastMessagePreview.contains(q, ignoreCase = true)
        }
    }

    val onlineFriends = remember(friends) {
        friends.filter {
            val st = OnlineStatus.fromKey(it.user.onlineStatus)
            st != OnlineStatus.HIDDEN
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        // Floating Liquid Glass Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                val myStatus = OnlineStatus.fromKey(currentUser?.onlineStatus ?: OnlineStatus.ONLINE.name)
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { showStatusMenu = true }
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassAvatar(
                        name = currentUser?.nickname ?: "我",
                        avatarIndex = currentUser?.avatarIndex ?: 0,
                        size = 42.dp,
                        status = myStatus,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = currentUser?.nickname ?: "琉璃用户",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            maxLines = 1,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(myStatus.color())
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = buildString {
                                    append(myStatus.label)
                                    if (myStatus.networkHint.isNotEmpty()) append(" · ${myStatus.networkHint}")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                    }
                }
                DropdownMenu(
                    expanded = showStatusMenu,
                    onDismissRequest = { showStatusMenu = false },
                ) {
                    OnlineStatus.entries.forEach { st ->
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(st.color())
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(st.label)
                                }
                            },
                            onClick = {
                                showStatusMenu = false
                                onStatusChange(st)
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Box {
                GlassPill(
                    onClick = { showAddMenu = true },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("messages_add_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "发起群聊或添加好友",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                DropdownMenu(
                    expanded = showAddMenu,
                    onDismissRequest = { showAddMenu = false },
                ) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Rounded.GroupAdd, null, tint = palette.accent) },
                        text = { Text("发起群聊") },
                        onClick = {
                            showAddMenu = false
                            onOpenCreateGroup()
                        },
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Rounded.PersonAdd, null, tint = palette.accent) },
                        text = { Text("添加好友 / 申请") },
                        onClick = {
                            showAddMenu = false
                            onOpenFriendRequests()
                        },
                    )
                }
            }
        }

        // Glass Search Pill
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(44.dp),
            shape = CircleShape,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "搜索",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary.copy(alpha = 0.8f),
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = palette.textPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("messages_search_input"),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "清除搜索",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Online Friends Quick Strip
            if (onlineFriends.isNotEmpty() && searchQuery.isBlank()) {
                item {
                    Column {
                        Text(
                            text = "在线好友",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp),
                        ) {
                            items(onlineFriends, key = { it.user.uid }) { item ->
                                val st = OnlineStatus.fromKey(item.user.onlineStatus)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(58.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onOpenPrivateChat(item.user.uid) }
                                        .padding(vertical = 2.dp),
                                ) {
                                    GlassAvatar(
                                        name = item.displayName,
                                        avatarIndex = item.user.avatarIndex,
                                        size = 48.dp,
                                        status = st,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.displayName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            if (filteredConversations.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        shape = RoundedCornerShape(28.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_empty_chat),
                                contentDescription = "暂无消息",
                                modifier = Modifier
                                    .size(130.dp)
                                    .clip(RoundedCornerShape(24.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.empty_messages_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.empty_messages_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                    }
                }
            } else {
                items(filteredConversations, key = { it.id }) { conv ->
                    val isGroup = conv.type == ConversationType.GROUP.name
                    val peer = conv.peerUid?.let { usersByUid[it] }
                    val peerStatus = if (!isGroup && peer != null) OnlineStatus.fromKey(peer.onlineStatus) else null

                    Box {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { onOpenChat(conv.id) },
                                    onLongClick = { contextTarget = conv },
                                )
                                .testTag("conversation_card_${conv.id}"),
                            shape = RoundedCornerShape(22.dp),
                            strong = conv.isPinned,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                GlassAvatar(
                                    name = conv.title,
                                    avatarIndex = conv.avatarIndex,
                                    size = 50.dp,
                                    status = peerStatus,
                                    isGroup = isGroup,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (conv.isPinned) {
                                            Icon(
                                                imageVector = Icons.Rounded.PushPin,
                                                contentDescription = "已置顶",
                                                tint = palette.accent,
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .padding(end = 2.dp),
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                        }
                                        Text(
                                            text = conv.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (isGroup) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(palette.accent.copy(alpha = 0.16f))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = "群聊",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = palette.accent,
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Text(
                                            text = formatRelativeTime(conv.lastMessageTime),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = conv.lastMessagePreview.ifBlank { "点击开始聊天" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        if (conv.isMuted) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsOff,
                                                contentDescription = "已免打扰",
                                                tint = palette.textSecondary.copy(alpha = 0.7f),
                                                modifier = Modifier.size(16.dp),
                                            )
                                            if (conv.unreadCount > 0) Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        GlassBadge(count = conv.unreadCount, muted = conv.isMuted)
                                    }
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = contextTarget?.id == conv.id,
                            onDismissRequest = { contextTarget = null },
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                                text = { Text(if (conv.isPinned) "取消置顶" else "置顶聊天") },
                                onClick = {
                                    contextTarget = null
                                    onTogglePin(conv.id)
                                },
                            )
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        if (conv.isMuted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                        null,
                                    )
                                },
                                text = { Text(if (conv.isMuted) "取消免打扰" else "消息免打扰") },
                                onClick = {
                                    contextTarget = null
                                    onToggleMute(conv.id)
                                },
                            )
                            if (conv.unreadCount > 0) {
                                DropdownMenuItem(
                                    leadingIcon = { Icon(Icons.Rounded.MarkChatRead, null) },
                                    text = { Text("标为已读") },
                                    onClick = {
                                        contextTarget = null
                                        onMarkRead(conv.id)
                                    },
                                )
                            }
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = GlassCoral) },
                                text = { Text("删除会话", color = GlassCoral) },
                                onClick = {
                                    contextTarget = null
                                    onDeleteConversation(conv.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
