package org.galio.bussantiago.common

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import org.galio.bussantiago.core.model.Coordinates
import org.galio.bussantiago.features.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class StopShareTest {

  @Test
  fun `the chooser shares a browsable stop link and an independent Maps fallback`() {
    val context = RuntimeEnvironment.getApplication()
    val name = "Rúa do Vilar / Praza #2? 50% & +"
    val share = requireNotNull(StopShare.create("001", name, Coordinates(42.87, -8.54)))
    val chooser = share.chooser(context)

    assertEquals(Intent.ACTION_CHOOSER, chooser.action)
    val send = requireNotNull(
      IntentCompat.getParcelableExtra(chooser, Intent.EXTRA_INTENT, Intent::class.java)
    )
    assertEquals(Intent.ACTION_SEND, send.action)
    assertEquals("text/plain", send.type)
    val text = requireNotNull(send.getStringExtra(Intent.EXTRA_TEXT))
    assertTrue(text.contains(name))
    assertTrue(text.contains("001"))

    val link = text.lines().single { it.startsWith("intent://") }
    val view = Intent.parseUri(link, Intent.URI_INTENT_SCHEME)
    assertEquals(context.packageName, view.`package`)
    assertEquals("bussantiago", view.data?.scheme)
    assertEquals("times", view.data?.host)
    assertEquals(listOf("001", name), view.data?.pathSegments)
    view.addCategory(Intent.CATEGORY_BROWSABLE)
    assertEquals(MainActivity::class.java.name, view.resolveActivity(context.packageManager)?.className)

    val maps = text.lines().single { it.startsWith("https://") }
    assertEquals(maps, view.getStringExtra("browser_fallback_url"))
    val uri = Uri.parse(maps)
    assertEquals("www.google.com", uri.host)
    assertEquals("/maps/search/", uri.path)
    assertEquals("1", uri.getQueryParameter("api"))
    assertEquals("42.87,-8.54", uri.getQueryParameter("query"))
  }

  @Test
  fun `do not share a missing or invalid location`() {
    listOf(
      Coordinates(0.0, 0.0),
      Coordinates(91.0, 0.0),
      Coordinates(43.0, -181.0),
      Coordinates(Double.NaN, -8.5)
    ).forEach { assertNull(StopShare.create("123", "Parada", it)) }
    assertNull(StopShare.create("", "Parada", Coordinates(42.87, -8.54)))
    assertNull(StopShare.create("123", " ", Coordinates(42.87, -8.54)))
  }
}
