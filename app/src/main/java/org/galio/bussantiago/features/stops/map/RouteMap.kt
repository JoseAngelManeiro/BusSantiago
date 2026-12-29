package org.galio.bussantiago.features.stops.map

import android.graphics.Color
import android.location.Location
import androidx.core.graphics.toColorInt
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions

internal val BusStopMapModel.position: LatLng
  get() = LatLng(coordinates.latitude, coordinates.longitude)

internal fun GoogleMap.drawRoute(route: LineMapModel, arrow: BitmapDescriptor) {
  clear()
  val stops = route.busStopMapModels
  val points = stops.map { it.position }
  stops.forEachIndexed { index, stop ->
    val hue = when (index) {
      0 -> BitmapDescriptorFactory.HUE_GREEN
      stops.lastIndex -> BitmapDescriptorFactory.HUE_BLUE
      else -> BitmapDescriptorFactory.HUE_RED
    }
    addMarker(
      MarkerOptions()
        .position(points[index])
        .title(stop.code)
        .snippet(stop.name)
        .icon(BitmapDescriptorFactory.defaultMarker(hue))
    )
  }

  if (points.size < 2) return
  val color = runCatching { route.lineStyle.trim().toColorInt() }.getOrDefault(Color.BLACK)
  addPolyline(PolylineOptions().addAll(points).color(color))

  // The stops are already in travel order for each direction, including VUELTA.
  val distanceAndBearing = FloatArray(2)
  for (i in 1 until points.size) {
    val from = points[i - 1]
    val to = points[i]
    if (from == to) continue

    Location.distanceBetween(
      from.latitude, from.longitude, to.latitude, to.longitude, distanceAndBearing
    )
    val midpoint = LatLng(
      (from.latitude + to.latitude) / 2,
      (from.longitude + to.longitude) / 2
    )
    addMarker(
      MarkerOptions()
        .position(midpoint)
        .icon(arrow)
        .title(route.direction)
        .anchor(0.5f, 0.5f)
        .flat(true)
        .rotation(distanceAndBearing[1])
        .zIndex(-1f) // Keep stop pins above the arrows.
    )
  }
}
