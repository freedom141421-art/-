package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.GlassFloatingNavBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CallOverlayScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.CreateGroupDialog
import com.example.ui.screens.FriendRequestsScreen
import com.example.ui.screens.GroupManageScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.MomentsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.LiquidChatTheme
import com.example.ui.theme.LocalGlassPalette
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ChatViewModel
import com.example.viewmodel.MainTab
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: ChatViewModel = viewModel()
            val darkGlass by vm.darkGlassTheme.collectAsStateWithLifecycle()

            LaunchedEffect(darkGlass) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkGlass) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkGlass) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                )
            }

            LiquidChatTheme(darkTheme = darkGlass) {
                LiquidChatRoot(vm = vm)
            }
        }
    }
}

@Composable
private fun LiquidChatRoot(vm: ChatViewModel) {
    val authChecked by vm.authChecked.collectAsStateWithLifecycle()
    val currentUserId by vm.currentUserId.collectAsStateWithLifecycle()
    val currentUser by vm.currentUser.collectAsStateWithLifecycle()
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val friends by vm.friends.collectAsStateWithLifecycle()
    val friendRequests by vm.friendRequests.collectAsStateWithLifecycle()
    val pendingRequestCount by vm.pendingRequestCount.collectAsStateWithLifecycle()
    val moments by vm.moments.collectAsStateWithLifecycle()
    val allUsers by vm.allUsers.collectAsStateWithLifecycle()
    val searchResults by vm.searchResults.collectAsStateWithLifecycle()
    val currentTab by vm.currentTab.collectAsStateWithLifecycle()
    val activeScreen by vm.activeScreen.collectAsStateWithLifecycle()
    val activeCall by vm.activeCall.collectAsStateWithLifecycle()
    val darkGlass by vm.darkGlassTheme.collectAsStateWithLifecycle()
    val autoReply by vm.autoReplyEnabled.collectAsStateWithLifecycle()

    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        vm.toastEvent.collect { msg ->
            toastMessage = msg
        }
    }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2300L)
            toastMessage = null
        }
    }

    val totalUnread = remember(conversations) {
        conversations.filter { !it.isMuted }.sumOf { it.unreadCount }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!authChecked) {
            LiquidGlassBackground {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LocalGlassPalette.current.accent)
                }
            }
        } else if (currentUserId.isNullOrBlank()) {
            AuthScreen(
                onLogin = { account, password, onResult ->
                    vm.login(account, password, onResult)
                },
                onRegister = { account, nick, password, avatarIdx, status, onResult ->
                    vm.register(account, nick, password, avatarIdx, status, onResult)
                },
            )
        } else {
            LiquidGlassBackground {
                Crossfade(targetState = activeScreen, label = "screen_transition") { screen ->
                    when (screen) {
                        is AppScreen.Home -> {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Crossfade(targetState = currentTab, label = "tab_transition") { tab ->
                                    when (tab) {
                                        MainTab.MESSAGES -> MessagesScreen(
                                            currentUser = currentUser,
                                            conversations = conversations,
                                            friends = friends,
                                            allUsers = allUsers,
                                            onOpenChat = { vm.openChat(it) },
                                            onOpenPrivateChat = { vm.openPrivateChatWith(it) },
                                            onTogglePin = { vm.togglePin(it) },
                                            onToggleMute = { vm.toggleMute(it) },
                                            onMarkRead = { vm.markRead(it) },
                                            onDeleteConversation = { vm.deleteConversation(it) },
                                            onOpenCreateGroup = { showCreateGroupDialog = true },
                                            onOpenFriendRequests = { vm.openFriendRequests() },
                                            onStatusChange = { vm.updateOnlineStatus(it) },
                                        )
                                        MainTab.CONTACTS -> ContactsScreen(
                                            friends = friends,
                                            conversations = conversations,
                                            pendingRequestCount = pendingRequestCount,
                                            onOpenFriendRequests = { vm.openFriendRequests() },
                                            onOpenCreateGroup = { showCreateGroupDialog = true },
                                            onOpenPrivateChat = { vm.openPrivateChatWith(it) },
                                            onOpenGroupChat = { vm.openChat(it) },
                                            onUpdateFriendMeta = { fuid, remark, cat ->
                                                vm.updateFriendMeta(fuid, remark, cat)
                                            },
                                            onDeleteFriend = { vm.deleteFriend(it) },
                                        )
                                        MainTab.MOMENTS -> MomentsScreen(
                                            currentUser = currentUser,
                                            posts = moments,
                                            onPublish = { text, uris, vis ->
                                                vm.publishMoment(text, uris, vis) {}
                                            },
                                            onDeletePost = { vm.deleteMoment(it) },
                                            onToggleLike = { vm.toggleMomentLike(it) },
                                            onAddComment = { pid, text -> vm.addMomentComment(pid, text) },
                                        )
                                        MainTab.PROFILE -> ProfileScreen(
                                            currentUser = currentUser,
                                            darkGlassTheme = darkGlass,
                                            autoReplyEnabled = autoReply,
                                            onToggleDarkGlass = { vm.toggleDarkGlass(it) },
                                            onToggleAutoReply = { vm.toggleAutoReply(it) },
                                            onUpdateStatus = { vm.updateOnlineStatus(it) },
                                            onUpdateProfile = { nick, bio, nudge, avatarIdx ->
                                                vm.updateProfile(nick, bio, nudge, avatarIdx)
                                            },
                                            onChangePassword = { old, new, cb ->
                                                vm.changePassword(old, new, cb)
                                            },
                                            onSignOut = { vm.signOut() },
                                            onToast = { vm.emitToast(it) },
                                        )
                                    }
                                }
                                GlassFloatingNavBar(
                                    currentTab = currentTab,
                                    unreadMessages = totalUnread,
                                    pendingRequests = pendingRequestCount,
                                    onSelectTab = { vm.selectTab(it) },
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                )
                            }
                        }

                        is AppScreen.Chat -> {
                            val conv by vm.observeConversation(screen.conversationId)
                                .collectAsStateWithLifecycle(initialValue = conversations.firstOrNull { it.id == screen.conversationId })
                            val msgs by vm.observeMessages(screen.conversationId)
                                .collectAsStateWithLifecycle(initialValue = emptyList())
                            val members by vm.observeGroupMembers(screen.conversationId)
                                .collectAsStateWithLifecycle(initialValue = emptyList())

                            ChatDetailScreen(
                                conversation = conv,
                                messages = msgs,
                                members = members,
                                currentUser = currentUser,
                                allUsers = allUsers,
                                onBack = { vm.navigateBack() },
                                onOpenGroupManage = { vm.openGroupManage(screen.conversationId) },
                                onSendText = { text, replyTo, replyName ->
                                    vm.sendTextMessage(screen.conversationId, text, replyTo, replyName)
                                },
                                onSendVoice = { path, dur ->
                                    vm.sendVoiceMessage(screen.conversationId, path, dur)
                                },
                                onSendMedia = { type, uri, name, size ->
                                    vm.sendMediaMessage(screen.conversationId, type, uri, name, size)
                                },
                                onSendSticker = { sid, label ->
                                    vm.sendStickerMessage(screen.conversationId, sid, label)
                                },
                                onSendNudge = { targetUid ->
                                    vm.sendNudge(screen.conversationId, targetUid)
                                },
                                onRecallMessage = { vm.recallMessage(it) },
                                onDeleteMessage = { vm.deleteMessage(it) },
                                onStartCall = { isVideo ->
                                    conv?.let { vm.startCall(it, isVideo) }
                                },
                                onToast = { vm.emitToast(it) },
                            )
                        }

                        is AppScreen.GroupManage -> {
                            val conv by vm.observeConversation(screen.conversationId)
                                .collectAsStateWithLifecycle(initialValue = conversations.firstOrNull { it.id == screen.conversationId })
                            val members by vm.observeGroupMembers(screen.conversationId)
                                .collectAsStateWithLifecycle(initialValue = emptyList())

                            GroupManageScreen(
                                conversation = conv,
                                members = members,
                                friends = friends,
                                currentUser = currentUser,
                                onBack = { vm.navigateBack() },
                                onUpdateInfo = { title, ann -> vm.updateGroupInfo(screen.conversationId, title, ann) },
                                onInviteMembers = { vm.inviteMembers(screen.conversationId, it) },
                                onToggleAdmin = { vm.toggleAdmin(screen.conversationId, it) },
                                onToggleMemberMute = { vm.toggleMemberMute(screen.conversationId, it) },
                                onRemoveMember = { vm.removeMember(screen.conversationId, it) },
                                onToggleMuteAll = { vm.toggleGroupMuteAll(screen.conversationId) },
                                onTogglePin = { vm.togglePin(screen.conversationId) },
                                onToggleMuteNotify = { vm.toggleMute(screen.conversationId) },
                                onClearHistory = { vm.clearHistory(screen.conversationId) },
                                onDeleteGroup = { vm.deleteConversation(screen.conversationId) },
                            )
                        }

                        is AppScreen.FriendRequests -> {
                            FriendRequestsScreen(
                                requests = friendRequests,
                                searchResults = searchResults,
                                friends = friends,
                                onBack = { vm.navigateBack() },
                                onSearch = { vm.refreshUserSearch(it) },
                                onSendRequest = { toUid, msg -> vm.sendFriendRequest(toUid, msg) },
                                onRespond = { reqId, accept -> vm.respondFriendRequest(reqId, accept) },
                            )
                        }
                    }
                }
            }
        }

        // Create Group Modal
        if (showCreateGroupDialog) {
            CreateGroupDialog(
                friends = friends,
                onDismiss = { showCreateGroupDialog = false },
                onCreate = { name, uids ->
                    vm.createGroup(name, uids) { res ->
                        if (res.isSuccess) showCreateGroupDialog = false
                        else vm.emitToast(res.exceptionOrNull()?.message ?: "创建失败")
                    }
                },
            )
        }

        // Active Voice / Video Call Full-screen Overlay
        AnimatedVisibility(
            visible = activeCall != null,
            enter = fadeIn() + slideInVertically { it / 4 },
            exit = fadeOut() + slideOutVertically { it / 4 },
        ) {
            activeCall?.let { session ->
                CallOverlayScreen(
                    session = session,
                    onEndCall = { duration -> vm.endCall(duration) },
                )
            }
        }

        // Floating Glass Toast Pill
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 24.dp, end = 24.dp),
        ) {
            toastMessage?.let { text ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xD9101A2E))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = text,
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}
