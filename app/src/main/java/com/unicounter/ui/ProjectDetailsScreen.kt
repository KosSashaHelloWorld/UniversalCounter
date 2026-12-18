package com.unicounter.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unicounter.AppViewModel
import com.unicounter.data.Counter
import com.unicounter.data.CounterLogic
import com.unicounter.data.Project

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailsScreen(
    projectId: Long,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onAddCounter: () -> Unit,
    onEditCounter: (Long) -> Unit,
) {
    val project by remember(viewModel, projectId) { viewModel.project(projectId) }
        .collectAsState(initial = null)
    val counters by remember(viewModel, projectId) { viewModel.counters(projectId) }
        .collectAsState(initial = emptyList())
    var projectEditorOpen by remember { mutableStateOf(false) }

    project?.let { currentProject ->
        val primary = currentProject.color.asColor()
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme.copy(
                primary = primary,
                onPrimary = Color.White,
                primaryContainer = primary.copy(alpha = 0.2f),
                onPrimaryContainer = Color.White,
            ),
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(currentProject.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                            }
                        },
                        actions = {
                            IconButton(onClick = { projectEditorOpen = true }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Настроить проект")
                            }
                        },
                    )
                },
                floatingActionButton = {
                    FloatingActionButton(onClick = onAddCounter) {
                        Icon(Icons.Filled.Add, contentDescription = "Добавить счётчик")
                    }
                },
            ) { padding ->
                if (counters.isEmpty()) {
                    EmptyState(
                        title = "Счётчиков пока нет",
                        message = "Добавьте первый счётчик и настройте его шаги, пределы и оформление.",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(32.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 104.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(counters, key = { it.id }) { counter ->
                            CounterListItem(
                                counter = counter,
                                project = currentProject,
                                onChange = { viewModel.adjustCounter(counter.id, it) },
                                onReset = { viewModel.resetCounter(counter.id) },
                                onSettings = { onEditCounter(counter.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (projectEditorOpen) {
        project?.let {
            ProjectEditorDialog(
                project = it,
                onDismiss = { projectEditorOpen = false },
                onSave = { project ->
                    viewModel.saveProject(project)
                    projectEditorOpen = false
                },
            )
        }
    }
}

@Composable
private fun CounterListItem(
    counter: Counter,
    project: Project,
    onChange: (Double) -> Unit,
    onReset: () -> Unit,
    onSettings: () -> Unit,
) {
    val primary = project.color.asColor()
    val activeColor = CounterLogic.activeColor(counter)?.asColor()
    val containerColor by animateColorAsState(
        targetValue = activeColor?.copy(alpha = 0.14f) ?: MaterialTheme.colorScheme.surface,
        label = "condition background",
    )
    val valueColor by animateColorAsState(
        targetValue = activeColor ?: MaterialTheme.colorScheme.onSurface,
        label = "condition value",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = activeColor?.let { BorderStroke(1.dp, it.copy(alpha = 0.5f)) },
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = iconFor(counter.icon ?: project.defaultIcon),
                    contentDescription = null,
                    tint = activeColor ?: primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        counter.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${counter.minimum.display()} — ${counter.maximum?.display() ?: "∞"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "Настроить счётчик")
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SquareCounterButton(
                    icon = Icons.Filled.Remove,
                    contentDescription = "Уменьшить на 1",
                    onClick = { onChange(-1.0) },
                    containerColor = primary,
                    enabled = counter.value > counter.minimum,
                )
                AnimatedContent(
                    targetState = counter.value,
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        val increasing = targetState > initialState
                        slideInVertically { height -> if (increasing) height else -height } + fadeIn() togetherWith
                            slideOutVertically { height -> if (increasing) -height else height } + fadeOut()
                    },
                    label = "counter value",
                ) { value ->
                    Text(
                        text = value.display(),
                        modifier = Modifier.fillMaxWidth(),
                        fontFamily = fontFor(counter.font),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 42.sp,
                        lineHeight = 48.sp,
                        maxLines = 1,
                        color = valueColor,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
                SquareCounterButton(
                    icon = Icons.Filled.Add,
                    contentDescription = "Увеличить на 1",
                    onClick = { onChange(1.0) },
                    containerColor = primary,
                    enabled = counter.maximum?.let { counter.value < it } ?: true,
                )
            }

            if (counter.steps.isNotEmpty() || counter.resetEnabled) {
                Spacer(Modifier.height(20.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(counter.steps, key = { it.id }) { step ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SquareCounterButton(
                                icon = iconFor(step.icon),
                                contentDescription = step.label.ifBlank { step.amount.signedDisplay() },
                                onClick = { onChange(step.amount) },
                                containerColor = primary,
                                enabled = CounterLogic.boundedValue(counter, counter.value + step.amount) != counter.value,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = step.label.ifBlank { step.amount.signedDisplay() },
                                modifier = Modifier.width(68.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                    if (counter.resetEnabled) {
                        item(key = "reset") {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                SquareCounterButton(
                                    icon = Icons.Filled.Refresh,
                                    contentDescription = "Сбросить",
                                    onClick = onReset,
                                    containerColor = primary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Сброс",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
