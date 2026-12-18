package com.unicounter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.unicounter.data.Comparison
import com.unicounter.data.CounterIcon
import com.unicounter.data.FormatCondition
import com.unicounter.data.SoundEffect
import com.unicounter.data.StepButton

@Composable
fun StepEditorDialog(
    step: StepButton?,
    onDismiss: () -> Unit,
    onSave: (StepButton) -> Unit,
) {
    var label by remember(step) { mutableStateOf(step?.label.orEmpty()) }
    var amountText by remember(step) { mutableStateOf(step?.amount?.display() ?: "1") }
    var icon by remember(step) { mutableStateOf(step?.icon ?: CounterIcon.PLUS.name) }
    val amount = amountText.parseNumber()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (step == null) "Новая кнопка шага" else "Кнопка шага") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Подпись (необязательно)") },
                    singleLine = true,
                )
                NumberField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = "Значение шага",
                    isError = amount == null || amount == 0.0,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Белый значок", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CounterIcon.entries) { counterIcon ->
                        Surface(
                            onClick = { icon = counterIcon.name },
                            modifier = Modifier.size(46.dp),
                            shape = RoundedCornerShape(13.dp),
                            color = if (icon == counterIcon.name) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (icon == counterIcon.name) {
                                BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface)
                            } else {
                                null
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    iconFor(counterIcon.name),
                                    counterIcon.name,
                                    tint = if (icon == counterIcon.name) Color.White else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = amount != null && amount != 0.0,
                onClick = {
                    onSave(
                        StepButton(
                            id = step?.id ?: java.util.UUID.randomUUID().toString(),
                            label = label.trim(),
                            amount = amount ?: return@TextButton,
                            icon = icon,
                        ),
                    )
                },
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

@Composable
fun ConditionEditorDialog(
    condition: FormatCondition?,
    onDismiss: () -> Unit,
    onSave: (FormatCondition) -> Unit,
) {
    var comparison by remember(condition) {
        mutableStateOf(condition?.comparison ?: Comparison.EQUAL.name)
    }
    var thresholdText by remember(condition) {
        mutableStateOf(condition?.threshold?.display() ?: "10")
    }
    var color by remember(condition) { mutableStateOf(condition?.color) }
    var sound by remember(condition) { mutableStateOf(condition?.sound ?: SoundEffect.NONE.name) }
    val threshold = thresholdText.parseNumber()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (condition == null) "Новое условие" else "Условие формата") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Срабатывает, когда значение", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(Comparison.entries) { item ->
                        FilterChip(
                            selected = comparison == item.name,
                            onClick = { comparison = item.name },
                            label = { Text(item.symbol()) },
                        )
                    }
                }
                NumberField(
                    value = thresholdText,
                    onValueChange = { thresholdText = it },
                    label = "Пороговое значение",
                    isError = threshold == null,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Цвет счётчика", style = MaterialTheme.typography.labelLarge)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item {
                        FilterChip(
                            selected = color == null,
                            onClick = { color = null },
                            label = { Text("Без цвета") },
                        )
                    }
                    items(ProjectPalette) { paletteColor ->
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(paletteColor.asColor(), CircleShape)
                                .clickable { color = paletteColor },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (color == paletteColor) {
                                Surface(
                                    modifier = Modifier.size(14.dp),
                                    shape = CircleShape,
                                    color = Color.White,
                                ) {}
                            }
                        }
                    }
                }
                Text("Звук при срабатывании", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(SoundEffect.entries) { effect ->
                        FilterChip(
                            selected = sound == effect.name,
                            onClick = { sound = effect.name },
                            label = { Text(effect.label()) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = threshold != null,
                onClick = {
                    onSave(
                        FormatCondition(
                            id = condition?.id ?: java.util.UUID.randomUUID().toString(),
                            comparison = comparison,
                            threshold = threshold ?: return@TextButton,
                            color = color,
                            sound = sound,
                        ),
                    )
                },
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
