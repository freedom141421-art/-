package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Users
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun observeUser(uid: String): Flow<UserAccount?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserById(uid: String): UserAccount?

    @Query("SELECT * FROM users WHERE LOWER(account) = LOWER(:account) OR qqNumber = :account LIMIT 1")
    suspend fun getUserByAccountOrQq(account: String): UserAccount?

    @Query("SELECT * FROM users")
    fun observeAllUsers(): Flow<List<UserAccount>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserAccount>

    @Query("SELECT * FROM users WHERE isPresetContact = 1")
    suspend fun getPresetUsers(): List<UserAccount>

    @Query("SELECT * FROM users WHERE uid != :excludeUid AND (LOWER(nickname) LIKE '%' || LOWER(:keyword) || '%' OR LOWER(account) LIKE '%' || LOWER(:keyword) || '%' OR qqNumber LIKE '%' || :keyword || '%')")
    suspend fun searchUsers(excludeUid: String, keyword: String): List<UserAccount>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserAccount)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUsersIgnore(users: List<UserAccount>)

    @Update
    suspend fun updateUser(user: UserAccount)

    // Friendships
    @Query("SELECT * FROM friendships WHERE ownerUid = :ownerUid ORDER BY createdAt ASC")
    fun observeFriendships(ownerUid: String): Flow<List<Friendship>>

    @Query("SELECT * FROM friendships WHERE ownerUid = :ownerUid AND friendUid = :friendUid LIMIT 1")
    suspend fun getFriendship(ownerUid: String, friendUid: String): Friendship?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFriendship(friendship: Friendship)

    @Query("DELETE FROM friendships WHERE ownerUid = :ownerUid AND friendUid = :friendUid")
    suspend fun deleteFriendship(ownerUid: String, friendUid: String)

    // Friend Requests
    @Query("SELECT * FROM friend_requests WHERE fromUid = :uid OR toUid = :uid ORDER BY createdAt DESC")
    fun observeFriendRequests(uid: String): Flow<List<FriendRequest>>

    @Query("SELECT * FROM friend_requests WHERE id = :id LIMIT 1")
    suspend fun getFriendRequestById(id: String): FriendRequest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFriendRequest(request: FriendRequest)

    // Conversations
    @Query("SELECT * FROM conversations WHERE ownerUid = :ownerUid ORDER BY isPinned DESC, lastMessageTime DESC")
    fun observeConversations(ownerUid: String): Flow<List<Conversation>>

    @Query("SELECT * FROM conversations WHERE id = :id LIMIT 1")
    fun observeConversation(id: String): Flow<Conversation?>

    @Query("SELECT * FROM conversations WHERE id = :id LIMIT 1")
    suspend fun getConversation(id: String): Conversation?

    @Query("SELECT * FROM conversations WHERE ownerUid = :ownerUid AND type = 'PRIVATE' AND peerUid = :peerUid LIMIT 1")
    suspend fun findPrivateConversation(ownerUid: String, peerUid: String): Conversation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversation(conversation: Conversation)

    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversation(conversationId: String)

    // Conversation Members
    @Query("SELECT * FROM conversation_members WHERE conversationId = :conversationId ORDER BY CASE role WHEN 'OWNER' THEN 0 WHEN 'ADMIN' THEN 1 ELSE 2 END, joinedAt ASC")
    fun observeMembers(conversationId: String): Flow<List<ConversationMember>>

    @Query("SELECT * FROM conversation_members WHERE conversationId = :conversationId")
    suspend fun getMembers(conversationId: String): List<ConversationMember>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMember(member: ConversationMember)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMembersIgnore(members: List<ConversationMember>)

    @Query("DELETE FROM conversation_members WHERE conversationId = :conversationId AND memberUid = :memberUid")
    suspend fun deleteMember(conversationId: String, memberUid: String)

    @Query("DELETE FROM conversation_members WHERE conversationId = :conversationId")
    suspend fun deleteAllMembers(conversationId: String)

    // Messages
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    fun observeMessages(conversationId: String): Flow<List<ChatMessage>>

    @Query("SELECT * FROM messages WHERE id = :messageId LIMIT 1")
    suspend fun getMessageById(messageId: String): ChatMessage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: ChatMessage)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMessagesIgnore(messages: List<ChatMessage>)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: String)

    @Query("DELETE FROM messages WHERE conversationId = :conversationId")
    suspend fun clearConversationMessages(conversationId: String)

    // Moments
    @Query("SELECT * FROM moment_posts ORDER BY createdAt DESC")
    fun observeMomentPosts(): Flow<List<MomentPost>>

    @Query("SELECT COUNT(*) FROM moment_posts")
    suspend fun countMomentPosts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMomentPost(post: MomentPost)

    @Query("DELETE FROM moment_posts WHERE id = :postId")
    suspend fun deleteMomentPost(postId: String)

    @Query("SELECT * FROM moment_likes")
    fun observeAllMomentLikes(): Flow<List<MomentLike>>

    @Query("SELECT * FROM moment_likes WHERE postId = :postId AND userUid = :userUid LIMIT 1")
    suspend fun getMomentLike(postId: String, userUid: String): MomentLike?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMomentLike(like: MomentLike)

    @Query("DELETE FROM moment_likes WHERE postId = :postId AND userUid = :userUid")
    suspend fun deleteMomentLike(postId: String, userUid: String)

    @Query("SELECT * FROM moment_comments ORDER BY createdAt ASC")
    fun observeAllMomentComments(): Flow<List<MomentComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMomentComment(comment: MomentComment)

    @Query("DELETE FROM moment_comments WHERE postId = :postId")
    suspend fun deleteCommentsForPost(postId: String)

    @Query("DELETE FROM moment_likes WHERE postId = :postId")
    suspend fun deleteLikesForPost(postId: String)
}
