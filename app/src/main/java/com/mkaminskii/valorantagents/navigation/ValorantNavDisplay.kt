package com.mkaminskii.valorantagents.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.mkaminskii.valorantagents.ui.ability.AbilityDetailScreen
import com.mkaminskii.valorantagents.ui.agents.AgentsScreen
import com.mkaminskii.valorantagents.ui.detail.AgentDetailScreen

/**
 * Navegação do app com Navigation 3: a pilha ([rememberNavBackStack]) é uma lista de chaves
 * que o próprio app controla. Navegar é adicionar uma chave; voltar é remover a última.
 */
@Composable
fun ValorantNavDisplay() {
    val backStack = rememberNavBackStack(AgentsRoute)
    val goBack: () -> Unit = { backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = goBack,
        entryDecorators = listOf(
            // Guarda o estado salvável (rolagem etc.) de cada tela da pilha.
            rememberSaveableStateHolderNavEntryDecorator(),
            // Dá a cada tela da pilha os seus próprios ViewModels, descartados quando ela sai da pilha.
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<AgentsRoute> {
                AgentsScreen(
                    onAgentClick = { agentId -> backStack.add(AgentDetailRoute(agentId)) },
                )
            }
            entry<AgentDetailRoute> { route ->
                AgentDetailScreen(
                    agentId = route.agentId,
                    onBack = goBack,
                    onAbilityClick = { slot -> backStack.add(AbilityDetailRoute(route.agentId, slot)) },
                )
            }
            entry<AbilityDetailRoute> { route ->
                AbilityDetailScreen(
                    agentId = route.agentId,
                    slot = route.slot,
                    onBack = goBack,
                )
            }
        },
    )
}
