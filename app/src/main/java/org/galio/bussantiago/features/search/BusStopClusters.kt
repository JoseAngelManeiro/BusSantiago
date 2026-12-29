package org.galio.bussantiago.features.search

import android.content.Context
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.maps.android.clustering.Cluster
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.view.DefaultClusterRenderer
import org.galio.bussantiago.core.model.BusStopSearch
import kotlin.math.roundToInt

internal class BusStopClusters(
  context: Context,
  private val map: GoogleMap,
  onStopClick: (BusStopSearch) -> Unit,
  private val manager: ClusterManager<BusStopClusterItem> = ClusterManager(context, map)
) {
  private val renderer = BusStopRenderer(context, map, manager)
  private var items = emptyMap<Int, BusStopClusterItem>()

  init {
    val padding = (48 * context.resources.displayMetrics.density).roundToInt()
    manager.renderer = renderer
    manager.setOnClusterClickListener { cluster ->
      val bounds = LatLngBounds.builder()
      cluster.items.forEach { bounds.include(it.position) }
      map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), padding))
      true
    }
    manager.setOnClusterItemClickListener { item ->
      renderer.selectedItem = item
      onStopClick(item.stop)
      true
    }
    // ClusterManager's MarkerManager registers the map's marker click listener.
    map.setOnCameraIdleListener(manager)
  }

  fun setStops(stops: List<BusStopSearch>) {
    items = stops.associate { it.id to BusStopClusterItem(it) }
    renderer.selectedItem = renderer.selectedItem?.let { items[it.stop.id] }
    manager.clearItems()
    manager.addItems(items.values)
    manager.cluster()
  }

  fun select(stop: BusStopSearch) {
    renderer.selectedItem = items[stop.id]
  }

  fun dispose() {
    map.setOnCameraIdleListener(null)
    manager.setOnClusterItemClickListener(null)
    manager.setOnClusterClickListener(null)
    manager.clearItems()
  }
}

internal class BusStopRenderer(
  context: Context,
  map: GoogleMap,
  manager: ClusterManager<BusStopClusterItem>
) : DefaultClusterRenderer<BusStopClusterItem>(context, map, manager) {

  private val regularIcon by lazy {
    BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
  }
  private val selectedIcon by lazy {
    BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
  }

  var selectedItem: BusStopClusterItem? = null
    set(value) {
      if (field == value) return
      field?.let { getMarker(it)?.setIcon(regularIcon) }
      field = value
      value?.let { getMarker(it)?.setIcon(selectedIcon) }
    }

  init {
    minClusterSize = 2
  }

  // Use the exact number of stops, including when the default label would be "10+".
  public override fun getBucket(cluster: Cluster<BusStopClusterItem>): Int = cluster.size

  public override fun getClusterText(bucket: Int): String = bucket.toString()

  public override fun onClusterItemRendered(item: BusStopClusterItem, marker: Marker) {
    // A selected stop may be hidden in a cluster until the camera zooms in.
    if (item == selectedItem) marker.setIcon(selectedIcon)
  }
}
