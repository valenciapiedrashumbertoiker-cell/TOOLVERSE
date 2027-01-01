package com.example.ui.screens.tools

import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.tr
import com.example.ui.components.HonestStatusBanner
import com.example.ui.components.MetricTile
import com.example.ui.components.NoticeTone
import com.example.ui.components.ToolSectionCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ToolverseThemeExtras
import com.example.util.copyToClipboard
import com.example.util.formatDecimal
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import kotlin.math.roundToInt

// ─── 7. PERCENTAGE CALCULATOR ───
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PercentageCalculatorTool() {
    var mode by remember { mutableIntStateOf(0) }
    var aStr by remember { mutableStateOf("20") }
    var bStr by remember { mutableStateOf("150") }

    val labels = listOf(
        tr("X% of Y", "X% de Y"),
        tr("X is ?% of Y", "X es ?% de Y"),
        tr("% Change", "Variación %"),
        tr("Y + X%", "Y + X%"),
    )

    val a = aStr.toDoubleOrNull()
    val b = bStr.toDoubleOrNull()
    val result = if (a != null && b != null) {
        when (mode) {
            0 -> (a / 100.0) * b
            1 -> if (b != 0.0) (a / b) * 100.0 else null
            2 -> if (a != 0.0) ((b - a) / a) * 100.0 else null
            else -> b * (1.0 + a / 100.0)
        }
    } else null

    val unitSuffix = if (mode == 1 || mode == 2) "%" else ""
    val labelA = when (mode) {
        0 -> tr("Percentage (X%)", "Porcentaje (X%)")
        1 -> tr("Part (X)", "Parte (X)")
        2 -> tr("Original value (X)", "Valor original (X)")
        else -> tr("Markup / Discount (%)", "Aumento / Descuento (%)")
    }
    val labelB = when (mode) {
        0 -> tr("Base value (Y)", "Valor base (Y)")
        1 -> tr("Total (Y)", "Total (Y)")
        2 -> tr("New value (Y)", "Valor nuevo (Y)")
        else -> tr("Base value (Y)", "Valor base (Y)")
    }

    ToolSectionCard {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            labels.forEachIndexed { idx, txt ->
                FilterChip(selected = mode == idx, onClick = { mode = idx }, label = { Text(txt) })
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = aStr,
            onValueChange = { aStr = it },
            label = { Text(labelA) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = bStr,
            onValueChange = { bStr = it },
            label = { Text(labelB) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        MetricTile(
            label = tr("Result", "Resultado"),
            value = if (result != null) "${formatDecimal(result, 2)}$unitSuffix" else "—",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ─── 8. TEXT CASE CONVERTER ───
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TextCaseConverterTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    val copiedMsg = tr("Converted text copied", "Texto copiado")

    fun toTitleCase(s: String): String =
        s.lowercase().split(Regex("(\\s+)")).joinToString("") { token ->
            token.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }

    fun toSentenceCase(s: String): String {
        val lower = s.lowercase()
        val sb = StringBuilder(lower.length)
        var capitalizeNext = true
        for (ch in lower) {
            if (capitalizeNext && ch.isLetter()) {
                sb.append(ch.uppercaseChar())
                capitalizeNext = false
            } else {
                sb.append(ch)
                if (ch == '.' || ch == '!' || ch == '?' || ch == '\n') capitalizeNext = true
            }
        }
        return sb.toString()
    }

    ToolSectionCard {
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text(tr("Input text", "Texto de entrada")) },
            minLines = 4,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { output = input.uppercase() }) { Text("UPPERCASE") }
            Button(onClick = { output = input.lowercase() }) { Text("lowercase") }
            OutlinedButton(onClick = { output = toTitleCase(input) }) { Text("Title Case") }
            OutlinedButton(onClick = { output = toSentenceCase(input) }) { Text("Sentence case") }
        }
        if (output.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = output,
                onValueChange = {},
                readOnly = true,
                label = { Text(tr("Output", "Resultado")) },
                minLines = 3,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Button(onClick = {
                copyToClipboard(context, "Converted Text", output)
                onShowMessage(copiedMsg)
            }) {
                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Copy Output", "Copiar resultado"))
            }
        }
    }
}

// ─── 9. PASSWORD GENERATOR (SecureRandom, NEVER stored) ───
@Composable
fun PasswordGeneratorTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    val extras = ToolverseThemeExtras.colors
    var length by remember { mutableFloatStateOf(16f) }
    var useUpper by remember { mutableStateOf(true) }
    var useLower by remember { mutableStateOf(true) }
    var useDigits by remember { mutableStateOf(true) }
    var useSymbols by remember { mutableStateOf(true) }

    fun generate(): String {
        val pool = buildString {
            if (useUpper) append("ABCDEFGHJKLMNPQRSTUVWXYZ")
            if (useLower) append("abcdefghijkmnopqrstuvwxyz")
            if (useDigits) append("23456789")
            if (useSymbols) append("!@#\$%^&*()-_=+[]{}?")
        }.ifEmpty { "abcdefghijkmnopqrstuvwxyz" }
        val rng = SecureRandom()
        return buildString {
            repeat(length.roundToInt()) {
                append(pool[rng.nextInt(pool.length)])
            }
        }
    }

    var password by remember { mutableStateOf(generate()) }
    val strength = remember(length, useUpper, useLower, useDigits, useSymbols) {
        val classes = listOf(useUpper, useLower, useDigits, useSymbols).count { it }
        ((length.roundToInt() / 24f) * 0.6f + (classes / 4f) * 0.4f).coerceIn(0f, 1f)
    }
    val copiedMsg = tr("Password copied (never saved)", "Contraseña copiada (no se guarda)")

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.LIVE,
            title = tr("Zero Storage Security", "Seguridad sin almacenamiento"),
            body = tr(
                "Generated with SecureRandom in memory only. Passwords are never saved or logged.",
                "Generada con SecureRandom solo en memoria. Nunca se guarda ni registra.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        Surface(
            color = extras.bgSecondary,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, extras.borderStrong),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = password,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(16.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { strength },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
            color = when {
                strength > 0.72f -> MaterialTheme.colorScheme.primary
                strength > 0.45f -> extras.warning
                else -> extras.danger
            },
            trackColor = extras.bgSecondary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${tr("Strength", "Fortaleza")}: " + when {
                strength > 0.72f -> tr("Strong", "Fuerte")
                strength > 0.45f -> tr("Medium", "Media")
                else -> tr("Weak", "Débil")
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Text("${tr("Length", "Longitud")}: ${length.roundToInt()}", style = MaterialTheme.typography.titleSmall)
        Slider(value = length, onValueChange = { length = it }, valueRange = 8f..40f)

        @Composable
        fun OptionRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Checkbox(checked = checked, onCheckedChange = onChange)
                Text(label, style = MaterialTheme.typography.bodyMedium)
            }
        }
        OptionRow(tr("Uppercase (A–Z)", "Mayúsculas (A–Z)"), useUpper) { useUpper = it }
        OptionRow(tr("Lowercase (a–z)", "Minúsculas (a–z)"), useLower) { useLower = it }
        OptionRow(tr("Numbers (0–9)", "Números (0–9)"), useDigits) { useDigits = it }
        OptionRow(tr("Symbols (!@#\$…)", "Símbolos (!@#\$…)"), useSymbols) { useSymbols = it }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { password = generate() }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Generate", "Generar"))
            }
            OutlinedButton(
                onClick = {
                    copyToClipboard(context, "Password", password)
                    onShowMessage(copiedMsg)
                },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Copy", "Copiar"))
            }
        }
    }
}

// ─── 10. COLOR CONVERTER (HEX ↔ RGB ↔ HSL) ───
@Composable
fun ColorConverterTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    val extras = ToolverseThemeExtras.colors
    var hexInput by remember { mutableStateOf("#9AF0C5") }

    val parsedColor = remember(hexInput) {
        val clean = hexInput.trim().removePrefix("#")
        runCatching {
            val full = if (clean.length == 3) {
                "${clean[0]}${clean[0]}${clean[1]}${clean[1]}${clean[2]}${clean[2]}"
            } else clean
            if (full.length != 6) error("bad")
            android.graphics.Color.parseColor("#$full")
        }.getOrNull()
    }

    val r = parsedColor?.let { android.graphics.Color.red(it) } ?: 0
    val g = parsedColor?.let { android.graphics.Color.green(it) } ?: 0
    val b = parsedColor?.let { android.graphics.Color.blue(it) } ?: 0
    val hsl = remember(r, g, b) {
        val rf = r / 255f
        val gf = g / 255f
        val bf = b / 255f
        val max = maxOf(rf, gf, bf)
        val min = minOf(rf, gf, bf)
        val l = (max + min) / 2f
        val d = max - min
        val s = if (d == 0f) 0f else d / (1f - kotlin.math.abs(2f * l - 1f))
        val h = when {
            d == 0f -> 0f
            max == rf -> ((gf - bf) / d + (if (gf < bf) 6f else 0f)) * 60f
            max == gf -> ((bf - rf) / d + 2f) * 60f
            else -> ((rf - gf) / d + 4f) * 60f
        }
        Triple(h.roundToInt(), (s * 100).roundToInt(), (l * 100).roundToInt())
    }

    val hexOut = if (parsedColor != null) String.format("#%02X%02X%02X", r, g, b) else "—"
    val rgbOut = if (parsedColor != null) "rgb($r, $g, $b)" else "—"
    val hslOut = if (parsedColor != null) "hsl(${hsl.first}, ${hsl.second}%, ${hsl.third}%)" else "—"
    val copiedMsg = tr("Color code copied", "Color copiado")

    ToolSectionCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (parsedColor != null) Color(parsedColor) else extras.bgSecondary)
                .border(1.dp, extras.borderStrong, RoundedCornerShape(14.dp)),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = hexInput,
            onValueChange = { hexInput = it.take(7) },
            label = { Text("HEX") },
            placeholder = { Text("#9AF0C5") },
            isError = hexInput.isNotBlank() && parsedColor == null,
            textStyle = TextStyle(fontFamily = JetBrainsMonoFamily),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("HEX" to hexOut, "RGB" to rgbOut, "HSL" to hslOut).forEach { (k, v) ->
                Surface(
                    color = extras.cardElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, extras.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(k, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(v, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Medium)
                        }
                        OutlinedButton(
                            onClick = {
                                copyToClipboard(context, k, v)
                                onShowMessage(copiedMsg)
                            },
                            enabled = parsedColor != null,
                        ) {
                            Text(tr("Copy", "Copiar"))
                        }
                    }
                }
            }
        }
    }
}

// ─── 11. JSON FORMATTER ───
@Composable
fun JsonFormatterTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("{\"app\":\"TOOLVERSE\",\"version\":1,\"active\":true}") }
    var output by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun process(indent: Int?) {
        val raw = input.trim()
        runCatching {
            val formatted = when {
                raw.startsWith("[") -> {
                    val arr = JSONArray(raw)
                    if (indent != null) arr.toString(indent) else arr.toString()
                }
                else -> {
                    val obj = JSONObject(raw)
                    if (indent != null) obj.toString(indent) else obj.toString()
                }
            }
            output = formatted
            errorMsg = null
        }.onFailure {
            errorMsg = it.message ?: "Invalid JSON"
        }
    }

    ToolSectionCard {
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("JSON") },
            textStyle = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 13.sp),
            minLines = 5,
            maxLines = 10,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { process(2) }, modifier = Modifier.weight(1f)) { Text(tr("Format", "Formatear")) }
            OutlinedButton(onClick = { process(null) }, modifier = Modifier.weight(1f)) { Text(tr("Minify", "Minificar")) }
        }
        Spacer(Modifier.height(12.dp))
        if (errorMsg != null) {
            HonestStatusBanner(NoticeTone.SETUP, tr("Invalid JSON", "JSON inválido"), errorMsg!!)
        } else if (output.isNotEmpty()) {
            HonestStatusBanner(NoticeTone.LIVE, tr("Valid JSON", "JSON válido"), "${output.length} ${tr("characters", "caracteres")}")
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = output,
                onValueChange = {},
                readOnly = true,
                textStyle = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 12.sp),
                minLines = 4,
                maxLines = 12,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            val jsonCopiedMsg = tr("JSON copied", "JSON copiado")
            Button(onClick = {
                copyToClipboard(context, "JSON", output)
                onShowMessage(jsonCopiedMsg)
            }) {
                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Copy JSON", "Copiar JSON"))
            }
        }
    }
}

// ─── 12. BASE64 CONVERTER ───
@Composable
fun Base64ConverterTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("TOOLVERSE") }
    var output by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ToolSectionCard {
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text(tr("Text or Base64", "Texto o Base64")) },
            textStyle = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 13.sp),
            minLines = 4,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        val invalidB64Msg = tr("Invalid Base64 string.", "Cadena Base64 inválida.")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    output = Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                    errorMsg = null
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(tr("Encode", "Codificar"))
            }
            OutlinedButton(
                onClick = {
                    runCatching {
                        val decoded = Base64.decode(input.trim(), Base64.DEFAULT)
                        output = String(decoded, Charsets.UTF_8)
                        errorMsg = null
                    }.onFailure {
                        errorMsg = invalidB64Msg
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                Text(tr("Decode", "Decodificar"))
            }
        }
        Spacer(Modifier.height(12.dp))
        if (errorMsg != null) {
            HonestStatusBanner(NoticeTone.SETUP, tr("Decode Error", "Error al decodificar"), errorMsg!!)
        } else if (output.isNotEmpty()) {
            OutlinedTextField(
                value = output,
                onValueChange = {},
                readOnly = true,
                textStyle = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 13.sp),
                minLines = 3,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            val resultCopiedMsg = tr("Result copied", "Resultado copiado")
            Button(onClick = {
                copyToClipboard(context, "Base64", output)
                onShowMessage(resultCopiedMsg)
            }) {
                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Copy", "Copiar"))
            }
        }
    }
}
