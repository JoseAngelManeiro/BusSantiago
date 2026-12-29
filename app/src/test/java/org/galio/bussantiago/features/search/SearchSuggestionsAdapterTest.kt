package org.galio.bussantiago.features.search

import android.app.Application
import android.view.View
import android.widget.FrameLayout
import org.galio.bussantiago.R
import org.galio.bussantiago.core.model.BusStopSearch
import org.galio.bussantiago.core.model.Coordinates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SearchSuggestionsAdapterTest {

  @Test
  fun `recent actions never remove or open a favorite when the row is recycled`() {
    val context = RuntimeEnvironment.getApplication()
    context.setTheme(R.style.AppTheme)
    val parent = FrameLayout(context)
    val recent = BusStopSearch(8, "8", "Parque", null, Coordinates(42.0, -8.0), emptyList())
    val favorite = recent.copy(code = "9", id = 9)
    var opened: BusStopSearch? = null
    var removed: String? = null
    var cleared = false
    val adapter = SearchSuggestionsAdapter(
      listOf(
        SearchSuggestion.Stop(recent, recent = true),
        SearchSuggestion.Stop(favorite),
        SearchSuggestion.ClearHistory
      ),
      { opened = it }, { removed = it }, { cleared = true }
    )
    val row = adapter.onCreateViewHolder(parent, adapter.getItemViewType(0))
    adapter.onBindViewHolder(row, 0)
    val remove = row.itemView.findViewById<View>(R.id.removeRecentButton)
    assertEquals(View.VISIBLE, remove.visibility)
    assertEquals(context.getString(R.string.remove_recent_stop, recent.toString()), remove.contentDescription)
    remove.performClick()
    assertEquals(recent.code, removed)
    assertNull(opened)
    row.itemView.performClick()
    assertEquals(recent, opened)

    adapter.onBindViewHolder(row, 1)
    assertEquals(View.GONE, remove.visibility)
    row.itemView.performClick()
    assertEquals(favorite, opened)

    val clearButton = adapter.onCreateViewHolder(parent, adapter.getItemViewType(2))
    adapter.onBindViewHolder(clearButton, 2)
    clearButton.itemView.performClick()
    assertEquals(true, cleared)
  }
}
