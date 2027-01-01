package com.example.ui.screens.tools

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.tr
import com.example.data.network.DnsLookupResult
import com.example.data.network.PublicDataService
import com.example.ui.components.HonestStatusBanner
import com.example.ui.components.MetricTile
import com.example.ui.components.NoticeTone
import com.example.ui.components.ToolSectionCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ToolverseThemeExtras
import kotlinx.coroutines.launch

private val DOMAIN_REGEX = Regex("^(?!-)[A-Za-z0-9-]{1,63}(?<!-)(\\.[A-Za-z0-9-]{1,63})*\\.[A-Za-z]{2,24}$")

// ─── 1. TREND EXPLORER (Unconfigured External Source) ───
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrendExplorerTool() {
    var category by remember { mutableStateOf("Tech") }
    val cats = listOf("Tech", "Creator Economy", "Design", "Science", "Business")
    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.SETUP,
            title = tr("External Trend Source Required", "Fuente externa de tendencias requerida"),
            body = tr(
                "To avoid inventing fake trends, live topic curves appear here only after connecting an authorized trends provider.",
                "Para no inventar tendencias falsas, los datos reales aparecerán al conectar un proveedor autorizado.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        Text(tr("Preview category slot", "Categoría de consulta"), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            cats.forEach { c ->
                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
            }
        }
        Spacer(Modifier.height(12.dp))
        MetricTile(
            label = category,
            value = tr("Awaiting API Feed", "Esperando API"),
            subtitle = tr("No synthetic data displayed", "Sin datos inventados"),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ─── 2. WEBSITE INFORMATION (Real DNS-over-HTTPS Lookup) ───
@Composable
fun WebsiteInfoTool() {
    val scope = rememberCoroutineScope()
    val extras = ToolverseThemeExtras.colors
    var input by remember { mutableStateOf("google.com") }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var dnsResult by remember { mutableStateOf<DnsLookupResult?>(null) }

    fun normalizeDomain(raw: String): String =
        raw.trim().lowercase()
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
            .substringBefore("?")
            .substringBefore(":")

    fun inspect() {
        val domain = normalizeDomain(input)
        if (!DOMAIN_REGEX.matches(domain)) {
            errorMsg = "Enter a valid domain like example.com"
            return
        }
        scope.launch {
            loading = true
            errorMsg = null
            PublicDataService.lookupDnsRecords(domain)
                .onSuccess { dnsResult = it }
                .onFailure { errorMsg = it.message ?: "Lookup failed" }
            loading = false
        }
    }

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.LIVE,
            title = tr("Live Public DNS Lookup", "Consulta DNS pública en vivo"),
            body = tr(
                "Uses Google DNS-over-HTTPS for real A, AAAA, MX, NS, and TXT records. Private traffic/visit stats are not fabricated.",
                "Usa Google DNS-over-HTTPS para registros A, AAAA, MX, NS y TXT reales. No se inventan visitas privadas.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text(tr("Domain or URL", "Dominio o URL")) },
            placeholder = { Text("example.com") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Button(onClick = { inspect() }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary)
            } else {
                Icon(Icons.Rounded.Search, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Inspect DNS Records", "Consultar registros DNS"))
            }
        }
        if (errorMsg != null) {
            Spacer(Modifier.height(12.dp))
            HonestStatusBanner(NoticeTone.SETUP, tr("Lookup error", "Error de consulta"), errorMsg!!)
        }
        dnsResult?.let { result ->
            Spacer(Modifier.height(14.dp))
            MetricTile(
                label = result.domain,
                value = "${result.records.size} ${tr("records found", "registros encontrados")}",
                subtitle = "DNS Status: ${if (result.status == 0) "NOERROR" else "CODE ${result.status}"}",
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                result.records.take(18).forEach { rec ->
                    Surface(
                        color = extras.cardElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, extras.border),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(rec.type, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text("TTL ${rec.ttl}s", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(rec.data, fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

// ─── 3. DOMAIN CHECKER (Real RFC Syntax + DNS Signal) ───
@Composable
fun DomainCheckerTool() {
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("toolverse.app") }
    var loading by remember { mutableStateOf(false) }
    var dnsStatus by remember { mutableStateOf<String?>(null) }

    val cleanDomain = input.trim().lowercase().removePrefix("https://").removePrefix("http://").substringBefore("/")
    val syntaxValid = DOMAIN_REGEX.matches(cleanDomain)
    val tld = if (syntaxValid) cleanDomain.substringAfterLast(".") else "—"

    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.INFO,
            title = tr("Syntax Validator + DNS Signal", "Validador de sintaxis + señal DNS"),
            body = tr(
                "Checks RFC domain format and live DNS records. Registrar purchase availability requires an external WHOIS/RDAP provider.",
                "Comprueba formato RFC y registros DNS. La disponibilidad real de compra requiere un proveedor WHOIS/RDAP.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it; dnsStatus = null },
            label = { Text(tr("Domain name", "Nombre de dominio")) },
            singleLine = true,
            isError = input.isNotBlank() && !syntaxValid,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile(
                tr("Format", "Formato"),
                if (syntaxValid) tr("Valid", "Válido") else tr("Invalid", "Inválido"),
                modifier = Modifier.weight(1f),
            )
            MetricTile("TLD", ".$tld", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                scope.launch {
                    loading = true
                    PublicDataService.lookupDnsRecords(cleanDomain, listOf("NS", "A"))
                        .onSuccess { res ->
                            dnsStatus = when {
                                res.records.isNotEmpty() -> "ACTIVE_DNS"
                                res.status == 3 -> "NXDOMAIN"
                                else -> "NO_RECORDS"
                            }
                        }
                        .onFailure { dnsStatus = "ERROR:${it.message}" }
                    loading = false
                }
            },
            enabled = syntaxValid && !loading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (loading) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary)
            else Text(tr("Check Live DNS Presence", "Comprobar presencia DNS"))
        }
        dnsStatus?.let { st ->
            Spacer(Modifier.height(12.dp))
            val (tone, title, body) = when {
                st == "ACTIVE_DNS" -> Triple(
                    NoticeTone.INFO,
                    tr("DNS Records Detected", "Registros DNS detectados"),
                    tr("Domain actively resolves on the internet (likely registered).", "El dominio resuelve en Internet (probablemente registrado)."),
                )
                st == "NXDOMAIN" -> Triple(
                    NoticeTone.LIVE,
                    tr("No DNS Entry (NXDOMAIN)", "Sin registro DNS (NXDOMAIN)"),
                    tr("No active DNS found. Verify with a registrar/WHOIS before assuming availability.", "No se encontró DNS activo. Confirma en un registrador WHOIS."),
                )
                st.startsWith("ERROR:") -> Triple(
                    NoticeTone.SETUP,
                    tr("Network error", "Error de red"),
                    st.removePrefix("ERROR:"),
                )
                else -> Triple(
                    NoticeTone.INFO,
                    tr("No A/NS Records Returned", "Sin registros A/NS"),
                    tr("Domain may be parked or unconfigured. WHOIS check recommended.", "Puede estar aparcado o sin configurar. Revisa en WHOIS."),
                )
            }
            HonestStatusBanner(tone, title, body)
        }
    }
}

// ─── 4. INTERNET STATISTICS (Honest Integration Architecture) ───
@Composable
fun InternetStatisticsTool() {
    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.SETUP,
            title = tr("Verified Public Dataset Required", "Fuente pública verificada requerida"),
            body = tr(
                "This dashboard reserves slots for verified public datasets (e.g., ITU, Cloudflare Radar, or Open Data APIs). No fabricated global counts are shown.",
                "Este panel reserva espacio para datos públicos verificados (ej. ITU o Cloudflare Radar). No muestra cifras inventadas.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile(tr("Global Users", "Usuarios globales"), "—", subtitle = tr("Source pending", "Pendiente"), modifier = Modifier.weight(1f))
            MetricTile(tr("Mobile Share", "Cuota móvil"), "—", subtitle = tr("Source pending", "Pendiente"), modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricTile(tr("HTTPS Adoption", "Adopción HTTPS"), "—", subtitle = tr("Source pending", "Pendiente"), modifier = Modifier.weight(1f))
            MetricTile(tr("IPv6 Traffic", "Tráfico IPv6"), "—", subtitle = tr("Source pending", "Pendiente"), modifier = Modifier.weight(1f))
        }
    }
}

// ─── 5. TRENDING SEARCHES (External Feed Setup) ───
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrendingSearchesTool() {
    var region by remember { mutableStateOf("Global") }
    val regions = listOf("Global", "US", "ES", "MX", "AR", "CO", "UK")
    ToolSectionCard {
        HonestStatusBanner(
            tone = NoticeTone.SETUP,
            title = tr("External Search Feed Required", "Fuente externa de búsquedas requerida"),
            body = tr(
                "Connect an authorized search trends API to display live regional rankings. No simulated rankings are generated.",
                "Conecta una API autorizada de tendencias de búsqueda para ver rankings reales por región.",
            ),
        )
        Spacer(Modifier.height(14.dp))
        Text(tr("Region filter", "Filtro de región"), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            regions.forEach { r ->
                FilterChip(selected = region == r, onClick = { region = r }, label = { Text(r) })
            }
        }
        Spacer(Modifier.height(12.dp))
        MetricTile(
            label = "${tr("Region", "Región")}: $region",
            value = tr("No Feed Connected", "Sin fuente conectada"),
            subtitle = tr("Ready for external provider", "Listo para proveedor externo"),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
