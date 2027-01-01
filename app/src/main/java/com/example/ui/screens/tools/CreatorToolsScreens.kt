package com.example.ui.screens.tools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.i18n.tr
import com.example.ui.components.ComparisonBarPair
import com.example.ui.components.GrowthLineChart
import com.example.ui.components.HonestStatusBanner
import com.example.ui.components.MetricTile
import com.example.ui.components.NoticeTone
import com.example.ui.components.ToolSectionCard
import com.example.ui.theme.ToolverseThemeExtras
import com.example.util.LocalImageInfo
import com.example.util.formatBytes
import com.example.util.formatCompactNumber
import com.example.util.formatDecimal
import com.example.util.loadLocalImageInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.ceil

// ─── 1. CHANNEL ANALYZER (Explicit Demo Mode + API Setup) ───
@Composable
fun ChannelAnalyzerTool() {
    var query by remember { mutableStateOf("@demo_creator_studio") }
    var inspected by remember { mutableStateOf(true) }
    val extras = ToolverseThemeExtras.colors

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.DEMO,
            title = tr("Demo Mode — YouTube API Not Connected", "Modo Demo — API de YouTube no conectada"),
            body = tr(
                "Sample channel numbers below are clearly illustrative placeholders. Real lookups require configuring a YouTube Data API key on a secure backend.",
                "Los números mostrados son datos ilustrativos de demostración. Las consultas reales requieren configurar YouTube Data API en un backend seguro.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(tr("Channel handle or URL", "Handle o URL del canal")) },
            placeholder = { Text("@channelname") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Button(onClick = { inspected = true }, modifier = Modifier.fillMaxWidth()) {
            Text(tr("Preview Demo Report", "Ver informe demo"))
        }

        if (inspected) {
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(extras.mintSoft)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = query.trim().removePrefix("@").take(2).uppercase().ifEmpty { "YT" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = query.trim().ifEmpty { "@demo_creator" },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = tr("Illustrative demo snapshot", "Vista de demostración ilustrativa"),
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.warning,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(tr("Subscribers (Demo)", "Suscriptores (Demo)"), "142.8K", modifier = Modifier.weight(1f))
                MetricTile(tr("Views (Demo)", "Visitas (Demo)"), "18.4M", modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(tr("Videos (Demo)", "Vídeos (Demo)"), "284", modifier = Modifier.weight(1f))
                MetricTile(tr("Avg Views/Video", "Media/Vídeo"), "64.8K", modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Text(tr("Illustrative Growth Trend (Demo)", "Tendencia ilustrativa (Demo)"), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            GrowthLineChart(listOf(82f, 89f, 94f, 102f, 111f, 121f, 129f, 142.8f))
        }
    }
}

// ─── 2. VIDEO ANALYZER (Real URL/ID Parser + Demo Preview) ───
@Composable
fun VideoAnalyzerTool() {
    var urlInput by remember { mutableStateOf("https://www.youtube.com/watch?v=dQw4w9WgXcQ") }
    val extractedId = remember(urlInput) { extractYouTubeId(urlInput) }

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.SETUP,
            title = tr("Real Video ID Parser · API Pending", "Parser de ID real · API pendiente"),
            body = tr(
                "Video ID extraction works offline. Live titles, views, publish dates, duration, and likes require YouTube Data API configuration.",
                "La extracción de ID funciona sin conexión. Títulos, visitas, fecha, duración y likes reales requieren YouTube Data API.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            label = { Text(tr("YouTube Video URL", "URL de vídeo de YouTube")) },
            placeholder = { Text("https://youtu.be/...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        if (extractedId != null) {
            MetricTile(
                label = tr("Detected Video ID", "ID de vídeo detectado"),
                value = extractedId,
                subtitle = "youtube.com/watch?v=$extractedId",
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            Text(tr("Public Thumbnail Preview", "Vista previa de miniatura pública"), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            AsyncImage(
                model = "https://img.youtube.com/vi/$extractedId/hqdefault.jpg",
                contentDescription = tr("YouTube video thumbnail", "Miniatura de vídeo"),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp)),
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(tr("Views", "Visitas"), tr("API req.", "Req. API"), modifier = Modifier.weight(1f))
                MetricTile(tr("Likes", "Me gusta"), tr("API req.", "Req. API"), modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(tr("Duration", "Duración"), tr("API req.", "Req. API"), modifier = Modifier.weight(1f))
                MetricTile(tr("Published", "Publicado"), tr("API req.", "Req. API"), modifier = Modifier.weight(1f))
            }
        } else {
            HonestStatusBanner(
                tone = NoticeTone.INFO,
                title = tr("Enter a valid YouTube link", "Introduce un enlace válido"),
                body = tr("Supports youtube.com/watch?v=, youtu.be/, and /shorts/ URLs.", "Admite youtube.com/watch?v=, youtu.be/ y /shorts/."),
            )
        }
    }
}

private fun extractYouTubeId(url: String): String? {
    val clean = url.trim()
    val regexes = listOf(
        Regex("[?&]v=([A-Za-z0-9_-]{11})"),
        Regex("youtu\\.be/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/shorts/([A-Za-z0-9_-]{11})"),
        Regex("youtube\\.com/embed/([A-Za-z0-9_-]{11})"),
    )
    return regexes.firstNotNullOfOrNull { it.find(clean)?.groupValues?.get(1) }
}

// ─── 3. THUMBNAIL CHECKER (100% Real Photo Picker + URL Preview) ───
@Composable
fun ThumbnailCheckerTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extras = ToolverseThemeExtras.colors
    var localInfo by remember { mutableStateOf<LocalImageInfo?>(null) }
    var imageUrl by remember { mutableStateOf("") }
    var showSafeZone by remember { mutableStateOf(true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                localInfo = withContext(Dispatchers.IO) { loadLocalImageInfo(context, uri) }
            }
        }
    }

    ToolSectionCard {
        Button(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.PhotoLibrary, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr("Upload Thumbnail Image", "Subir miniatura"))
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text(tr("Or preview image URL", "O previsualizar URL")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(tr("Show 16:9 safe-zone overlay", "Mostrar zona segura 16:9"), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showSafeZone, onCheckedChange = { showSafeZone = it })
        }

        val info = localInfo
        if (info != null || imageUrl.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(extras.bgSecondary),
            ) {
                if (info != null) {
                    Image(
                        bitmap = info.bitmap.asImageBitmap(),
                        contentDescription = tr("Thumbnail preview", "Vista previa"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                } else {
                    AsyncImage(
                        model = imageUrl.trim(),
                        contentDescription = tr("Thumbnail URL preview", "Vista previa por URL"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                }
                if (showSafeZone) {
                    // Bottom-right duration timestamp warning zone + margin frame
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(12.dp)
                            .border(1.5.dp, Color(0xAA9AF0C5), RoundedCornerShape(8.dp)),
                    )
                    Surface(
                        color = Color(0xCC000000),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                    ) {
                        Text(
                            text = "12:34",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }

        if (info != null) {
            Spacer(Modifier.height(14.dp))
            val ratio = if (info.height > 0) info.width.toFloat() / info.height.toFloat() else 0f
            val is16x9 = abs(ratio - (16f / 9f)) < 0.08f
            val isHd = info.width >= 1280 && info.height >= 720
            val under2Mb = info.byteSize <= 2L * 1024L * 1024L

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(tr("Dimensions", "Dimensiones"), "${info.width}×${info.height}", modifier = Modifier.weight(1f))
                MetricTile(tr("File Size", "Peso"), formatBytes(info.byteSize), modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(tr("Aspect Ratio", "Proporción"), formatDecimal(ratio.toDouble(), 2) + ":1", modifier = Modifier.weight(1f))
                MetricTile(tr("Format", "Formato"), info.mimeType.substringAfter("/").uppercase(), modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            CheckRow(isHd, tr("HD resolution (≥ 1280×720)", "Resolución HD (≥ 1280×720)"))
            CheckRow(is16x9, tr("Standard 16:9 ratio", "Proporción 16:9 estándar"))
            CheckRow(under2Mb, tr("Under YouTube 2 MB limit", "Menor al límite de 2 MB"))
            CheckRow(info.contrastSpread > 0.55f, tr("Strong tonal contrast", "Buen contraste tonal"))
        }
    }
}

@Composable
private fun CheckRow(ok: Boolean, label: String) {
    val extras = ToolverseThemeExtras.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = if (ok) MaterialTheme.colorScheme.primary else extras.warning,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

// ─── 4. CHANNEL COMPARATOR (Editable + Labeled Demo Presets) ───
@Composable
fun ChannelComparatorTool() {
    var nameA by remember { mutableStateOf("Channel A (Demo)") }
    var subsA by remember { mutableStateOf("142000") }
    var viewsA by remember { mutableStateOf("18400000") }
    var vidsA by remember { mutableStateOf("284") }

    var nameB by remember { mutableStateOf("Channel B (Demo)") }
    var subsB by remember { mutableStateOf("98500") }
    var viewsB by remember { mutableStateOf("21600000") }
    var vidsB by remember { mutableStateOf("410") }

    val sA = subsA.toLongOrNull() ?: 0L
    val sB = subsB.toLongOrNull() ?: 0L
    val vA = viewsA.toLongOrNull() ?: 0L
    val vB = viewsB.toLongOrNull() ?: 0L
    val cA = vidsA.toLongOrNull() ?: 0L
    val cB = vidsB.toLongOrNull() ?: 0L

    fun deltaText(a: Long, b: Long): String {
        if (b == 0L) return "—"
        val pct = ((a - b) * 100.0) / b
        return (if (pct >= 0) "+" else "") + formatDecimal(pct, 1) + "%"
    }

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.DEMO,
            title = tr("Editable Comparison · Demo Defaults", "Comparativa editable · Valores demo"),
            body = tr(
                "Enter real channel stats manually to compare deltas and charts, or preview with the labeled demo presets.",
                "Introduce estadísticas manualmente para comparar diferencias y gráficos, o usa los valores demo.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(nameA, { nameA = it }, label = { Text(tr("Name A", "Nombre A")) }, singleLine = true)
                OutlinedTextField(subsA, { subsA = it }, label = { Text(tr("Subs A", "Subs A")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(viewsA, { viewsA = it }, label = { Text(tr("Views A", "Visitas A")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(vidsA, { vidsA = it }, label = { Text(tr("Videos A", "Vídeos A")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(nameB, { nameB = it }, label = { Text(tr("Name B", "Nombre B")) }, singleLine = true)
                OutlinedTextField(subsB, { subsB = it }, label = { Text(tr("Subs B", "Subs B")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(viewsB, { viewsB = it }, label = { Text(tr("Views B", "Visitas B")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(vidsB, { vidsB = it }, label = { Text(tr("Videos B", "Vídeos B")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        }
        Spacer(Modifier.height(16.dp))
        ComparisonBarPair(
            label = "${tr("Subscribers", "Suscriptores")} (${deltaText(sA, sB)})",
            valueA = sA.toDouble(),
            valueB = sB.toDouble(),
            labelA = nameA,
            labelB = nameB,
            formattedA = formatCompactNumber(sA),
            formattedB = formatCompactNumber(sB),
        )
        Spacer(Modifier.height(14.dp))
        ComparisonBarPair(
            label = "${tr("Total Views", "Visitas totales")} (${deltaText(vA, vB)})",
            valueA = vA.toDouble(),
            valueB = vB.toDouble(),
            labelA = nameA,
            labelB = nameB,
            formattedA = formatCompactNumber(vA),
            formattedB = formatCompactNumber(vB),
        )
        Spacer(Modifier.height(14.dp))
        ComparisonBarPair(
            label = "${tr("Videos", "Vídeos")} (${deltaText(cA, cB)})",
            valueA = cA.toDouble(),
            valueB = cB.toDouble(),
            labelA = nameA,
            labelB = nameB,
            formattedA = formatCompactNumber(cA),
            formattedB = formatCompactNumber(cB),
        )
    }
}

// ─── 5. CREATOR GROWTH CALCULATOR (100% Real Math) ───
@Composable
fun CreatorGrowthCalculatorTool() {
    var currentStr by remember { mutableStateOf("12500") }
    var dailyStr by remember { mutableStateOf("120") }
    var monthlyPctStr by remember { mutableStateOf("0") }
    var targetStr by remember { mutableStateOf("50000") }

    val current = (currentStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val daily = (dailyStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val monthlyPct = (monthlyPctStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val target = (targetStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)

    val points = remember(current, daily, monthlyPct) {
        val list = mutableListOf<Float>()
        var v = current
        repeat(13) { m ->
            list.add(v.toFloat())
            v = v * (1.0 + monthlyPct / 100.0) + (daily * 30.0)
        }
        list
    }

    val daysToTarget = remember(current, daily, monthlyPct, target) {
        if (target <= current) 0
        else if (daily <= 0.0 && monthlyPct <= 0.0) null
        else {
            var subs = current
            var days = 0
            val dailyCompound = Math.pow(1.0 + monthlyPct / 100.0, 1.0 / 30.0)
            while (subs < target && days < 3650) {
                subs = subs * dailyCompound + daily
                days++
            }
            if (subs >= target) days else null
        }
    }

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.INFO,
            title = tr("Mathematical Estimate Only", "Solo estimación matemática"),
            body = tr(
                "Projections assume constant rates and are not guaranteed growth predictions.",
                "Las proyecciones asumen ritmos constantes y no son predicciones garantizadas.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(currentStr, { currentStr = it }, label = { Text(tr("Current subs", "Subs actuales")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(targetStr, { targetStr = it }, label = { Text(tr("Target subs", "Meta subs")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(dailyStr, { dailyStr = it }, label = { Text(tr("Daily gain (+)", "Diarios (+)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(monthlyPctStr, { monthlyPctStr = it }, label = { Text(tr("Monthly %", "% mensual")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile(
                label = tr("Est. Time to Goal", "Tiempo estimado"),
                value = when {
                    daysToTarget == null -> "—"
                    daysToTarget == 0 -> tr("Reached", "Alcanzado")
                    daysToTarget < 60 -> "$daysToTarget ${tr("days", "días")}"
                    else -> "${formatDecimal(daysToTarget / 30.0, 1)} ${tr("mo", "meses")}"
                },
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = tr("12-Month Est.", "Est. 12 meses"),
                value = formatCompactNumber(points.last().toLong()),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(tr("12-Month Projection Curve", "Curva de proyección a 12 meses"), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(6.dp))
        GrowthLineChart(points)
    }
}

// ─── 6. VIDEO TITLE ANALYZER (100% Real Deterministic Analysis) ───
@Composable
fun VideoTitleAnalyzerTool() {
    var title by remember { mutableStateOf("How I Built a Minimal Desk Setup for Deep Focus in 2026") }
    var keyword by remember { mutableStateOf("desk setup") }

    val chars = title.trim().length
    val words = remember(title) {
        if (title.isBlank()) 0 else title.trim().split(Regex("\\s+")).size
    }
    val hasKeyword = keyword.isNotBlank() && title.lowercase().contains(keyword.trim().lowercase())
    val keywordEarly = keyword.isNotBlank() && title.lowercase().indexOf(keyword.trim().lowercase()) in 0..30
    val goodLength = chars in 35..70
    val hasCapsSpam = title.count { it.isUpperCase() } > title.count { it.isLetter() } * 0.6 && chars > 10

    val score = remember(title, keyword) {
        var s = 40
        if (goodLength) s += 25 else if (chars in 20..85) s += 10
        if (words in 6..12) s += 15 else if (words in 4..15) s += 8
        if (hasKeyword) s += 12
        if (keywordEarly) s += 8
        if (hasCapsSpam) s -= 18
        s.coerceIn(0, 100)
    }

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.INFO,
            title = tr("Clarity & Structure Check", "Análisis de claridad y estructura"),
            body = tr(
                "Checks length, readability, and keyword placement. Does not guarantee views or virality.",
                "Evalúa longitud, legibilidad y ubicación de palabras clave. No garantiza visitas ni viralidad.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(tr("Video title", "Título del vídeo")) },
            minLines = 2,
            maxLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = keyword,
            onValueChange = { keyword = it },
            label = { Text(tr("Target keyword (optional)", "Palabra clave objetivo (opcional)")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile(tr("Structure Score", "Puntuación"), "$score/100", modifier = Modifier.weight(1f))
            MetricTile(tr("Length", "Longitud"), "$chars ch", modifier = Modifier.weight(1f), subtitle = "$words ${tr("words", "palabras")}")
        }
        Spacer(Modifier.height(12.dp))
        CheckRow(goodLength, tr("Ideal mobile length (35–70 chars)", "Longitud ideal (35–70 caracteres)"))
        CheckRow(words in 6..12, tr("Scannable word count (6–12 words)", "Cantidad legible (6–12 palabras)"))
        if (keyword.isNotBlank()) {
            CheckRow(hasKeyword, tr("Includes target keyword", "Incluye palabra clave"))
            CheckRow(keywordEarly, tr("Keyword near start (first 30 chars)", "Palabra clave al inicio"))
        }
        CheckRow(!hasCapsSpam, tr("Balanced capitalization", "Uso equilibrado de mayúsculas"))
    }
}
