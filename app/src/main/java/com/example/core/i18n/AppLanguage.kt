package com.example.core.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(val code: String, val label: String) {
    EN("en", "EN"),
    ES("es", "ES");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

@Composable
fun tr(en: String, es: String): String {
    return if (LocalAppLanguage.current == AppLanguage.ES) es else en
}

fun trStatic(language: AppLanguage, en: String, es: String): String {
    return if (language == AppLanguage.ES) es else en
}
