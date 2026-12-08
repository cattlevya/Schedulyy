package com.pemmob.schedulyy.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import java.util.Locale

@Composable
fun getPastelColor(key: String): Color {
    val ext = SchedulyyTheme.extendedColors
    return when (key.lowercase(Locale.ROOT)) {
        "bubblegum", "pink", "pastelpink" -> ext.pastelPink
        "butter", "yellow", "pastelbutter" -> ext.pastelButter
        "mint", "green", "pastelmint" -> ext.pastelMint
        "sky", "blue", "pastelsky" -> ext.pastelSky
        "lilac", "purple", "pastellilac" -> ext.pastelLilac
        "lime", "pastellime" -> ext.pastelLime
        else -> ext.pastelSky
    }
}
