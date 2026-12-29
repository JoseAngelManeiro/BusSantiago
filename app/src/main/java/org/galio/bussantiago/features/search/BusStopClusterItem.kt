package org.galio.bussantiago.features.search

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem
import org.galio.bussantiago.core.model.BusStopSearch

internal data class BusStopClusterItem(val stop: BusStopSearch) : ClusterItem {
  private val point = LatLng(stop.coordinates.latitude, stop.coordinates.longitude)

  override fun getPosition(): LatLng = point
  override fun getTitle(): String = stop.code
  override fun getSnippet(): String = stop.name
  override fun getZIndex(): Float? = null
}
