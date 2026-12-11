package com.mkaminskii.valorantagents.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.mkaminskii.valorantagents.model.Agent

/** Cor do agente vinda da API; se ela não existir ou for inválida, usa a cor primária do tema. */
@Composable
fun Agent.accentColor(): Color = parseHexColor(colorHex) ?: MaterialTheme.colorScheme.primary

private fun parseHexColor(hex: String?): Color? {
    if (hex == null) return null
    return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
}

/**
 * Cor do texto sobre um fundo colorido: entre o texto claro e o escuro do tema, o que tiver
 * mais contraste. As cores dos agentes na API são escuras e pedem texto claro; o vermelho do
 * tema, usado quando falta a cor do agente, pede texto escuro.
 */
@Composable
fun readableContentColor(background: Color): Color {
    val light = MaterialTheme.colorScheme.onSurface
    val dark = MaterialTheme.colorScheme.onPrimary
    return if (contrastRatio(background, dark) > contrastRatio(background, light)) dark else light
}

/** Razão de contraste da WCAG: vai de 1 (mesma luminância) a 21 (preto sobre branco). */
private fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance() + 0.05f
    val lb = b.luminance() + 0.05f
    return maxOf(la, lb) / minOf(la, lb)
}

/**
 * Ícone redondo do agente sobre a cor dele. Sem URL de ícone, ou se a imagem não carregar,
 * mostra a inicial do nome.
 */
@Composable
fun AgentAvatar(
    agent: Agent,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val background = agent.accentColor()
    var imageFailed by remember(agent.iconUrl) { mutableStateOf(false) }
    val iconUrl = agent.iconUrl

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        if (iconUrl == null || imageFailed) {
            Text(
                text = agent.initial,
                color = readableContentColor(background),
                fontSize = (size.value * 0.4f).sp,
                fontWeight = FontWeight.Black,
            )
        } else {
            AsyncImage(
                model = iconUrl,
                contentDescription = agent.name,
                contentScale = ContentScale.Crop,
                onError = { imageFailed = true },
                modifier = Modifier.size(size),
            )
        }
    }
}

/** Selo com texto curto: função do agente, tag ou tecla da habilidade. */
@Composable
fun InfoBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
