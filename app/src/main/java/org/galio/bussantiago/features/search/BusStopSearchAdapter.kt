package org.galio.bussantiago.features.search

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView
import org.galio.bussantiago.R
import org.galio.bussantiago.core.model.BusStopSearch
import org.galio.bussantiago.core.model.Coordinates

class BusStopSearchAdapter(
  context: Context,
  private val busStops: List<BusStopSearch>,
  private val searchUtils: SearchUtils,
  @Volatile internal var userLocation: Coordinates? = null
) : ArrayAdapter<BusStopSearch>(context, 0) {

  override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
    val view = convertView ?: LayoutInflater.from(context)
      .inflate(R.layout.busstop_favorite_item, parent, false)

    getItem(position)?.let { busStop ->
      view.findViewById<TextView>(R.id.codeTextView).apply {
        text = busStop.code
      }
      view.findViewById<TextView>(R.id.nameTextView).apply {
        text = busStop.name
      }
    }

    return view
  }

  override fun getFilter(): Filter = suggestionsFilter

  // Keep typed queries and location updates on the same filter worker.
  private val suggestionsFilter = object : Filter() {
    override fun performFiltering(constraint: CharSequence?): FilterResults {
      val query = constraint?.toString().orEmpty()
      val matches = searchUtils.filterBusStops(busStops, query, userLocation)
      return FilterResults().apply {
        values = matches
        count = matches.size
      }
    }

    override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
      setNotifyOnChange(false)
      clear()
      val matches = (results?.values as? List<*>)?.filterIsInstance<BusStopSearch>()
      if (matches != null) addAll(matches)
      notifyDataSetChanged()
    }
  }
}
