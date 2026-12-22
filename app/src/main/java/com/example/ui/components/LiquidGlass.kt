package com.example.ui.components

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.OpenableColumns
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OnlineStatus
import com.example.ui.theme.AvatarGradients
import com.example.ui.theme.GlassCoral
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.StatusAway
import com.example.ui.theme.StatusBusy
import com.example.ui.theme.StatusHidden
import com.example.ui.theme.StatusMusic
import com.example.ui.theme.StatusOnline
import com.example.ui.theme.StatusStudy
import com.example.viewmodel.MainTab
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalGlassPalette.current
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(
                if (palette.isDark) R.drawable.img_glass_wallpaper_dark
                else R.drawable.img_glass_wallpaper_light
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        // Subtle veil ensures high contrast readability behind translucent glass panes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (palette.isDark) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x66060B18),
                                Color(0x4D0C152B),
                                Color(0x73060B18),
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x52F6FAFF),
                                Color(0x30EAF2FC),
                                Color(0x66EDF4FC),
                            )
                        )
                    }
                )
        )
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalGlassPalette.current
    val fill = if (strong) palette.glassSurfaceStrong else palette.glassSurface
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            palette.glassHighlightTop,
            palette.glassBorder.copy(alpha = 0.55f),
            palette.glassBorder.copy(alpha = 0.18f),
            palette.glassHighlightTop.copy(alpha = 0.45f),
        )
    )
    Surface(
        modifier = modifier
            .shadow(
                elevation = if (strong) 14.dp else 8.dp,
                shape = shape,
                ambientColor = palette.glassShadow,
                spotColor = palette.glassShadow,
            )
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = fill,
        border = BorderStroke(1.dp, borderBrush),
    ) {
        Box(content = content)
    }
}

@Composable
fun GlassPill(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalGlassPalette.current
    val bg by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = if (palette.isDark) 0.34f else 0.18f)
        else palette.glassSurface,
        label = "glass_pill_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) palette.accent.copy(alpha = 0.7f) else palette.glassBorder,
        label = "glass_pill_border",
    )
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Box(content = content, contentAlignment = Alignment.Center)
    }
}

@Composable
fun GlassAvatar(
    name: String,
    avatarIndex: Int,
    size: Dp = 48.dp,
    status: OnlineStatus? = null,
    isGroup: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val pair = AvatarGradients[abs(avatarIndex) % AvatarGradients.size]
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "琉"

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(4.dp, CircleShape, ambientColor = pair.second.copy(alpha = 0.25f))
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(pair.first, pair.second)
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.15f))
                    ),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Glossy liquid glass upper dome reflection
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.36f), Color.Transparent),
                        center = Offset(this.size.width * 0.32f, this.size.height * 0.24f),
                        radius = this.size.width * 0.55f,
                    )
                )
            }
            if (isGroup) {
                Icon(
                    imageVector = Icons.Rounded.Group,
                    contentDescription = name,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.52f),
                )
            } else {
                Text(
                    text = initial,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.42f).sp,
                )
            }
        }
        if (status != null) {
            val dotSize = (size * 0.28f).coerceIn(11.dp, 16.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(if (palette.isDark) Color(0xFF0E1629) else Color.White)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(status.color()),
            )
        }
    }
}

fun OnlineStatus.color(): Color = when (this) {
    OnlineStatus.ONLINE -> StatusOnline
    OnlineStatus.AWAY -> StatusAway
    OnlineStatus.BUSY -> StatusBusy
    OnlineStatus.HIDDEN -> StatusHidden
    OnlineStatus.MUSIC -> StatusMusic
    OnlineStatus.STUDY -> StatusStudy
}

@Composable
fun GlassFloatingNavBar(
    currentTab: MainTab,
    unreadMessages: Int,
    pendingRequests: Int,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val items = listOf(
        Triple(MainTab.MESSAGES, "消息", Icons.Rounded.ChatBubble to Icons.Outlined.ChatBubbleOutline),
        Triple(MainTab.CONTACTS, "联系人", Icons.Rounded.Group to Icons.Outlined.Group),
        Triple(MainTab.MOMENTS, "动态", Icons.Rounded.Explore to Icons.Outlined.Explore),
        Triple(MainTab.PROFILE, "我", Icons.Rounded.Person to Icons.Outlined.Person),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            shape = CircleShape,
            strong = true,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { (tab, label, icons) ->
                    val selected = tab == currentTab
                    val badge = when (tab) {
                        MainTab.MESSAGES -> unreadMessages
                        MainTab.CONTACTS -> pendingRequests
                        else -> 0
                    }
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) palette.navPillActive else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_pill_color",
                    )
                    val tint by animateColorAsState(
                        targetValue = if (selected) palette.accent else palette.textSecondary,
                        label = "nav_icon_tint",
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.04f else 1f,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
                        label = "nav_scale",
                    )
                    val hPad by animateDpAsState(
                        targetValue = if (selected) 16.dp else 10.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "nav_pad",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .scale(scale)
                            .clip(CircleShape)
                            .background(pillColor)
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_tab_${tab.name.lowercase()}")
                            .semantics { contentDescription = label },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = hPad.coerceAtLeast(4.dp)),
                        ) {
                            Box {
                                Icon(
                                    imageVector = if (selected) icons.first else icons.second,
                                    contentDescription = label,
                                    tint = tint,
                                    modifier = Modifier.size(22.dp),
                                )
                                if (badge > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 8.dp, y = (-4).dp)
                                            .height(16.dp)
                                            .clip(CircleShape)
                                            .background(GlassCoral)
                                            .padding(horizontal = 4.5.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = if (badge > 99) "99+" else badge.toString(),
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 10.sp,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                color = tint,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassBadge(
    count: Int,
    muted: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (count <= 0) return
    val palette = LocalGlassPalette.current
    Box(
        modifier = modifier
            .height(20.dp)
            .clip(CircleShape)
            .background(if (muted) palette.textSecondary.copy(alpha = 0.45f) else GlassCoral)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (count > 99) "99+" else count.toString(),
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 11.sp,
        )
    }
}

// --- Custom QQ-style Liquid Glass Sticker Pack ---

data class GlassStickerItem(
    val id: String,
    val emoji: String,
    val label: String,
    val colorStart: Color,
    val colorEnd: Color,
)

val GlassStickerCatalog: List<GlassStickerItem> = listOf(
    GlassStickerItem("heart", "🥰", "开心比心", Color(0xFFFF9BB3), Color(0xFFFF4D7D)),
    GlassStickerItem("ok", "👌", "收到", Color(0xFF60A5FA), Color(0xFF0A84FF)),
    GlassStickerItem("duck", "🚀", "冲鸭", Color(0xFF34D399), Color(0xFF0D9488)),
    GlassStickerItem("goodnight", "🌙", "晚安", Color(0xFF818CF8), Color(0xFF4F46E5)),
    GlassStickerItem("like", "👍", "赞爆", Color(0xFFFBBF24), Color(0xFFF97316)),
    GlassStickerItem("laugh", "😂", "笑哭", Color(0xFF38BDF8), Color(0xFF0284C7)),
    GlassStickerItem("pat", "🫧", "摸头", Color(0xFFC084FC), Color(0xFF7C3AED)),
    GlassStickerItem("cheers", "🥂", "干杯", Color(0xFFFB7185), Color(0xFFE11D48)),
    GlassStickerItem("think", "🤔", "思考", Color(0xFF94A3B8), Color(0xFF475569)),
    GlassStickerItem("fighting", "💪", "加油", Color(0xFF4ADE80), Color(0xFF16A34A)),
    GlassStickerItem("hug", "🤗", "抱抱", Color(0xFFFDA4AF), Color(0xFFF43F5E)),
    GlassStickerItem("star", "✨", "绝绝子", Color(0xFF67E8F9), Color(0xFF2563EB)),
)

val CuratedEmojis: List<String> = listOf(
    "😀", "😄", "😁", "🤣", "😊", "😇", "🥰", "😍",
    "😘", "🤪", "🥳", "😎", "🥺", "😭", "😮", "🤯",
    "🤔", "🤭", "🤫", "😴", "🤗", "👍", "👌", "✌️",
    "🤝", "🙏", "❤️", "💖", "✨", "🎉", "🔥", "☕",
    "🧋", "🌈", "🌙", "⭐", "🐱", "🐶", "🫧", "🚀",
)

val QuickPhrases: List<String> = listOf(
    "在的呀，怎么啦？",
    "收到，马上处理～",
    "晚点联系你哦！",
    "哈哈哈哈太有意思了",
    "一会儿一起喝奶茶吗？",
    "辛苦啦，早点休息！",
)

@Composable
fun GlassStickerBubble(
    stickerId: String?,
    fallbackLabel: String = "",
    size: Dp = 108.dp,
    modifier: Modifier = Modifier,
) {
    val sticker = GlassStickerCatalog.firstOrNull { it.id == stickerId }
        ?: GlassStickerCatalog.first()
    Box(
        modifier = modifier
            .size(size)
            .shadow(10.dp, RoundedCornerShape(26.dp), ambientColor = sticker.colorEnd.copy(alpha = 0.25f))
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(sticker.colorStart.copy(alpha = 0.92f), sticker.colorEnd.copy(alpha = 0.95f))
                )
            )
            .border(
                1.5.dp,
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.8f), Color.White.copy(alpha = 0.2f))),
                RoundedCornerShape(26.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = sticker.emoji, fontSize = (size.value * 0.44f).sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sticker.label.ifBlank { fallbackLabel },
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.13f).sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// --- Scenic gradient art for seeded Moments posts ---

@Composable
fun SampleMomentScenicCard(
    style: Int,
    modifier: Modifier = Modifier,
) {
    val (colors, title, subtitle) = when (style) {
        0 -> Triple(
            listOf(Color(0xFF93C5FD), Color(0xFFFBCFE8), Color(0xFFFDE68A)),
            "海风与日落",
            "Coastal Glass Hour · 18:42",
        )
        1 -> Triple(
            listOf(Color(0xFF0EA5E9), Color(0xFF6366F1), Color(0xFFA855F7)),
            "琉璃光学设计笔记",
            "Refraction & Specular Highlights",
        )
        else -> Triple(
            listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0D9488)),
            "深夜歌单 · Aurora Tape",
            "Now Playing · Hi-Fi Lossless",
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(colors)),
    ) {
        if (style == 0) {
            Image(
                painter = painterResource(R.drawable.img_moments_cover),
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = size.height * 0.55f,
                    center = Offset(size.width * 0.8f, size.height * 0.25f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = size.height * 0.42f,
                    center = Offset(size.width * 0.2f, size.height * 0.85f),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f))
                    )
                )
                .padding(14.dp),
            contentAlignment = Alignment.BottomStart,
        ) {
            Column {
                Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.White.copy(alpha = 0.86f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// --- Formatting & Haptic Utilities ---

fun formatRelativeTime(timestampMs: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestampMs
    if (diff < 60_000L) return "刚刚"
    val calNow = Calendar.getInstance()
    val calMsg = Calendar.getInstance().apply { timeInMillis = timestampMs }
    return when {
        calNow.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR) &&
            calNow.get(Calendar.DAY_OF_YEAR) == calMsg.get(Calendar.DAY_OF_YEAR) -> {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestampMs))
        }
        calNow.get(Calendar.YEAR) == calMsg.get(Calendar.YEAR) &&
            calNow.get(Calendar.DAY_OF_YEAR) - calMsg.get(Calendar.DAY_OF_YEAR) == 1 -> {
            "昨天"
        }
        else -> SimpleDateFormat("MM/dd", Locale.getDefault()).format(Date(timestampMs))
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "未知大小"
    val kb = bytes / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
    return String.format(Locale.US, "%.2f GB", mb / 1024.0)
}

fun formatCallDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

fun performNudgeHaptic(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 35, 55, 50), -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(80L)
        }
    } catch (_: Exception) {
        // Ignore if device lacks vibrator
    }
}

fun queryUriMeta(context: Context, uri: Uri): Pair<String, Long> {
    var name = uri.lastPathSegment ?: "附件"
    var size = 0L
    try {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
            }
        }
    } catch (_: Exception) {
        // Ignore
    }
    return name to size
}
