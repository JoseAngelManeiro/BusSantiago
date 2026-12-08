package org.galio.bussantiago.features.favorites

import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.galio.bussantiago.R
import org.galio.bussantiago.common.inflate
import org.galio.bussantiago.core.model.BusStopFavorite

sealed class FavoriteRow {
  abstract val favorite: BusStopFavorite

  data class Content(override val favorite: BusStopFavorite) : FavoriteRow()
  data class Undo(override val favorite: BusStopFavorite) : FavoriteRow()
}

class BusStopFavoritesAdapter(
  private val items: List<FavoriteRow>,
  private val onUndoButtonListener: (BusStopFavorite) -> Unit,
  private val onFavoriteClickListener: (BusStopFavorite) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

  companion object {
    private const val VIEW_TYPE_CONTENT = 0
    private const val VIEW_TYPE_UNDO = 1
  }

  override fun getItemViewType(position: Int): Int {
    return when (items[position]) {
      is FavoriteRow.Content -> VIEW_TYPE_CONTENT
      is FavoriteRow.Undo -> VIEW_TYPE_UNDO
    }
  }

  override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
    return if (viewType == VIEW_TYPE_UNDO) {
      val itemViewHolder = parent.inflate(R.layout.busstop_favorite_undo_item)
      UndoViewHolder(itemViewHolder)
    } else {
      val itemViewHolder = parent.inflate(R.layout.busstop_favorite_item)
      ContentViewHolder(itemViewHolder)
    }
  }

  override fun getItemCount() = items.size

  override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
    when (val row = items[position]) {
      is FavoriteRow.Content -> (holder as ContentViewHolder).bind(row.favorite)
      is FavoriteRow.Undo -> (holder as UndoViewHolder).bind(row.favorite)
    }
  }

  inner class ContentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val codeView: TextView = itemView.findViewById(R.id.codeTextView)
    private val nameView: TextView = itemView.findViewById(R.id.nameTextView)

    init {
      itemView.setOnClickListener {
        (items[adapterPosition] as? FavoriteRow.Content)?.let {
          onFavoriteClickListener(it.favorite)
        }
      }
    }

    fun bind(busStopFavorite: BusStopFavorite) {
      codeView.text = busStopFavorite.code
      nameView.text = busStopFavorite.name
    }
  }

  inner class UndoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val undoButton: TextView = itemView.findViewById(R.id.undoButton)

    fun bind(busStopFavorite: BusStopFavorite) {
      undoButton.setOnClickListener {
        onUndoButtonListener.invoke(busStopFavorite)
      }
    }
  }

  fun isItemSwipable(position: Int): Boolean {
    return position in items.indices && items[position] is FavoriteRow.Content
  }

  fun getItem(position: Int): BusStopFavorite? {
    if (position !in items.indices) return null
    return items[position].favorite
  }
}
