package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Conversation
import com.example.data.ConversationType
import com.example.data.FriendListItem
import com.example.data.FriendRequestDisplay
import com.example.data.FriendRequestStatus
import com.example.data.OnlineStatus
import com.example.data.UserAccount
import com.example.ui.components.GlassAvatar
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.color
import com.example.ui.theme.GlassCoral
import com.example.ui.theme.GlassMint
import com.example.ui.theme.LocalGlassPalette

private val FriendCategories = listOf("特别关心", "我的好友", "公司同事", "校园同学")

@Composable
fun ContactsScreen(
    friends: List<FriendListItem>,
    conversations: List<Conversation>,
    pendingRequestCount: Int,
    onOpenFriendRequests: () -> Unit,
    onOpenCreateGroup: () -> Unit,
    onOpenPrivateChat: (String) -> Unit,
    onOpenGroupChat: (String) -> Unit,
    onUpdateFriendMeta: (friendUid: String, remark: String, category: String) -> Unit,
    onDeleteFriend: (friendUid: String) -> Unit,
) {
    val palette = LocalGlassPalette.current
    var showGroupsTab by remember { mutableStateOf(false) }
    val expandedCategories = remember {
        mutableStateMapOf(
            "特别关心" to true,
            "我的好友" to true,
            "公司同事" to false,
            "校园同学" to false,
        )
    }
    var detailFriend by remember { mutableStateOf<FriendListItem?>(null) }

    val groupedFriends = remember(friends) {
        friends.groupBy { it.category }
    }
    val groupConversations = remember(conversations) {
        conversations.filter { it.type == ConversationType.GROUP.name }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "联系人",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f),
            )
            GlassPill(
                onClick = onOpenFriendRequests,
                modifier = Modifier
                    .height(40.dp)
                    .testTag("contacts_add_friend_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PersonAdd, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("加好友", fontSize = 13.sp, color = palette.accent, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // New Friend Requests Entry Card
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contacts_friend_requests_card"),
                    shape = RoundedCornerShape(22.dp),
                    strong = pendingRequestCount > 0,
                    onClick = onOpenFriendRequests,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.PersonAdd, null, tint = palette.accent)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("新朋友 / 好友申请", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                            Text(
                                text = if (pendingRequestCount > 0) "你有 $pendingRequestCount 条待处理的好友申请" else "查看验证消息或搜索添加好友",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        }
                        GlassBadge(count = pendingRequestCount)
                    }
                }
            }

            // Segmented Switch: 好友分组 / 群聊
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(palette.glassSubtleFill)
                        .padding(4.dp),
                ) {
                    listOf(false to "好友 (${friends.size})", true to "群聊 (${groupConversations.size})").forEach { (grp, label) ->
                        val active = showGroupsTab == grp
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(CircleShape)
                                .background(if (active) palette.glassSurfaceStrong else Color.Transparent)
                                .clickable { showGroupsTab = grp },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (active) palette.accent else palette.textSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }

            if (!showGroupsTab) {
                items(FriendCategories) { cat ->
                    val list = groupedFriends[cat].orEmpty()
                    val onlineCount = list.count { OnlineStatus.fromKey(it.user.onlineStatus) != OnlineStatus.HIDDEN }
                    val expanded = expandedCategories[cat] == true

                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedCategories[cat] = !expanded }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = palette.textSecondary,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "$onlineCount/${list.size}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Column(
                                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (list.isEmpty()) {
                                        Text(
                                            text = "暂无联系人",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(start = 26.dp, bottom = 4.dp),
                                        )
                                    } else {
                                        list.forEach { item ->
                                            val st = OnlineStatus.fromKey(item.user.onlineStatus)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { onOpenPrivateChat(item.user.uid) }
                                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                GlassAvatar(
                                                    name = item.displayName,
                                                    avatarIndex = item.user.avatarIndex,
                                                    size = 44.dp,
                                                    status = st,
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.displayName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = palette.textPrimary,
                                                        maxLines = 1,
                                                    )
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(st.color())
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "[${st.label}] ${item.user.bio}",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = palette.textSecondary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                                TextButton(onClick = { detailFriend = item }) {
                                                    Text("资料", fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        onClick = onOpenCreateGroup,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = palette.accent)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("创建新的群聊", fontWeight = FontWeight.SemiBold, color = palette.accent)
                        }
                    }
                }
                items(groupConversations, key = { it.id }) { grp ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        onClick = { onOpenGroupChat(grp.id) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GlassAvatar(
                                name = grp.title,
                                avatarIndex = grp.avatarIndex,
                                size = 46.dp,
                                isGroup = true,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(grp.title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Text(
                                    text = grp.announcement.ifBlank { grp.lastMessagePreview },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(Icons.Rounded.Group, null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    detailFriend?.let { item ->
        var remark by remember { mutableStateOf(item.remark) }
        var category by remember { mutableStateOf(item.category) }
        AlertDialog(
            onDismissRequest = { detailFriend = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassAvatar(item.user.nickname, item.user.avatarIndex, size = 44.dp, status = OnlineStatus.fromKey(item.user.onlineStatus))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(item.user.nickname, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("琉璃号 ${item.user.qqNumber}", fontSize = 12.sp, color = palette.textSecondary)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("个性签名：${item.user.bio}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    OutlinedTextField(
                        value = remark,
                        onValueChange = { remark = it },
                        label = { Text("好友备注") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("选择分组", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FriendCategories.forEach { c ->
                            GlassPill(
                                selected = category == c,
                                onClick = { category = c },
                                modifier = Modifier.height(32.dp),
                            ) {
                                Text(c, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp), color = palette.textPrimary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateFriendMeta(item.user.uid, remark, category)
                        detailFriend = null
                    },
                    shape = CircleShape,
                ) { Text("保存") }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            onDeleteFriend(item.user.uid)
                            detailFriend = null
                        },
                    ) { Text("删除好友", color = GlassCoral) }
                    TextButton(onClick = { detailFriend = null }) { Text("关闭") }
                }
            },
        )
    }
}

@Composable
fun FriendRequestsScreen(
    requests: List<FriendRequestDisplay>,
    searchResults: List<UserAccount>,
    friends: List<FriendListItem>,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onSendRequest: (toUid: String, verifyMessage: String) -> Unit,
    onRespond: (requestId: String, accept: Boolean) -> Unit,
) {
    BackHandler { onBack() }

    val palette = LocalGlassPalette.current
    var keyword by remember { mutableStateOf("") }
    var requestTarget by remember { mutableStateOf<UserAccount?>(null) }
    val friendUids = remember(friends) { friends.map { it.user.uid }.toSet() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(26.dp),
            strong = true,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "返回", tint = palette.textPrimary)
                }
                Text(
                    text = "新朋友与好友申请",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Search & Add
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("搜索添加新好友", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = keyword,
                                onValueChange = {
                                    keyword = it
                                    onSearch(it)
                                },
                                placeholder = { Text("输入昵称、账号或琉璃号", fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("friend_search_input"),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        searchResults.take(5).forEach { user ->
                            val alreadyFriend = user.uid in friendUids
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                GlassAvatar(user.nickname, user.avatarIndex, size = 40.dp, status = OnlineStatus.fromKey(user.onlineStatus))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.nickname, color = palette.textPrimary, fontWeight = FontWeight.Medium)
                                    Text("琉璃号 ${user.qqNumber}", fontSize = 11.sp, color = palette.textSecondary)
                                }
                                if (alreadyFriend) {
                                    Text("已是好友", fontSize = 12.sp, color = palette.textSecondary)
                                } else {
                                    Button(
                                        onClick = { requestTarget = user },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    ) {
                                        Text("加好友", fontSize = 12.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Friend Requests List
            item {
                Text(
                    text = "好友验证记录 (${requests.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                )
            }

            if (requests.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Text(
                            text = "暂无好友申请记录",
                            color = palette.textSecondary,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
            } else {
                items(requests, key = { it.request.id }) { display ->
                    val status = FriendRequestStatus.fromKey(display.request.status)
                    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GlassAvatar(display.otherUser.nickname, display.otherUser.avatarIndex, size = 46.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = display.otherUser.nickname,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary,
                                )
                                Text(
                                    text = display.request.verifyMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (display.isIncoming) "对方请求添加你" else "我发送的申请",
                                    fontSize = 10.sp,
                                    color = palette.textSecondary.copy(alpha = 0.75f),
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            if (display.isIncoming && status == FriendRequestStatus.PENDING) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = { onRespond(display.request.id, false) },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(GlassCoral.copy(alpha = 0.14f)),
                                    ) {
                                        Icon(Icons.Rounded.Close, "拒绝", tint = GlassCoral, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { onRespond(display.request.id, true) },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(GlassMint.copy(alpha = 0.18f))
                                            .testTag("accept_friend_request_${display.request.id}"),
                                    ) {
                                        Icon(Icons.Rounded.Check, "同意", tint = GlassMint, modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else {
                                Text(
                                    text = status.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = when (status) {
                                        FriendRequestStatus.ACCEPTED -> GlassMint
                                        FriendRequestStatus.REJECTED -> GlassCoral
                                        else -> palette.textSecondary
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    requestTarget?.let { user ->
        var verifyMsg by remember { mutableStateOf("你好，我是琉璃聊的新朋友～") }
        AlertDialog(
            onDismissRequest = { requestTarget = null },
            title = { Text("添加 ${user.nickname}", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = verifyMsg,
                    onValueChange = { verifyMsg = it },
                    label = { Text("验证信息") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSendRequest(user.uid, verifyMsg)
                        requestTarget = null
                    },
                    shape = CircleShape,
                ) { Text("发送申请") }
            },
            dismissButton = { TextButton(onClick = { requestTarget = null }) { Text("取消") } },
        )
    }
}
