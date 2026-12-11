package com.mkaminskii.valorantagents.ui.agents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mkaminskii.valorantagents.data.AgentRepository
import com.mkaminskii.valorantagents.data.AgentsLoadException
import com.mkaminskii.valorantagents.data.LoadError
import com.mkaminskii.valorantagents.model.Agent
import com.mkaminskii.valorantagents.model.AgentRole
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** O que a lista mostra: cada estado da operação assíncrona tem a sua tela. */
sealed interface AgentsListState {
    data object Loading : AgentsListState
    data class Error(val error: LoadError) : AgentsListState

    /** Carregou, mas não há agentes (ou nenhum com a função escolhida no filtro). */
    data object Empty : AgentsListState
    data class Success(val agents: List<Agent>) : AgentsListState
}

data class AgentsUiState(
    val list: AgentsListState = AgentsListState.Loading,
    val roles: List<AgentRole> = emptyList(),
    val selectedRoleId: String? = null,
    val isRefreshing: Boolean = false,
    val isShowingCachedData: Boolean = false,
) {
    val selectedRole: AgentRole?
        get() = roles.firstOrNull { it.id == selectedRoleId }
}

class AgentsViewModel(
    private val repository: AgentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgentsUiState())
    val uiState: StateFlow<AgentsUiState> = _uiState.asStateFlow()

    private var allAgents: List<Agent> = emptyList()
    private var loadJob: Job? = null

    init {
        loadAgents(forceRefresh = false)
    }

    fun onRoleSelected(roleId: String?) {
        _uiState.update {
            it.copy(selectedRoleId = roleId, list = listStateFor(roleId))
        }
    }

    fun onRetry() = loadAgents(forceRefresh = true)

    fun onRefresh() = loadAgents(forceRefresh = true)

    private fun loadAgents(forceRefresh: Boolean) {
        // Um novo pedido cancela o anterior, para as respostas não chegarem fora de ordem.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val hasData = allAgents.isNotEmpty()
            _uiState.update {
                if (hasData) it.copy(isRefreshing = true) else it.copy(list = AgentsListState.Loading)
            }

            try {
                val result = repository.getAgents(forceRefresh)
                allAgents = result.agents
                _uiState.update {
                    // Se a função filtrada sumiu da nova lista, o filtro volta para "Todos".
                    val roles = rolesOf(result.agents)
                    val roleId = it.selectedRoleId?.takeIf { id -> roles.any { role -> role.id == id } }
                    it.copy(
                        roles = roles,
                        selectedRoleId = roleId,
                        list = listStateFor(roleId),
                        isRefreshing = false,
                        isShowingCachedData = result.fromCache,
                    )
                }
            } catch (e: AgentsLoadException) {
                _uiState.update {
                    if (hasData) {
                        // Já havia agentes na tela: mantém a lista e avisa que ela pode estar desatualizada.
                        it.copy(isRefreshing = false, isShowingCachedData = true)
                    } else {
                        it.copy(isRefreshing = false, list = AgentsListState.Error(e.error))
                    }
                }
            }
        }
    }

    private fun listStateFor(roleId: String?): AgentsListState {
        val agents = allAgents.filter { roleId == null || it.role?.id == roleId }
        return if (agents.isEmpty()) AgentsListState.Empty else AgentsListState.Success(agents)
    }

    private fun rolesOf(agents: List<Agent>): List<AgentRole> =
        agents.mapNotNull { it.role }.distinctBy { it.id }.sortedBy { it.name }

    companion object {
        fun factory(repository: AgentRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { AgentsViewModel(repository) }
        }
    }
}
