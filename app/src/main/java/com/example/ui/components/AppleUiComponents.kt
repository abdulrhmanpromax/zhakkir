package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.db.DailyLogEntity
import com.example.domain.model.MainTab
import com.example.domain.model.ShareCardPayload
import com.example.engine.ShareCardEngine
import com.example.engine.ShareCardStyle
import com.example.ui.theme.LocalDhikrColors
import java.time.LocalDate

/**
 * Taptic Engine simulation strictly via LocalView.current.performHapticFeedback()
 * without requiring android.permission.VIBRATE.
 */
object TapticEngine {
    fun tick(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun confirm(view: View) {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.CONFIRM
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(code)
    }

    fun segment(view: View) {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackConstants.SEGMENT_TICK
        } else {
            HapticFeedbackConstants.CLOCK_TICK
        }
        view.performHapticFeedback(code)
    }

    fun reject(view: View) {
        val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            HapticFeedbackConstants.REJECT
        } else {
            HapticFeedbackConstants.LONG_PRESS
        }
        view.performHapticFeedback(code)
    }
}

/**
 * Solid, Fixed, 60fps Apple iOS 18 Top Bar (Zero Blur, Zero Overlap):
 * - Takes a 100% solid, pure background color (#000000 in OLED dark mode, #F2F2F7 in light mode).
 * - Uses statusBarsPadding() and a clean 0.5.dp bottom divider.
 * - Uses a non-overlapping Row(Arrangement.SpaceBetween) so the title and trailingAction
 *   never collide or overlap.
 */
@Composable
fun IosCollapsingTopBar(
    title: String,
    collapsed: Boolean,
    backgroundColor: Color? = null,
    titleColor: Color? = null,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val colors = LocalDhikrColors.current
    val barBg = backgroundColor ?: colors.background
    val textCol = titleColor ?: colors.primaryText
    val titleAlpha by animateFloatAsState(
        targetValue = if (collapsed) 1f else 0.92f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "topBarTitleAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(barBg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textCol.copy(alpha = titleAlpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (trailingAction != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(contentAlignment = Alignment.CenterEnd) {
                    trailingAction()
                }
            }
        }
        HorizontalDivider(
            thickness = 0.5.dp,
            color = colors.separator
        )
    }
}

/**
 * Apple iOS 18 Segmented Control with smooth Spring animation & Taptic segment feedback.
 */
@Composable
fun IosSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val view = LocalView.current
    val safeIndex = selectedIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0))

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (colors.isDark) Color(0xFF1C1C1E) else Color(0xFFE3E3E8))
            .padding(3.dp)
    ) {
        val segWidth = maxWidth / options.size.coerceAtLeast(1)
        val indicatorOffset by animateDpAsState(
            targetValue = segWidth * safeIndex,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium),
            label = "segOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segWidth)
                .fillMaxHeight()
                .shadow(if (colors.isDark) 0.dp else 2.dp, RoundedCornerShape(9.dp))
                .clip(RoundedCornerShape(9.dp))
                .background(if (colors.isDark) Color(0xFF3A3A3C) else Color.White)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { idx, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (idx != safeIndex) {
                                TapticEngine.segment(view)
                                onSelect(idx)
                            }
                        }
                        .testTag("segment_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (idx == safeIndex) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (idx == safeIndex) colors.primaryText else colors.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Apple iOS 18 Oval Spring Switch.
 */
@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val colors = LocalDhikrColors.current
    val view = LocalView.current
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "iosSwitch"
    )
    val trackColor = when {
        !enabled -> colors.tertiaryBackground.copy(alpha = 0.5f)
        checked -> colors.green
        colors.isDark -> Color(0xFF39393D)
        else -> Color(0xFFE9E9EA)
    }

    Box(
        modifier = modifier
            .size(width = 51.dp, height = 31.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch
            ) {
                TapticEngine.tick(view)
                onCheckedChange(!checked)
            }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(27.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/**
 * Apple iOS 18 Slider with white shadowed circular thumb.
 */
@Composable
fun IosSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp),
        contentAlignment = Alignment.Center
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val thumbSize = 27.dp
        val maxThumbOffset = (maxWidth - thumbSize).coerceAtLeast(0.dp)

        val updateFromX: (Float) -> Unit = { rawX ->
            val norm = (rawX / widthPx).coerceIn(0f, 1f)
            val logical = if (isRtl) (1f - norm) else norm
            onValueChange((valueRange.start + logical * span).coerceIn(valueRange.start, valueRange.endInclusive))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(valueRange, isRtl) { detectTapGestures { updateFromX(it.x) } }
                .pointerInput(valueRange, isRtl) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        updateFromX(change.position.x)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (colors.isDark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.accent)
            )
            Box(
                modifier = Modifier
                    .offset(x = maxThumbOffset * fraction)
                    .size(thumbSize)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

/**
 * Apple iOS 18 Inset Grouped Card (18.dp radius).
 */
@Composable
fun IosInsetGroupedCard(
    title: String? = null,
    footer: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalDhikrColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = colors.secondaryText,
                modifier = Modifier.padding(start = 16.dp, bottom = 7.dp)
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.cardBackground,
            border = androidx.compose.foundation.BorderStroke(
                width = 0.6.dp,
                color = if (colors.isDark) Color(0xFF242428) else colors.separator
            ),
            tonalElevation = 0.dp,
            shadowElevation = if (colors.isDark) 0.dp else 1.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth(), content = content)
        }
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryText,
                modifier = Modifier.padding(start = 16.dp, top = 6.dp, end = 12.dp)
            )
        }
    }
}

@Composable
fun IosHairlineDivider(startIndent: Dp = 16.dp) {
    val colors = LocalDhikrColors.current
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent),
        thickness = 0.5.dp,
        color = colors.separator
    )
}

@Composable
fun IosIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(tint),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * 5 Fixed Bottom Tabs styled after Apple iOS 18 Frosted Glass Tab Bar
 * with strict navigationBarsPadding() safe area compliance.
 */
@Composable
fun IosFrostedTabBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val colors = LocalDhikrColors.current
    val view = LocalView.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.frostedBarBg)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = colors.separator)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                Triple(MainTab.TODAY, "اليوم", Icons.Rounded.WbSunny),
                Triple(MainTab.QURAN, "القرآن", Icons.Rounded.MenuBook),
                Triple(MainTab.ADHKAR, "الأذكار", Icons.Rounded.AutoStories),
                Triple(MainTab.ILM, "العلم", Icons.Rounded.School),
                Triple(MainTab.PRAYER_TOOLS, "الصلاة والأدوات", Icons.Rounded.Explore)
            )
            items.forEach { (tab, label, icon) ->
                val selected = tab == currentTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab
                        ) {
                            if (!selected) {
                                TapticEngine.segment(view)
                                onSelectTab(tab)
                            }
                        }
                        .semantics { contentDescription = label }
                        .testTag("tab_${tab.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) colors.accent else colors.secondaryText,
                        modifier = Modifier.size(23.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) colors.accent else colors.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Dynamic Island top capsule notification toast.
 */
@Composable
fun DynamicIslandToastHost(
    message: String?,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 8.dp, start = 20.dp, end = 20.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = !message.isNullOrBlank(),
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
        ) {
            Surface(
                shape = CircleShape,
                color = if (colors.isDark) Color(0xFF1C1C1E) else Color(0xFF111113),
                shadowElevation = 8.dp,
                modifier = Modifier.border(0.6.dp, colors.accent.copy(alpha = 0.45f), CircleShape)
            ) {
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }
        }
    }
}

/**
 * Lightweight, transparent, scroll-disabled WebView for intra-word Tajweed & Noorania
 * character coloring without ever breaking Arabic ligatures or separating Tashkeel.
 */
@Composable
fun TajweedHtmlView(
    coloredHtml: String,
    fontSizeSp: Float = 26f,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val textColorHex = if (colors.isDark) "#FFFFFF" else "#000000"
    val fullHtml = remember(coloredHtml, textColorHex, fontSizeSp) {
        """
        <!DOCTYPE html>
        <html lang="ar" dir="rtl">
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <style>
            @font-face {
              font-family: 'AmiriLocal';
              src: url('file:///android_res/font/amiri.ttf');
            }
            html, body {
              margin: 0;
              padding: 4px 2px;
              background: transparent;
              color: $textColorHex;
              font-family: 'AmiriLocal', serif;
              font-size: ${fontSizeSp}px;
              line-height: 2.05;
              text-align: center;
              direction: rtl;
              overflow: hidden;
            }
          </style>
        </head>
        <body>$coloredHtml</body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            WebView(ctx).apply {
                setBackgroundColor(AndroidColor.TRANSPARENT)
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                settings.javaScriptEnabled = false
                settings.allowFileAccess = true
                isClickable = false
                isFocusable = false
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("file:///android_res/font/", fullHtml, "text/html", "UTF-8", null)
        }
    )
}

/**
 * 3 Calm Apple Fitness Concentric Progress Rings:
 * Outer = Quran Wird, Middle = Daily Adhkar, Inner = Salawat Goal.
 */
@Composable
fun AppleFitnessRingsCanvas(
    quranProgress: Float,
    adhkarProgress: Float,
    salawatProgress: Float,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val qAnim by animateFloatAsState(quranProgress.coerceIn(0f, 1f), spring(stiffness = Spring.StiffnessLow), label = "rQ")
    val aAnim by animateFloatAsState(adhkarProgress.coerceIn(0f, 1f), spring(stiffness = Spring.StiffnessLow), label = "rA")
    val sAnim by animateFloatAsState(salawatProgress.coerceIn(0f, 1f), spring(stiffness = Spring.StiffnessLow), label = "rS")

    Canvas(modifier = modifier.size(124.dp)) {
        val strokeW = 10.dp.toPx()
        val gap = 4.dp.toPx()
        val rings = listOf(
            Triple(colors.green, qAnim, 0),
            Triple(colors.blue, aAnim, 1),
            Triple(colors.gold, sAnim, 2)
        )
        rings.forEach { (color, progress, idx) ->
            val inset = strokeW / 2f + idx * (strokeW + gap)
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = color.copy(alpha = 0.18f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            if (progress > 0.005f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }
        }
    }
}

/**
 * Calm, guilt-free 90-day commitment heatmap (inspired by Apple Health / Activity trends).
 */
@Composable
fun NinetyDayConsistencyGrid(
    logs: List<DailyLogEntity>,
    modifier: Modifier = Modifier
) {
    val colors = LocalDhikrColors.current
    val logMap = remember(logs) { logs.associateBy { it.dateIso } }
    val today = remember { LocalDate.now() }
    val days = remember(today) { (89 downTo 0).map { today.minusDays(it.toLong()).toString() } }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // 6 rows x 15 columns = 90 days
        for (row in 0 until 6) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (col in 0 until 15) {
                    val iso = days[row * 15 + col]
                    val log = logMap[iso]
                    val score = if (log == null) 0 else {
                        (if (log.quranPagesRead > 0) 1 else 0) +
                            (if (log.adhkarCompleted > 0) 1 else 0) +
                            (if (log.salawatCount > 0) 1 else 0)
                    }
                    val cellColor = when {
                        log?.frozenByExcuse == true -> colors.purple.copy(alpha = 0.55f)
                        score >= 3 -> colors.green
                        score == 2 -> colors.green.copy(alpha = 0.65f)
                        score == 1 -> colors.green.copy(alpha = 0.32f)
                        else -> colors.tertiaryBackground
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(11.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(cellColor)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareStudioBottomSheet(
    payload: ShareCardPayload,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalDhikrColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedStyle by remember { mutableStateOf(ShareCardStyle.APPLE_EMERALD) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardBackground,
        contentColor = colors.primaryText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "استوديو البطاقات الدعوية",
                style = MaterialTheme.typography.titleLarge,
                color = colors.primaryText
            )

            // Style selector
            IosSegmentedControl(
                options = ShareCardStyle.entries.map { it.labelAr },
                selectedIndex = ShareCardStyle.entries.indexOf(selectedStyle),
                onSelect = { selectedStyle = ShareCardStyle.entries[it] }
            )

            // Live Card Preview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color(selectedStyle.topColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(selectedStyle.goldColor).copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "✦  ${payload.categoryLabel}  ✦",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(selectedStyle.goldColor)
                    )
                    Text(
                        text = payload.bodyText,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(selectedStyle.textColor),
                        textAlign = TextAlign.Center,
                        lineHeight = 32.sp
                    )
                    if (payload.sourceText.isNotBlank()) {
                        Text(
                            text = payload.sourceText,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(selectedStyle.goldColor)
                        )
                    }
                    Text(
                        text = "تطبيق ذَكِّر",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(selectedStyle.textColor).copy(alpha = 0.6f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        ShareCardEngine.shareAsImage(context, payload, selectedStyle)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("share_card_image_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text("مشاركة كصورة فخمة", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        ShareCardEngine.shareAsText(context, payload)
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("share_card_text_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("مشاركة كنص", color = colors.primaryText)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
