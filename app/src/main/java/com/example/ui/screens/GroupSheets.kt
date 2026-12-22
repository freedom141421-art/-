package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Conversation
import com.example.data.FriendListItem
import com.example.data.GroupMemberDisplay
import com.example.data.GroupRole
import com.example.data.OnlineStatus
import com.example.data.UserAccount
import com.example.ui.components.GlassAvatar
import com.example.ui.components.GlassCard
import com.example.ui.theme.GlassAmber
import com.example.ui.theme.GlassCoral
import com.example.ui.theme.LocalGlassPalette

@Composable
fun CreateGroupDialog(
    friends: List<FriendListItem>,
    onDismiss: () -> Unit,
    onCreate: (groupName: String, memberUids: List<String>) -> Unit,
) {
    val palette = LocalGlassPalette.current
    var groupName by remember { mutableStateOf("") }
    val selectedUids = remember { mutableStateListOf<String>() }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("发起群聊", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it; errorText = null },
                    label = { Text("群聊名称") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_group_name_input"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "选择好友（已选 ${selectedUids.size} 人）",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier.height(220.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(friends, key = { it.user.uid }) { item ->
                        val checked = item.user.uid in selectedUids
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (checked) palette.accent.copy(alpha = 0.14f)
                                    else palette.glassSubtleFill
                                )
                                .clickable {
                                    if (checked) selectedUids.remove(item.user.uid)
                                    else selectedUids.add(item.user.uid)
                                    errorText = null
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GlassAvatar(
                                name = item.displayName,
                                avatarIndex = item.user.avatarIndex,
                                size = 36.dp,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = item.displayName,
                                modifier = Modifier.weight(1f),
                                color = palette.textPrimary,
                            )
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (checked) palette.accent else Color.Transparent)
                                    .border(1.5.dp, if (checked) palette.accent else palette.textSecondary, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (checked) {
                                    Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
                if (errorText != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(errorText.orEmpty(), color = GlassCoral, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        groupName.trim().isEmpty() -> errorText = "请输入群聊名称"
                        selectedUids.isEmpty() -> errorText = "请至少选择 1 位好友"
                        else -> onCreate(groupName.trim(), selectedUids.toList())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                shape = CircleShape,
            ) {
                Text("创建", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        },
    )
}

@Composable
fun GroupManageScreen(
    conversation: Conversation?,
    members: List<GroupMemberDisplay>,
    friends: List<FriendListItem>,
    currentUser: UserAccount?,
    onBack: () -> Unit,
    onUpdateInfo: (title: String, announcement: String) -> Unit,
    onInviteMembers: (List<String>) -> Unit,
    onToggleAdmin: (memberUid: String) -> Unit,
    onToggleMemberMute: (memberUid: String) -> Unit,
    onRemoveMember: (memberUid: String) -> Unit,
    onToggleMuteAll: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleMuteNotify: () -> Unit,
    onClearHistory: () -> Unit,
    onDeleteGroup: () -> Unit,
) {
    BackHandler { onBack() }

    val palette = LocalGlassPalette.current
    if (conversation == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("群聊不存在", color = palette.textSecondary)
        }
        return
    }

    val myRole = members.firstOrNull { it.member.memberUid == currentUser?.uid }?.member?.role
    val isOwnerOrAdmin = myRole == GroupRole.OWNER.name || myRole == GroupRole.ADMIN.name ||
        conversation.creatorUid == currentUser?.uid
    val isOwner = myRole == GroupRole.OWNER.name || conversation.creatorUid == currentUser?.uid

    var showEditDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var selectedMember by remember { mutableStateOf<GroupMemberDisplay?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        // Header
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
                    text = "群聊资料与管理",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                if (isOwnerOrAdmin) {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Rounded.Edit, "编辑群资料", tint = palette.accent)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Group Header Card
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), strong = true) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GlassAvatar(
                                name = conversation.title,
                                avatarIndex = conversation.avatarIndex,
                                size = 56.dp,
                                isGroup = true,
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = conversation.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "共 ${members.size} 名成员 · 身份：${GroupRole.fromKey(myRole ?: GroupRole.MEMBER.name).label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.glassSubtleFill)
                                .clickable(enabled = isOwnerOrAdmin) { showEditDialog = true }
                                .padding(12.dp),
                        ) {
                            Column {
                                Text(
                                    text = "群公告",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GlassAmber,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = conversation.announcement.ifBlank { "暂无公告，点击编辑" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textPrimary,
                                )
                            }
                        }
                    }
                }
            }

            // Members Section
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "群成员 (${members.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.16f))
                                    .clickable { showInviteDialog = true }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Add, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("邀请好友", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        members.forEach { md ->
                            val role = GroupRole.fromKey(md.member.role)
                            val st = OnlineStatus.fromKey(md.user.onlineStatus)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = isOwnerOrAdmin && md.user.uid != currentUser?.uid) {
                                        selectedMember = md
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                GlassAvatar(
                                    name = md.user.nickname,
                                    avatarIndex = md.user.avatarIndex,
                                    size = 40.dp,
                                    status = st,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = md.user.nickname,
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (role != GroupRole.MEMBER) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(
                                                        if (role == GroupRole.OWNER) GlassAmber.copy(alpha = 0.24f)
                                                        else palette.accent.copy(alpha = 0.2f)
                                                    )
                                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                            ) {
                                                Text(
                                                    text = role.label,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (role == GroupRole.OWNER) GlassAmber else palette.accent,
                                                )
                                            }
                                        }
                                        if (md.member.isMuted) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("已禁言", fontSize = 10.sp, color = GlassCoral)
                                        }
                                    }
                                    Text(
                                        text = "琉璃号 ${md.user.qqNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary,
                                    )
                                }
                                if (isOwnerOrAdmin && md.user.uid != currentUser?.uid && role != GroupRole.OWNER) {
                                    Text("管理", fontSize = 12.sp, color = palette.accent)
                                }
                            }
                        }
                    }
                }
            }

            // Group Settings Switches
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        if (isOwnerOrAdmin) {
                            GroupSwitchRow("全员禁言", "开启后仅群主与管理员可发言", conversation.isMutedAll) {
                                onToggleMuteAll()
                            }
                        }
                        GroupSwitchRow("置顶群聊", "固定在消息列表顶部", conversation.isPinned) {
                            onTogglePin()
                        }
                        GroupSwitchRow("消息免打扰", "静默接收群消息", conversation.isMuted) {
                            onToggleMuteNotify()
                        }
                    }
                }
            }

            // Destructive Actions
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onClearHistory() }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Delete, null, tint = palette.textSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("清空聊天记录", color = palette.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onDeleteGroup() }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.ExitToApp, null, tint = GlassCoral, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isOwner) "解散并删除群聊" else "退出群聊",
                                color = GlassCoral,
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }

    // Edit group name & announcement dialog
    if (showEditDialog) {
        var newTitle by remember { mutableStateOf(conversation.title) }
        var newAnnouncement by remember { mutableStateOf(conversation.announcement) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("编辑群资料", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("群名称") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = newAnnouncement,
                        onValueChange = { newAnnouncement = it },
                        label = { Text("群公告") },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateInfo(newTitle, newAnnouncement)
                        showEditDialog = false
                    },
                    shape = CircleShape,
                ) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("取消") } },
        )
    }

    // Invite friends dialog
    if (showInviteDialog) {
        val currentMemberUids = members.map { it.member.memberUid }.toSet()
        val inviteable = friends.filter { it.user.uid !in currentMemberUids }
        val chosen = remember { mutableStateListOf<String>() }
        AlertDialog(
            onDismissRequest = { showInviteDialog = false },
            title = { Text("邀请好友入群", fontWeight = FontWeight.Bold) },
            text = {
                if (inviteable.isEmpty()) {
                    Text("所有好友都已在群内", color = palette.textSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        inviteable.forEach { item ->
                            val isSel = item.user.uid in chosen
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSel) palette.accent.copy(alpha = 0.14f) else palette.glassSubtleFill)
                                    .clickable { if (isSel) chosen.remove(item.user.uid) else chosen.add(item.user.uid) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                GlassAvatar(item.displayName, item.user.avatarIndex, size = 34.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(item.displayName, modifier = Modifier.weight(1f))
                                if (isSel) Icon(Icons.Rounded.Check, null, tint = palette.accent)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (chosen.isNotEmpty()) onInviteMembers(chosen.toList())
                        showInviteDialog = false
                    },
                    enabled = chosen.isNotEmpty(),
                    shape = CircleShape,
                ) { Text("邀请") }
            },
            dismissButton = { TextButton(onClick = { showInviteDialog = false }) { Text("关闭") } },
        )
    }

    // Member action dialog
    selectedMember?.let { md ->
        AlertDialog(
            onDismissRequest = { selectedMember = null },
            title = { Text("管理成员：${md.user.nickname}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isOwner) {
                        MemberActionRow(
                            icon = Icons.Rounded.AdminPanelSettings,
                            label = if (md.member.role == GroupRole.ADMIN.name) "取消管理员" else "设为管理员",
                            tint = palette.accent,
                        ) {
                            onToggleAdmin(md.user.uid)
                            selectedMember = null
                        }
                    }
                    MemberActionRow(
                        icon = Icons.Rounded.VolumeOff,
                        label = if (md.member.isMuted) "解除禁言" else "禁言该成员",
                        tint = GlassAmber,
                    ) {
                        onToggleMemberMute(md.user.uid)
                        selectedMember = null
                    }
                    MemberActionRow(
                        icon = Icons.Rounded.PersonRemove,
                        label = "移出群聊",
                        tint = GlassCoral,
                    ) {
                        onRemoveMember(md.user.uid)
                        selectedMember = null
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedMember = null }) { Text("关闭") } },
        )
    }
}

@Composable
private fun GroupSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = palette.textPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, color = palette.textSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun MemberActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(label, color = tint, fontWeight = FontWeight.Medium)
    }
}
