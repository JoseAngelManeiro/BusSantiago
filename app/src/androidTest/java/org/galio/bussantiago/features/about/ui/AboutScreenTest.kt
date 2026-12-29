package org.galio.bussantiago.features.about.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.galio.bussantiago.R
import org.galio.bussantiago.common.BusSantiagoTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AboutScreenTest {

  @get:Rule
  val composeRule = createComposeRule()

  private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

  @Test
  fun privacyPolicyCanBeScrolledWhileBackStaysAvailable() {
    var dismissed = false
    composeRule.setContent {
      BusSantiagoTheme {
        AboutScreen(onBack = { dismissed = true })
      }
    }

    composeRule.onNodeWithText(context.getString(R.string.app_version)).performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText(context.getString(R.string.privacy_policy_permission_description))
      .performScrollTo()
      .assertIsDisplayed()
    val back = context.getString(androidx.appcompat.R.string.abc_action_bar_up_description)
    composeRule.onNodeWithContentDescription(back).assertIsDisplayed().performClick()
    composeRule.runOnIdle { assertTrue(dismissed) }
  }

  @Test
  fun authorEmailOpensAMailLink() {
    var opened: String? = null
    val handler = object : UriHandler {
      override fun openUri(uri: String) {
        opened = uri
      }
    }
    composeRule.setContent {
      BusSantiagoTheme {
        CompositionLocalProvider(LocalUriHandler provides handler) {
          AboutScreen(onBack = {})
        }
      }
    }

    val email = context.getString(R.string.author_email)
    composeRule.onNodeWithText(email).performScrollTo().performTouchInput { click() }
    composeRule.runOnIdle { assertEquals("mailto:$email", opened) }
  }
}
