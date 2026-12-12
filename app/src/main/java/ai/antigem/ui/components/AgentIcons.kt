package ai.antigem.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import ai.antigem.R
import ai.antigem.domain.model.AgentKind

@DrawableRes
fun agentIconRes(agent: AgentKind): Int = agent.iconRes()

@DrawableRes
fun AgentKind.iconRes(): Int = when (this) {
    AgentKind.AGY -> R.drawable.ic_agent_agy
    AgentKind.CLAUDE -> R.drawable.ic_agent_claude
    AgentKind.OPENCODE -> R.drawable.ic_agent_opencode
    AgentKind.CODEX -> R.drawable.ic_agent_codex
    AgentKind.DSH -> R.drawable.ic_agent_dsh
    AgentKind.LOCAL -> R.drawable.ic_agent_local
}

/**
 * Renders the cached monochrome brand vector for [agent] via [ImageVector.vectorResource],
 * backed by Compose's [androidx.compose.ui.res.ImageVectorCache] for zero-jank scrolling.
 */
@Composable
fun AgentIcon(
    agent: AgentKind,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = ImageVector.vectorResource(id = agent.iconRes()),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
    )
}
