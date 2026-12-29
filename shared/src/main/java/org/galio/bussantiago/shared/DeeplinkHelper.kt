package org.galio.bussantiago.shared

import android.content.Context
import android.net.Uri

object DeeplinkHelper {

  fun getTimesDeeplink(context: Context, code: String, name: String): String {
    val scheme = context.getString(R.string.app_scheme)
    val host = context.getString(R.string.times_host)
    return Uri.Builder()
      .scheme(scheme)
      .authority(host)
      .appendPath(code)
      .appendPath(name)
      .build()
      .toString()
  }
}
