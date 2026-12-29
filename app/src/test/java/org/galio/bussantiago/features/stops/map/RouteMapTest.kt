package org.galio.bussantiago.features.stops.map

import android.app.Application
import android.graphics.Color
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import org.galio.bussantiago.core.model.Coordinates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mockStatic
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class RouteMapTest {

  private val map = mock<GoogleMap>()
  private val arrow = mock<BitmapDescriptor>()
  private val a = BusStopMapModel("A", "First", Coordinates(0.0, 0.0))
  private val b = BusStopMapModel("B", "Second", Coordinates(0.0, 0.02))
  private val c = BusStopMapModel("C", "Third", Coordinates(0.02, 0.02))

  @Test
  fun `return route follows its own stop order with the line color and distinct endpoints`() {
    val origin = mock<BitmapDescriptor>()
    val intermediate = mock<BitmapDescriptor>()
    val destination = mock<BitmapDescriptor>()
    mockStatic(BitmapDescriptorFactory::class.java).use { icons ->
      icons.`when`<BitmapDescriptor> {
        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
      }.thenReturn(origin)
      icons.`when`<BitmapDescriptor> {
        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
      }.thenReturn(intermediate)
      icons.`when`<BitmapDescriptor> {
        BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)
      }.thenReturn(destination)
      map.drawRoute(LineMapModel("#753ABC", "VUELTA", listOf(c, b, a)), arrow)
    }

    val line = argumentCaptor<PolylineOptions>()
    verify(map).addPolyline(line.capture())
    assertEquals(Color.rgb(117, 58, 188), line.firstValue.color)
    assertEquals(listOf(c.position, b.position, a.position), line.firstValue.points)

    val markers = argumentCaptor<MarkerOptions>()
    verify(map, times(5)).addMarker(markers.capture())
    val (arrows, stops) = markers.allValues.partition { it.icon == arrow }
    assertEquals(listOf(origin, intermediate, destination), stops.map { it.icon })
    assertEquals(listOf("C", "B", "A"), stops.map { it.title })
    assertEquals(listOf("Third", "Second", "First"), stops.map { it.snippet })
    assertEquals(LatLng(0.01, 0.02), arrows.first().position)
    assertEquals(180f, arrows.first().rotation, 0.01f)
    assertEquals(270f, (arrows.last().rotation + 360f) % 360f, 0.01f)
    assertTrue(arrows.all { it.isFlat && it.zIndex < 0 && it.title == "VUELTA" })
    assertNull(arrows.first().snippet)
  }

  @Test
  fun `repeated coordinates keep their stops without a directionless arrow`() {
    mockStatic(BitmapDescriptorFactory::class.java).use {
      map.drawRoute(LineMapModel("#123456", "IDA", listOf(a, a.copy(code = "D"), b)), arrow)
    }
    val markers = argumentCaptor<MarkerOptions>()
    verify(map, times(4)).addMarker(markers.capture())
    assertEquals(90f, markers.allValues.single { it.icon == arrow }.rotation, 0.01f)
  }

  @Test
  fun `malformed style falls back to the default polyline color`() {
    mockStatic(BitmapDescriptorFactory::class.java).use {
      map.drawRoute(LineMapModel("invalid", "IDA", listOf(a, b)), arrow)
    }
    val line = argumentCaptor<PolylineOptions>()
    verify(map).addPolyline(line.capture())
    assertEquals(PolylineOptions().color, line.firstValue.color)
  }

  @Test
  fun `empty and single-stop routes have no segments`() {
    mockStatic(BitmapDescriptorFactory::class.java).use {
      map.drawRoute(LineMapModel("#123456", "IDA", emptyList()), arrow)
      map.drawRoute(LineMapModel("#123456", "IDA", listOf(a)), arrow)
    }
    verify(map, times(2)).clear()
    verify(map).addMarker(any())
    verify(map, never()).addPolyline(any())
  }
}
