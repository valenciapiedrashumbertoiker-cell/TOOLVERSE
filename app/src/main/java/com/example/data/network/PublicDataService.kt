package com.example.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class ExchangeRatesResult(
    val base: String,
    val date: String,
    val rates: Map<String, Double>,
)

data class DnsRecord(
    val type: String,
    val name: String,
    val ttl: Int,
    val data: String,
)

data class DnsLookupResult(
    val domain: String,
    val status: Int,
    val records: List<DnsRecord>,
)

object PublicDataService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    /**
     * Fetches live public exchange rates from Frankfurter API (no API key required).
     */
    suspend fun fetchExchangeRates(base: String = "USD"): Result<ExchangeRatesResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeBase = URLEncoder.encode(base.uppercase(), "UTF-8")
                val request = Request.Builder()
                    .url("https://api.frankfurter.app/latest?from=$safeBase")
                    .header("Accept", "application/json")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("HTTP ${response.code}")
                    }
                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val date = json.optString("date", "")
                    val ratesObj = json.getJSONObject("rates")
                    val rates = linkedMapOf<String, Double>()
                    rates[base.uppercase()] = 1.0
                    val keys = ratesObj.keys()
                    val sortedKeys = mutableListOf<String>()
                    while (keys.hasNext()) sortedKeys.add(keys.next())
                    sortedKeys.sort()
                    for (k in sortedKeys) {
                        rates[k] = ratesObj.getDouble(k)
                    }
                    ExchangeRatesResult(base = base.uppercase(), date = date, rates = rates)
                }
            }
        }

    /**
     * Queries public DNS records via Google DNS-over-HTTPS (no API key required).
     */
    suspend fun lookupDnsRecords(
        domain: String,
        types: List<String> = listOf("A", "AAAA", "MX", "NS", "TXT"),
    ): Result<DnsLookupResult> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = domain.trim().lowercase()
            val encodedDomain = URLEncoder.encode(clean, "UTF-8")
            val allRecords = mutableListOf<DnsRecord>()
            var lastStatus = 0

            for (type in types) {
                val request = Request.Builder()
                    .url("https://dns.google/resolve?name=$encodedDomain&type=$type")
                    .header("Accept", "application/dns-json")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("DNS HTTP ${response.code}")
                    }
                    val body = response.body?.string().orEmpty()
                    val json = JSONObject(body)
                    lastStatus = json.optInt("Status", -1)
                    val answers = json.optJSONArray("Answer")
                    if (answers != null) {
                        for (i in 0 until answers.length()) {
                            val item = answers.getJSONObject(i)
                            val recType = dnsTypeName(item.optInt("type", 0))
                            allRecords.add(
                                DnsRecord(
                                    type = recType,
                                    name = item.optString("name", clean).trimEnd('.'),
                                    ttl = item.optInt("TTL", 0),
                                    data = item.optString("data", "").trimEnd('.'),
                                )
                            )
                        }
                    }
                }
            }
            DnsLookupResult(domain = clean, status = lastStatus, records = allRecords)
        }
    }

    private fun dnsTypeName(code: Int): String = when (code) {
        1 -> "A"
        2 -> "NS"
        5 -> "CNAME"
        6 -> "SOA"
        15 -> "MX"
        16 -> "TXT"
        28 -> "AAAA"
        else -> "TYPE$code"
    }
}
