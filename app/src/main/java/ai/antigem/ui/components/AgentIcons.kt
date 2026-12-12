package ai.antigem.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import ai.antigem.R
import ai.antigem.domain.model.AgentKind

/** Tintable 24dp vector brand glyph for each supported agent. */
@DrawableRes
fun AgentKind.iconRes(): Int = when (this) {
    AgentKind.AGY -> R.drawable.ic_agent_agy
    AgentKind.CLAUDE -> R.drawable.ic_agent_claude
    AgentKind.OPENCODE -> R.drawable.ic_agent_opencode
    AgentKind.CODEX -> R.drawable.ic_agent_codex
    AgentKind.LOCAL -> R.drawable.ic_agent_local
    AgentKind.DSH -> R.drawable.ic_agent_dsh
}

/**
 * Renders the brand vector icon for [agent] with [tint].
 * Uses [ImageVector.vectorResource] so Compose caches the parsed vector path once per resource.
 */
@Composable
fun AgentIcon(
    agent: AgentKind,
    tint: Color,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Icon(
        imageVector = ImageVector.vectorResource(id = agent.iconRes()),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
    )
}
