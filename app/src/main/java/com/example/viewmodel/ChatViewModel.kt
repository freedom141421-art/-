package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CallSession
import com.example.data.ChatMessage
import com.example.data.ChatRepository
import com.example.data.Conversation
import com.example.data.FriendListItem
import com.example.data.FriendRequestDisplay
import com.example.data.GroupMemberDisplay
import com.example.data.MessageType
import com.example.data.MomentPostDisplay
import com.example.data.OnlineStatus
import com.example.data.SessionStore
import com.example.data.UserAccount
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    MESSAGES,
    CONTACTS,
    MOMENTS,
    PROFILE,
}

sealed interface AppScreen {
    data object Home : AppScreen
    data class Chat(val conversationId: String) : AppScreen
    data class GroupManage(val conversationId: String) : AppScreen
    data object FriendRequests : AppScreen
}

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = ChatRepository(db.appDao())
    private val sessionStore = SessionStore(application)

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvent = _toastEvent.asSharedFlow()

    val currentUserId: StateFlow<String?> = sessionStore.currentUserId
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val darkGlassTheme: StateFlow<Boolean> = sessionStore.darkGlassTheme
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val autoReplyEnabled: StateFlow<Boolean> = sessionStore.autoReplyEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _authChecked = MutableStateFlow(false)
    val authChecked: StateFlow<Boolean> = _authChecked.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.MESSAGES)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _activeScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val activeScreen: StateFlow<AppScreen> = _activeScreen.asStateFlow()

    private val _activeCall = MutableStateFlow<CallSession?>(null)
    val activeCall: StateFlow<CallSession?> = _activeCall.asStateFlow()

    private val _searchResults = MutableStateFlow<List<UserAccount>>(emptyList())
    val searchResults: StateFlow<List<UserAccount>> = _searchResults.asStateFlow()

    val allUsers: StateFlow<List<UserAccount>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val currentUser: StateFlow<UserAccount?> = currentUserId
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(null) else repository.observeUser(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val conversations: StateFlow<List<Conversation>> = currentUserId
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeConversations(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val friends: StateFlow<List<FriendListItem>> = currentUserId
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeFriends(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val friendRequests: StateFlow<List<FriendRequestDisplay>> = currentUserId
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeFriendRequests(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val pendingRequestCount: StateFlow<Int> = currentUserId
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(0) else repository.observePendingRequestCount(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)

    val moments: StateFlow<List<MomentPostDisplay>> = currentUserId
        .flatMapLatest { uid -> if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeMoments(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensurePresetData()
            _authChecked.value = true
        }
    }

    fun emitToast(message: String) {
        _toastEvent.tryEmit(message)
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun openChat(conversationId: String) {
        _activeScreen.value = AppScreen.Chat(conversationId)
        viewModelScope.launch {
            repository.markConversationRead(conversationId)
        }
    }

    fun openPrivateChatWith(friendUid: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val convId = repository.openOrCreatePrivateConversation(uid, friendUid)
            _activeScreen.value = AppScreen.Chat(convId)
            repository.markConversationRead(convId)
        }
    }

    fun openGroupManage(conversationId: String) {
        _activeScreen.value = AppScreen.GroupManage(conversationId)
    }

    fun openFriendRequests() {
        _activeScreen.value = AppScreen.FriendRequests
        refreshUserSearch("")
    }

    fun navigateBack() {
        when (val screen = _activeScreen.value) {
            is AppScreen.GroupManage -> _activeScreen.value = AppScreen.Chat(screen.conversationId)
            is AppScreen.Chat, is AppScreen.FriendRequests -> _activeScreen.value = AppScreen.Home
            is AppScreen.Home -> Unit
        }
    }

    // --- Flows scoped to a conversation ---

    fun observeConversation(conversationId: String) = repository.observeConversation(conversationId)
    fun observeMessages(conversationId: String) = repository.observeMessages(conversationId)
    fun observeGroupMembers(conversationId: String) = repository.observeGroupMembers(conversationId)

    // --- Auth ---

    fun register(
        account: String,
        nickname: String,
        password: String,
        avatarIndex: Int,
        status: OnlineStatus,
        onResult: (Result<Unit>) -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.register(account, nickname, password, avatarIndex, status)
            result.onSuccess { user ->
                sessionStore.setCurrentUserId(user.uid)
                _activeScreen.value = AppScreen.Home
                _currentTab.value = MainTab.MESSAGES
                emitToast("注册成功！你的琉璃号为 ${user.qqNumber}")
                onResult(Result.success(Unit))
            }.onFailure { err ->
                onResult(Result.failure(err))
            }
        }
    }

    fun login(
        account: String,
        password: String,
        onResult: (Result<Unit>) -> Unit,
    ) {
        viewModelScope.launch {
            val result = repository.login(account, password)
            result.onSuccess { user ->
                sessionStore.setCurrentUserId(user.uid)
                _activeScreen.value = AppScreen.Home
                _currentTab.value = MainTab.MESSAGES
                emitToast("欢迎回来，${user.nickname}")
                onResult(Result.success(Unit))
            }.onFailure { err ->
                onResult(Result.failure(err))
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            _activeCall.value = null
            _activeScreen.value = AppScreen.Home
            sessionStore.setCurrentUserId(null)
            emitToast("已退出登录")
        }
    }

    fun toggleDarkGlass(dark: Boolean) {
        viewModelScope.launch { sessionStore.setDarkGlassTheme(dark) }
    }

    fun toggleAutoReply(enabled: Boolean) {
        viewModelScope.launch { sessionStore.setAutoReplyEnabled(enabled) }
    }

    // --- Profile ---

    fun updateProfile(
        nickname: String,
        bio: String,
        nudgeSuffix: String,
        avatarIndex: Int,
        onResult: (Result<Unit>) -> Unit = {},
    ) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.updateProfile(uid, nickname, bio, nudgeSuffix, avatarIndex)
            if (res.isSuccess) emitToast("个人资料已更新")
            onResult(res)
        }
    }

    fun updateOnlineStatus(status: OnlineStatus) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            repository.updateOnlineStatus(uid, status)
            emitToast("状态已切换为「${status.label}」")
        }
    }

    fun changePassword(oldPassword: String, newPassword: String, onResult: (Result<Unit>) -> Unit) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.changePassword(uid, oldPassword, newPassword)
            if (res.isSuccess) emitToast("密码修改成功")
            onResult(res)
        }
    }

    // --- Messaging ---

    fun sendTextMessage(
        conversationId: String,
        text: String,
        replyTo: ChatMessage? = null,
        replySenderName: String? = null,
    ) {
        val uid = currentUserId.value ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val replyPreview = replyTo?.let { "${replySenderName ?: "消息"}: ${it.content.take(36)}" }
        viewModelScope.launch {
            val sent = repository.sendMessage(
                conversationId = conversationId,
                senderUid = uid,
                type = MessageType.TEXT,
                content = clean,
                replyToMessageId = replyTo?.id,
                replyPreview = replyPreview,
            )
            maybeSimulateReply(conversationId, uid, sent)
        }
    }

    fun sendVoiceMessage(conversationId: String, path: String?, durationSec: Int) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val sent = repository.sendMessage(
                conversationId = conversationId,
                senderUid = uid,
                type = MessageType.VOICE,
                content = "[语音] ${durationSec}\"",
                mediaUri = path,
                durationSec = durationSec.coerceAtLeast(1),
            )
            maybeSimulateReply(conversationId, uid, sent)
        }
    }

    fun sendMediaMessage(
        conversationId: String,
        type: MessageType,
        uri: String,
        name: String,
        sizeBytes: Long = 0L,
        durationSec: Int = 0,
    ) {
        val uid = currentUserId.value ?: return
        val label = when (type) {
            MessageType.IMAGE -> "[图片]"
            MessageType.VIDEO -> "[视频]"
            MessageType.FILE -> "[文件] $name"
            else -> name
        }
        viewModelScope.launch {
            val sent = repository.sendMessage(
                conversationId = conversationId,
                senderUid = uid,
                type = type,
                content = label,
                mediaUri = uri,
                mediaName = name,
                mediaSizeBytes = sizeBytes,
                durationSec = durationSec,
            )
            maybeSimulateReply(conversationId, uid, sent)
        }
    }

    fun sendStickerMessage(conversationId: String, stickerId: String, label: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val sent = repository.sendMessage(
                conversationId = conversationId,
                senderUid = uid,
                type = MessageType.STICKER,
                content = "[表情] $label",
                stickerId = stickerId,
            )
            maybeSimulateReply(conversationId, uid, sent)
        }
    }

    fun sendNudge(conversationId: String, targetUid: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            repository.sendNudge(conversationId, uid, targetUid)
        }
    }

    fun recallMessage(messageId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val ok = repository.recallMessage(messageId, uid)
            if (ok) emitToast("已撤回一条消息")
        }
    }

    fun deleteMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    private fun maybeSimulateReply(conversationId: String, currentUid: String, lastMessage: ChatMessage) {
        if (!autoReplyEnabled.value) return
        viewModelScope.launch {
            delay(1100L)
            repository.triggerSimulatedPeerReply(conversationId, currentUid, lastMessage)
        }
    }

    // --- Calls ---

    fun startCall(conversation: Conversation, isVideo: Boolean) {
        _activeCall.value = CallSession(
            conversationId = conversation.id,
            peerName = conversation.title,
            peerAvatarIndex = conversation.avatarIndex,
            isVideo = isVideo,
            isGroup = conversation.type == "GROUP",
        )
    }

    fun endCall(durationSec: Int) {
        val session = _activeCall.value ?: return
        _activeCall.value = null
        val uid = currentUserId.value ?: return
        val label = if (durationSec <= 0) {
            if (session.isVideo) "视频通话 · 已取消" else "语音通话 · 已取消"
        } else {
            val mm = (durationSec / 60).toString().padStart(2, '0')
            val ss = (durationSec % 60).toString().padStart(2, '0')
            if (session.isVideo) "视频通话 · $mm:$ss" else "语音通话 · $mm:$ss"
        }
        viewModelScope.launch {
            repository.sendMessage(
                conversationId = session.conversationId,
                senderUid = uid,
                type = MessageType.CALL,
                content = label,
                durationSec = durationSec,
            )
        }
    }

    // --- Conversations & Groups ---

    fun togglePin(conversationId: String) {
        viewModelScope.launch { repository.togglePinConversation(conversationId) }
    }

    fun toggleMute(conversationId: String) {
        viewModelScope.launch { repository.toggleMuteConversation(conversationId) }
    }

    fun markRead(conversationId: String) {
        viewModelScope.launch { repository.markConversationRead(conversationId) }
    }

    fun clearHistory(conversationId: String) {
        viewModelScope.launch {
            repository.clearConversationMessages(conversationId)
            emitToast("聊天记录已清空")
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            repository.deleteConversation(conversationId)
            if ((_activeScreen.value as? AppScreen.Chat)?.conversationId == conversationId ||
                (_activeScreen.value as? AppScreen.GroupManage)?.conversationId == conversationId
            ) {
                _activeScreen.value = AppScreen.Home
            }
            emitToast("已移除会话")
        }
    }

    fun createGroup(name: String, memberUids: List<String>, onCreated: (Result<String>) -> Unit) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.createGroupConversation(uid, name, memberUids)
            res.onSuccess { convId ->
                emitToast("群聊「$name」已创建")
                _activeScreen.value = AppScreen.Chat(convId)
            }
            onCreated(res)
        }
    }

    fun updateGroupInfo(conversationId: String, title: String, announcement: String) {
        viewModelScope.launch {
            val res = repository.updateGroupInfo(conversationId, title, announcement)
            if (res.isSuccess) emitToast("群资料已更新")
            else emitToast(res.exceptionOrNull()?.message ?: "更新失败")
        }
    }

    fun inviteMembers(conversationId: String, memberUids: List<String>) {
        viewModelScope.launch {
            repository.inviteGroupMembers(conversationId, memberUids)
            emitToast("已邀请新成员入群")
        }
    }

    fun toggleAdmin(conversationId: String, memberUid: String) {
        viewModelScope.launch { repository.toggleMemberAdmin(conversationId, memberUid) }
    }

    fun toggleMemberMute(conversationId: String, memberUid: String) {
        viewModelScope.launch { repository.toggleMemberMute(conversationId, memberUid) }
    }

    fun removeMember(conversationId: String, memberUid: String) {
        viewModelScope.launch { repository.removeGroupMember(conversationId, memberUid) }
    }

    fun toggleGroupMuteAll(conversationId: String) {
        viewModelScope.launch { repository.toggleGroupMuteAll(conversationId) }
    }

    // --- Friends & Requests ---

    fun refreshUserSearch(keyword: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            _searchResults.value = repository.searchUsers(uid, keyword)
        }
    }

    fun sendFriendRequest(toUid: String, message: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.sendFriendRequest(uid, toUid, message)
            if (res.isSuccess) emitToast("好友申请已发送")
            else emitToast(res.exceptionOrNull()?.message ?: "发送失败")
        }
    }

    fun respondFriendRequest(requestId: String, accept: Boolean) {
        viewModelScope.launch {
            repository.respondToFriendRequest(requestId, accept)
            emitToast(if (accept) "已同意好友申请" else "已拒绝好友申请")
        }
    }

    fun updateFriendMeta(friendUid: String, remark: String, category: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            repository.updateFriendRemarkAndCategory(uid, friendUid, remark, category)
            emitToast("好友备注与分组已更新")
        }
    }

    fun deleteFriend(friendUid: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            repository.deleteFriend(uid, friendUid)
            emitToast("已删除好友")
        }
    }

    // --- Moments ---

    fun publishMoment(content: String, imageUris: List<String>, visibility: String, onDone: (Result<Unit>) -> Unit) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = repository.publishMoment(uid, content, imageUris, visibility)
            if (res.isSuccess) emitToast("动态发布成功")
            onDone(res)
        }
    }

    fun deleteMoment(postId: String) {
        viewModelScope.launch {
            repository.deleteMoment(postId)
            emitToast("动态已删除")
        }
    }

    fun toggleMomentLike(postId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch { repository.toggleMomentLike(postId, uid) }
    }

    fun addMomentComment(postId: String, content: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch { repository.addMomentComment(postId, uid, content) }
    }
}
