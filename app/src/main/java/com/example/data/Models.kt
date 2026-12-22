package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class OnlineStatus(val label: String, val networkHint: String) {
    ONLINE("在线", "5G"),
    AWAY("离开", ""),
    BUSY("忙碌", ""),
    HIDDEN("隐身", ""),
    MUSIC("听歌中", "Hi-Fi"),
    STUDY("学习中", "专注");

    companion object {
        fun fromKey(key: String): OnlineStatus =
            entries.firstOrNull { it.name == key } ?: ONLINE
    }
}

enum class MessageType {
    TEXT,
    VOICE,
    IMAGE,
    VIDEO,
    FILE,
    STICKER,
    SYSTEM,
    CALL;

    companion object {
        fun fromKey(key: String): MessageType =
            entries.firstOrNull { it.name == key } ?: TEXT
    }
}

enum class ConversationType {
    PRIVATE,
    GROUP;

    companion object {
        fun fromKey(key: String): ConversationType =
            entries.firstOrNull { it.name == key } ?: PRIVATE
    }
}

enum class GroupRole(val label: String) {
    OWNER("群主"),
    ADMIN("管理员"),
    MEMBER("成员");

    companion object {
        fun fromKey(key: String): GroupRole =
            entries.firstOrNull { it.name == key } ?: MEMBER
    }
}

enum class FriendRequestStatus(val label: String) {
    PENDING("等待验证"),
    ACCEPTED("已同意"),
    REJECTED("已拒绝");

    companion object {
        fun fromKey(key: String): FriendRequestStatus =
            entries.firstOrNull { it.name == key } ?: PENDING
    }
}

@Entity(tableName = "users")
data class UserAccount(
    @PrimaryKey val uid: String,
    val account: String,
    val qqNumber: String,
    val passwordHash: String,
    val nickname: String,
    val bio: String = "这个人很懒，什么也没留下",
    val nudgeSuffix: String = "的小脑袋",
    val avatarIndex: Int = 0,
    val onlineStatus: String = OnlineStatus.ONLINE.name,
    val isPresetContact: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "friendships",
    primaryKeys = ["ownerUid", "friendUid"]
)
data class Friendship(
    val ownerUid: String,
    val friendUid: String,
    val groupCategory: String = "我的好友",
    val remark: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "friend_requests")
data class FriendRequest(
    @PrimaryKey val id: String,
    val fromUid: String,
    val toUid: String,
    val verifyMessage: String,
    val status: String = FriendRequestStatus.PENDING.name,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "conversations")
data class Conversation(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val type: String, // PRIVATE / GROUP
    val title: String,
    val avatarIndex: Int = 0,
    val announcement: String = "",
    val creatorUid: String = "",
    val peerUid: String? = null,
    val isMutedAll: Boolean = false,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val lastMessagePreview: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "conversation_members",
    primaryKeys = ["conversationId", "memberUid"]
)
data class ConversationMember(
    val conversationId: String,
    val memberUid: String,
    val role: String = GroupRole.MEMBER.name,
    val isMuted: Boolean = false,
    val joinedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "messages")
data class ChatMessage(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderUid: String,
    val type: String = MessageType.TEXT.name,
    val content: String = "",
    val mediaUri: String? = null,
    val mediaName: String? = null,
    val mediaSizeBytes: Long = 0L,
    val durationSec: Int = 0,
    val stickerId: String? = null,
    val replyToMessageId: String? = null,
    val replyPreview: String? = null,
    val isRecalled: Boolean = false,
    val originalRecalledText: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "moment_posts")
data class MomentPost(
    @PrimaryKey val id: String,
    val authorUid: String,
    val content: String,
    val imageUrisCsv: String = "",
    val visibility: String = "公开",
    val sampleCardStyle: Int = -1, // >= 0 renders rich built-in glass scenic card
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "moment_likes",
    primaryKeys = ["postId", "userUid"]
)
data class MomentLike(
    val postId: String,
    val userUid: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "moment_comments")
data class MomentComment(
    @PrimaryKey val id: String,
    val postId: String,
    val authorUid: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class FriendListItem(
    val user: UserAccount,
    val category: String,
    val remark: String,
) {
    val displayName: String get() = remark.ifBlank { user.nickname }
}

data class FriendRequestDisplay(
    val request: FriendRequest,
    val otherUser: UserAccount,
    val isIncoming: Boolean,
)

data class GroupMemberDisplay(
    val member: ConversationMember,
    val user: UserAccount,
)

data class MomentPostDisplay(
    val post: MomentPost,
    val author: UserAccount,
    val likes: List<UserAccount>,
    val comments: List<Pair<MomentComment, UserAccount>>,
    val isLikedByMe: Boolean,
)

data class CallSession(
    val conversationId: String,
    val peerName: String,
    val peerAvatarIndex: Int,
    val isVideo: Boolean,
    val isGroup: Boolean,
    val startedAtMs: Long = System.currentTimeMillis(),
)
