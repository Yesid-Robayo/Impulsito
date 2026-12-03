package io.github.yesidrobayo.shopledger.ui.community

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.yesidrobayo.shopledger.R
import io.github.yesidrobayo.shopledger.ui.privacy.LinkOutcome
import io.github.yesidrobayo.shopledger.ui.privacy.openInBrowser
import io.github.yesidrobayo.shopledger.ui.rescue.copyToClipboard
import io.github.yesidrobayo.shopledger.ui.theme.AppTheme
import io.github.yesidrobayo.shopledger.ui.theme.DISCORD_BRAND
import io.github.yesidrobayo.shopledger.ui.theme.ON_DISCORD_BRAND
import io.github.yesidrobayo.shopledger.ui.theme.PreviewTheme
import io.github.yesidrobayo.shopledger.ui.theme.ThemePreviews

/** Para qué es el cartel: unirse a la comunidad, o reportar un fallo con la información a mano. */
enum class DiscordBannerKind(@StringRes val title: Int, @StringRes val summary: Int) {
    JOIN(R.string.community_join_title, R.string.community_join_summary),
    REPORT(R.string.community_report_title, R.string.community_report_summary),
}

/**
 * El cartel del servidor de Discord: una franja del azul de su marca, con su logo blanco a la
 * izquierda, el título en negrita al centro y una línea más pequeña debajo. Se toca entero y, con
 * teclado o foco, se elige como un botón.
 *
 * El logo es el oficial, sin cambios, y va dentro del APK: nunca se descarga. Solo aparece junto a la
 * palabra Discord, que lleva el título. Para un lector de pantalla el logo es decoración: el título
 * ya dice adónde lleva.
 */
@Composable
fun DiscordBanner(kind: DiscordBannerKind, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val spacing = AppTheme.spacing
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().semantics { role = Role.Button },
        shape = MaterialTheme.shapes.large,
        color = DISCORD_BRAND,
        contentColor = ON_DISCORD_BRAND,
    ) {
        Row(
            Modifier
                .heightIn(min = AppTheme.sizes.listRow)
                .padding(horizontal = spacing.s16, vertical = spacing.s12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s12),
        ) {
            Image(
                painter = painterResource(R.drawable.discord_symbol_white),
                contentDescription = null,
                modifier = Modifier.width(LOGO_WIDTH).aspectRatio(LOGO_RATIO),
            )
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.s2),
            ) {
                Text(
                    stringResource(kind.title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    stringResource(kind.summary),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
            // Del ancho del logo, para que el texto quede centrado en el cartel y no en lo que sobra.
            Spacer(Modifier.width(LOGO_WIDTH))
        }
    }
}

/**
 * Abre la invitación al servidor en el navegador, solo porque la persona tocó el cartel. La app no
 * manda nada a Discord: ni datos, ni tokens. Lo demás lo hace el navegador.
 */
fun openCommunity(context: Context): LinkOutcome =
    openInBrowser(context, context.getString(R.string.community_invite_url))

/**
 * `Reportar en Discord`: copia [supportText], la información para soporte, para pegarla en el
 * formulario de reportes, y abre el servidor. `false` si ninguna app pudo abrir el enlace; la
 * información queda copiada igual.
 */
fun reportOnDiscord(context: Context, label: String, supportText: String): Boolean {
    copyToClipboard(context, label, supportText)
    return openCommunity(context) == LinkOutcome.OPENED
}

// El logo oficial mide 528 × 400: se muestra con esa misma proporción, sin recortarlo.
private val LOGO_WIDTH = 36.dp
private const val LOGO_RATIO = 528f / 400f

@ThemePreviews
@Composable
private fun DiscordBannerPreview() {
    PreviewTheme {
        Column(
            Modifier.padding(AppTheme.spacing.s16),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.s12),
        ) {
            DiscordBanner(DiscordBannerKind.JOIN, {})
            DiscordBanner(DiscordBannerKind.REPORT, {})
        }
    }
}
