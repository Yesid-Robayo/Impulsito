package io.github.yesidrobayo.shopledger.ui.community

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.yesidrobayo.shopledger.R
import io.github.yesidrobayo.shopledger.ui.privacy.isOpenableLink
import io.github.yesidrobayo.shopledger.ui.rescue.SupportInfoContent
import io.github.yesidrobayo.shopledger.ui.rescue.SupportLine
import io.github.yesidrobayo.shopledger.ui.theme.PreviewTheme
import java.net.URI
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * El cartel de Discord: un botón entero con su título y su línea, la invitación que abre, y
 * `Reportar en Discord` en la hoja de soporte, que dice cuando ninguna app pudo abrir el enlace.
 */
@RunWith(AndroidJUnit4::class)
class DiscordBannerTest {
    @get:Rule
    val compose = createComposeRule()

    private val resources = InstrumentationRegistry.getInstrumentation().targetContext.resources

    private fun text(id: Int) = resources.getString(id)

    @Test
    fun theInviteIsAnHttpsLinkToTheServer() {
        val invite = text(R.string.community_invite_url)

        assertTrue(isOpenableLink(invite))
        assertEquals("discord.gg", URI(invite).host)
    }

    @Test
    fun theWholeBannerIsOneButtonWithItsTitleAndLine() {
        var taps = 0
        compose.setContent {
            PreviewTheme { DiscordBanner(DiscordBannerKind.JOIN, { taps++ }) }
        }

        compose.onNodeWithText(text(R.string.community_join_title))
            .assertHasClickAction()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        compose.onNodeWithText(text(R.string.community_join_summary), substring = true)
            .performClick()

        assertEquals(1, taps)
    }

    @Test
    fun reportingWithoutABrowserSaysSoInTheSheet() {
        var reports = 0
        compose.setContent {
            PreviewTheme {
                SupportInfoContent(
                    listOf(SupportLine(text(R.string.support_field_android), "16 (36)")),
                    onReport = {
                        reports++
                        false
                    },
                )
            }
        }
        compose.onNodeWithText(text(R.string.transparency_no_browser)).assertDoesNotExist()

        compose.onNodeWithText(text(R.string.community_report_title)).performClick()

        assertEquals(1, reports)
        compose.onNodeWithText(text(R.string.transparency_no_browser)).assertExists()
    }

    @Test
    fun withoutAReportActionTheSheetHasNoBanner() {
        compose.setContent {
            PreviewTheme {
                SupportInfoContent(listOf(SupportLine(text(R.string.support_field_android), "16")))
            }
        }

        compose.onNodeWithText(text(R.string.community_report_title)).assertDoesNotExist()
    }
}
