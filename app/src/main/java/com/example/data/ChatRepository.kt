package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.random.Random

class ChatRepository(private val dao: AppDao) {

    fun observeUser(uid: String): Flow<UserAccount?> = dao.observeUser(uid)

    fun observeAllUsers(): Flow<List<UserAccount>> = dao.observeAllUsers()

    fun observeConversations(ownerUid: String): Flow<List<Conversation>> =
        dao.observeConversations(ownerUid)

    fun observeConversation(conversationId: String): Flow<Conversation?> =
        dao.observeConversation(conversationId)

    fun observeMessages(conversationId: String): Flow<List<ChatMessage>> =
        dao.observeMessages(conversationId)

    fun observeFriends(ownerUid: String): Flow<List<FriendListItem>> =
        combine(
            dao.observeFriendships(ownerUid),
            dao.observeAllUsers(),
        ) { friendships, users ->
            val map = users.associateBy { it.uid }
            friendships.mapNotNull { fs ->
                val user = map[fs.friendUid] ?: return@mapNotNull null
                FriendListItem(user = user, category = fs.groupCategory, remark = fs.remark)
            }
        }

    fun observeFriendRequests(uid: String): Flow<List<FriendRequestDisplay>> =
        combine(
            dao.observeFriendRequests(uid),
            dao.observeAllUsers(),
        ) { requests, users ->
            val map = users.associateBy { it.uid }
            requests.mapNotNull { req ->
                val incoming = req.toUid == uid
                val otherUid = if (incoming) req.fromUid else req.toUid
                val other = map[otherUid] ?: return@mapNotNull null
                FriendRequestDisplay(request = req, otherUser = other, isIncoming = incoming)
            }
        }

    fun observeGroupMembers(conversationId: String): Flow<List<GroupMemberDisplay>> =
        combine(
            dao.observeMembers(conversationId),
            dao.observeAllUsers(),
        ) { members, users ->
            val map = users.associateBy { it.uid }
            members.mapNotNull { member ->
                val user = map[member.memberUid] ?: return@mapNotNull null
                GroupMemberDisplay(member = member, user = user)
            }
        }

    fun observeMoments(currentUid: String): Flow<List<MomentPostDisplay>> =
        combine(
            dao.observeMomentPosts(),
            dao.observeAllMomentLikes(),
            dao.observeAllMomentComments(),
            dao.observeAllUsers(),
        ) { posts, likes, comments, users ->
            val userMap = users.associateBy { it.uid }
            val likesByPost = likes.groupBy { it.postId }
            val commentsByPost = comments.groupBy { it.postId }
            posts.mapNotNull { post ->
                val author = userMap[post.authorUid] ?: return@mapNotNull null
                val postLikes = likesByPost[post.id].orEmpty()
                val likeUsers = postLikes.mapNotNull { userMap[it.userUid] }
                val postComments = commentsByPost[post.id].orEmpty().mapNotNull { c ->
                    val commenter = userMap[c.authorUid] ?: return@mapNotNull null
                    c to commenter
                }
                MomentPostDisplay(
                    post = post,
                    author = author,
                    likes = likeUsers,
                    comments = postComments,
                    isLikedByMe = postLikes.any { it.userUid == currentUid },
                )
            }
        }

    fun observePendingRequestCount(uid: String): Flow<Int> =
        dao.observeFriendRequests(uid).map { list ->
            list.count { it.toUid == uid && it.status == FriendRequestStatus.PENDING.name }
        }

    // --- Seeding & Authentication ---

    suspend fun ensurePresetData() {
        val now = System.currentTimeMillis()
        val presets = listOf(
            UserAccount(
                uid = "preset_linwei",
                account = "linwei",
                qqNumber = "10293847",
                passwordHash = "",
                nickname = "林微",
                bio = "设计是一种让光透进屏幕的方式",
                nudgeSuffix = "的咖啡杯",
                avatarIndex = 0,
                onlineStatus = OnlineStatus.ONLINE.name,
                isPresetContact = true,
                createdAt = now - 86_400_000L * 30,
            ),
            UserAccount(
                uid = "preset_chenyu",
                account = "chenyu",
                qqNumber = "20481024",
                passwordHash = "",
                nickname = "陈宇",
                bio = "正在打磨下一版流畅动画",
                nudgeSuffix = "的机械键盘",
                avatarIndex = 2,
                onlineStatus = OnlineStatus.STUDY.name,
                isPresetContact = true,
                createdAt = now - 86_400_000L * 28,
            ),
            UserAccount(
                uid = "preset_suqing",
                account = "suqing",
                qqNumber = "30992108",
                passwordHash = "",
                nickname = "苏晴",
                bio = "周末海边露营，随时叫我",
                nudgeSuffix = "并递了一杯冰美式",
                avatarIndex = 1,
                onlineStatus = OnlineStatus.MUSIC.name,
                isPresetContact = true,
                createdAt = now - 86_400_000L * 25,
            ),
            UserAccount(
                uid = "preset_guyan",
                account = "guyan",
                qqNumber = "40551822",
                passwordHash = "",
                nickname = "顾言",
                bio = "开会中，急事请直接语音",
                nudgeSuffix = "的肩膀",
                avatarIndex = 3,
                onlineStatus = OnlineStatus.BUSY.name,
                isPresetContact = true,
                createdAt = now - 86_400_000L * 22,
            ),
            UserAccount(
                uid = "preset_zhouhang",
                account = "zhouhang",
                qqNumber = "50662319",
                passwordHash = "",
                nickname = "周航",
                bio = "早八人早八魂，今天也元气满满",
                nudgeSuffix = "并喊了一声冲鸭",
                avatarIndex = 4,
                onlineStatus = OnlineStatus.ONLINE.name,
                isPresetContact = true,
                createdAt = now - 86_400_000L * 18,
            ),
            UserAccount(
                uid = "preset_xuzhixia",
                account = "zhixia",
                qqNumber = "60889910",
                passwordHash = "",
                nickname = "许知夏",
                bio = "胶片摄影爱好者 · 收藏一切云朵",
                nudgeSuffix = "的相机镜头",
                avatarIndex = 6,
                onlineStatus = OnlineStatus.AWAY.name,
                isPresetContact = true,
                createdAt = now - 86_400_000L * 10,
            ),
        )
        dao.insertUsersIgnore(presets)

        if (dao.countMomentPosts() == 0) {
            val post1 = MomentPost(
                id = "moment_seed_1",
                authorUid = "preset_suqing",
                content = "今天傍晚的海面像一块温热的液态琉璃，风里都是淡淡的橘子味。大家这周都去哪里散步了？",
                visibility = "公开",
                sampleCardStyle = 0,
                createdAt = now - 3_600_000L * 2,
            )
            val post2 = MomentPost(
                id = "moment_seed_2",
                authorUid = "preset_linwei",
                content = "给新聊天界面调了一整天的毛玻璃高光边缘，现在看起来终于有了透亮呼吸感。",
                visibility = "公开",
                sampleCardStyle = 1,
                createdAt = now - 3_600_000L * 6,
            )
            val post3 = MomentPost(
                id = "moment_seed_3",
                authorUid = "preset_chenyu",
                content = "整理完一整个季度的歌单，耳机一戴世界就安静下来了，晚安各位。",
                visibility = "公开",
                sampleCardStyle = 2,
                createdAt = now - 86_400_000L,
            )
            dao.upsertMomentPost(post1)
            dao.upsertMomentPost(post2)
            dao.upsertMomentPost(post3)

            dao.insertMomentLike(MomentLike("moment_seed_1", "preset_linwei", now - 3_000_000L))
            dao.insertMomentLike(MomentLike("moment_seed_1", "preset_zhouhang", now - 2_400_000L))
            dao.insertMomentLike(MomentLike("moment_seed_2", "preset_suqing", now - 10_000_000L))

            dao.insertMomentComment(
                MomentComment(
                    id = "cmt_seed_1",
                    postId = "moment_seed_1",
                    authorUid = "preset_linwei",
                    content = "色调太温柔了，周末我也想去看海！",
                    createdAt = now - 2_800_000L,
                )
            )
            dao.insertMomentComment(
                MomentComment(
                    id = "cmt_seed_2",
                    postId = "moment_seed_2",
                    authorUid = "preset_chenyu",
                    content = "细节拉满，浅色模式和深色极夜都很好看。",
                    createdAt = now - 9_200_000L,
                )
            )
        }
    }

    suspend fun register(
        account: String,
        nickname: String,
        password: String,
        avatarIndex: Int,
        initialStatus: OnlineStatus,
    ): Result<UserAccount> {
        val cleanAccount = account.trim()
        val cleanNick = nickname.trim()
        if (cleanAccount.length < 3 || cleanAccount.length > 24) {
            return Result.failure(IllegalArgumentException("账号长度需在 3～24 个字符之间"))
        }
        if (cleanNick.isEmpty() || cleanNick.length > 18) {
            return Result.failure(IllegalArgumentException("昵称长度需在 1～18 个字符之间"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("密码长度至少为 6 位"))
        }
        ensurePresetData()
        if (dao.getUserByAccountOrQq(cleanAccount) != null) {
            return Result.failure(IllegalArgumentException("该账号或 QQ 号已被注册"))
        }
        val uid = "user_${UUID.randomUUID().toString().take(8)}"
        val qqNumber = generateUniqueQqNumber()
        val user = UserAccount(
            uid = uid,
            account = cleanAccount,
            qqNumber = qqNumber,
            passwordHash = PasswordHasher.hashPassword(password),
            nickname = cleanNick,
            bio = "新加入琉璃聊，欢迎拍一拍我",
            nudgeSuffix = "的琉璃泡泡",
            avatarIndex = avatarIndex,
            onlineStatus = initialStatus.name,
            isPresetContact = false,
            createdAt = System.currentTimeMillis(),
        )
        dao.upsertUser(user)
        seedStarterWorkspaceForUser(user)
        return Result.success(user)
    }

    suspend fun login(account: String, password: String): Result<UserAccount> {
        val cleanAccount = account.trim()
        if (cleanAccount.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("请输入账号和密码"))
        }
        ensurePresetData()
        val user = dao.getUserByAccountOrQq(cleanAccount)
            ?: return Result.failure(IllegalArgumentException("账号不存在，请先注册"))
        if (user.isPresetContact || user.passwordHash.isEmpty()) {
            return Result.failure(IllegalArgumentException("该账号为系统联系人，请使用注册账号登录"))
        }
        if (!PasswordHasher.verifyPassword(password, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("密码不正确，请重新输入"))
        }
        return Result.success(user)
    }

    suspend fun changePassword(uid: String, oldPassword: String, newPassword: String): Result<Unit> {
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("新密码至少需要 6 位"))
        }
        val user = dao.getUserById(uid)
            ?: return Result.failure(IllegalArgumentException("用户不存在"))
        if (!PasswordHasher.verifyPassword(oldPassword, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("原密码验证失败"))
        }
        dao.updateUser(user.copy(passwordHash = PasswordHasher.hashPassword(newPassword)))
        return Result.success(Unit)
    }

    private suspend fun generateUniqueQqNumber(): String {
        repeat(10) {
            val candidate = (10_000_000L + Random.nextLong(89_999_999L)).toString()
            if (dao.getUserByAccountOrQq(candidate) == null) return candidate
        }
        return (System.currentTimeMillis() % 100_000_000L).toString().padStart(8, '8')
    }

    private suspend fun seedStarterWorkspaceForUser(user: UserAccount) {
        val now = System.currentTimeMillis()
        // Friendships grouped like QQ
        val starterFriends = listOf(
            Friendship(user.uid, "preset_linwei", "特别关心", ""),
            Friendship(user.uid, "preset_suqing", "特别关心", ""),
            Friendship(user.uid, "preset_chenyu", "我的好友", ""),
            Friendship(user.uid, "preset_guyan", "公司同事", ""),
            Friendship(user.uid, "preset_zhouhang", "校园同学", ""),
        )
        starterFriends.forEach { dao.upsertFriendship(it) }

        // Incoming pending friend request
        dao.upsertFriendRequest(
            FriendRequest(
                id = "req_seed_${user.uid}",
                fromUid = "preset_xuzhixia",
                toUid = user.uid,
                verifyMessage = "你好呀，在动态里看到你啦，一起交流摄影和日常吧～",
                status = FriendRequestStatus.PENDING.name,
                createdAt = now - 600_000L,
            )
        )

        // Private conversation with 林微 (pinned)
        val linweiConvId = "conv_priv_${user.uid}_linwei"
        dao.upsertConversation(
            Conversation(
                id = linweiConvId,
                ownerUid = user.uid,
                type = ConversationType.PRIVATE.name,
                title = "林微",
                avatarIndex = 0,
                peerUid = "preset_linwei",
                isPinned = true,
                lastMessagePreview = "双击我的头像可以试试拍一拍哦～",
                lastMessageTime = now - 120_000L,
                unreadCount = 2,
                createdAt = now - 3_600_000L,
            )
        )
        dao.insertMessagesIgnore(
            listOf(
                ChatMessage(
                    id = "msg_seed_1_${user.uid}",
                    conversationId = linweiConvId,
                    senderUid = "preset_linwei",
                    type = MessageType.TEXT.name,
                    content = "嗨 ${user.nickname}！欢迎来到琉璃聊，这套液态玻璃界面是不是很通透？",
                    createdAt = now - 480_000L,
                ),
                ChatMessage(
                    id = "msg_seed_2_${user.uid}",
                    conversationId = linweiConvId,
                    senderUid = "preset_linwei",
                    type = MessageType.VOICE.name,
                    content = "语音消息",
                    durationSec = 6,
                    createdAt = now - 300_000L,
                ),
                ChatMessage(
                    id = "msg_seed_3_${user.uid}",
                    conversationId = linweiConvId,
                    senderUid = "preset_linwei",
                    type = MessageType.TEXT.name,
                    content = "双击我的头像可以试试拍一拍哦～长按消息还能撤回、引用和复制。",
                    createdAt = now - 120_000L,
                ),
            )
        )

        // Private conversation with 苏晴
        val suqingConvId = "conv_priv_${user.uid}_suqing"
        dao.upsertConversation(
            Conversation(
                id = suqingConvId,
                ownerUid = user.uid,
                type = ConversationType.PRIVATE.name,
                title = "苏晴",
                avatarIndex = 1,
                peerUid = "preset_suqing",
                lastMessagePreview = "[表情] 收到",
                lastMessageTime = now - 1_500_000L,
                unreadCount = 1,
                createdAt = now - 5_000_000L,
            )
        )
        dao.insertMessagesIgnore(
            listOf(
                ChatMessage(
                    id = "msg_seed_sq1_${user.uid}",
                    conversationId = suqingConvId,
                    senderUid = "preset_suqing",
                    type = MessageType.TEXT.name,
                    content = "周末海边天气预报大晴天，别忘了带墨镜和冷萃咖啡！",
                    createdAt = now - 1_800_000L,
                ),
                ChatMessage(
                    id = "msg_seed_sq2_${user.uid}",
                    conversationId = suqingConvId,
                    senderUid = "preset_suqing",
                    type = MessageType.STICKER.name,
                    content = "[表情] 收到",
                    stickerId = "ok",
                    createdAt = now - 1_500_000L,
                ),
            )
        )

        // Group chat: 琉璃设计小分队 (current user is OWNER so they can test full group management!)
        val groupConvId = "conv_grp_${user.uid}_design"
        dao.upsertConversation(
            Conversation(
                id = groupConvId,
                ownerUid = user.uid,
                type = ConversationType.GROUP.name,
                title = "琉璃设计小分队",
                avatarIndex = 5,
                announcement = "本周五下午 3 点同步新版本交互方案，记得上传最新原型文件到群里。",
                creatorUid = user.uid,
                lastMessagePreview = "陈宇：[文件] LiquidGlass_v2.pdf",
                lastMessageTime = now - 3_600_000L,
                unreadCount = 3,
                createdAt = now - 86_400_000L,
            )
        )
        dao.insertMembersIgnore(
            listOf(
                ConversationMember(groupConvId, user.uid, GroupRole.OWNER.name, false, now - 86_400_000L),
                ConversationMember(groupConvId, "preset_linwei", GroupRole.ADMIN.name, false, now - 86_000_000L),
                ConversationMember(groupConvId, "preset_chenyu", GroupRole.MEMBER.name, false, now - 85_000_000L),
                ConversationMember(groupConvId, "preset_suqing", GroupRole.MEMBER.name, false, now - 84_000_000L),
                ConversationMember(groupConvId, "preset_zhouhang", GroupRole.MEMBER.name, false, now - 83_000_000L),
            )
        )
        dao.insertMessagesIgnore(
            listOf(
                ChatMessage(
                    id = "msg_grp_sys_${user.uid}",
                    conversationId = groupConvId,
                    senderUid = "system",
                    type = MessageType.SYSTEM.name,
                    content = "你创建了群聊「琉璃设计小分队」，点击右上角可管理成员与群公告",
                    createdAt = now - 80_000_000L,
                ),
                ChatMessage(
                    id = "msg_grp_1_${user.uid}",
                    conversationId = groupConvId,
                    senderUid = "preset_suqing",
                    type = MessageType.TEXT.name,
                    content = "大家早！今天的配色方案我觉得晨曦琉璃版最舒服。",
                    createdAt = now - 7_200_000L,
                ),
                ChatMessage(
                    id = "msg_grp_2_${user.uid}",
                    conversationId = groupConvId,
                    senderUid = "preset_chenyu",
                    type = MessageType.FILE.name,
                    content = "[文件] LiquidGlass_v2.pdf",
                    mediaName = "LiquidGlass_v2.pdf",
                    mediaSizeBytes = 2_480_128L,
                    createdAt = now - 3_600_000L,
                ),
            )
        )
    }

    // --- Profile ---

    suspend fun updateProfile(
        uid: String,
        nickname: String,
        bio: String,
        nudgeSuffix: String,
        avatarIndex: Int,
    ): Result<Unit> {
        val cleanNick = nickname.trim()
        if (cleanNick.isEmpty() || cleanNick.length > 18) {
            return Result.failure(IllegalArgumentException("昵称长度需在 1～18 个字符之间"))
        }
        val user = dao.getUserById(uid) ?: return Result.failure(IllegalArgumentException("用户不存在"))
        dao.updateUser(
            user.copy(
                nickname = cleanNick,
                bio = bio.trim().take(60),
                nudgeSuffix = nudgeSuffix.trim().ifEmpty { "的小脑袋" }.take(20),
                avatarIndex = avatarIndex,
            )
        )
        return Result.success(Unit)
    }

    suspend fun updateOnlineStatus(uid: String, status: OnlineStatus) {
        val user = dao.getUserById(uid) ?: return
        dao.updateUser(user.copy(onlineStatus = status.name))
    }

    // --- Contacts & Friend Requests ---

    suspend fun searchUsers(currentUid: String, keyword: String): List<UserAccount> {
        val trimmed = keyword.trim()
        if (trimmed.isEmpty()) {
            return dao.getAllUsers().filter { it.uid != currentUid }.take(12)
        }
        return dao.searchUsers(currentUid, trimmed)
    }

    suspend fun sendFriendRequest(
        fromUid: String,
        toUid: String,
        verifyMessage: String,
    ): Result<Unit> {
        if (fromUid == toUid) {
            return Result.failure(IllegalArgumentException("不能添加自己为好友"))
        }
        if (dao.getFriendship(fromUid, toUid) != null) {
            return Result.failure(IllegalArgumentException("对方已经在你的好友列表中"))
        }
        val target = dao.getUserById(toUid)
            ?: return Result.failure(IllegalArgumentException("未找到该用户"))
        val request = FriendRequest(
            id = "req_${UUID.randomUUID().toString().take(8)}",
            fromUid = fromUid,
            toUid = toUid,
            verifyMessage = verifyMessage.trim().ifEmpty { "你好，我想添加你为好友" }.take(80),
            status = FriendRequestStatus.PENDING.name,
            createdAt = System.currentTimeMillis(),
        )
        dao.upsertFriendRequest(request)
        // If target is a real local account, they'll see it in incoming requests.
        // Return success referencing target nickname.
        if (target.uid.isNotEmpty()) {
            return Result.success(Unit)
        }
        return Result.success(Unit)
    }

    suspend fun respondToFriendRequest(requestId: String, accept: Boolean) {
        val req = dao.getFriendRequestById(requestId) ?: return
        val newStatus = if (accept) FriendRequestStatus.ACCEPTED else FriendRequestStatus.REJECTED
        dao.upsertFriendRequest(req.copy(status = newStatus.name))
        if (accept) {
            val now = System.currentTimeMillis()
            dao.upsertFriendship(Friendship(req.toUid, req.fromUid, "我的好友", "", now))
            dao.upsertFriendship(Friendship(req.fromUid, req.toUid, "我的好友", "", now))
            val convId = openOrCreatePrivateConversation(req.toUid, req.fromUid)
            val fromUser = dao.getUserById(req.fromUid)
            if (fromUser != null) {
                insertSystemMessage(convId, "你已添加了 ${fromUser.nickname} 为好友，现在可以开始聊天了")
            }
        }
    }

    suspend fun deleteFriend(ownerUid: String, friendUid: String) {
        dao.deleteFriendship(ownerUid, friendUid)
    }

    suspend fun updateFriendRemarkAndCategory(
        ownerUid: String,
        friendUid: String,
        remark: String,
        category: String,
    ) {
        val existing = dao.getFriendship(ownerUid, friendUid) ?: return
        dao.upsertFriendship(
            existing.copy(
                remark = remark.trim().take(20),
                groupCategory = category.ifBlank { "我的好友" },
            )
        )
    }

    // --- Conversations & Groups ---

    suspend fun openOrCreatePrivateConversation(ownerUid: String, peerUid: String): String {
        val existing = dao.findPrivateConversation(ownerUid, peerUid)
        if (existing != null) return existing.id
        val peer = dao.getUserById(peerUid)
        val convId = "conv_priv_${ownerUid}_${peerUid}"
        val now = System.currentTimeMillis()
        dao.upsertConversation(
            Conversation(
                id = convId,
                ownerUid = ownerUid,
                type = ConversationType.PRIVATE.name,
                title = peer?.nickname ?: "好友",
                avatarIndex = peer?.avatarIndex ?: 0,
                peerUid = peerUid,
                lastMessagePreview = "我们已成为好友，打个招呼吧",
                lastMessageTime = now,
                unreadCount = 0,
                createdAt = now,
            )
        )
        return convId
    }

    suspend fun createGroupConversation(
        ownerUid: String,
        groupName: String,
        memberUids: List<String>,
    ): Result<String> {
        val cleanName = groupName.trim()
        if (cleanName.isEmpty() || cleanName.length > 24) {
            return Result.failure(IllegalArgumentException("群聊名称需在 1～24 个字符之间"))
        }
        val uniqueMembers = memberUids.filter { it != ownerUid }.distinct()
        if (uniqueMembers.isEmpty()) {
            return Result.failure(IllegalArgumentException("请至少选择 1 位好友加入群聊"))
        }
        val convId = "conv_grp_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val avatarIdx = Random.nextInt(8)
        dao.upsertConversation(
            Conversation(
                id = convId,
                ownerUid = ownerUid,
                type = ConversationType.GROUP.name,
                title = cleanName,
                avatarIndex = avatarIdx,
                announcement = "欢迎加入「$cleanName」，请文明交流～",
                creatorUid = ownerUid,
                lastMessagePreview = "群聊已创建",
                lastMessageTime = now,
                unreadCount = 0,
                createdAt = now,
            )
        )
        val members = buildList {
            add(ConversationMember(convId, ownerUid, GroupRole.OWNER.name, false, now))
            uniqueMembers.forEach { uid ->
                add(ConversationMember(convId, uid, GroupRole.MEMBER.name, false, now))
            }
        }
        dao.insertMembersIgnore(members)
        insertSystemMessage(convId, "你发起了群聊「$cleanName」")
        return Result.success(convId)
    }

    suspend fun updateGroupInfo(conversationId: String, title: String, announcement: String): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("群名称不能为空"))
        }
        val conv = dao.getConversation(conversationId) ?: return Result.failure(IllegalArgumentException("群聊不存在"))
        dao.upsertConversation(
            conv.copy(
                title = cleanTitle.take(24),
                announcement = announcement.trim().take(200),
            )
        )
        if (announcement.trim() != conv.announcement && announcement.isNotBlank()) {
            insertSystemMessage(conversationId, "群公告已更新：${announcement.trim().take(60)}")
        }
        return Result.success(Unit)
    }

    suspend fun inviteGroupMembers(conversationId: String, memberUids: List<String>) {
        val now = System.currentTimeMillis()
        val existing = dao.getMembers(conversationId).map { it.memberUid }.toSet()
        val addedNames = mutableListOf<String>()
        memberUids.filter { it !in existing }.forEach { uid ->
            dao.upsertMember(ConversationMember(conversationId, uid, GroupRole.MEMBER.name, false, now))
            dao.getUserById(uid)?.nickname?.let(addedNames::add)
        }
        if (addedNames.isNotEmpty()) {
            insertSystemMessage(conversationId, "你邀请了 ${addedNames.joinToString("、")} 加入群聊")
        }
    }

    suspend fun toggleMemberAdmin(conversationId: String, memberUid: String) {
        val members = dao.getMembers(conversationId)
        val target = members.firstOrNull { it.memberUid == memberUid } ?: return
        if (target.role == GroupRole.OWNER.name) return
        val newRole = if (target.role == GroupRole.ADMIN.name) GroupRole.MEMBER else GroupRole.ADMIN
        dao.upsertMember(target.copy(role = newRole.name))
        val name = dao.getUserById(memberUid)?.nickname ?: "成员"
        val msg = if (newRole == GroupRole.ADMIN) "$name 已被设为管理员" else "$name 的管理员身份已取消"
        insertSystemMessage(conversationId, msg)
    }

    suspend fun toggleMemberMute(conversationId: String, memberUid: String) {
        val members = dao.getMembers(conversationId)
        val target = members.firstOrNull { it.memberUid == memberUid } ?: return
        if (target.role == GroupRole.OWNER.name) return
        val muted = !target.isMuted
        dao.upsertMember(target.copy(isMuted = muted))
        val name = dao.getUserById(memberUid)?.nickname ?: "成员"
        insertSystemMessage(conversationId, if (muted) "$name 已被管理员禁言" else "$name 已解除禁言")
    }

    suspend fun removeGroupMember(conversationId: String, memberUid: String) {
        val name = dao.getUserById(memberUid)?.nickname ?: "成员"
        dao.deleteMember(conversationId, memberUid)
        insertSystemMessage(conversationId, "$name 已被移出群聊")
    }

    suspend fun toggleGroupMuteAll(conversationId: String) {
        val conv = dao.getConversation(conversationId) ?: return
        val next = !conv.isMutedAll
        dao.upsertConversation(conv.copy(isMutedAll = next))
        insertSystemMessage(conversationId, if (next) "群主已开启全员禁言" else "群主已关闭全员禁言")
    }

    suspend fun togglePinConversation(conversationId: String) {
        val conv = dao.getConversation(conversationId) ?: return
        dao.upsertConversation(conv.copy(isPinned = !conv.isPinned))
    }

    suspend fun toggleMuteConversation(conversationId: String) {
        val conv = dao.getConversation(conversationId) ?: return
        dao.upsertConversation(conv.copy(isMuted = !conv.isMuted))
    }

    suspend fun markConversationRead(conversationId: String) {
        val conv = dao.getConversation(conversationId) ?: return
        if (conv.unreadCount > 0) {
            dao.upsertConversation(conv.copy(unreadCount = 0))
        }
    }

    suspend fun clearConversationMessages(conversationId: String) {
        dao.clearConversationMessages(conversationId)
        val conv = dao.getConversation(conversationId) ?: return
        dao.upsertConversation(
            conv.copy(
                lastMessagePreview = "",
                unreadCount = 0,
            )
        )
    }

    suspend fun deleteConversation(conversationId: String) {
        dao.clearConversationMessages(conversationId)
        dao.deleteAllMembers(conversationId)
        dao.deleteConversation(conversationId)
    }

    // --- Messages ---

    suspend fun sendMessage(
        conversationId: String,
        senderUid: String,
        type: MessageType,
        content: String,
        mediaUri: String? = null,
        mediaName: String? = null,
        mediaSizeBytes: Long = 0L,
        durationSec: Int = 0,
        stickerId: String? = null,
        replyToMessageId: String? = null,
        replyPreview: String? = null,
    ): ChatMessage {
        val now = System.currentTimeMillis()
        val msg = ChatMessage(
            id = "msg_${UUID.randomUUID().toString().take(12)}",
            conversationId = conversationId,
            senderUid = senderUid,
            type = type.name,
            content = content,
            mediaUri = mediaUri,
            mediaName = mediaName,
            mediaSizeBytes = mediaSizeBytes,
            durationSec = durationSec,
            stickerId = stickerId,
            replyToMessageId = replyToMessageId,
            replyPreview = replyPreview,
            createdAt = now,
        )
        dao.upsertMessage(msg)
        val preview = when (type) {
            MessageType.VOICE -> "[语音] ${durationSec}\""
            MessageType.IMAGE -> "[图片]"
            MessageType.VIDEO -> "[视频]"
            MessageType.FILE -> "[文件] ${mediaName ?: ""}"
            MessageType.STICKER -> content.ifBlank { "[表情包]" }
            MessageType.CALL -> content
            else -> content
        }
        dao.getConversation(conversationId)?.let { conv ->
            dao.upsertConversation(
                conv.copy(
                    lastMessagePreview = preview,
                    lastMessageTime = now,
                )
            )
        }
        return msg
    }

    suspend fun sendNudge(
        conversationId: String,
        senderUid: String,
        targetUid: String,
    ) {
        val sender = dao.getUserById(senderUid)
        val target = dao.getUserById(targetUid)
        val senderName = sender?.nickname ?: "我"
        val targetName = if (senderUid == targetUid) "自己" else "\"${target?.nickname ?: "好友"}\""
        val suffix = target?.nudgeSuffix?.ifBlank { "的小脑袋" } ?: "的小脑袋"
        val text = if (senderUid == targetUid) {
            "我拍了拍自己$suffix"
        } else {
            "${senderName}拍了拍$targetName$suffix"
        }
        insertSystemMessage(conversationId, text)
    }

    suspend fun recallMessage(messageId: String, operatorUid: String): Boolean {
        val msg = dao.getMessageById(messageId) ?: return false
        if (msg.isRecalled) return false
        val originalText = if (msg.type == MessageType.TEXT.name) msg.content else null
        val senderName = if (msg.senderUid == operatorUid) "你" else (dao.getUserById(msg.senderUid)?.nickname ?: "成员")
        dao.upsertMessage(
            msg.copy(
                isRecalled = true,
                type = MessageType.SYSTEM.name,
                content = "${senderName}撤回了一条消息",
                originalRecalledText = originalText,
                mediaUri = null,
                stickerId = null,
            )
        )
        dao.getConversation(msg.conversationId)?.let { conv ->
            dao.upsertConversation(conv.copy(lastMessagePreview = "${senderName}撤回了一条消息"))
        }
        return true
    }

    suspend fun deleteMessage(messageId: String) {
        dao.deleteMessage(messageId)
    }

    suspend fun insertSystemMessage(conversationId: String, text: String) {
        val now = System.currentTimeMillis()
        dao.upsertMessage(
            ChatMessage(
                id = "sys_${UUID.randomUUID().toString().take(10)}",
                conversationId = conversationId,
                senderUid = "system",
                type = MessageType.SYSTEM.name,
                content = text,
                createdAt = now,
            )
        )
        dao.getConversation(conversationId)?.let { conv ->
            dao.upsertConversation(
                conv.copy(
                    lastMessagePreview = text,
                    lastMessageTime = now,
                )
            )
        }
    }

    suspend fun triggerSimulatedPeerReply(
        conversationId: String,
        currentUid: String,
        lastUserMessage: ChatMessage,
    ) {
        val conv = dao.getConversation(conversationId) ?: return
        val sender = if (conv.type == ConversationType.PRIVATE.name) {
            val peerUid = conv.peerUid ?: return
            dao.getUserById(peerUid)?.takeIf { it.isPresetContact } ?: return
        } else {
            val members = dao.getMembers(conversationId)
                .map { it.memberUid }
                .filter { it != currentUid }
            val candidates = members.mapNotNull { dao.getUserById(it) }.filter { it.isPresetContact }
            if (candidates.isEmpty()) return
            candidates.random()
        }

        val replyText = when (MessageType.fromKey(lastUserMessage.type)) {
            MessageType.VOICE -> "收到你的语音啦，声音很清晰～"
            MessageType.IMAGE -> "哇，这张照片氛围感真好！"
            MessageType.VIDEO -> "视频已收到，晚点我戴耳机细看。"
            MessageType.FILE -> "文件收到：${lastUserMessage.mediaName ?: "文档"}，我这就下载查看。"
            MessageType.STICKER -> "哈哈哈哈这个表情太贴切了！"
            else -> {
                val t = lastUserMessage.content
                when {
                    t.contains("你好") || t.contains("嗨") || t.contains("在吗") -> "在的呀～今天过得怎么样？"
                    t.contains("吃") || t.contains("喝") -> "好呀好呀，随时喊我一起去！"
                    t.contains("晚安") -> "晚安，做个甜甜的好梦 ✨"
                    t.contains("?") || t.contains("？") -> "我觉得这个想法很棒，我们可以按这个方向试试看！"
                    else -> listOf(
                        "收到啦，我马上看一下～",
                        "哈哈说得对，我也这么觉得！",
                        "好滴，待会详聊哦。",
                        "赞同！这个细节处理得很精致。",
                    ).random()
                }
            }
        }
        val now = System.currentTimeMillis()
        dao.upsertMessage(
            ChatMessage(
                id = "reply_${UUID.randomUUID().toString().take(10)}",
                conversationId = conversationId,
                senderUid = sender.uid,
                type = MessageType.TEXT.name,
                content = replyText,
                createdAt = now,
            )
        )
        val preview = if (conv.type == ConversationType.GROUP.name) "${sender.nickname}：$replyText" else replyText
        dao.upsertConversation(
            conv.copy(
                lastMessagePreview = preview,
                lastMessageTime = now,
            )
        )
    }

    // --- Moments ---

    suspend fun publishMoment(
        authorUid: String,
        content: String,
        imageUris: List<String>,
        visibility: String,
    ): Result<Unit> {
        if (content.isBlank() && imageUris.isEmpty()) {
            return Result.failure(IllegalArgumentException("请输入文字或至少选择一张图片"))
        }
        val post = MomentPost(
            id = "moment_${UUID.randomUUID().toString().take(10)}",
            authorUid = authorUid,
            content = content.trim().take(500),
            imageUrisCsv = imageUris.joinToString("|"),
            visibility = visibility,
            sampleCardStyle = -1,
            createdAt = System.currentTimeMillis(),
        )
        dao.upsertMomentPost(post)
        return Result.success(Unit)
    }

    suspend fun deleteMoment(postId: String) {
        dao.deleteLikesForPost(postId)
        dao.deleteCommentsForPost(postId)
        dao.deleteMomentPost(postId)
    }

    suspend fun toggleMomentLike(postId: String, userUid: String) {
        val existing = dao.getMomentLike(postId, userUid)
        if (existing != null) {
            dao.deleteMomentLike(postId, userUid)
        } else {
            dao.insertMomentLike(MomentLike(postId, userUid, System.currentTimeMillis()))
        }
    }

    suspend fun addMomentComment(postId: String, authorUid: String, content: String) {
        val clean = content.trim()
        if (clean.isEmpty()) return
        dao.insertMomentComment(
            MomentComment(
                id = "cmt_${UUID.randomUUID().toString().take(10)}",
                postId = postId,
                authorUid = authorUid,
                content = clean.take(200),
                createdAt = System.currentTimeMillis(),
            )
        )
    }
}
