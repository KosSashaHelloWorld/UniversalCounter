package com.unicounter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.unicounter.data.Counter
import com.unicounter.data.CounterLogic
import com.unicounter.data.Project
import com.unicounter.data.SoundEffect
import com.unicounter.data.UniCounterRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AppViewModel(private val repository: UniCounterRepository) : ViewModel() {
    val projects = repository.projects
    private val soundChannel = Channel<SoundEffect>(Channel.BUFFERED)
    private val valueMutex = Mutex()
    val soundEvents = soundChannel.receiveAsFlow()

    fun project(projectId: Long) = repository.project(projectId)
    fun counters(projectId: Long) = repository.counters(projectId)
    fun counter(counterId: Long) = repository.counter(counterId)

    fun saveProject(project: Project) = viewModelScope.launch {
        repository.saveProject(project.copy(name = project.name.trim()))
    }

    fun deleteProject(project: Project) = viewModelScope.launch {
        repository.deleteProject(project)
    }

    fun saveCounter(counter: Counter, onSaved: () -> Unit) = viewModelScope.launch {
        repository.saveCounter(counter)
        onSaved()
    }

    fun deleteCounter(counter: Counter, onDeleted: () -> Unit) = viewModelScope.launch {
        repository.deleteCounter(counter)
        onDeleted()
    }

    fun adjustCounter(counterId: Long, amount: Double) {
        updateValue(counterId) { counter ->
            CounterLogic.boundedValue(counter, counter.value + amount)
        }
    }

    fun resetCounter(counterId: Long) {
        updateValue(counterId, CounterLogic::resetValue)
    }

    private fun updateValue(counterId: Long, valueFor: (Counter) -> Double) {
        viewModelScope.launch {
            valueMutex.withLock {
                val counter = repository.counterOnce(counterId) ?: return@withLock
                val value = valueFor(counter)
                if (value == counter.value) return@withLock
                val sounds = CounterLogic.triggeredSounds(counter, value)
                repository.saveCounter(counter.copy(value = value))
                sounds.forEach { soundChannel.send(it) }
            }
        }
    }

    companion object {
        fun factory(repository: UniCounterRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(AppViewModel::class.java))
                    return AppViewModel(repository) as T
                }
            }
    }
}
