package com.mkaminskii.valorantagents.ui.ability

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.mkaminskii.valorantagents.R
import com.mkaminskii.valorantagents.model.Ability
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

/** Tela 3: detalhe de uma habilidade, com atalho para as outras habilidades do mesmo agente. */
@Composable
fun AbilityDetailScreen(
    agentId: String,
    slot: AbilitySlot,
    onBack: () -> Unit,
    viewModel: AbilityDetailViewModel = viewModel(
        factory = AbilityDetailViewModel.factory(agentId, slot, appContainer().agentRepository),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        when (val state = uiState) {
            AbilityDetailUiState.Loading -> LoadingState(stringResource(R.string.loading_agents))

            is AbilityDetailUiState.Error -> ErrorState(error = state.error, onRetry = viewModel::onRetry)

            is AbilityDetailUiState.NotFound -> MessageState(
                title = stringResource(R.string.ability_not_found),
                message = stringResource(R.string.ability_not_found_message, state.slot.key),
                actionLabel = stringResource(R.string.back),
                onAction = onBack,
            )

            is AbilityDetailUiState.Success -> AbilityDetailContent(
                agent = state.agent,
                ability = state.ability,
                onAbilitySelected = viewModel::onAbilitySelected,
            )
        }

        BackButton(onBack = onBack)
    }
}

@Composable
private fun AbilityDetailContent(
    agent: Agent,
    ability: Ability,
    onAbilitySelected: (AbilitySlot) -> Unit,
) {
    val accent = agent.accentColor()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(accent.copy(alpha = 0.6f), MaterialTheme.colorScheme.background),
                    ),
                )
                .statusBarsPadding()
                .padding(top = 56.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AbilityIcon(ability = ability)
            InfoBadge(
                text = stringResource(R.string.ability_slot_key, ability.slot.key),
                containerColor = accent,
                contentColor = readableContentColor(accent),
                modifier = Modifier.padding(top = 16.dp),
            )
            Text(
                text = ability.name,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 12.dp, start = 16.dp, end = 16.dp),
            )
            Text(
                text = stringResource(ability.slot.typeLabel()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AgentAvatar(agent = agent, size = 32.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.ability_of_agent, agent.name),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = ability.description,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 16.dp),
            )
            Text(
                text = stringResource(R.string.other_abilities),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 32.dp, bottom = 8.dp),
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(agent.abilities, key = { it.slot }) { item ->
                AbilityCard(
                    ability = item,
                    selected = item.slot == ability.slot,
                    onClick = { onAbilitySelected(item.slot) },
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun AbilityIcon(ability: Ability) {
    Box(
        modifier = Modifier
            .size(112.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        val iconUrl = ability.iconUrl
        if (iconUrl != null) {
            AsyncImage(
                model = iconUrl,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
            )
        } else {
            Text(text = ability.slot.key, style = MaterialTheme.typography.headlineLarge)
        }
    }
}

/** C e Q são compradas na loja, E é a de assinatura (recarrega sozinha) e X é a ultimate. */
private fun AbilitySlot.typeLabel(): Int = when (this) {
    AbilitySlot.GRENADE, AbilitySlot.ABILITY_1 -> R.string.ability_type_basic
    AbilitySlot.ABILITY_2 -> R.string.ability_type_signature
    AbilitySlot.ULTIMATE -> R.string.ability_type_ultimate
}
