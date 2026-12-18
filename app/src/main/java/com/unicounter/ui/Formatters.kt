package com.unicounter.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import com.unicounter.data.Comparison
import com.unicounter.data.CounterFont
import com.unicounter.data.CounterIcon
import com.unicounter.data.CounterLogic.enumValueOr
import com.unicounter.data.ResetTarget
import com.unicounter.data.SoundEffect
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

val ProjectPalette = listOf(
    0xFF8B80F9,
    0xFF58C9B9,
    0xFFFF8A70,
    0xFFE9B949,
    0xFF5EA9F7,
    0xFFE778B5,
    0xFF92C353,
    0xFFB8B4C4,
)

fun Long.asColor(): Color = Color(this)
fun Double.display(): String = DecimalFormat(
    "0.##########",
    DecimalFormatSymbols.getInstance(Locale.getDefault()),
).format(this)

fun Double.signedDisplay(): String = if (this > 0) "+${display()}" else display()

fun iconFor(name: String?): ImageVector = when (enumValueOr(name ?: "", CounterIcon.SPARK)) {
    CounterIcon.SPARK -> Icons.Filled.AutoAwesome
    CounterIcon.STAR -> Icons.Filled.Star
    CounterIcon.HEART -> Icons.Filled.Favorite
    CounterIcon.BOLT -> Icons.Filled.Bolt
    CounterIcon.LEAF -> Icons.Filled.Spa
    CounterIcon.DROP -> Icons.Filled.WaterDrop
    CounterIcon.TROPHY -> Icons.Filled.EmojiEvents
    CounterIcon.MOON -> Icons.Filled.Bedtime
    CounterIcon.PLUS -> Icons.Filled.Add
    CounterIcon.MINUS -> Icons.Filled.Remove
    CounterIcon.RESET -> Icons.Filled.Refresh
    CounterIcon.ROCKET -> Icons.Filled.RocketLaunch
    CounterIcon.FITNESS -> Icons.Filled.FitnessCenter
    CounterIcon.COFFEE -> Icons.Filled.Coffee
    CounterIcon.PAW -> Icons.Filled.Pets
    CounterIcon.CHECK -> Icons.Filled.Check
}

fun fontFor(name: String): FontFamily = when (enumValueOr(name, CounterFont.SANS)) {
    CounterFont.SANS -> FontFamily.SansSerif
    CounterFont.SERIF -> FontFamily.Serif
    CounterFont.MONO -> FontFamily.Monospace
    CounterFont.CURSIVE -> FontFamily.Cursive
}

fun CounterFont.label(): String = when (this) {
    CounterFont.SANS -> "Sans"
    CounterFont.SERIF -> "Serif"
    CounterFont.MONO -> "Mono"
    CounterFont.CURSIVE -> "Script"
}

fun ResetTarget.label(): String = when (this) {
    ResetTarget.INITIAL -> "Стандартное"
    ResetTarget.MINIMUM -> "Минимум"
    ResetTarget.MAXIMUM -> "Максимум"
    ResetTarget.CUSTOM -> "Своё значение"
}

fun Comparison.symbol(): String = when (this) {
    Comparison.GREATER -> ">"
    Comparison.GREATER_OR_EQUAL -> "≥"
    Comparison.LESS -> "<"
    Comparison.LESS_OR_EQUAL -> "≤"
    Comparison.EQUAL -> "="
}

fun SoundEffect.label(): String = when (this) {
    SoundEffect.NONE -> "Без звука"
    SoundEffect.CHIME -> "Сигнал"
    SoundEffect.POP -> "Щелчок"
    SoundEffect.SUCCESS -> "Успех"
}
