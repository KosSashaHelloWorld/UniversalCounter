package com.unicounter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.unicounter.data.CounterIcon
import com.unicounter.data.Project
import com.unicounter.data.ProjectSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(
    projects: List<ProjectSummary>,
    onOpenProject: (Long) -> Unit,
    onSaveProject: (Project) -> Unit,
    onDeleteProject: (Project) -> Unit,
) {
    var editedProject by remember { mutableStateOf<Project?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deletedProject by remember { mutableStateOf<Project?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GalaxyMark(modifier = Modifier.size(38.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("UniCounter", fontWeight = FontWeight.Bold)
                            Text(
                                "Всё, что можно посчитать",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editedProject = null
                    showEditor = true
                },
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Создать проект")
            }
        },
    ) { padding ->
        if (projects.isEmpty()) {
            EmptyState(
                title = "Начните с проекта",
                message = "Соберите свои счётчики в одном месте — от тренировок до чашек кофе.",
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(projects, key = { it.project.id }) { summary ->
                    ProjectListItem(
                        summary = summary,
                        onClick = { onOpenProject(summary.project.id) },
                        onEdit = {
                            editedProject = summary.project
                            showEditor = true
                        },
                        onDelete = { deletedProject = summary.project },
                    )
                }
            }
        }
    }

    if (showEditor) {
        ProjectEditorDialog(
            project = editedProject,
            onDismiss = { showEditor = false },
            onSave = {
                onSaveProject(it)
                showEditor = false
            },
        )
    }

    deletedProject?.let { project ->
        AlertDialog(
            onDismissRequest = { deletedProject = null },
            title = { Text("Удалить «${project.name}»?") },
            text = { Text("Все счётчики внутри проекта также будут удалены.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProject(project)
                        deletedProject = null
                    },
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletedProject = null }) { Text("Отмена") }
            },
        )
    }
}

@Composable
private fun ProjectListItem(
    summary: ProjectSummary,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val project = summary.project

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(58.dp),
                shape = RoundedCornerShape(18.dp),
                color = project.color.asColor().copy(alpha = 0.16f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconFor(project.defaultIcon),
                        contentDescription = null,
                        modifier = Modifier.size(30.dp),
                        tint = project.color.asColor(),
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(project.name, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    counterCountLabel(summary.counterCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Действия с проектом")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Настроить") },
                        leadingIcon = { Icon(Icons.Filled.Edit, null) },
                        onClick = {
                            menuOpen = false
                            onEdit()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Удалить") },
                        leadingIcon = { Icon(Icons.Filled.Delete, null) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectEditorDialog(
    project: Project?,
    onDismiss: () -> Unit,
    onSave: (Project) -> Unit,
) {
    var name by remember(project) { mutableStateOf(project?.name.orEmpty()) }
    var color by remember(project) { mutableStateOf(project?.color ?: ProjectPalette.first()) }
    var icon by remember(project) { mutableStateOf(project?.defaultIcon ?: CounterIcon.SPARK.name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (project == null) "Новый проект" else "Настройки проекта") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Название") },
                    singleLine = true,
                )
                Text("Основной цвет", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                Text("Картинка счётчиков по умолчанию", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CounterIcon.entries.take(8)) { counterIcon ->
                        Surface(
                            onClick = { icon = counterIcon.name },
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = if (icon == counterIcon.name) {
                                color.asColor().copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = if (icon == counterIcon.name) {
                                BorderStroke(2.dp, color.asColor())
                            } else {
                                null
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(iconFor(counterIcon.name), counterIcon.name)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        (project ?: Project(name = name)).copy(
                            name = name,
                            color = color,
                            defaultIcon = icon,
                        ),
                    )
                },
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

private fun counterCountLabel(count: Int): String {
    val lastTwo = count % 100
    val last = count % 10
    val word = when {
        lastTwo in 11..14 -> "счётчиков"
        last == 1 -> "счётчик"
        last in 2..4 -> "счётчика"
        else -> "счётчиков"
    }
    return "$count $word"
}
