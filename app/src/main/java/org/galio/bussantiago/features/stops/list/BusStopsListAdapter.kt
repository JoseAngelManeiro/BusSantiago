package org.galio.bussantiago.features.stops.list

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.galio.bussantiago.common.inflate
import org.galio.bussantiago.common.model.BusStopModel
import org.galio.bussantiago.shared.R as sharedR

class BusStopsListAdapter(
  private val items: List<BusStopModel>,
  private val listener: (BusStopModel) -> Unit
) : RecyclerView.Adapter<BusStopsListAdapter.ItemViewHolder>() {

  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
    val itemViewHolder = parent.inflate(sharedR.layout.busstop_item)
    return ItemViewHolder(itemViewHolder)
  }

  override fun getItemCount() = items.size

  override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
    holder.bind(items[position])
  }

  inner class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val codeView: TextView = itemView.findViewById(sharedR.id.codeTextView)
    private val nameView: TextView = itemView.findViewById(sharedR.id.nameTextView)

    init {
      itemView.setOnClickListener {
        listener(items[adapterPosition])
      }
    }

    fun bind(busStopModel: BusStopModel) {
      codeView.text = busStopModel.code
      nameView.text = busStopModel.name
    }
  }
}
