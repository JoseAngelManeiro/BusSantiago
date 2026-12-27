package org.galio.bussantiago.features.search

import android.location.Location
import org.galio.bussantiago.core.model.BusStopSearch
import org.galio.bussantiago.core.model.Coordinates
import java.text.Normalizer

class SearchUtils {

  fun filterBusStops(
    busStops: List<BusStopSearch>,
    query: String,
    userLocation: Coordinates? = null
  ): List<BusStopSearch> {
    if (query.isBlank()) return emptyList()

    val normalizedQuery = removeAccents(query.lowercase()).trim()
    val tokens = normalizedQuery.split("\\s+".toRegex())

    val matches = busStops.filter { stop ->
      val searchableText = removeAccents("${stop.code} ${stop.name}".lowercase())
      tokens.all { token -> searchableText.contains(token) }
    }
    if (userLocation == null || matches.size < 2) return matches

    // Compute each distance once. The stable sort keeps the original order for ties.
    val distance = FloatArray(1)
    return matches.map { stop ->
      Location.distanceBetween(
        userLocation.latitude, userLocation.longitude,
        stop.coordinates.latitude, stop.coordinates.longitude,
        distance
      )
      stop to distance[0]
    }.sortedBy { it.second }.map { it.first }
  }

  private fun removeAccents(input: String): String {
    val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
    return normalized.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
  }
}
