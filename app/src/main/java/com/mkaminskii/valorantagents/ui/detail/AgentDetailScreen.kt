package com.mkaminskii.valorantagents.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.mkaminskii.valorantagents.R
import com.mkaminskii.valorantagents.model.AbilitySlot
import com.mkaminskii.valorantagents.model.Agent
import com.mkaminskii.valorantagents.ui.components.AbilityCard
import com.mkaminskii.valorantagents.ui.components.AgentAvatar
import com.mkaminskii.valorantagents.ui.components.BackButton
import com.mkaminskii.valorantagents.ui.components.ErrorState
import com.mkaminskii.valorantagents.ui.components.InfoBadge
import com.mkaminskii.valorantagents.ui.components.LoadingState
import com.mkaminskii.valorantagents.ui.components.MessageState
import com.mkaminskii.valorantagents.ui.components.accentColor
import com.mkaminskii.valorantagents.ui.components.appContainer
import com.mkaminskii.valorantagents.ui.components.readableContentColor

/** Tela 2: detalhe do agente. Tocar numa habilidade abre a tela 3. */
@Composable
fun AgentDetailScreen(
    agentId: String,
    onBack: () -> Unit,
    onAbilityClick: (AbilitySlot) -> Unit,
    viewModel: AgentDetailViewModel = viewModel(
        factory = AgentDetailViewModel.factory(agentId, appContainer().agentRepository),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            AgentDetailUiState.Loading -> LoadingState(stringResource(R.string.loading_agents))

            is AgentDetailUiState.Error -> ErrorState(error = state.error, onRetry = viewModel::onRetry)

            AgentDetailUiState.NotFound -> MessageState(
                title = stringResource(R.string.agent_not_found),
                message = stringResource(R.string.agent_not_found_message),
                actionLabel = stringResource(R.string.back),
                onAction = onBack,
            )

            is AgentDetailUiState.Success -> AgentDetailContent(
                agent = state.agent,
                onAbilityClick = onAbilityClick,
            )
        }

        BackButton(onBack = onBack)
    }
}

@Composable
private fun AgentDetailContent(
    agent: Agent,
    onAbilityClick: (AbilitySlot) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
    ) {
        AgentHeader(agent)

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(text = agent.name, style = MaterialTheme.typography.headlineLarge)

            val accent = agent.accentColor()
            InfoBadge(
                text = agent.role?.name ?: stringResource(R.string.no_role),
                containerColor = accent,
                contentColor = readableContentColor(accent),
                modifier = Modifier.padding(top = 8.dp),
            )

            // Vários agentes não têm nome real revelado: o campo é opcional.
            val realName = agent.realName
            Text(
                text = if (realName != null) {
                    stringResource(R.string.real_name, realName)
                } else {
                    stringResource(R.string.real_name_unknown)
                },
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = if (realName == null) FontStyle.Italic else FontStyle.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )

            val tags = agent.tags
            if (tags != null) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 12.dp),
                ) {
                    items(tags) { tag -> InfoBadge(text = tag) }
                }
            }

            if (agent.description.isNotBlank()) {
                SectionTitle(stringResource(R.string.biography))
                Text(text = agent.description, style = MaterialTheme.typography.bodyLarge)
            }

            val role = agent.role
            if (role != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.role_title, role.name),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        role.description?.let { description ->
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }

            SectionTitle(stringResource(R.string.abilities_section))
        }

        if (agent.abilities.isEmpty()) {
            Text(
                text = stringResource(R.string.no_abilities),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(agent.abilities, key = { it.slot }) { ability ->
                    AbilityCard(ability = ability, onClick = { onAbilityClick(ability.slot) })
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/** Arte de fundo do agente com o retrato por cima e um degradê da cor dele para o fundo da tela. */
@Composable
private fun AgentHeader(agent: Agent) {
    val accent = agent.accentColor()
    val background = MaterialTheme.colorScheme.background
    var portraitFailed by remember(agent.portraitUrl) { mutableStateOf(false) }
    val portraitUrl = agent.portraitUrl

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(380.dp)
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.7f), background))),
        contentAlignment = Alignment.Center,
    ) {
        agent.backgroundUrl?.let { url ->
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alpha = 0.35f,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (portraitUrl == null || portraitFailed) {
            AgentAvatar(agent = agent, size = 120.dp)
        } else {
            AsyncImage(
                model = portraitUrl,
                contentDescription = agent.name,
                contentScale = ContentScale.Fit,
                onError = { portraitFailed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 48.dp),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
    )
}
