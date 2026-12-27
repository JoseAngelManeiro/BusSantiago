package org.galio.bussantiago.features.search

import android.app.Application
import org.galio.bussantiago.core.model.BusStopSearch
import org.galio.bussantiago.core.model.Coordinates
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class BusStopSearchAdapterTest {

  private val north = BusStopSearch(
    1, "101", "Estación Norte", null, Coordinates(42.88, -8.54), emptyList()
  )
  private val east = north.copy(
    id = 2, code = "102", name = "Estación Leste", coordinates = Coordinates(42.87, -8.528)
  )
  private val other = north.copy(
    id = 3, code = "103", name = "Praza", coordinates = Coordinates(42.87, -8.54)
  )
  private val stops = arrayListOf(north, east, other)
  private val adapter = BusStopSearchAdapter(
    RuntimeEnvironment.getApplication(), stops, SearchUtils()
  )

  @Test
  fun `filtering without location keeps the original order and leaves map data intact`() {
    adapter.filter.filter("estacion")

    assertEquals(listOf(north, east), suggestions())
    assertEquals(listOf(north, east, other), stops)
  }

  @Test
  fun `sorts only matches using ground distance and preserves the order of ties`() {
    // At Santiago's latitude, 0.012 degrees east is closer than 0.010 degrees north.
    val sameDistance = east.copy(id = 4, code = "104")
    val nearby = BusStopSearchAdapter(
      RuntimeEnvironment.getApplication(), listOf(north, east, other, sameDistance),
      SearchUtils(), other.coordinates
    )

    nearby.filter.filter("estacion 10")

    assertEquals(listOf(east, sameDistance, north), suggestions(nearby))
  }

  @Test
  fun `a late location reorders the query and losing it restores the original order`() {
    val filter = adapter.filter
    filter.filter("estacion")
    assertEquals(listOf(north, east), suggestions())

    adapter.userLocation = east.coordinates
    filter.filter("estacion")
    assertEquals(listOf(east, north), suggestions())

    adapter.userLocation = null
    filter.filter("estacion")
    assertEquals(listOf(north, east), suggestions())
  }

  @Test
  fun `clearing a query with location available leaves no suggestions`() {
    adapter.userLocation = east.coordinates
    adapter.filter.filter("estacion")
    adapter.filter.filter(null)

    assertEquals(0, adapter.count)
  }

  private fun suggestions(source: BusStopSearchAdapter = adapter) =
    (0 until source.count).map { source.getItem(it) }
}
