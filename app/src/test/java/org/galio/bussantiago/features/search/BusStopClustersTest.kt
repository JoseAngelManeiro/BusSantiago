package org.galio.bussantiago.features.search

import android.app.Application
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.clustering.algo.NonHierarchicalDistanceBasedAlgorithm
import org.galio.bussantiago.core.model.BusStopSearch
import org.galio.bussantiago.core.model.Coordinates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mockStatic
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.spy
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class BusStopClustersTest {

  private fun item(id: Int) = BusStopClusterItem(
    BusStopSearch(id, "S$id", "Stop $id", null, Coordinates(0.0, id * 0.001), emptyList())
  )

  private fun renderer() = BusStopRenderer(RuntimeEnvironment.getApplication(), mock(), mock())

  @Test
  fun `nearby stops display their exact count and separate on zoom`() {
    val stops = (1..12).map(::item)
    val algorithm = NonHierarchicalDistanceBasedAlgorithm<BusStopClusterItem>()
    algorithm.addItems(stops)
    val cluster = algorithm.getClusters(11f).single()
    val renderer = renderer()

    assertEquals(2, renderer.minClusterSize)
    assertEquals("12", renderer.getClusterText(renderer.getBucket(cluster)))
    val individual = algorithm.getClusters(18f).map { it.items.single() }
    assertEquals(stops.toSet(), individual.toSet())
    assertEquals(LatLng(0.0, 0.001), stops.first().position)
    assertEquals("S1", stops.first().title)
    assertEquals("Stop 1", stops.first().snippet)
  }

  @Test
  fun `refresh replaces stops and individual clicks open details once`() {
    val manager = mock<ClusterManager<BusStopClusterItem>>()
    val map = mock<GoogleMap>()
    val clicks = mutableListOf<BusStopSearch>()
    val layer = BusStopClusters(RuntimeEnvironment.getApplication(), map, { clicks.add(it) }, manager)
    val listener = argumentCaptor<ClusterManager.OnClusterItemClickListener<BusStopClusterItem>>()
    verify(manager).setOnClusterItemClickListener(listener.capture())
    verify(map).setOnCameraIdleListener(manager)

    val chosen = item(2)
    layer.setStops(listOf(item(1).stop, chosen.stop))
    layer.setStops(listOf(chosen.stop))
    verify(manager, times(2)).clearItems()
    verify(manager, times(2)).cluster()
    assertTrue(listener.firstValue.onClusterItemClick(chosen))
    assertEquals(listOf(chosen.stop), clicks)

    layer.dispose()
    verify(map).setOnCameraIdleListener(null)
    verify(manager).setOnClusterItemClickListener(null)
  }

  @Test
  fun `a stop selected inside a cluster is highlighted when rendered and reset on the next click`() {
    val renderer = spy(renderer())
    val previous = item(1)
    val next = item(2)
    val firstMarker = mock<Marker>()
    val secondMarker = mock<Marker>()
    val red = mock<BitmapDescriptor>()
    val azure = mock<BitmapDescriptor>()

    mockStatic(BitmapDescriptorFactory::class.java).use { icons ->
      icons.`when`<BitmapDescriptor> {
        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
      }.thenReturn(red)
      icons.`when`<BitmapDescriptor> {
        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
      }.thenReturn(azure)

      renderer.selectedItem = previous
      renderer.onClusterItemRendered(previous, firstMarker)
      verify(firstMarker).setIcon(azure)

      doReturn(firstMarker).whenever(renderer).getMarker(previous)
      doReturn(secondMarker).whenever(renderer).getMarker(next)
      renderer.selectedItem = next
      verify(firstMarker).setIcon(red)
      verify(secondMarker).setIcon(azure)
    }
  }
}
