package com.example.votingapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.votingapp.data.local.entity.VoteOptionEntity
import com.example.votingapp.data.repository.VoteOptionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VoteViewModel(private val repository: VoteOptionRepository) : ViewModel() {

    val options: StateFlow<List<VoteOptionEntity>> = repository.allOptions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val leader: StateFlow<VoteOptionEntity?> = repository.allOptions
        .map { list -> list.filter { it.votes > 0 }.maxByOrNull { it.votes } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun getOptionById(id: Int) = repository.getOptionById(id)

    fun addOption(title: String, description: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addOption(
                VoteOptionEntity(title = title.trim(), description = description.trim())
            )
        }
    }

    fun vote(id: Int) {
        viewModelScope.launch {
            repository.vote(id)
        }
    }

    fun deleteOption(id: Int) {
        viewModelScope.launch {
            repository.deleteOption(id)
        }
    }
}

class VoteViewModelFactory(
    private val repository: VoteOptionRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return VoteViewModel(repository) as T
    }
}