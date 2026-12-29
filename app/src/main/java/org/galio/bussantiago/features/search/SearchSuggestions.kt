package org.galio.bussantiago.features.search

import androidx.annotation.StringRes
import org.galio.bussantiago.R
import org.galio.bussantiago.core.model.BusStopFavorite
import org.galio.bussantiago.core.model.BusStopSearch

internal sealed interface SearchSuggestion {
  data class Section(@StringRes val title: Int) : SearchSuggestion
  data class Stop(val stop: BusStopSearch, val recent: Boolean = false) : SearchSuggestion
  data object ClearHistory : SearchSuggestion
}

internal fun searchSuggestions(
  stops: List<BusStopSearch>,
  favorites: List<BusStopFavorite>,
  recentCodes: List<String>
): List<SearchSuggestion> = buildList {
  // Resolve codes against the current map data so renamed or retired stops cannot go stale.
  val byCode = stops.associateBy { it.code }
  val favoriteCodes = favorites.map { it.code }.toSet()
  val favoriteStops = favoriteCodes.mapNotNull(byCode::get)
  val recentStops = recentCodes.filterNot(favoriteCodes::contains).mapNotNull(byCode::get)

  if (favoriteStops.isNotEmpty()) {
    add(SearchSuggestion.Section(R.string.favorites))
    favoriteStops.forEach { add(SearchSuggestion.Stop(it)) }
  }
  if (recentStops.isNotEmpty()) {
    add(SearchSuggestion.Section(R.string.recent_stops))
    recentStops.forEach { add(SearchSuggestion.Stop(it, recent = true)) }
  }
  // The user can still clear history when every recent stop is also a favorite.
  if (recentCodes.isNotEmpty()) add(SearchSuggestion.ClearHistory)
}
