package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.LocalAppLanguage
import com.example.core.i18n.tr
import com.example.core.model.ToolBadge
import com.example.core.model.ToolCategory
import com.example.core.model.ToolDefinition
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.ToolverseThemeExtras

@Composable
fun ToolverseLogo(
    modifier: Modifier = Modifier,
    showSlogan: Boolean = false,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(
                    Brush.linearGradient(
                        listOf(primary.copy(alpha = 0.22f), secondary.copy(alpha = 0.14f))
                    )
                )
                .border(1.dp, primary.copy(alpha = 0.5f), RoundedCornerShape(9.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val w = size.width
                val h = size.height
                val hex = Path().apply {
                    moveTo(w * 0.5f, h * 0.06f)
                    lineTo(w * 0.92f, h * 0.28f)
                    lineTo(w * 0.92f, h * 0.72f)
                    lineTo(w * 0.5f, h * 0.94f)
                    lineTo(w * 0.08f, h * 0.72f)
                    lineTo(w * 0.08f, h * 0.28f)
                    close()
                }
                drawPath(hex, color = primary, style = Stroke(width = 2.2f))
                drawCircle(color = primary, radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.5f))
            }
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = "TOOLVERSE",
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 1.6.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (showSlogan) {
                Text(
                    text = tr("Your universe of tools.", "Tu universo de herramientas."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun StatusBadgeChip(
    badge: ToolBadge,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val extras = ToolverseThemeExtras.colors
    val primary = MaterialTheme.colorScheme.primary
    val (bg, fg) = when (badge) {
        ToolBadge.FREE -> extras.mintSoft to primary
        ToolBadge.NEW -> extras.infoBg to extras.info
        ToolBadge.POPULAR -> extras.mintSoft to MaterialTheme.colorScheme.secondary
        ToolBadge.BETA -> extras.violetBg to extras.violet
        ToolBadge.DEMO -> extras.warningBg to extras.warning
        ToolBadge.SETUP -> extras.warningBg to extras.warning
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.5.dp, fg.copy(alpha = 0.28f)),
    ) {
        Text(
            text = badge.label(lang),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun ToolSectionCard(
    modifier: Modifier = Modifier,
    contentPadding: Int = 16,
    content: @Composable ColumnScope.() -> Unit,
) {
    val extras = ToolverseThemeExtras.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = extras.card,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, extras.border),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding.dp),
            content = content,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolCard(
    tool: ToolDefinition,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val lang = LocalAppLanguage.current
    val extras = ToolverseThemeExtras.colors
    val primary = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tool_card_${tool.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen),
        color = extras.card,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, extras.border),
    ) {
        Column(modifier = Modifier.padding(if (compact) 14.dp else 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(extras.mintSoft)
                            .border(1.dp, primary.copy(alpha = 0.22f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = tool.icon,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tool.name(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = tool.category.title(lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_btn_${tool.id}"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isFavorite) {
                            tr("Remove favorite", "Quitar favorito")
                        } else {
                            tr("Add favorite", "Añadir favorito")
                        },
                        tint = if (isFavorite) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = tool.description(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (compact) 2 else 3,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    tool.badges.take(3).forEach { badge ->
                        StatusBadgeChip(badge)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Text(
                        text = tr("Open", "Abrir"),
                        style = MaterialTheme.typography.labelLarge,
                        color = primary,
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryOverviewCard(
    category: ToolCategory,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val extras = ToolverseThemeExtras.colors
    val primary = MaterialTheme.colorScheme.primary
    val accent = when (category) {
        ToolCategory.CREATOR -> primary
        ToolCategory.AI -> extras.violet
        ToolCategory.INTERNET -> extras.info
        ToolCategory.UTILITIES -> MaterialTheme.colorScheme.secondary
        ToolCategory.SOCIAL -> extras.warning
    }
    val accentBg = when (category) {
        ToolCategory.CREATOR -> extras.mintSoft
        ToolCategory.AI -> extras.violetBg
        ToolCategory.INTERNET -> extras.infoBg
        ToolCategory.UTILITIES -> extras.mintSoft
        ToolCategory.SOCIAL -> extras.warningBg
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_card_${category.id}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = extras.card,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, extras.border),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Surface(
                    color = extras.cardElevated,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, extras.border),
                ) {
                    Text(
                        text = "$count ${tr("tools", "herr.")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = category.title(lang),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = category.description(lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

enum class NoticeTone { DEMO, SETUP, LIVE, INFO }

@Composable
fun HonestStatusBanner(
    tone: NoticeTone,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    val extras = ToolverseThemeExtras.colors
    val (bg, fg, icon) = when (tone) {
        NoticeTone.DEMO -> Triple(extras.warningBg, extras.warning, Icons.Rounded.Science)
        NoticeTone.SETUP -> Triple(extras.warningBg, extras.warning, Icons.Rounded.SettingsSuggest)
        NoticeTone.LIVE -> Triple(extras.mintSoft, MaterialTheme.colorScheme.primary, Icons.Rounded.CheckCircle)
        NoticeTone.INFO -> Triple(extras.infoBg, extras.info, Icons.Rounded.Info)
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = fg,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                )
            }
        }
    }
}

@Composable
fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary,
    subtitle: String? = null,
) {
    val extras = ToolverseThemeExtras.colors
    Surface(
        modifier = modifier,
        color = extras.cardElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, extras.border),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val extras = ToolverseThemeExtras.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(extras.cardElevated)
                .border(1.dp, extras.border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.clickable(onClick = onAction),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
fun GrowthLineChart(
    points: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
) {
    val extras = ToolverseThemeExtras.colors
    if (points.size < 2) return
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(extras.bgSecondary)
            .padding(14.dp),
    ) {
        val maxVal = (points.maxOrNull() ?: 1f).coerceAtLeast(1f)
        val minVal = (points.minOrNull() ?: 0f)
        val span = (maxVal - minVal).coerceAtLeast(1f)
        val stepX = size.width / (points.size - 1)

        // Subtle horizontal grid lines
        repeat(4) { i ->
            val y = size.height * (i / 3f)
            drawLine(
                color = extras.border,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
            )
        }

        val linePath = Path()
        val fillPath = Path()
        points.forEachIndexed { index, value ->
            val x = index * stepX
            val normalized = (value - minVal) / span
            val y = size.height - (normalized * size.height * 0.88f) - size.height * 0.06f
            if (index == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)
            ),
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 4f, cap = StrokeCap.Round),
        )

        // Endpoint dot
        val lastNorm = (points.last() - minVal) / span
        val lastY = size.height - (lastNorm * size.height * 0.88f) - size.height * 0.06f
        drawCircle(color = lineColor, radius = 6.5f, center = Offset(size.width, lastY))
    }
}

@Composable
fun ComparisonBarPair(
    label: String,
    valueA: Double,
    valueB: Double,
    labelA: String,
    labelB: String,
    formattedA: String,
    formattedB: String,
    modifier: Modifier = Modifier,
) {
    val maxVal = maxOf(valueA, valueB, 1.0)
    val fracA = (valueA / maxVal).toFloat().coerceIn(0f, 1f)
    val fracB = (valueB / maxVal).toFloat().coerceIn(0f, 1f)
    val primary = MaterialTheme.colorScheme.primary
    val info = ToolverseThemeExtras.colors.info
    val track = ToolverseThemeExtras.colors.bgSecondary

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(labelA, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formattedA, style = MaterialTheme.typography.labelMedium, color = primary)
        }
        Spacer(Modifier.height(4.dp))
        Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
            drawRoundRect(track, cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(
                color = primary,
                size = Size(size.width * fracA, size.height),
                cornerRadius = CornerRadius(6f, 6f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(labelB, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formattedB, style = MaterialTheme.typography.labelMedium, color = info)
        }
        Spacer(Modifier.height(4.dp))
        Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
            drawRoundRect(track, cornerRadius = CornerRadius(6f, 6f))
            drawRoundRect(
                color = info,
                size = Size(size.width * fracB, size.height),
                cornerRadius = CornerRadius(6f, 6f),
            )
        }
    }
}
