package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.ChatMessage
import com.example.data.Conversation
import com.example.data.ConversationType
import com.example.data.GroupMemberDisplay
import com.example.data.GroupRole
import com.example.data.MessageType
import com.example.data.OnlineStatus
import com.example.data.UserAccount
import com.example.media.VoiceRecorderHelper
import com.example.ui.components.CuratedEmojis
import com.example.ui.components.GlassAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.GlassStickerBubble
import com.example.ui.components.GlassStickerCatalog
import com.example.ui.components.QuickPhrases
import com.example.ui.components.color
import com.example.ui.components.formatFileSize
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.performNudgeHaptic
import com.example.ui.components.queryUriMeta
import com.example.ui.theme.GlassAmber
import com.example.ui.theme.GlassCoral
import com.example.ui.theme.GlassMint
import com.example.ui.theme.GlassSkyBlue
import com.example.ui.theme.GlassViolet
import com.example.ui.theme.LocalGlassPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatDetailScreen(
    conversation: Conversation?,
    messages: List<ChatMessage>,
    members: List<GroupMemberDisplay>,
    currentUser: UserAccount?,
    allUsers: List<UserAccount>,
    onBack: () -> Unit,
    onOpenGroupManage: () -> Unit,
    onSendText: (text: String, replyTo: ChatMessage?, replySenderName: String?) -> Unit,
    onSendVoice: (path: String?, durationSec: Int) -> Unit,
    onSendMedia: (type: MessageType, uri: String, name: String, sizeBytes: Long) -> Unit,
    onSendSticker: (stickerId: String, label: String) -> Unit,
    onSendNudge: (targetUid: String) -> Unit,
    onRecallMessage: (String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onStartCall: (isVideo: Boolean) -> Unit,
    onToast: (String) -> Unit,
) {
    BackHandler { onBack() }

    val palette = LocalGlassPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val usersByUid = remember(allUsers) { allUsers.associateBy { it.uid } }

    var inputText by remember { mutableStateOf("") }
    var voiceMode by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableIntStateOf(0) }
    var showStickerPanel by remember { mutableStateOf(false) }
    var showAttachPanel by remember { mutableStateOf(false) }
    var stickerTab by remember { mutableIntStateOf(0) }
    var replyTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var menuMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var playingVoiceId by remember { mutableStateOf<String?>(null) }
    var previewImageUri by remember { mutableStateOf<String?>(null) }
    var previewVideoUri by remember { mutableStateOf<String?>(null) }
    var showAnnouncement by remember { mutableStateOf(true) }
    var lastShakenUid by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    val voiceHelper = remember { VoiceRecorderHelper(context.applicationContext) }
    DisposableEffect(Unit) {
        onDispose { voiceHelper.release() }
    }

    // Track voice recording timer
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordSeconds = 0
            while (isRecording && recordSeconds < 60) {
                delay(1000L)
                recordSeconds++
            }
        }
    }

    // Auto-scroll to newest message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    // Clear simulated voice playback indicator after duration
    LaunchedEffect(playingVoiceId) {
        val id = playingVoiceId ?: return@LaunchedEffect
        val msg = messages.firstOrNull { it.id == id }
        if (msg != null && msg.mediaUri.isNullOrBlank()) {
            delay((msg.durationSec.coerceIn(2, 10) * 1000L))
            if (playingVoiceId == id) playingVoiceId = null
        }
    }

    fun triggerNudgeAnimation(targetUid: String) {
        performNudgeHaptic(context)
        lastShakenUid = targetUid
        onSendNudge(targetUid)
        scope.launch {
            repeat(3) {
                shakeOffset.animateTo(12f, spring(stiffness = Spring.StiffnessHigh))
                shakeOffset.animateTo(-12f, spring(stiffness = Spring.StiffnessHigh))
            }
            shakeOffset.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
        }
    }

    // Runtime mic permission launcher for real voice recording
    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceHelper.startRecording()
            isRecording = true
        } else {
            onToast("未授予麦克风权限，已切换为模拟语音时长发送")
            isRecording = true
        }
    }

    // Zero-permission Photo Picker (Image)
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val (name, size) = queryUriMeta(context, uri)
            onSendMedia(MessageType.IMAGE, uri.toString(), name, size)
            showAttachPanel = false
        }
    }

    // Zero-permission Photo Picker (Video)
    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val (name, size) = queryUriMeta(context, uri)
            onSendMedia(MessageType.VIDEO, uri.toString(), name, size)
            showAttachPanel = false
        }
    }

    // Zero-permission SAF Document Picker (File)
    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val (name, size) = queryUriMeta(context, uri)
            onSendMedia(MessageType.FILE, uri.toString(), name, size)
            showAttachPanel = false
        }
    }

    if (conversation == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("会话不存在", color = palette.textSecondary)
        }
        return
    }

    val isGroup = conversation.type == ConversationType.GROUP.name
    val peer = conversation.peerUid?.let { usersByUid[it] }
    val peerStatus = peer?.let { OnlineStatus.fromKey(it.onlineStatus) }
    val myMemberRecord = members.firstOrNull { it.member.memberUid == currentUser?.uid }
    val isMyMuted = isGroup && (
        myMemberRecord?.member?.isMuted == true ||
            (conversation.isMutedAll && myMemberRecord?.member?.role == GroupRole.MEMBER.name)
        )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding(),
    ) {
        // Liquid Glass Chat Top Bar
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
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("chat_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = palette.textPrimary,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            if (isGroup) onOpenGroupManage()
                            else if (peer != null) triggerNudgeAnimation(peer.uid)
                        },
                ) {
                    Text(
                        text = conversation.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isGroup) {
                            val onlineCount = members.count {
                                OnlineStatus.fromKey(it.user.onlineStatus) != OnlineStatus.HIDDEN
                            }.coerceAtLeast(1)
                            Text(
                                text = "群聊 · ${members.size}人 · ${onlineCount}人在线",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                        } else if (peerStatus != null) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(peerStatus.color())
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = buildString {
                                    append(peerStatus.label)
                                    if (peerStatus.networkHint.isNotEmpty()) append(" · ${peerStatus.networkHint}")
                                    append(" · 双击头像拍一拍")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onStartCall(false) },
                    modifier = Modifier.testTag("chat_voice_call_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "语音通话",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(21.dp),
                    )
                }
                IconButton(
                    onClick = { onStartCall(true) },
                    modifier = Modifier.testTag("chat_video_call_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = "视频通话",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (isGroup) {
                    IconButton(
                        onClick = onOpenGroupManage,
                        modifier = Modifier.testTag("chat_group_manage_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "群管理",
                            tint = palette.textPrimary,
                        )
                    }
                }
            }
        }

        // Group Announcement Banner
        AnimatedVisibility(
            visible = isGroup && conversation.announcement.isNotBlank() && showAnnouncement,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                shape = RoundedCornerShape(16.dp),
                onClick = onOpenGroupManage,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = "群公告",
                        tint = GlassAmber,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = conversation.announcement,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { showAnnouncement = false },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "收起公告",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        // Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderUid == currentUser?.uid
                val msgType = MessageType.fromKey(msg.type)
                val sender = usersByUid[msg.senderUid]

                if (msgType == MessageType.SYSTEM) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.glassSurface.copy(alpha = 0.72f))
                                .border(0.8.dp, palette.glassBorder.copy(alpha = 0.5f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                            )
                            if (msg.isRecalled && !msg.originalRecalledText.isNullOrBlank()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "重新编辑",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.accent,
                                    modifier = Modifier.clickable {
                                        inputText = msg.originalRecalledText
                                        voiceMode = false
                                    },
                                )
                            }
                        }
                    }
                } else {
                    val isShaking = lastShakenUid == msg.senderUid
                    val dx = if (isShaking) shakeOffset.value.roundToInt() else 0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Top,
                    ) {
                        if (!isMine) {
                            GlassAvatar(
                                name = sender?.nickname ?: "好友",
                                avatarIndex = sender?.avatarIndex ?: conversation.avatarIndex,
                                size = 38.dp,
                                modifier = Modifier
                                    .offset { IntOffset(dx, 0) }
                                    .combinedClickable(
                                        onClick = {},
                                        onDoubleClick = {
                                            triggerNudgeAnimation(msg.senderUid)
                                        },
                                    ),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Column(
                            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                            modifier = Modifier.widthIn(max = 264.dp),
                        ) {
                            if (isGroup && !isMine) {
                                val role = members.firstOrNull { it.member.memberUid == msg.senderUid }?.member?.role
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 4.dp, bottom = 3.dp),
                                ) {
                                    Text(
                                        text = sender?.nickname ?: "群成员",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary,
                                    )
                                    if (role == GroupRole.OWNER.name || role == GroupRole.ADMIN.name) {
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    if (role == GroupRole.OWNER.name) GlassAmber.copy(alpha = 0.25f)
                                                    else palette.accent.copy(alpha = 0.2f)
                                                )
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = if (role == GroupRole.OWNER.name) "群主" else "管理",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (role == GroupRole.OWNER.name) GlassAmber else palette.accent,
                                            )
                                        }
                                    }
                                }
                            }

                            Box {
                                MessageBubbleContent(
                                    msg = msg,
                                    msgType = msgType,
                                    isMine = isMine,
                                    isPlayingVoice = playingVoiceId == msg.id,
                                    onVoiceClick = {
                                        voiceHelper.playVoice(msg.id, msg.mediaUri) { activeId ->
                                            playingVoiceId = activeId
                                        }
                                    },
                                    onImageClick = { previewImageUri = msg.mediaUri },
                                    onVideoClick = { previewVideoUri = msg.mediaUri },
                                    onFileClick = {
                                        val uriStr = msg.mediaUri
                                        if (uriStr.isNullOrBlank()) {
                                            onToast("演示文件：${msg.mediaName ?: "文档"}")
                                        } else {
                                            try {
                                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                                    data = Uri.parse(uriStr)
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(intent)
                                            } catch (_: Exception) {
                                                onToast("已保存文件信息：${msg.mediaName ?: "附件"}")
                                            }
                                        }
                                    },
                                    onLongClick = { menuMessage = msg },
                                )

                                DropdownMenu(
                                    expanded = menuMessage?.id == msg.id,
                                    onDismissRequest = { menuMessage = null },
                                ) {
                                    if (msgType == MessageType.TEXT) {
                                        DropdownMenuItem(
                                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                                            text = { Text("复制文本") },
                                            onClick = {
                                                clipboard.setText(AnnotatedString(msg.content))
                                                menuMessage = null
                                                onToast("已复制到剪贴板")
                                            },
                                        )
                                    }
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Rounded.Reply, null) },
                                        text = { Text("引用回复") },
                                        onClick = {
                                            replyTarget = msg
                                            menuMessage = null
                                        },
                                    )
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Rounded.TouchApp, null) },
                                        text = { Text("拍一拍") },
                                        onClick = {
                                            menuMessage = null
                                            triggerNudgeAnimation(msg.senderUid)
                                        },
                                    )
                                    if (isMine || (isGroup && myMemberRecord?.member?.role != GroupRole.MEMBER.name)) {
                                        DropdownMenuItem(
                                            leadingIcon = { Icon(Icons.Rounded.Undo, null, tint = GlassAmber) },
                                            text = { Text("撤回消息") },
                                            onClick = {
                                                menuMessage = null
                                                onRecallMessage(msg.id)
                                            },
                                        )
                                    }
                                    DropdownMenuItem(
                                        leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = GlassCoral) },
                                        text = { Text("删除", color = GlassCoral) },
                                        onClick = {
                                            menuMessage = null
                                            onDeleteMessage(msg.id)
                                        },
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatRelativeTime(msg.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary.copy(alpha = 0.72f),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        }

                        if (isMine) {
                            Spacer(modifier = Modifier.width(8.dp))
                            GlassAvatar(
                                name = currentUser?.nickname ?: "我",
                                avatarIndex = currentUser?.avatarIndex ?: 0,
                                size = 38.dp,
                                modifier = Modifier
                                    .offset { IntOffset(dx, 0) }
                                    .combinedClickable(
                                        onClick = {},
                                        onDoubleClick = {
                                            currentUser?.uid?.let { triggerNudgeAnimation(it) }
                                        },
                                    ),
                            )
                        }
                    }
                }
            }
        }

        // Reply Preview Bar
        AnimatedVisibility(visible = replyTarget != null) {
            val target = replyTarget
            if (target != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.glassSurfaceStrong)
                        .border(0.8.dp, palette.glassBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "回复 ${usersByUid[target.senderUid]?.nickname ?: "消息"}：${target.content}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { replyTarget = null }) {
                        Icon(Icons.Rounded.Close, "取消引用", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Liquid Glass Input Bar
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(28.dp),
            strong = true,
        ) {
            if (isMyMuted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("当前群聊已开启禁言，暂无法发言", color = palette.textSecondary, style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                voiceMode = !voiceMode
                                showStickerPanel = false
                                showAttachPanel = false
                            },
                            modifier = Modifier.testTag("chat_voice_toggle"),
                        ) {
                            Icon(
                                imageVector = if (voiceMode) Icons.Rounded.Keyboard else Icons.Rounded.Mic,
                                contentDescription = if (voiceMode) "切换键盘" else "切换语音",
                                tint = palette.textPrimary,
                            )
                        }

                        if (voiceMode) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isRecording) GlassCoral.copy(alpha = 0.22f)
                                        else palette.glassSubtleFill
                                    )
                                    .border(
                                        1.dp,
                                        if (isRecording) GlassCoral.copy(alpha = 0.6f) else palette.glassBorder,
                                        CircleShape,
                                    )
                                    .clickable {
                                        if (!isRecording) {
                                            val hasMic = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO,
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasMic) {
                                                voiceHelper.startRecording()
                                                isRecording = true
                                            } else {
                                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        } else {
                                            val recorded = voiceHelper.stopRecording(discard = false)
                                            val dur = recorded?.second ?: recordSeconds.coerceAtLeast(2)
                                            isRecording = false
                                            onSendVoice(recorded?.first, dur)
                                        }
                                    }
                                    .testTag("chat_voice_record_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                                        contentDescription = null,
                                        tint = if (isRecording) GlassCoral else palette.accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isRecording) "录音中 ${recordSeconds}s · 点击发送" else "点击开始录制语音",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isRecording) GlassCoral else palette.textPrimary,
                                    )
                                }
                            }
                            if (isRecording) {
                                IconButton(
                                    onClick = {
                                        voiceHelper.stopRecording(discard = true)
                                        isRecording = false
                                    }
                                ) {
                                    Icon(Icons.Rounded.Close, "取消录音", tint = palette.textSecondary)
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(palette.glassSubtleFill)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = "发消息...",
                                        color = palette.textSecondary.copy(alpha = 0.75f),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                                BasicTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    maxLines = 4,
                                    textStyle = TextStyle(color = palette.textPrimary, fontSize = 15.sp),
                                    cursorBrush = SolidColor(palette.accent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("chat_message_input"),
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                showStickerPanel = !showStickerPanel
                                showAttachPanel = false
                                voiceMode = false
                            },
                            modifier = Modifier.testTag("chat_sticker_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEmotions,
                                contentDescription = "表情包",
                                tint = if (showStickerPanel) palette.accent else palette.textPrimary,
                            )
                        }

                        if (inputText.isNotBlank() && !voiceMode) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                                    .clickable {
                                        val senderName = replyTarget?.let { usersByUid[it.senderUid]?.nickname }
                                        onSendText(inputText, replyTarget, senderName)
                                        inputText = ""
                                        replyTarget = null
                                    }
                                    .testTag("chat_send_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "发送",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        } else {
                            IconButton(
                                onClick = {
                                    showAttachPanel = !showAttachPanel
                                    showStickerPanel = false
                                },
                                modifier = Modifier.testTag("chat_attach_button"),
                            ) {
                                Icon(
                                    imageVector = if (showAttachPanel) Icons.Rounded.Close else Icons.Rounded.Add,
                                    contentDescription = "更多功能",
                                    tint = palette.textPrimary,
                                )
                            }
                        }
                    }

                    // Sticker / Emoji / Phrase Drawer
                    AnimatedVisibility(visible = showStickerPanel) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 8.dp),
                            ) {
                                listOf("表情包", "Emoji", "快捷语").forEachIndexed { idx, label ->
                                    GlassPill(
                                        selected = stickerTab == idx,
                                        onClick = { stickerTab = idx },
                                        modifier = Modifier.height(32.dp),
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (stickerTab == idx) palette.accent else palette.textSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                        )
                                    }
                                }
                            }
                            when (stickerTab) {
                                0 -> LazyVerticalGrid(
                                    columns = GridCells.Fixed(4),
                                    modifier = Modifier.height(210.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    items(GlassStickerCatalog, key = { it.id }) { st ->
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(18.dp))
                                                .clickable {
                                                    onSendSticker(st.id, st.label)
                                                    showStickerPanel = false
                                                },
                                        ) {
                                            GlassStickerBubble(stickerId = st.id, size = 72.dp)
                                        }
                                    }
                                }
                                1 -> LazyVerticalGrid(
                                    columns = GridCells.Fixed(8),
                                    modifier = Modifier.height(190.dp),
                                ) {
                                    items(CuratedEmojis) { emoji ->
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .clickable { inputText += emoji },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(emoji, fontSize = 22.sp)
                                        }
                                    }
                                }
                                else -> Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(bottom = 8.dp),
                                ) {
                                    QuickPhrases.forEach { phrase ->
                                        GlassPill(
                                            onClick = {
                                                onSendText(phrase, null, null)
                                                showStickerPanel = false
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(38.dp),
                                        ) {
                                            Text(phrase, color = palette.textPrimary, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Attachment Panel (Photo / Video / File / Nudge / Voice Call / Video Call)
                    AnimatedVisibility(visible = showAttachPanel) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                AttachTile(Icons.Rounded.Image, "照片", GlassSkyBlue) {
                                    imagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                AttachTile(Icons.Rounded.Videocam, "视频", GlassViolet) {
                                    videoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                }
                                AttachTile(Icons.Rounded.InsertDriveFile, "文件", GlassAmber) {
                                    filePicker.launch(arrayOf("*/*"))
                                }
                                AttachTile(Icons.Rounded.TouchApp, "拍一拍", GlassMint) {
                                    showAttachPanel = false
                                    val targetUid = peer?.uid ?: members.firstOrNull {
                                        it.member.memberUid != currentUser?.uid
                                    }?.member?.memberUid ?: currentUser?.uid.orEmpty()
                                    if (targetUid.isNotBlank()) triggerNudgeAnimation(targetUid)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                            ) {
                                AttachTile(Icons.Rounded.Call, "语音通话", GlassMint) {
                                    showAttachPanel = false
                                    onStartCall(false)
                                }
                                Spacer(modifier = Modifier.width(24.dp))
                                AttachTile(Icons.Rounded.Videocam, "视频通话", GlassSkyBlue) {
                                    showAttachPanel = false
                                    onStartCall(true)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Full-screen Image Lightbox
    if (previewImageUri != null) {
        Dialog(
            onDismissRequest = { previewImageUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { previewImageUri = null },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = previewImageUri,
                    contentDescription = "图片预览",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit,
                )
                IconButton(
                    onClick = { previewImageUri = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp),
                ) {
                    Icon(Icons.Rounded.Close, "关闭预览", tint = Color.White)
                }
            }
        }
    }

    // Full-screen Video Preview Modal
    if (previewVideoUri != null) {
        Dialog(
            onDismissRequest = { previewVideoUri = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(Uri.parse(previewVideoUri))
                            setOnPreparedListener { it.start() }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                IconButton(
                    onClick = { previewVideoUri = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp),
                ) {
                    Icon(Icons.Rounded.Close, "关闭视频", tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun AttachTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(66.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(tint.copy(alpha = 0.16f))
                .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, label, tint = tint, modifier = Modifier.size(25.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleContent(
    msg: ChatMessage,
    msgType: MessageType,
    isMine: Boolean,
    isPlayingVoice: Boolean,
    onVoiceClick: () -> Unit,
    onImageClick: () -> Unit,
    onVideoClick: () -> Unit,
    onFileClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val bubbleShape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isMine) 20.dp else 6.dp,
        bottomEnd = if (isMine) 6.dp else 20.dp,
    )
    val bubbleBg = if (isMine) {
        Brush.linearGradient(listOf(palette.selfBubble, palette.accentSecondary.copy(alpha = 0.92f)))
    } else {
        Brush.linearGradient(listOf(palette.peerBubble, palette.peerBubble))
    }
    val textColor = if (isMine) palette.selfBubbleText else palette.peerBubbleText

    when (msgType) {
        MessageType.STICKER -> {
            Box(
                modifier = Modifier.combinedClickable(onClick = {}, onLongClick = onLongClick)
            ) {
                GlassStickerBubble(
                    stickerId = msg.stickerId,
                    fallbackLabel = msg.content.removePrefix("[表情] "),
                    size = 112.dp,
                )
            }
        }
        MessageType.IMAGE -> {
            Box(
                modifier = Modifier
                    .size(width = 190.dp, height = 220.dp)
                    .clip(bubbleShape)
                    .border(1.dp, palette.glassBorder, bubbleShape)
                    .combinedClickable(onClick = onImageClick, onLongClick = onLongClick),
            ) {
                AsyncImage(
                    model = msg.mediaUri,
                    contentDescription = "图片消息",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        MessageType.VIDEO -> {
            Box(
                modifier = Modifier
                    .size(width = 210.dp, height = 150.dp)
                    .clip(bubbleShape)
                    .background(Color(0xFF101828))
                    .border(1.dp, palette.glassBorder, bubbleShape)
                    .combinedClickable(onClick = onVideoClick, onLongClick = onLongClick),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = msg.mediaUri,
                    contentDescription = "视频缩略图",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, "播放视频", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
        else -> {
            Box(
                modifier = Modifier
                    .clip(bubbleShape)
                    .background(bubbleBg)
                    .border(
                        width = 0.9.dp,
                        color = if (isMine) Color.White.copy(alpha = 0.3f) else palette.glassBorder,
                        shape = bubbleShape,
                    )
                    .combinedClickable(
                        onClick = {
                            when (msgType) {
                                MessageType.VOICE -> onVoiceClick()
                                MessageType.FILE -> onFileClick()
                                else -> Unit
                            }
                        },
                        onLongClick = onLongClick,
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Column {
                    if (!msg.replyPreview.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isMine) Color.White.copy(alpha = 0.2f)
                                    else palette.glassSubtleFill
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = msg.replyPreview,
                                fontSize = 11.sp,
                                color = textColor.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    when (msgType) {
                        MessageType.VOICE -> {
                            val barWidth = (64 + msg.durationSec * 8).coerceIn(80, 175).dp
                            Row(
                                modifier = Modifier.width(barWidth),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                            ) {
                                Icon(
                                    imageVector = if (isPlayingVoice) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                                    contentDescription = if (isPlayingVoice) "停止播放" else "播放语音",
                                    tint = textColor,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPlayingVoice) "播放中 ${msg.durationSec}\"" else "${msg.durationSec}\"",
                                    color = textColor,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                )
                            }
                        }
                        MessageType.FILE -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isMine) Color.White.copy(alpha = 0.25f) else GlassAmber.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Description,
                                        "文件",
                                        tint = if (isMine) Color.White else GlassAmber,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = msg.mediaName ?: "未知文件",
                                        color = textColor,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = formatFileSize(msg.mediaSizeBytes),
                                        color = textColor.copy(alpha = 0.78f),
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        }
                        MessageType.CALL -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (msg.content.contains("视频")) Icons.Rounded.Videocam else Icons.Rounded.Call,
                                    contentDescription = null,
                                    tint = textColor,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(msg.content, color = textColor, fontSize = 14.sp)
                            }
                        }
                        else -> {
                            Text(
                                text = msg.content,
                                color = textColor,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
