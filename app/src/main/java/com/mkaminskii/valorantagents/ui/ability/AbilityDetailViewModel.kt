package com.mkaminskii.valorantagents.ui.ability

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mkaminskii.valorantagents.data.AgentRepository
import com.mkaminskii.valorantagents.data.AgentsLoadException
import com.mkaminskii.valorantagents.data.LoadError
import com.mkaminskii.valorantagents.model.Ability
import com.mkaminskii.valorantagents.model.AbilitySlot
import com.mkaminskii.valorantagents.model.Agent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AbilityDetailUiState {
    data object Loading : AbilityDetailUiState
    data class Error(val error: LoadError) : AbilityDetailUiState

    /** O agente não existe, ou não tem habilidade na tecla pedida. */
    data class NotFound(val slot: AbilitySlot) : AbilityDetailUiState
    data class Success(val agent: Agent, val ability: Ability) : AbilityDetailUiState
}

class AbilityDetailViewModel(
    private val agentId: String,
    initialSlot: AbilitySlot,
    private val repository: AgentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AbilityDetailUiState>(AbilityDetailUiState.Loading)
    val uiState: StateFlow<AbilityDetailUiState> = _uiState.asStateFlow()

    private var selectedSlot: AbilitySlot = initialSlot

    init {
        loadAbility()
    }

    fun onRetry() = loadAbility()

    /** Troca a habilidade mostrada sem abrir outra tela (lista "Outras habilidades"). */
    fun onAbilitySelected(slot: AbilitySlot) {
        selectedSlot = slot
        _uiState.update { state ->
            if (state !is AbilityDetailUiState.Success) return@update state
            val ability = state.agent.abilityAt(slot) ?: return@update state
            state.copy(ability = ability)
        }
    }

    private fun loadAbility() {
        viewModelScope.launch {
            _uiState.value = AbilityDetailUiState.Loading
            _uiState.value = try {
                val agent = repository.getAgent(agentId)
                val ability = agent?.abilityAt(selectedSlot)
                if (agent == null || ability == null) {
                    AbilityDetailUiState.NotFound(selectedSlot)
                } else {
                    AbilityDetailUiState.Success(agent, ability)
                }
            } catch (e: AgentsLoadException) {
                AbilityDetailUiState.Error(e.error)
            }
        }
    }

    companion object {
        fun factory(
            agentId: String,
            slot: AbilitySlot,
            repository: AgentRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { AbilityDetailViewModel(agentId, slot, repository) }
        }
    }
}
