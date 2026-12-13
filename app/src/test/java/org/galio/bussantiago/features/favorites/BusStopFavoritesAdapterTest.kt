package org.galio.bussantiago.features.favorites

import org.galio.bussantiago.core.model.BusStopFavorite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.stopKoin
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BusStopFavoritesAdapterTest {

  private val item1 = BusStopFavorite("1", "Stop 1")
  private val item2 = BusStopFavorite("2", "Stop 2")

  @Before
  fun setUp() {
    // ensure a clean state for each test
    stopKoin()
  }

  private fun createAdapter(vararg rows: FavoriteRow) =
    BusStopFavoritesAdapter(rows.toList(), {}, {})

  @Test
  fun `getItemCount returns correct size`() {
    val adapter = createAdapter(FavoriteRow.Content(item1), FavoriteRow.Undo(item2))

    assertEquals(2, adapter.itemCount)
  }

  @Test
  fun `getItem returns correct favorite for valid position`() {
    val adapter = createAdapter(FavoriteRow.Content(item1), FavoriteRow.Undo(item2))

    assertEquals(item1, adapter.getItem(0))
    assertEquals(item2, adapter.getItem(1))
  }

  @Test
  fun `getItem returns null for invalid position`() {
    val adapter = createAdapter(FavoriteRow.Content(item1))

    assertNull(adapter.getItem(-1))
    assertNull(adapter.getItem(1))
  }

  @Test
  fun `only content rows are swipable`() {
    val adapter = createAdapter(FavoriteRow.Content(item1), FavoriteRow.Undo(item2))

    assertTrue(adapter.isItemSwipable(0))
    assertFalse(adapter.isItemSwipable(1))
  }

  @Test
  fun `isItemSwipable returns false for invalid position`() {
    val adapter = createAdapter(FavoriteRow.Content(item1))

    assertFalse(adapter.isItemSwipable(-1))
    assertFalse(adapter.isItemSwipable(1))
  }

  @Test
  fun `getItemViewType differs between content and undo rows`() {
    val adapter = createAdapter(FavoriteRow.Content(item1), FavoriteRow.Undo(item2))

    assertTrue(adapter.getItemViewType(0) != adapter.getItemViewType(1))
  }
}
