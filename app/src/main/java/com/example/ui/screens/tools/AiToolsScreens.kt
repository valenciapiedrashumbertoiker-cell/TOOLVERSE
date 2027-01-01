package com.example.ui.screens.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.i18n.tr
import com.example.ui.components.HonestStatusBanner
import com.example.ui.components.NoticeTone
import com.example.ui.components.ToolSectionCard
import com.example.ui.theme.ToolverseThemeExtras

/**
 * Unconfigured AI Workspace template used by all 5 AI Tools until Gemini API backend
 * configuration is explicitly enabled. Never generates fake/simulated AI responses and
 * never embeds API keys in client code.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiToolUnconfiguredScreen(
    toolId: String,
    onShowMessage: (String) -> Unit,
) {
    val extras = ToolverseThemeExtras.colors
    var prompt by remember(toolId) { mutableStateOf("") }
    val options = when (toolId) {
        "ai_idea_generator" -> listOf("YouTube", "Shorts / Reels", "Blog", "Podcast")
        "ai_description_generator" -> listOf("SEO Focused", "Concise", "Storytelling", "With Chapters")
        "ai_title_generator" -> listOf("Curiosity", "How-To", "Listicle", "Direct")
        "ai_summarizer" -> listOf("3 Bullets", "One Paragraph", "Key Actions", "Executive")
        else -> listOf("Professional", "Friendly", "Concise", "Creative")
    }
    var selectedOption by remember(toolId) { mutableStateOf(options.first()) }

    val labelText = when (toolId) {
        "ai_idea_generator" -> tr("Topic, niche, or audience", "Tema, nicho o audiencia")
        "ai_description_generator" -> tr("Video/post summary & links", "Resumen del vídeo/post y enlaces")
        "ai_title_generator" -> tr("What is your content about?", "¿De qué trata tu contenido?")
        "ai_summarizer" -> tr("Paste text to summarize", "Pega el texto a resumir")
        else -> tr("Write your prompt or instructions", "Escribe tu instrucción o prompt")
    }

    val pendingNotice = tr(
        "AI backend not configured yet. Connect Gemini API via a secure server later.",
        "El motor IA aún no está configurado. Conecta Gemini API desde un backend seguro más adelante.",
    )

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.SETUP,
            title = tr("API Configuration Required", "Configuración de API requerida"),
            body = tr(
                "This workspace is prepared for Gemini API integration via a secure backend proxy. No client API keys are exposed and no simulated AI responses are shown.",
                "Este espacio está preparado para conectar Gemini API mediante un backend seguro. No se exponen claves ni se simulan respuestas de IA.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        Text(tr("Output style", "Estilo de salida"), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { opt ->
                FilterChip(
                    selected = selectedOption == opt,
                    onClick = { selectedOption = opt },
                    label = { Text(opt) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text(labelText) },
            minLines = 5,
            maxLines = 10,
            supportingText = {
                Text("${prompt.length} ${tr("characters", "caracteres")}")
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { onShowMessage(pendingNotice) },
            colors = ButtonDefaults.buttonColors(
                containerColor = extras.cardElevated,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr("Run (Requires API Setup)", "Ejecutar (Requiere API)"))
        }
        Spacer(Modifier.height(12.dp))
        HonestStatusBanner(
            tone = NoticeTone.INFO,
            title = tr("Ready for Future Connection", "Listo para futura conexión"),
            body = tr(
                "Selected mode: $selectedOption · Once connected to Firebase AI Logic or your server proxy, responses will render directly here.",
                "Modo elegido: $selectedOption · Al conectar Firebase AI Logic o tu servidor seguro, las respuestas aparecerán aquí.",
            ),
        )
    }
}
