package com.mkaminskii.valorantagents.ui.agents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mkaminskii.valorantagents.R
import com.mkaminskii.valorantagents.model.Agent
import com.mkaminskii.valorantagents.model.AgentRole
import com.mkaminskii.valorantagents.ui.components.AgentAvatar
import com.mkaminskii.valorantagents.ui.components.ErrorState
import com.mkaminskii.valorantagents.ui.components.InfoBadge
import com.mkaminskii.valorantagents.ui.components.LoadingState
import com.mkaminskii.valorantagents.ui.components.MessageState
import com.mkaminskii.valorantagents.ui.components.OfflineBanner
import com.mkaminskii.valorantagents.ui.components.appContainer

/** Tela 1: lista de agentes com filtro por função. */
@Composable
fun AgentsScreen(
    onAgentClick: (agentId: String) -> Unit,
    viewModel: AgentsViewModel = viewModel(
        factory = AgentsViewModel.factory(appContainer().agentRepository),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AgentsContent(
        uiState = uiState,
        onRoleSelected = viewModel::onRoleSelected,
        onRetry = viewModel::onRetry,
        onRefresh = viewModel::onRefresh,
        onAgentClick = onAgentClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgentsContent(
    uiState: AgentsUiState,
    onRoleSelected: (String?) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onAgentClick: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Header()

        if (uiState.roles.isNotEmpty()) {
            RoleFilter(
                roles = uiState.roles,
                selectedRoleId = uiState.selectedRoleId,
                onRoleSelected = onRoleSelected,
            )
        }

        if (uiState.isShowingCachedData) {
            OfflineBanner(modifier = Modifier.padding(top = 8.dp))
        }

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            when (val list = uiState.list) {
                AgentsListState.Loading -> LoadingState(stringResource(R.string.loading_agents))

                is AgentsListState.Error -> ErrorState(error = list.error, onRetry = onRetry)

                AgentsListState.Empty -> {
                    val selectedRole = uiState.selectedRole
                    MessageState(
                        title = stringResource(R.string.empty_agents_title),
                        message = if (selectedRole != null) {
                            stringResource(R.string.empty_agents_filtered, selectedRole.name)
                        } else {
                            stringResource(R.string.empty_agents_all)
                        },
                        actionLabel = if (selectedRole != null) {
                            stringResource(R.string.show_all_agents)
                        } else {
                            stringResource(R.string.retry)
                        },
                        onAction = if (selectedRole != null) {
                            { onRoleSelected(null) }
                        } else {
                            onRetry
                        },
                    )
                }

                is AgentsListState.Success -> AgentList(agents = list.agents, onAgentClick = onAgentClick)
            }
        }
    }
}

@Composable
private fun Header() {
    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 12.dp)) {
        Text(
            text = stringResource(R.string.agents_title),
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text = stringResource(R.string.agents_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RoleFilter(
    roles: List<AgentRole>,
    selectedRoleId: String?,
    onRoleSelected: (String?) -> Unit,
) {
    // null representa o chip "Todos".
    val options: List<AgentRole?> = listOf(null) + roles

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(options, key = { it?.id ?: "all" }) { role ->
            FilterChip(
                selected = role?.id == selectedRoleId,
                onClick = { onRoleSelected(role?.id) },
                label = { Text(role?.name ?: stringResource(R.string.filter_all)) },
            )
        }
    }
}

@Composable
private fun AgentList(
    agents: List<Agent>,
    onAgentClick: (String) -> Unit,
) {
    val navigationBars = WindowInsets.navigationBars.asPaddingValues()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 16.dp + navigationBars.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(agents, key = { it.id }) { agent ->
            AgentListItem(agent = agent, onClick = { onAgentClick(agent.id) })
        }
    }
}

@Composable
private fun AgentListItem(
    agent: Agent,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AgentAvatar(agent = agent, size = 64.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
            ) {
                Text(text = agent.name, style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InfoBadge(text = agent.role?.name ?: stringResource(R.string.no_role))
                    Spacer(modifier = Modifier.width(8.dp))
                    val count = agent.abilities.size
                    Text(
                        text = pluralStringResource(R.plurals.abilities_count, count, count),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
