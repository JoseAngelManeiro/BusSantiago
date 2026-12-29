package org.galio.bussantiago.common

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import org.galio.bussantiago.R
import org.galio.bussantiago.core.model.Coordinates
import org.galio.bussantiago.shared.DeeplinkHelper

internal class StopShare private constructor(
  private val code: String,
  private val name: String,
  private val coordinates: Coordinates
) {
  fun chooser(context: Context): Intent {
    val maps = "https://www.google.com/maps/search/".toUri().buildUpon()
      .appendQueryParameter("api", "1")
      .appendQueryParameter("query", "${coordinates.latitude},${coordinates.longitude}")
      .build()
    val stop = DeeplinkHelper.getTimesDeeplink(context, code, name)
    val link = Intent(Intent.ACTION_VIEW, stop.toUri())
      .setPackage(context.packageName)
      .putExtra("browser_fallback_url", maps.toString())
      .toUri(Intent.URI_INTENT_SCHEME)

    // Some messaging apps only make HTTPS links clickable.
    val text = context.getString(R.string.share_stop_text, name, code, link, maps)
    val send = Intent(Intent.ACTION_SEND)
      .setType("text/plain")
      .putExtra(Intent.EXTRA_TEXT, text)
    return Intent.createChooser(send, context.getString(R.string.share_stop))
  }

  companion object {
    fun create(code: String, name: String, coordinates: Coordinates): StopShare? {
      if (code.isBlank() || name.isBlank()) return null
      if (coordinates.latitude !in -90.0..90.0 || coordinates.longitude !in -180.0..180.0) return null
      if (coordinates.latitude == 0.0 && coordinates.longitude == 0.0) return null
      return StopShare(code, name, coordinates)
    }
  }
}
