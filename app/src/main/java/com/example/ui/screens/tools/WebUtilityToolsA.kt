package com.example.ui.screens.tools

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.i18n.tr
import com.example.data.network.ExchangeRatesResult
import com.example.data.network.PublicDataService
import com.example.ui.components.HonestStatusBanner
import com.example.ui.components.MetricTile
import com.example.ui.components.NoticeTone
import com.example.ui.components.ToolSectionCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ToolverseThemeExtras
import com.example.util.LocalImageInfo
import com.example.util.compressBitmapBytes
import com.example.util.copyToClipboard
import com.example.util.formatBytes
import com.example.util.formatDecimal
import com.example.util.generateQrBitmap
import com.example.util.loadLocalImageInfo
import com.example.util.saveBytesToGallery
import com.example.util.shareImageBytes
import com.example.util.webpLossyFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.ceil
import kotlin.math.roundToInt

// ─── 1. QR GENERATOR ───
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QrGeneratorTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extras = ToolverseThemeExtras.colors
    var input by remember { mutableStateOf("https://toolverse.app") }
    var fgPreset by remember { mutableIntStateOf(0) }
    var qrSize by remember { mutableIntStateOf(720) }
    val fgOptions = listOf(
        Color(0xFF0B100E) to tr("Obsidian", "Obsidiana"),
        Color(0xFF16794F) to tr("Emerald", "Esmeralda"),
        Color(0xFF0B4F6C) to tr("Ocean", "Océano"),
    )
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(input, fgPreset, qrSize) {
        val fg = fgOptions[fgPreset].first.toArgb()
        qrBitmap = withContext(Dispatchers.Default) {
            generateQrBitmap(input.trim(), sizePx = qrSize, fgColor = fg, bgColor = android.graphics.Color.WHITE)
        }
    }

    val savedMsg = tr("QR saved to Pictures/TOOLVERSE", "QR guardado en Pictures/TOOLVERSE")
    val errMsg = tr("Unable to save QR image", "No se pudo guardar la imagen QR")

    ToolSectionCard {
        Text(tr("Content or URL", "Contenido o enlace"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(tr("Enter text, URL, email, or phone…", "Escribe texto, URL, correo o teléfono…")) },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
        )
        Spacer(Modifier.height(14.dp))
        Text(tr("Foreground color", "Color principal"), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            fgOptions.forEachIndexed { idx, (color, label) ->
                FilterChip(
                    selected = fgPreset == idx,
                    onClick = { fgPreset = idx },
                    label = { Text(label) },
                    leadingIcon = {
                        Box(
                            Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(1.dp, extras.borderStrong, CircleShape)
                        )
                    },
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "${tr("Export resolution", "Resolución PNG")}: ${qrSize}×${qrSize} px",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Slider(
            value = qrSize.toFloat(),
            onValueChange = { qrSize = ((it / 120f).roundToInt() * 120).coerceIn(480, 1200) },
            valueRange = 480f..1200f,
        )
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            val bmp = qrBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = tr("Generated QR code", "Código QR generado"),
                    modifier = Modifier.size(220.dp),
                )
            } else {
                Text(
                    tr("Type content above to generate a QR code.", "Escribe contenido arriba para generar tu QR."),
                    color = Color(0xFF444444),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    val bmp = qrBitmap ?: return@Button
                    scope.launch {
                        val bytes = withContext(Dispatchers.Default) {
                            ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
                        }
                        val res = withContext(Dispatchers.IO) {
                            saveBytesToGallery(context, bytes, "toolverse_qr_${System.currentTimeMillis()}.png", "image/png")
                        }
                        onShowMessage(if (res.isSuccess) savedMsg else errMsg)
                    }
                },
                enabled = qrBitmap != null,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Save PNG", "Guardar PNG"))
            }
            OutlinedButton(
                onClick = {
                    val bmp = qrBitmap ?: return@OutlinedButton
                    scope.launch {
                        val bytes = withContext(Dispatchers.Default) {
                            ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
                        }
                        shareImageBytes(context, bytes, "toolverse_qr.png", "image/png")
                    }
                },
                enabled = qrBitmap != null,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Share", "Compartir"))
            }
        }
    }
}

// ─── 2. WORD COUNTER ───
@Composable
fun WordCounterTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }

    val words = remember(text) {
        if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }
    val chars = text.length
    val charsNoSpaces = remember(text) { text.count { !it.isWhitespace() } }
    val sentences = remember(text) {
        if (text.isBlank()) 0 else text.split(Regex("[.!?]+")).count { it.trim().isNotEmpty() }
    }
    val paragraphs = remember(text) {
        if (text.isBlank()) 0 else text.split(Regex("\\n+")).count { it.trim().isNotEmpty() }
    }
    val readMinutes = remember(words) {
        if (words == 0) 0 else ceil(words / 200.0).toInt()
    }
    val copiedMsg = tr("Stats copied", "Estadísticas copiadas")

    ToolSectionCard {
        Text(tr("Paste or write text", "Pega o escribe tu texto"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 5,
            maxLines = 10,
            placeholder = { Text(tr("Start typing to count live…", "Empieza a escribir para contar en vivo…")) },
            shape = RoundedCornerShape(12.dp),
        )
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile(tr("Words", "Palabras"), "$words", modifier = Modifier.weight(1f))
            MetricTile(tr("Characters", "Caracteres"), "$chars", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile(tr("No Spaces", "Sin espacios"), "$charsNoSpaces", modifier = Modifier.weight(1f))
            MetricTile(tr("Sentences", "Frases"), "$sentences", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile(tr("Paragraphs", "Párrafos"), "$paragraphs", modifier = Modifier.weight(1f))
            MetricTile(tr("Read Time", "Lectura"), "~$readMinutes min", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    val summary = "Words: $words | Chars: $chars | No spaces: $charsNoSpaces | Sentences: $sentences | Paragraphs: $paragraphs"
                    copyToClipboard(context, "Word Stats", summary)
                    onShowMessage(copiedMsg)
                },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Copy Stats", "Copiar"))
            }
            OutlinedButton(onClick = { text = "" }, enabled = text.isNotEmpty()) {
                Text(tr("Clear", "Limpiar"))
            }
        }
    }
}

// ─── 3. IMAGE COMPRESSOR ───
@Composable
fun ImageCompressorTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extras = ToolverseThemeExtras.colors
    var info by remember { mutableStateOf<LocalImageInfo?>(null) }
    var quality by remember { mutableFloatStateOf(70f) }
    var compressedBytes by remember { mutableStateOf<ByteArray?>(null) }
    var compressedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isWorking by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                isWorking = true
                info = withContext(Dispatchers.IO) { loadLocalImageInfo(context, uri) }
                isWorking = false
            }
        }
    }

    LaunchedEffect(info, quality) {
        val current = info ?: return@LaunchedEffect
        isWorking = true
        val (bytes, decoded) = withContext(Dispatchers.Default) {
            val out = compressBitmapBytes(current.bitmap, Bitmap.CompressFormat.JPEG, quality.roundToInt())
            val bmp = android.graphics.BitmapFactory.decodeByteArray(out, 0, out.size)
            out to bmp
        }
        compressedBytes = bytes
        compressedBitmap = decoded
        isWorking = false
    }

    val savedMsg = tr("Compressed image saved to Pictures/TOOLVERSE", "Imagen comprimida guardada en Pictures/TOOLVERSE")

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.LIVE,
            title = tr("100% On-Device & Private", "100% local y privado"),
            body = tr(
                "Uses the zero-permission Android Photo Picker. Images never leave your device.",
                "Usa el selector nativo de fotos sin permisos amplios. Tus imágenes no salen del dispositivo.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.PhotoLibrary, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (info == null) tr("Pick Image", "Seleccionar imagen") else tr("Change Image", "Cambiar imagen"))
        }

        val loaded = info
        if (loaded != null) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = "${tr("JPEG Quality", "Calidad JPEG")}: ${quality.roundToInt()}%",
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(value = quality, onValueChange = { quality = it }, valueRange = 10f..95f)

            val outSize = compressedBytes?.size?.toLong() ?: 0L
            val reduction = if (loaded.byteSize > 0 && outSize > 0) {
                ((loaded.byteSize - outSize) * 100.0 / loaded.byteSize)
            } else 0.0

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(tr("Original", "Original"), formatBytes(loaded.byteSize), modifier = Modifier.weight(1f))
                MetricTile(tr("Compressed", "Comprimida"), formatBytes(outSize), modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            MetricTile(
                label = tr("Size Change", "Reducción"),
                value = if (reduction >= 0) "-${formatDecimal(reduction, 1)}%" else "+${formatDecimal(-reduction, 1)}%",
                accent = if (reduction >= 0) MaterialTheme.colorScheme.primary else extras.warning,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr("Original", "Original"), style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(4.dp))
                    Image(
                        bitmap = loaded.bitmap.asImageBitmap(),
                        contentDescription = tr("Original image", "Imagen original"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tr("Compressed", "Comprimida"), style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(extras.bgSecondary),
                        contentAlignment = Alignment.Center,
                    ) {
                        val cBmp = compressedBitmap
                        if (isWorking) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        } else if (cBmp != null) {
                            Image(
                                bitmap = cBmp.asImageBitmap(),
                                contentDescription = tr("Compressed preview", "Vista comprimida"),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize(),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            val saveFailedMsg = tr("Save failed", "Error al guardar")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val bytes = compressedBytes ?: return@Button
                        scope.launch {
                            val res = withContext(Dispatchers.IO) {
                                saveBytesToGallery(context, bytes, "toolverse_compressed_${System.currentTimeMillis()}.jpg", "image/jpeg")
                            }
                            onShowMessage(if (res.isSuccess) savedMsg else saveFailedMsg)
                        }
                    },
                    enabled = compressedBytes != null,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Save", "Guardar"))
                }
                OutlinedButton(
                    onClick = {
                        val bytes = compressedBytes ?: return@OutlinedButton
                        shareImageBytes(context, bytes, "toolverse_compressed.jpg", "image/jpeg")
                    },
                    enabled = compressedBytes != null,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Share", "Compartir"))
                }
            }
        }
    }
}

// ─── 4. IMAGE CONVERTER ───
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImageConverterTool(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var info by remember { mutableStateOf<LocalImageInfo?>(null) }
    var targetFormat by remember { mutableStateOf("WEBP") }
    var convertedBytes by remember { mutableStateOf<ByteArray?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                info = withContext(Dispatchers.IO) { loadLocalImageInfo(context, uri) }
            }
        }
    }

    LaunchedEffect(info, targetFormat) {
        val current = info ?: return@LaunchedEffect
        convertedBytes = withContext(Dispatchers.Default) {
            val fmt = when (targetFormat) {
                "PNG" -> Bitmap.CompressFormat.PNG
                "JPEG" -> Bitmap.CompressFormat.JPEG
                else -> webpLossyFormat()
            }
            compressBitmapBytes(current.bitmap, fmt, if (targetFormat == "PNG") 100 else 88)
        }
    }

    val savedMsg = tr("Converted image saved", "Imagen convertida guardada")

    ToolSectionCard {
        Button(
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Rounded.PhotoLibrary, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (info == null) tr("Pick Source Image", "Elegir imagen origen") else tr("Pick Another Image", "Elegir otra imagen"))
        }
        Spacer(Modifier.height(14.dp))
        Text(tr("Target Format", "Formato de salida"), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("PNG", "JPEG", "WEBP").forEach { fmt ->
                FilterChip(
                    selected = targetFormat == fmt,
                    onClick = { targetFormat = fmt },
                    label = { Text(fmt) },
                )
            }
        }
        val loaded = info
        if (loaded != null) {
            Spacer(Modifier.height(12.dp))
            Image(
                bitmap = loaded.bitmap.asImageBitmap(),
                contentDescription = tr("Source image", "Imagen origen"),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(tr("Input", "Origen"), loaded.mimeType.substringAfter("/").uppercase(), modifier = Modifier.weight(1f), subtitle = formatBytes(loaded.byteSize))
                MetricTile(tr("Output", "Salida"), targetFormat, modifier = Modifier.weight(1f), subtitle = formatBytes(convertedBytes?.size?.toLong() ?: 0L))
            }
            Spacer(Modifier.height(14.dp))
            val mime = when (targetFormat) {
                "PNG" -> "image/png"
                "JPEG" -> "image/jpeg"
                else -> "image/webp"
            }
            val ext = targetFormat.lowercase()
            val saveFailedMsg = tr("Save failed", "Error al guardar")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val bytes = convertedBytes ?: return@Button
                        scope.launch {
                            val res = withContext(Dispatchers.IO) {
                                saveBytesToGallery(context, bytes, "toolverse_converted_${System.currentTimeMillis()}.$ext", mime)
                            }
                            onShowMessage(if (res.isSuccess) savedMsg else saveFailedMsg)
                        }
                    },
                    enabled = convertedBytes != null,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Save $targetFormat", "Guardar"))
                }
                OutlinedButton(
                    onClick = {
                        val bytes = convertedBytes ?: return@OutlinedButton
                        shareImageBytes(context, bytes, "toolverse_converted.$ext", mime)
                    },
                    enabled = convertedBytes != null,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Share", "Compartir"))
                }
            }
        }
    }
}

// ─── 5. UNIT CONVERTER ───
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterTool() {
    val families = listOf("Length", "Weight", "Temperature", "Volume")
    val familyLabels = mapOf(
        "Length" to tr("Length", "Longitud"),
        "Weight" to tr("Weight", "Peso"),
        "Temperature" to tr("Temp", "Temp."),
        "Volume" to tr("Volume", "Volumen"),
    )
    val unitMaps: Map<String, List<Pair<String, Double>>> = mapOf(
        "Length" to listOf("m" to 1.0, "km" to 1000.0, "cm" to 0.01, "mm" to 0.001, "mi" to 1609.344, "ft" to 0.3048, "in" to 0.0254),
        "Weight" to listOf("kg" to 1.0, "g" to 0.001, "lb" to 0.45359237, "oz" to 0.02834952, "ton" to 1000.0),
        "Temperature" to listOf("°C" to 1.0, "°F" to 1.0, "K" to 1.0),
        "Volume" to listOf("L" to 1.0, "mL" to 0.001, "gal (US)" to 3.78541, "cup" to 0.236588, "fl oz" to 0.0295735),
    )

    var family by remember { mutableStateOf("Length") }
    val units = unitMaps[family].orEmpty()
    var fromIdx by remember(family) { mutableIntStateOf(0) }
    var toIdx by remember(family) { mutableIntStateOf(if (units.size > 1) 1 else 0) }
    var inputStr by remember { mutableStateOf("10") }
    var fromMenu by remember { mutableStateOf(false) }
    var toMenu by remember { mutableStateOf(false) }

    val inputVal = inputStr.toDoubleOrNull()
    val result = remember(inputVal, family, fromIdx, toIdx) {
        if (inputVal == null) null
        else if (family == "Temperature") {
            val fromU = units[fromIdx].first
            val toU = units[toIdx].first
            val celsius = when (fromU) {
                "°F" -> (inputVal - 32.0) * 5.0 / 9.0
                "K" -> inputVal - 273.15
                else -> inputVal
            }
            when (toU) {
                "°F" -> celsius * 9.0 / 5.0 + 32.0
                "K" -> celsius + 273.15
                else -> celsius
            }
        } else {
            val inBase = inputVal * units[fromIdx].second
            inBase / units[toIdx].second
        }
    }

    ToolSectionCard {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            families.forEach { fam ->
                FilterChip(
                    selected = family == fam,
                    onClick = { family = fam },
                    label = { Text(familyLabels[fam] ?: fam) },
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = inputStr,
            onValueChange = { inputStr = it },
            label = { Text(tr("Value", "Valor")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExposedDropdownMenuBox(expanded = fromMenu, onExpandedChange = { fromMenu = it }, modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = units[fromIdx].first,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(tr("From", "De")) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(fromMenu) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = fromMenu, onDismissRequest = { fromMenu = false }) {
                    units.forEachIndexed { idx, (label, _) ->
                        DropdownMenuItem(text = { Text(label) }, onClick = { fromIdx = idx; fromMenu = false })
                    }
                }
            }
            IconButton(onClick = { val t = fromIdx; fromIdx = toIdx; toIdx = t }) {
                Icon(Icons.Rounded.SwapHoriz, tr("Swap units", "Intercambiar"))
            }
            ExposedDropdownMenuBox(expanded = toMenu, onExpandedChange = { toMenu = it }, modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = units[toIdx].first,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(tr("To", "A")) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(toMenu) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = toMenu, onDismissRequest = { toMenu = false }) {
                    units.forEachIndexed { idx, (label, _) ->
                        DropdownMenuItem(text = { Text(label) }, onClick = { toIdx = idx; toMenu = false })
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        MetricTile(
            label = tr("Converted Result", "Resultado"),
            value = if (result != null) "${formatDecimal(result, 4)} ${units[toIdx].first}" else "—",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ─── 6. CURRENCY CONVERTER (Live Frankfurter API) ───
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyConverterTool() {
    val scope = rememberCoroutineScope()
    val currencies = listOf("USD", "EUR", "GBP", "MXN", "JPY", "CAD", "AUD", "CHF", "BRL", "COP")
    var amountStr by remember { mutableStateOf("100") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("EUR") }
    var fromMenu by remember { mutableStateOf(false) }
    var toMenu by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var ratesResult by remember { mutableStateOf<ExchangeRatesResult?>(null) }

    fun loadRates(base: String) {
        scope.launch {
            loading = true
            errorMsg = null
            PublicDataService.fetchExchangeRates(base)
                .onSuccess { ratesResult = it }
                .onFailure { errorMsg = it.message ?: "Network error" }
            loading = false
        }
    }

    LaunchedEffect(fromCurrency) { loadRates(fromCurrency) }

    val amount = amountStr.toDoubleOrNull()
    val rate = ratesResult?.rates?.get(toCurrency)
    val converted = if (amount != null && rate != null) amount * rate else null

    ToolSectionCard {
        HonestStatusBanner(
            tone = if (ratesResult != null) NoticeTone.LIVE else NoticeTone.INFO,
            title = tr("Frankfurter Live Exchange API", "Tipos de cambio en vivo (Frankfurter API)"),
            body = if (ratesResult != null) {
                "${tr("Last official rate date:", "Fecha de actualización:")} ${ratesResult?.date}"
            } else {
                tr("Fetching live reference rates…", "Consultando tipos de cambio oficiales…")
            },
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = amountStr,
            onValueChange = { amountStr = it },
            label = { Text(tr("Amount", "Cantidad")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExposedDropdownMenuBox(expanded = fromMenu, onExpandedChange = { fromMenu = it }, modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = fromCurrency,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(tr("From", "De")) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(fromMenu) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = fromMenu, onDismissRequest = { fromMenu = false }) {
                    currencies.forEach { code ->
                        DropdownMenuItem(text = { Text(code) }, onClick = { fromCurrency = code; fromMenu = false })
                    }
                }
            }
            IconButton(onClick = { val t = fromCurrency; fromCurrency = toCurrency; toCurrency = t }) {
                Icon(Icons.Rounded.SwapHoriz, tr("Swap currencies", "Intercambiar"))
            }
            ExposedDropdownMenuBox(expanded = toMenu, onExpandedChange = { toMenu = it }, modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = toCurrency,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(tr("To", "A")) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(toMenu) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = toMenu, onDismissRequest = { toMenu = false }) {
                    currencies.forEach { code ->
                        DropdownMenuItem(text = { Text(code) }, onClick = { toCurrency = code; toMenu = false })
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (loading) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(tr("Updating live rates…", "Actualizando tipos…"))
            }
        } else if (errorMsg != null) {
            HonestStatusBanner(
                tone = NoticeTone.SETUP,
                title = tr("Connection unavailable", "Conexión no disponible"),
                body = "${tr("Could not fetch live rates:", "No se pudieron obtener los tipos:")} $errorMsg",
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = { loadRates(fromCurrency) }) {
                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Retry", "Reintentar"))
            }
        } else {
            MetricTile(
                label = tr("Converted Total", "Total convertido"),
                value = if (converted != null) "${formatDecimal(converted, 2)} $toCurrency" else "—",
                subtitle = if (rate != null) "1 $fromCurrency = ${formatDecimal(rate, 4)} $toCurrency" else null,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
