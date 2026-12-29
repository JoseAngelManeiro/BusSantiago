package org.galio.bussantiago.features.about.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ContentAlpha
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.galio.bussantiago.R
import org.galio.bussantiago.common.BusSantiagoTheme
import org.galio.bussantiago.shared.R as sharedR

@Composable
internal fun AboutScreen(onBack: () -> Unit) {
  val defaultMargin = dimensionResource(sharedR.dimen.default_margin)
  val nameSize = with(LocalDensity.current) { dimensionResource(sharedR.dimen.small_text_size).toSp() }
  val bodySize = with(LocalDensity.current) { dimensionResource(sharedR.dimen.extra_small_text_size).toSp() }
  val appName = stringResource(R.string.app_name)
  val bodyStyle = TextStyle(
    color = MaterialTheme.colors.onSurface.copy(alpha = ContentAlpha.medium),
    fontSize = bodySize,
    platformStyle = PlatformTextStyle(includeFontPadding = true)
  )

  Column(modifier = Modifier.fillMaxSize()) {
    TopAppBar(
      title = { Text(stringResource(R.string.about)) },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(
            painter = painterResource(R.drawable.ic_back_button),
            contentDescription = stringResource(androidx.appcompat.R.string.abc_action_bar_up_description)
          )
        }
      },
      elevation = 0.dp
    )

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(dimensionResource(sharedR.dimen.default_padding)),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Image(
        painter = painterResource(R.drawable.ic_app),
        contentDescription = appName,
        modifier = Modifier.size(64.dp)
      )
      CompositionLocalProvider(LocalTextStyle provides bodyStyle) {
        Text(
          text = appName,
          modifier = Modifier.padding(top = defaultMargin),
          fontSize = nameSize,
          fontWeight = FontWeight.Bold
        )
        Text(stringResource(R.string.app_version))
        AboutInfoBox(
          title = stringResource(R.string.author),
          modifier = Modifier.padding(top = dimensionResource(sharedR.dimen.large_margin))
        ) {
          Text(stringResource(R.string.author_name))
          val email = stringResource(R.string.author_email)
          val style = SpanStyle(color = MaterialTheme.colors.secondary, textDecoration = TextDecoration.Underline)
          Text(buildAnnotatedString {
            withLink(LinkAnnotation.Url("mailto:$email", TextLinkStyles(style))) { append(email) }
          })
        }
        AboutInfoBox(
          title = stringResource(R.string.privacy_policy),
          modifier = Modifier.padding(top = defaultMargin)
        ) {
          Text(stringResource(R.string.privacy_policy_description))
          Text(stringResource(R.string.privacy_policy_user_data_label))
          Text(stringResource(R.string.privacy_policy_user_data_description))
          Text(stringResource(R.string.privacy_policy_permission_label))
          Text(stringResource(R.string.privacy_policy_permission_description))
        }
      }
    }
  }
}

@Composable
private fun AboutInfoBox(
  title: String,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(5.dp),
    color = colorResource(R.color.about_info_background),
    border = BorderStroke(1.dp, colorResource(R.color.about_info_border))
  ) {
    Column(
      modifier = Modifier.padding(dimensionResource(sharedR.dimen.small_padding)),
      verticalArrangement = Arrangement.spacedBy(dimensionResource(sharedR.dimen.small_margin))
    ) {
      Text(
        text = title.uppercase(LocalConfiguration.current.locales[0]),
        fontWeight = FontWeight.Bold,
        modifier = Modifier.semantics { heading() }
      )
      content()
    }
  }
}

@Preview(showBackground = true)
@Composable
private fun AboutScreenPreview() {
  BusSantiagoTheme {
    AboutScreen(onBack = {})
  }
}
