package org.galio.bussantiago.features.search

import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import org.galio.bussantiago.R
import org.galio.bussantiago.common.inflate
import org.galio.bussantiago.core.model.BusStopSearch
import org.galio.bussantiago.shared.R as sharedR

internal class SearchSuggestionsAdapter(
  private val items: List<SearchSuggestion>,
  private val onStopClick: (BusStopSearch) -> Unit,
  private val onRemove: (String) -> Unit,
  private val onClear: () -> Unit
) : RecyclerView.Adapter<SearchSuggestionsAdapter.Holder>() {

  class Holder(view: View) : RecyclerView.ViewHolder(view)

  override fun getItemCount() = items.size

  override fun getItemViewType(position: Int) = when (items[position]) {
    is SearchSuggestion.Section -> R.layout.search_section_item
    is SearchSuggestion.Stop -> R.layout.search_stop_item
    SearchSuggestion.ClearHistory -> R.layout.search_clear_history_item
  }

  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(parent.inflate(viewType))

  override fun onBindViewHolder(holder: Holder, position: Int) {
    val view = holder.itemView
    when (val item = items[position]) {
      is SearchSuggestion.Section -> (view as TextView).setText(item.title)
      is SearchSuggestion.Stop -> {
        val stop = item.stop
        view.findViewById<TextView>(sharedR.id.codeTextView).text = stop.code
        view.findViewById<TextView>(sharedR.id.nameTextView).text = stop.name
        view.setOnClickListener { onStopClick(stop) }
        view.findViewById<ImageButton>(R.id.removeRecentButton).apply {
          isVisible = item.recent
          contentDescription = context.getString(R.string.remove_recent_stop, stop.toString())
          setOnClickListener { onRemove(stop.code) }
        }
      }
      SearchSuggestion.ClearHistory -> view.setOnClickListener { onClear() }
    }
  }
}
