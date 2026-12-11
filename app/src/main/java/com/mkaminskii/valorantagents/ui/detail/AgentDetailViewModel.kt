package com.mkaminskii.valorantagents.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mkaminskii.valorantagents.data.AgentRepository
import com.mkaminskii.valorantagents.data.AgentsLoadException
import com.mkaminskii.valorantagents.data.LoadError
import com.mkaminskii.valorantagents.model.Agent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AgentDetailUiState {
    data object Loading : AgentDetailUiState
    data class Error(val error: LoadError) : AgentDetailUiState

    /** O id recebido pela navegação não existe na lista da API. */
    data object NotFound : AgentDetailUiState
    data class Success(val agent: Agent) : AgentDetailUiState
}

class AgentDetailViewModel(
    private val agentId: String,
    private val repository: AgentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AgentDetailUiState>(AgentDetailUiState.Loading)
    val uiState: StateFlow<AgentDetailUiState> = _uiState.asStateFlow()

    init {
        loadAgent()
    }

    fun onRetry() = loadAgent()

    private fun loadAgent() {
        viewModelScope.launch {
            _uiState.value = AgentDetailUiState.Loading
            _uiState.value = try {
                val agent = repository.getAgent(agentId)
                if (agent == null) AgentDetailUiState.NotFound else AgentDetailUiState.Success(agent)
            } catch (e: AgentsLoadException) {
                AgentDetailUiState.Error(e.error)
            }
        }
    }

    companion object {
        fun factory(agentId: String, repository: AgentRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { AgentDetailViewModel(agentId, repository) }
            }
    }
}
