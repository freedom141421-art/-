package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OnlineStatus
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPill
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.color
import com.example.ui.theme.AvatarGradients
import com.example.ui.theme.GlassCoral
import com.example.ui.theme.LocalGlassPalette

@Composable
fun AuthScreen(
    onLogin: (account: String, password: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onRegister: (account: String, nickname: String, password: String, avatarIndex: Int, status: OnlineStatus, onResult: (Result<Unit>) -> Unit) -> Unit,
) {
    val palette = LocalGlassPalette.current
    var isRegister by remember { mutableStateOf(false) }
    var account by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedAvatar by remember { mutableIntStateOf(0) }
    var selectedStatus by remember { mutableStateOf(OnlineStatus.ONLINE) }
    var isLoading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = if (palette.isDark) Color(0x33FFFFFF) else Color(0x99FFFFFF),
        unfocusedContainerColor = if (palette.isDark) Color(0x22FFFFFF) else Color(0x75FFFFFF),
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.glassBorder,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.textSecondary,
        cursorColor = palette.accent,
    )

    LiquidGlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(24.dp)),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_art),
                    contentDescription = "琉璃聊图标",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "琉璃聊",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.textPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "通透灵动的液态玻璃即时通讯",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
            )
            Spacer(modifier = Modifier.height(22.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                strong = true,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                ) {
                    // Segmented Login / Register Switch
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(palette.glassSubtleFill)
                            .padding(4.dp),
                    ) {
                        listOf(false to "登录", true to "注册新账号").forEach { (reg, label) ->
                            val active = isRegister == reg
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) palette.glassSurfaceStrong else Color.Transparent
                                    )
                                    .clickable {
                                        isRegister = reg
                                        errorText = null
                                    }
                                    .testTag(if (reg) "auth_switch_register" else "auth_switch_login"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) palette.accent else palette.textSecondary,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = account,
                        onValueChange = { account = it; errorText = null },
                        label = { Text(if (isRegister) "设置账号（英文或数字）" else "账号 / 琉璃号") },
                        leadingIcon = { Icon(Icons.Rounded.AccountCircle, null, tint = palette.accent) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_account_input"),
                    )

                    AnimatedVisibility(visible = isRegister) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = nickname,
                                onValueChange = { nickname = it; errorText = null },
                                label = { Text("聊天昵称") },
                                leadingIcon = { Icon(Icons.Rounded.Badge, null, tint = palette.accent) },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_nickname_input"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorText = null },
                        label = { Text("密码") },
                        leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = palette.accent) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                                    tint = palette.textSecondary,
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        shape = RoundedCornerShape(18.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input"),
                    )

                    AnimatedVisibility(visible = isRegister) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; errorText = null },
                                label = { Text("确认密码") },
                                leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = palette.accent) },
                                singleLine = true,
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                shape = RoundedCornerShape(18.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_confirm_password_input"),
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "选择头像琉璃色",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                AvatarGradients.forEachIndexed { idx, pair ->
                                    val isSel = selectedAvatar == idx
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(pair.first, pair.second)))
                                            .border(
                                                width = if (isSel) 2.5.dp else 1.dp,
                                                color = if (isSel) palette.textPrimary else Color.White.copy(alpha = 0.6f),
                                                shape = CircleShape,
                                            )
                                            .clickable { selectedAvatar = idx },
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "初始在线状态",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(OnlineStatus.ONLINE, OnlineStatus.AWAY, OnlineStatus.MUSIC, OnlineStatus.STUDY).forEach { st ->
                                    GlassPill(
                                        selected = selectedStatus == st,
                                        onClick = { selectedStatus = st },
                                        modifier = Modifier.height(36.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(st.color())
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(st.label, fontSize = 12.sp, color = palette.textPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = errorText != null, enter = fadeIn(), exit = fadeOut()) {
                        Text(
                            text = errorText.orEmpty(),
                            color = GlassCoral,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (isRegister) {
                                if (password != confirmPassword) {
                                    errorText = "两次输入的密码不一致"
                                    return@Button
                                }
                                isLoading = true
                                onRegister(account, nickname, password, selectedAvatar, selectedStatus) { res ->
                                    isLoading = false
                                    errorText = res.exceptionOrNull()?.message
                                }
                            } else {
                                isLoading = true
                                onLogin(account, password) { res ->
                                    isLoading = false
                                    errorText = res.exceptionOrNull()?.message
                                }
                            }
                        },
                        enabled = !isLoading,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = if (isRegister) "立即注册并进入" else "登 录",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            GlassPill(modifier = Modifier.padding(horizontal = 4.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.local_mode_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
