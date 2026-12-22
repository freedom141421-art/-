package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.CallSession
import com.example.ui.components.GlassAvatar
import com.example.ui.components.formatCallDuration
import com.example.ui.theme.GlassCoral
import com.example.ui.theme.GlassMint
import kotlinx.coroutines.delay

@Composable
fun CallOverlayScreen(
    session: CallSession,
    onEndCall: (durationSec: Int) -> Unit,
) {
    BackHandler { onEndCall(0) }

    val context = LocalContext.current
    var isConnected by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeaker by remember { mutableStateOf(session.isVideo) }
    var isCameraOn by remember { mutableStateOf(session.isVideo) }
    var isFrontCamera by remember { mutableStateOf(true) }
    var permissionHint by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val micOk = results[Manifest.permission.RECORD_AUDIO] == true
        val camOk = !session.isVideo || results[Manifest.permission.CAMERA] == true
        if (!micOk || !camOk) {
            permissionHint = "本地演示模式 · 部分设备权限未开启"
        }
    }

    LaunchedEffect(session) {
        val needed = buildList {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.RECORD_AUDIO)
            }
            if (session.isVideo && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.CAMERA)
            }
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
        delay(2200L)
        isConnected = true
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    val pulse = rememberInfiniteTransition(label = "call_pulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_scale",
    )
    val ringAlpha by pulse.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_alpha",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.img_glass_wallpaper_dark),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xA6070B16),
                            Color(0x730E1D3B),
                            Color(0xD9050914),
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text(
                    text = when {
                        session.isVideo && session.isGroup -> "群视频通话"
                        session.isVideo -> "高清视频通话"
                        session.isGroup -> "群语音通话"
                        else -> "加密语音通话"
                    },
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .scale(ringScale)
                        .alpha(ringAlpha)
                        .clip(CircleShape)
                        .border(2.dp, if (isConnected) GlassMint else Color.White, CircleShape)
                )
                GlassAvatar(
                    name = session.peerName,
                    avatarIndex = session.peerAvatarIndex,
                    size = 124.dp,
                    isGroup = session.isGroup,
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = session.peerName,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isConnected) "通话中 · ${formatCallDuration(elapsedSeconds)}" else "正在呼叫对方...",
                color = if (isConnected) GlassMint else Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.titleSmall,
            )
            if (session.isVideo && isConnected && isCameraOn) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isFrontCamera) "前置镜头画面已开启（演示视图）" else "后置镜头画面已开启（演示视图）",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp,
                )
            }
            if (permissionHint != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(permissionHint.orEmpty(), color = Color.White.copy(alpha = 0.58f), fontSize = 11.sp)
            }

            // Live Audio Waveform Bars when connected
            if (isConnected) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(9) { idx ->
                        val h by pulse.animateFloat(
                            initialValue = 8f + (idx % 3) * 6f,
                            targetValue = 28f - (idx % 2) * 10f,
                            animationSpec = infiniteRepeatable(
                                tween(360 + idx * 55, easing = LinearEasing),
                                RepeatMode.Reverse,
                            ),
                            label = "wave_$idx",
                        )
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(if (isMuted) 6.dp else h.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = if (isMuted) 0.3f else 0.85f))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Liquid Glass Call Control Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(34.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(34.dp))
                    .padding(vertical = 22.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    CallCircleControl(
                        icon = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = if (isMuted) "已静音" else "静音",
                        active = isMuted,
                        onClick = { isMuted = !isMuted },
                    )
                    CallCircleControl(
                        icon = Icons.Rounded.VolumeUp,
                        label = if (isSpeaker) "扬声器开" else "听筒",
                        active = isSpeaker,
                        onClick = { isSpeaker = !isSpeaker },
                    )
                    if (session.isVideo) {
                        CallCircleControl(
                            icon = if (isCameraOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                            label = if (isCameraOn) "关摄像头" else "开摄像头",
                            active = !isCameraOn,
                            onClick = { isCameraOn = !isCameraOn },
                        )
                        CallCircleControl(
                            icon = Icons.Rounded.Cameraswitch,
                            label = "翻转镜头",
                            active = false,
                            onClick = { isFrontCamera = !isFrontCamera },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(GlassCoral)
                        .clickable { onEndCall(if (isConnected) elapsedSeconds else 0) }
                        .testTag("call_hangup_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = "挂断通话",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CallCircleControl(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (active) Color.White else Color.White.copy(alpha = 0.16f))
                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF0F172A) else Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
    }
}
