package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OnlineStatus
import com.example.data.UserAccount
import com.example.ui.components.GlassAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.color
import com.example.ui.theme.AvatarGradients
import com.example.ui.theme.GlassCoral
import com.example.ui.theme.LocalGlassPalette

@Composable
fun ProfileScreen(
    currentUser: UserAccount?,
    darkGlassTheme: Boolean,
    autoReplyEnabled: Boolean,
    onToggleDarkGlass: (Boolean) -> Unit,
    onToggleAutoReply: (Boolean) -> Unit,
    onUpdateStatus: (OnlineStatus) -> Unit,
    onUpdateProfile: (nickname: String, bio: String, nudgeSuffix: String, avatarIndex: Int) -> Unit,
    onChangePassword: (oldPwd: String, newPwd: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onToast: (String) -> Unit,
) {
    val palette = LocalGlassPalette.current
    val clipboard = LocalClipboardManager.current
    var showEditProfile by remember { mutableStateOf(false) }
    var showChangePwd by remember { mutableStateOf(false) }

    val status = OnlineStatus.fromKey(currentUser?.onlineStatus ?: OnlineStatus.ONLINE.name)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "个人中心",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary,
                modifier = Modifier.padding(start = 4.dp),
            )
        }

        // Main Profile Hero Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), strong = true) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassAvatar(
                            name = currentUser?.nickname ?: "我",
                            avatarIndex = currentUser?.avatarIndex ?: 0,
                            size = 68.dp,
                            status = status,
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser?.nickname ?: "琉璃用户",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        currentUser?.qqNumber?.let {
                                            clipboard.setText(AnnotatedString(it))
                                            onToast("已复制琉璃号：$it")
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "琉璃号：${currentUser?.qqNumber ?: "--"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Rounded.ContentCopy, "复制", tint = palette.accent, modifier = Modifier.size(13.dp))
                            }
                            Text(
                                text = "账号：${currentUser?.account ?: "--"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary.copy(alpha = 0.8f),
                            )
                        }
                        IconButton(onClick = { showEditProfile = true }) {
                            Icon(Icons.Rounded.Edit, "编辑资料", tint = palette.accent)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.glassSubtleFill)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = currentUser?.bio ?: "点击右上角编辑你的个性签名",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.TouchApp, null, tint = palette.accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "拍一拍文案：朋友拍了拍我${currentUser?.nudgeSuffix ?: "的小脑袋"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                        )
                    }
                }
            }
        }

        // Online Status Switcher
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "当前在线状态",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OnlineStatus.entries.chunked(3).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                row.forEach { st ->
                                    GlassPill(
                                        selected = status == st,
                                        onClick = { onUpdateStatus(st) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp),
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(st.color())
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(st.label, fontSize = 12.sp, color = palette.textPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Appearance & Experience Settings
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.DarkMode, null, tint = palette.accent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("极夜琉璃深色模式", color = palette.textPrimary, fontWeight = FontWeight.Medium)
                            Text(if (darkGlassTheme) "当前：深色极夜琉璃" else "当前：浅色晨曦琉璃", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        Switch(
                            checked = darkGlassTheme,
                            onCheckedChange = onToggleDarkGlass,
                            modifier = Modifier.testTag("profile_dark_mode_switch"),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = palette.accent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("联系人自动回复体验", color = palette.textPrimary, fontWeight = FontWeight.Medium)
                            Text("给系统预置好友发消息时自动回应", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        Switch(checked = autoReplyEnabled, onCheckedChange = onToggleAutoReply)
                    }
                }
            }
        }

        // Account Security Actions
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showChangePwd = true }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.LockReset, null, tint = palette.accent)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("修改登录密码", color = palette.textPrimary, fontWeight = FontWeight.Medium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSignOut() }
                            .padding(horizontal = 12.dp, vertical = 14.dp)
                            .testTag("profile_logout_button"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Logout, null, tint = GlassCoral)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("退出登录 / 切换账号", color = GlassCoral, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Shield, null, tint = palette.textSecondary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.local_mode_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }
    }

    if (showEditProfile && currentUser != null) {
        var nick by remember { mutableStateOf(currentUser.nickname) }
        var bio by remember { mutableStateOf(currentUser.bio) }
        var nudge by remember { mutableStateOf(currentUser.nudgeSuffix) }
        var avatarIdx by remember { mutableIntStateOf(currentUser.avatarIndex) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("编辑个人资料", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nick, onValueChange = { nick = it }, label = { Text("昵称") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("个性签名") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = nudge, onValueChange = { nudge = it }, label = { Text("拍一拍后缀") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        AvatarGradients.forEachIndexed { idx, pair ->
                            val isSel = avatarIdx == idx
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(pair.first, pair.second)))
                                    .border(if (isSel) 2.5.dp else 1.dp, if (isSel) palette.textPrimary else Color.White, CircleShape)
                                    .clickable { avatarIdx = idx },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nick, bio, nudge, avatarIdx)
                        showEditProfile = false
                    },
                    shape = CircleShape,
                ) { Text("保存") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("取消") } },
        )
    }

    if (showChangePwd) {
        var oldPwd by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showChangePwd = false },
            title = { Text("修改登录密码", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = oldPwd,
                        onValueChange = { oldPwd = it; err = null },
                        label = { Text("原密码") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it; err = null },
                        label = { Text("新密码（至少6位）") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (err != null) Text(err.orEmpty(), color = GlassCoral, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onChangePassword(oldPwd, newPwd) { res ->
                            if (res.isSuccess) showChangePwd = false
                            else err = res.exceptionOrNull()?.message
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                    shape = CircleShape,
                ) { Text("确认修改", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showChangePwd = false }) { Text("取消") } },
        )
    }
}
