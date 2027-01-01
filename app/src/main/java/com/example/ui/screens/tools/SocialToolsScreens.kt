package com.example.ui.screens.tools

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.i18n.tr
import com.example.data.local.SocialLinkEntity
import com.example.ui.components.HonestStatusBanner
import com.example.ui.components.MetricTile
import com.example.ui.components.NoticeTone
import com.example.ui.components.ToolSectionCard
import com.example.ui.theme.ToolverseThemeExtras
import com.example.util.copyToClipboard
import com.example.util.formatDecimal

// ─── 1. SOCIAL PROFILE ANALYZER (Handle Parser + Authorized API Notice) ───
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocialProfileAnalyzerTool() {
    val platforms = listOf("Instagram", "TikTok", "X", "YouTube", "LinkedIn")
    var platform by remember { mutableStateOf("Instagram") }
    var handle by remember { mutableStateOf("@toolverse") }
    val cleanHandle = handle.trim().removePrefix("@").ifBlank { "—" }

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.SETUP,
            title = tr("Authorized API Required for Private Data", "API autorizada requerida para datos privados"),
            body = tr(
                "Private analytics (reach, audience demographics, saves) require official platform OAuth integrations. We never simulate private account access.",
                "Las métricas privadas (alcance, demografía, guardados) requieren integraciones OAuth oficiales. Nunca simulamos acceso privado.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            platforms.forEach { p ->
                FilterChip(selected = platform == p, onClick = { platform = p }, label = { Text(p) })
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = handle,
            onValueChange = { handle = it },
            label = { Text(tr("Profile handle", "Usuario del perfil")) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        MetricTile(
            label = "$platform · @$cleanHandle",
            value = tr("Connect OAuth", "Conectar OAuth"),
            subtitle = tr("Ready for authorized provider", "Listo para proveedor oficial"),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ─── 2. HASHTAG RESEARCH (Local Builder + Organizer) ───
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HashtagResearchTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    var keywords by remember { mutableStateOf("design, productivity, android, minimal setup") }
    var includeCamel by remember { mutableStateOf(true) }

    val tags = remember(keywords, includeCamel) {
        keywords.split(Regex("[,\\n]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .flatMap { phrase ->
                val words = phrase.split(Regex("\\s+")).filter { it.isNotEmpty() }
                val base = if (includeCamel) {
                    words.joinToString("") { w -> w.lowercase().replaceFirstChar { it.uppercaseChar() } }
                } else {
                    words.joinToString("") { it.lowercase() }
                }
                val clean = base.filter { it.isLetterOrDigit() }
                if (clean.isEmpty()) emptyList()
                else listOf("#$clean", "#${clean}Tips")
            }
            .distinct()
    }

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.INFO,
            title = tr("Local Tag Composer", "Compositor local de hashtags"),
            body = tr(
                "Generates clean formatted hashtag sets from your keywords. Live search volume metrics require platform APIs.",
                "Crea grupos limpios de hashtags desde tus palabras clave. El volumen real requiere APIs externas.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = keywords,
            onValueChange = { keywords = it },
            label = { Text(tr("Keywords (comma separated)", "Palabras clave (separadas por coma)")) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(tr("CamelCase readability", "Legibilidad CamelCase"), style = MaterialTheme.typography.bodyMedium)
            Switch(checked = includeCamel, onCheckedChange = { includeCamel = it })
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            tags.forEach { tag ->
                Surface(
                    color = ToolverseThemeExtras.colors.mintSoft,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                ) {
                    Text(
                        tag,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        val hashtagsCopiedMsg = tr("${tags.size} hashtags copied", "${tags.size} hashtags copiados")
        Button(
            onClick = {
                copyToClipboard(context, "Hashtags", tags.joinToString(" "))
                onShowMessage(hashtagsCopiedMsg)
            },
            enabled = tags.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(tr("Copy Hashtag Set", "Copiar grupo"))
        }
    }
}

// ─── 3. ENGAGEMENT RATE CALCULATOR (100% Real) ───
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EngagementRateCalculatorTool() {
    var mode by remember { mutableIntStateOf(0) }
    val modes = listOf(
        tr("By Followers", "Por Seguidores"),
        tr("By Reach", "Por Alcance"),
        tr("By Impressions", "Por Impresiones"),
    )
    var likesStr by remember { mutableStateOf("480") }
    var commentsStr by remember { mutableStateOf("42") }
    var sharesStr by remember { mutableStateOf("28") }
    var denomStr by remember { mutableStateOf("12000") }

    val total = (likesStr.toDoubleOrNull() ?: 0.0) +
        (commentsStr.toDoubleOrNull() ?: 0.0) +
        (sharesStr.toDoubleOrNull() ?: 0.0)
    val denom = (denomStr.toDoubleOrNull() ?: 0.0)
    val er = if (denom > 0) (total / denom) * 100.0 else null

    ToolSectionCard {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            modes.forEachIndexed { idx, txt ->
                FilterChip(selected = mode == idx, onClick = { mode = idx }, label = { Text(txt) })
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(likesStr, { likesStr = it }, label = { Text(tr("Likes", "Me gusta")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(commentsStr, { commentsStr = it }, label = { Text(tr("Comments", "Coment.")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(sharesStr, { sharesStr = it }, label = { Text(tr("Shares/Saves", "Comp./Guard.")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(denomStr, { denomStr = it }, label = { Text(modes[mode].removePrefix("By ").removePrefix("Por ")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))
        MetricTile(
            label = tr("Engagement Rate", "Tasa de engagement"),
            value = if (er != null) "${formatDecimal(er, 2)}%" else "—",
            subtitle = "${tr("Total interactions:", "Interacciones totales:")} ${total.toLong()}",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ─── 4. SOCIAL MEDIA BIO GENERATOR (Template Composer, Clearly Non-AI) ───
@Composable
fun SocialBioGeneratorTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    var role by remember { mutableStateOf("Product Designer & Builder") }
    var niche by remember { mutableStateOf("mobile apps & clean workflows") }
    var cta by remember { mutableStateOf("Explore my tools below") }
    var limit by remember { mutableIntStateOf(150) }

    val bio = "$role\nHelping creators master $niche.\n$cta ↓".trim()
    val frac = (bio.length.toFloat() / limit.coerceAtLeast(1)).coerceIn(0f, 1f)

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.INFO,
            title = tr("Structured Template Composer (Non-AI)", "Compositor por plantilla (sin IA)"),
            body = tr(
                "Assembles a clean, scannable bio using structured rules with live character limit tracking.",
                "Compone una bio clara y estructurada con contador de límite de caracteres.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(role, { role = it }, label = { Text(tr("Your role / identity", "Rol / identidad")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(niche, { niche = it }, label = { Text(tr("Topic / value prop", "Tema / propuesta")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(cta, { cta = it }, label = { Text(tr("Call to action", "Llamada a la acción")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = limit == 150, onClick = { limit = 150 }, label = { Text("IG (150)") })
            FilterChip(selected = limit == 160, onClick = { limit = 160 }, label = { Text("X (160)") })
            FilterChip(selected = limit == 80, onClick = { limit = 80 }, label = { Text("TikTok (80)") })
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(bio, {}, readOnly = true, label = { Text(tr("Preview Bio", "Vista previa")) }, minLines = 3, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
            color = if (bio.length <= limit) MaterialTheme.colorScheme.primary else ToolverseThemeExtras.colors.danger,
        )
        Spacer(Modifier.height(4.dp))
        Text("${bio.length} / $limit ${tr("chars", "car.")}", style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.height(12.dp))
        val bioCopiedMsg = tr("Bio copied", "Bio copiada")
        Button(
            onClick = {
                copyToClipboard(context, "Social Bio", bio)
                onShowMessage(bioCopiedMsg)
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(tr("Copy Bio", "Copiar bio"))
        }
    }
}

// ─── 5. POST CHARACTER COUNTER (Multi-Platform Limits) ───
@Composable
fun PostCharacterCounterTool() {
    var draft by remember { mutableStateOf("") }
    val extras = ToolverseThemeExtras.colors
    val limits = listOf(
        "X (Standard)" to 280,
        "Threads" to 500,
        "Instagram Caption" to 2200,
        "TikTok Description" to 4000,
        "LinkedIn Post" to 3000,
        "YouTube Description" to 5000,
    )

    ToolSectionCard {
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            label = { Text(tr("Write your post draft", "Escribe tu borrador")) },
            minLines = 4,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            limits.forEach { (platform, maxLen) ->
                val count = draft.length
                val ratio = (count.toFloat() / maxLen).coerceIn(0f, 1f)
                val over = count > maxLen
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(platform, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "$count / $maxLen",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (over) extras.danger else MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                        color = if (over) extras.danger else if (ratio > 0.85f) extras.warning else MaterialTheme.colorScheme.primary,
                        trackColor = extras.bgSecondary,
                    )
                }
            }
        }
    }
}

// ─── 6. SOCIAL MEDIA LINK ORGANIZER (Real Local Room CRUD + Reorder) ───
@Composable
fun SocialLinkOrganizerTool(
    links: List<SocialLinkEntity>,
    onAddLink: (String, String, String) -> Unit,
    onDeleteLink: (Long) -> Unit,
    onMoveUp: (Int) -> Unit,
    onMoveDown: (Int) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val extras = ToolverseThemeExtras.colors
    var title by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf("Website") }
    var url by remember { mutableStateOf("https://") }

    val addedMsg = tr("Link saved locally", "Enlace guardado localmente")
    val invalidMsg = tr("Enter a title and valid http(s) URL", "Introduce título y URL http(s) válida")

    ToolSectionCard {
        Text(tr("Add a new link", "Añadir enlace"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(title, { title = it }, label = { Text(tr("Title", "Título")) }, placeholder = { Text("My Portfolio") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(platform, { platform = it }, label = { Text(tr("Platform", "Plataforma")) }, singleLine = true, modifier = Modifier.weight(0.42f))
            OutlinedTextField(url, { url = it }, label = { Text("URL") }, singleLine = true, modifier = Modifier.weight(0.58f))
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                val cleanUrl = url.trim()
                if (title.isBlank() || (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://"))) {
                    onShowMessage(invalidMsg)
                } else {
                    onAddLink(title, platform.ifBlank { "Link" }, cleanUrl)
                    title = ""
                    url = "https://"
                    onShowMessage(addedMsg)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(tr("Save Link", "Guardar enlace"))
        }

        Spacer(Modifier.height(18.dp))
        Text(
            "${tr("Saved Links", "Enlaces guardados")} (${links.size})",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(10.dp))
        if (links.isEmpty()) {
            HonestStatusBanner(
                tone = NoticeTone.INFO,
                title = tr("No links yet", "Aún sin enlaces"),
                body = tr("Add your YouTube, X, portfolio, or store links above to keep them organized.", "Añade tus enlaces arriba para organizarlos y copiarlos rápido."),
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                links.forEachIndexed { idx, link ->
                    Surface(
                        color = extras.cardElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, extras.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(link.platform.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(link.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(link.url, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { onMoveUp(idx) }, enabled = idx > 0) {
                                    Icon(Icons.Rounded.ArrowUpward, tr("Move up", "Subir"), modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onMoveDown(idx) }, enabled = idx < links.lastIndex) {
                                    Icon(Icons.Rounded.ArrowDownward, tr("Move down", "Bajar"), modifier = Modifier.size(18.dp))
                                }
                            }
                            val urlCopiedMsg = tr("URL copied", "URL copiada")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = {
                                    copyToClipboard(context, link.title, link.url)
                                    onShowMessage(urlCopiedMsg)
                                }) {
                                    Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("Copy", "Copiar"))
                                }
                                OutlinedButton(onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link.url)))
                                    }
                                }) {
                                    Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("Open", "Abrir"))
                                }
                                IconButton(onClick = { onDeleteLink(link.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, tr("Delete", "Eliminar"), tint = extras.danger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
