package com.example.myapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme

data class TaskItem(
    val id: Long,
    val title: String,
    val category: String,
    val priority: String,
    val isCompleted: Boolean = false
)

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "ActivityLifecycle"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate вызван")
        
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SmartTaskTrackerScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart вызван")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume вызван")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause вызван")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop вызван")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart вызван")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy вызван")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Log.d(TAG, "onSaveInstanceState вызван")
    }
}

@Composable
fun SmartTaskTrackerScreen(modifier: Modifier = Modifier) {
    var taskInput by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("Все") }
    var selectedPriority by rememberSaveable { mutableStateOf("Средний") }
    var filterTab by rememberSaveable { mutableStateOf(0) }
    var editingTaskId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editTitle by rememberSaveable { mutableStateOf("") }
    var editCategory by rememberSaveable { mutableStateOf("Личное") }
    var editPriority by rememberSaveable { mutableStateOf("Средний") }

    val categories = listOf("Все", "Работа", "Учеба", "Личное", "Покупки")
    val categoryStringRes = mapOf(
        "Все" to R.string.cat_all,
        "Работа" to R.string.cat_work,
        "Учеба" to R.string.cat_study,
        "Личное" to R.string.cat_personal,
        "Покупки" to R.string.cat_shopping
    )
    val priorities = listOf("Высокий", "Средний", "Низкий")
    val priorityStringRes = mapOf(
        "Высокий" to R.string.prio_high,
        "Средний" to R.string.prio_medium,
        "Низкий" to R.string.prio_low
    )

    val taskListSaver = Saver<MutableList<TaskItem>, List<Any>>(
        save = { list -> list.flatMap { listOf(it.id, it.title, it.category, it.priority, it.isCompleted) } },
        restore = { savedList ->
            val restored = mutableStateListOf<TaskItem>()
            var i = 0
            while (i < savedList.size) {
                val id = savedList[i] as Long
                val title = savedList[i + 1] as String
                val category = savedList[i + 2] as String
                val priority = savedList[i + 3] as String
                val isCompleted = savedList[i + 4] as Boolean
                restored.add(TaskItem(id, title, category, priority, isCompleted))
                i += 5
            }
            restored
        }
    )

    val tasks = rememberSaveable(saver = taskListSaver) {
        mutableStateListOf(
            TaskItem(1L, "Подготовиться к сессии", "Учеба", "Высокий", false),
            TaskItem(2L, "Помыть посуду", "Личное", "Низкий", true),
            TaskItem(3L, "Задеплоить таску", "Работа", "Высокий", false),
            TaskItem(4L, "Чтение книги", "Личное", "Средний", false)
        )
    }

    val filteredTasks = tasks.filter { task ->
        val matchesCategory = selectedCategory == "Все" || task.category == selectedCategory
        val matchesTab = when (filterTab) {
            1 -> !task.isCompleted
            2 -> task.isCompleted
            else -> true
        }
        matchesCategory && matchesTab
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.task_list_title),
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = taskInput,
            onValueChange = { taskInput = it },
            placeholder = { Text(text = stringResource(R.string.task_input_hint)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Text(text = stringResource(R.string.category_label), style = MaterialTheme.typography.labelMedium)
        ScrollableTabRow(
            selectedTabIndex = categories.indexOf(selectedCategory),
            edgePadding = 0.dp
        ) {
            categories.forEach { cat ->
                Tab(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    text = { Text(stringResource(categoryStringRes[cat] ?: R.string.cat_all)) }
                )
            }
        }

        Text(text = stringResource(R.string.priority_label), style = MaterialTheme.typography.labelMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            priorities.forEach { prio ->
                FilterChip(
                    selected = selectedPriority == prio,
                    onClick = { selectedPriority = prio },
                    label = { Text(stringResource(priorityStringRes[prio] ?: R.string.prio_medium)) }
                )
            }
        }

        Button(
            onClick = {
                if (taskInput.isNotBlank()) {
                    tasks.add(
                        TaskItem(
                            id = System.currentTimeMillis(),
                            title = taskInput.trim(),
                            category = if (selectedCategory == "Все") "Личное" else selectedCategory,
                            priority = selectedPriority
                        )
                    )
                    taskInput = ""
                    filterTab = 0
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.add_button))
        }

        ScrollableTabRow(
            selectedTabIndex = filterTab,
            edgePadding = 0.dp
        ) {
            Tab(selected = filterTab == 0, onClick = { filterTab = 0 }, text = { Text(stringResource(R.string.filter_all)) })
            Tab(selected = filterTab == 1, onClick = { filterTab = 1 }, text = { Text(stringResource(R.string.filter_active)) })
            Tab(selected = filterTab == 2, onClick = { filterTab = 2 }, text = { Text(stringResource(R.string.filter_completed)) })
        }

        if (filteredTasks.isEmpty()) {
            Text(
                text = stringResource(R.string.empty_tasks),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredTasks, key = { it.id }) { task ->
                    val priorityColor = when (task.priority) {
                        "Высокий" -> Color(0xFFE53935)
                        "Средний" -> Color(0xFFFB8C00)
                        else -> Color(0xFF43A047)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (task.isCompleted) 
                                MaterialTheme.colorScheme.surfaceVariant 
                            else 
                                MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { checked ->
                                    val index = tasks.indexOfFirst { it.id == task.id }
                                    if (index != -1) {
                                        tasks[index] = task.copy(isCompleted = checked)
                                    }
                                }
                            )
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(priorityColor, CircleShape)
                                    )
                                    Text(
                                        text = "[${task.category}]",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        editingTaskId = task.id
                                        editTitle = task.title
                                        editCategory = if (task.category == "Все") "Личное" else task.category
                                        editPriority = task.priority
                                    }
                                ) {
                                    Text(
                                        text = stringResource(R.string.edit_button),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        tasks.removeAll { it.id == task.id }
                                    }
                                ) {
                                    Text(
                                        text = stringResource(R.string.delete_button),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (editingTaskId != null) {
            AlertDialog(
                onDismissRequest = { editingTaskId = null },
                title = { Text(text = stringResource(R.string.edit_dialog_title)) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = editTitle,
                            onValueChange = { editTitle = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(text = stringResource(R.string.category_label), style = MaterialTheme.typography.labelMedium)
                        ScrollableTabRow(
                            selectedTabIndex = categories.filter { it != "Все" }.indexOf(editCategory).coerceAtLeast(0),
                            edgePadding = 0.dp
                        ) {
                            categories.filter { it != "Все" }.forEach { cat ->
                                Tab(
                                    selected = editCategory == cat,
                                    onClick = { editCategory = cat },
                                    text = { Text(stringResource(categoryStringRes[cat] ?: R.string.cat_personal)) }
                                )
                            }
                        }
                        Text(text = stringResource(R.string.priority_label), style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            priorities.forEach { prio ->
                                FilterChip(
                                    selected = editPriority == prio,
                                    onClick = { editPriority = prio },
                                    label = { Text(stringResource(priorityStringRes[prio] ?: R.string.prio_medium)) }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (editTitle.isNotBlank()) {
                                val index = tasks.indexOfFirst { it.id == editingTaskId }
                                if (index != -1) {
                                    tasks[index] = tasks[index].copy(
                                        title = editTitle.trim(),
                                        category = editCategory,
                                        priority = editPriority
                                    )
                                }
                                editingTaskId = null
                            }
                        }
                    ) {
                        Text(text = stringResource(R.string.save_button))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingTaskId = null }) {
                        Text(text = stringResource(R.string.cancel_button))
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SmartTaskTrackerPreview() {
    MyApplicationTheme {
        SmartTaskTrackerScreen()
    }
}