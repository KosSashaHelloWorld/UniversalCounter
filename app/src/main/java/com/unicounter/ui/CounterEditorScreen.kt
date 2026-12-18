package com.unicounter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.unicounter.AppViewModel
import com.unicounter.data.Comparison
import com.unicounter.data.Counter
import com.unicounter.data.CounterFont
import com.unicounter.data.CounterIcon
import com.unicounter.data.CounterLogic
import com.unicounter.data.CounterLogic.enumValueOr
import com.unicounter.data.FormatCondition
import com.unicounter.data.ResetTarget
import com.unicounter.data.SoundEffect
import com.unicounter.data.StepButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CounterEditorScreen(
    projectId: Long,
    counterId: Long,
    viewModel: AppViewModel,
    onBack: () -> Unit,
) {
    val storedCounter by remember(viewModel, counterId) { viewModel.counter(counterId) }
        .collectAsState(initial = null)
    var draft by remember { mutableStateOf<Counter?>(null) }
    var minimumText by remember { mutableStateOf("0") }
    var maximumText by remember { mutableStateOf("") }
    var initialText by remember { mutableStateOf("0") }
    var customResetText by remember { mutableStateOf("0") }
    var editedStep by remember { mutableStateOf<StepButton?>(null) }
    var showStepEditor by remember { mutableStateOf(false) }
    var editedCondition by remember { mutableStateOf<FormatCondition?>(null) }
    var showConditionEditor by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(storedCounter, counterId) {
        if (draft != null) return@LaunchedEffect
        val initial = if (counterId == -1L) {
            Counter(projectId = projectId, name = "")
        } else {
            storedCounter
        }
        initial?.let {
            draft = it
            minimumText = it.minimum.display()
            maximumText = it.maximum?.display().orEmpty()
            initialText = it.initialValue.display()
            customResetText = it.customResetValue.display()
        }
    }

    val current = draft
    val minimum = minimumText.parseNumber()
    val maximum = if (maximumText.isBlank()) null else maximumText.parseNumber()
    val initialValue = initialText.parseNumber()
    val customReset = customResetText.parseNumber()
    val boundsValid = minimum != null &&
        (maximumText.isBlank() || (maximum != null && maximum >= minimum)) &&
        initialValue != null && initialValue >= minimum && (maximum == null || initialValue <= maximum)
    val resetValid = current?.resetTarget != ResetTarget.CUSTOM.name ||
        (customReset != null && minimum != null && customReset >= minimum &&
            (maximum == null || customReset <= maximum))
    val canSave = current != null && current.name.isNotBlank() && boundsValid && resetValid

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (counterId == -1L) "Новый счётчик" else "Настройки счётчика") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (counterId != -1L) {
                        IconButton(onClick = { confirmDelete = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Удалить счётчик")
                        }
                    }
                    TextButton(
                        enabled = canSave,
                        onClick = {
                            current ?: return@TextButton
                            val safeMinimum = minimum ?: return@TextButton
                            val safeInitial = initialValue ?: return@TextButton
                            val resetTarget = if (maximum == null && current.resetTarget == ResetTarget.MAXIMUM.name) {
                                ResetTarget.INITIAL.name
                            } else {
                                current.resetTarget
                            }
                            val updated = current.copy(
                                name = current.name.trim(),
                                minimum = safeMinimum,
                                maximum = maximum,
                                initialValue = safeInitial,
                                customResetValue = customReset ?: current.customResetValue,
                                resetTarget = resetTarget,
                            )
                            viewModel.saveCounter(
                                updated.copy(value = CounterLogic.boundedValue(updated, updated.value)),
                                onSaved = onBack,
                            )
                        },
                    ) { Text("Готово", fontWeight = FontWeight.Bold) }
                },
            )
        },
    ) { padding ->
        if (current == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 48.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        SectionTitle("Основное")
                        OutlinedTextField(
                            value = current.name,
                            onValueChange = { draft = current.copy(name = it) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Название счётчика") },
                            singleLine = true,
                        )
                        Text("Картинка", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                FilterChip(
                                    selected = current.icon == null,
                                    onClick = { draft = current.copy(icon = null) },
                                    label = { Text("Из проекта") },
                                )
                            }
                            items(CounterIcon.entries) { icon ->
                                Surface(
                                    onClick = { draft = current.copy(icon = icon.name) },
                                    modifier = Modifier.size(48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (current.icon == icon.name) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    border = if (current.icon == icon.name) {
                                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                    } else {
                                        null
                                    },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(iconFor(icon.name), icon.name)
                                    }
                                }
                            }
                        }
                        Text("Шрифт числа", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CounterFont.entries) { font ->
                                FilterChip(
                                    selected = current.font == font.name,
                                    onClick = { draft = current.copy(font = font.name) },
                                    label = {
                                        Text(font.label(), fontFamily = fontFor(font.name))
                                    },
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionTitle("Значения и ограничения")
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NumberField(
                                value = minimumText,
                                onValueChange = { minimumText = it },
                                label = "Минимум",
                                isError = minimum == null,
                                modifier = Modifier.weight(1f),
                            )
                            NumberField(
                                value = maximumText,
                                onValueChange = { maximumText = it },
                                label = "Максимум (∞)",
                                isError = maximumText.isNotBlank() && maximum == null,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        NumberField(
                            value = initialText,
                            onValueChange = { initialText = it },
                            label = "Стандартное значение",
                            isError = initialValue == null,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (!boundsValid) {
                            Text(
                                "Максимум должен быть не меньше минимума. Стандартное значение должно находиться в этих пределах.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                SectionTitle("Кнопка сброса")
                                Text(
                                    "Возвращает выбранное значение",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = current.resetEnabled,
                                onCheckedChange = { draft = current.copy(resetEnabled = it) },
                            )
                        }
                        if (current.resetEnabled) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ResetTarget.entries) { target ->
                                    FilterChip(
                                        selected = current.resetTarget == target.name,
                                        onClick = { draft = current.copy(resetTarget = target.name) },
                                        label = { Text(target.label()) },
                                        enabled = target != ResetTarget.MAXIMUM || maximum != null,
                                    )
                                }
                            }
                            if (current.resetTarget == ResetTarget.CUSTOM.name) {
                                NumberField(
                                    value = customResetText,
                                    onValueChange = { customResetText = it },
                                    label = "Значение после сброса",
                                    isError = !resetValid,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }

                item {
                    SectionTitle("Кнопки шага · ${current.steps.size}")
                    Text(
                        "Дополнительные кнопки с любым положительным или отрицательным шагом",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(current.steps, key = { it.id }) { step ->
                    StepSettingsItem(
                        step = step,
                        onEdit = {
                            editedStep = step
                            showStepEditor = true
                        },
                        onDelete = {
                            draft = current.copy(steps = current.steps.filterNot { it.id == step.id })
                        },
                    )
                }
                item {
                    OutlinedButton(
                        onClick = {
                            editedStep = null
                            showStepEditor = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Добавить кнопку шага")
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    SectionTitle("Условия формата · ${current.conditions.size}")
                    Text(
                        "Меняйте цвет или проигрывайте звук при достижении значений",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(current.conditions, key = { it.id }) { condition ->
                    ConditionSettingsItem(
                        condition = condition,
                        onEdit = {
                            editedCondition = condition
                            showConditionEditor = true
                        },
                        onDelete = {
                            draft = current.copy(
                                conditions = current.conditions.filterNot { it.id == condition.id },
                            )
                        },
                    )
                }
                item {
                    OutlinedButton(
                        onClick = {
                            editedCondition = null
                            showConditionEditor = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Добавить условие")
                    }
                }
            }
        }
    }

    if (showStepEditor) {
        StepEditorDialog(
            step = editedStep,
            onDismiss = { showStepEditor = false },
            onSave = { step ->
                current?.let { counter ->
                    val exists = counter.steps.any { it.id == step.id }
                    draft = counter.copy(
                        steps = if (exists) {
                            counter.steps.map { if (it.id == step.id) step else it }
                        } else {
                            counter.steps + step
                        },
                    )
                }
                showStepEditor = false
            },
        )
    }

    if (showConditionEditor) {
        ConditionEditorDialog(
            condition = editedCondition,
            onDismiss = { showConditionEditor = false },
            onSave = { condition ->
                current?.let { counter ->
                    val exists = counter.conditions.any { it.id == condition.id }
                    draft = counter.copy(
                        conditions = if (exists) {
                            counter.conditions.map { if (it.id == condition.id) condition else it }
                        } else {
                            counter.conditions + condition
                        },
                    )
                }
                showConditionEditor = false
            },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Удалить счётчик?") },
            text = { Text("Настройки и текущее значение будут удалены.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    current?.let { viewModel.deleteCounter(it, onDeleted = onBack) }
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Отмена") }
            },
        )
    }
}

@Composable
fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
}

@Composable
private fun StepSettingsItem(step: StepButton, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        onClick = onEdit,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(iconFor(step.icon), null, tint = Color.White)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    step.label.ifBlank { "Кнопка шага" },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    step.amount.signedDisplay(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Icon(Icons.Filled.Edit, contentDescription = "Изменить кнопку")
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Удалить кнопку")
            }
        }
    }
}

@Composable
private fun ConditionSettingsItem(
    condition: FormatCondition,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        onClick = onEdit,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            condition.color?.let {
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = CircleShape,
                    color = it.asColor(),
                ) {}
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${enumValueOr(condition.comparison, Comparison.EQUAL).symbol()} ${condition.threshold.display()}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    enumValueOr(condition.sound, SoundEffect.NONE).label(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Удалить условие")
            }
        }
    }
}

fun String.parseNumber(): Double? = replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
