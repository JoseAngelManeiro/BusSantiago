package org.galio.bussantiago.features.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.galio.bussantiago.common.BaseViewModel
import org.galio.bussantiago.common.Resource
import org.galio.bussantiago.common.SingleLiveEvent
import org.galio.bussantiago.common.model.BusStopModel
import org.galio.bussantiago.core.GetBusStopFavorites
import org.galio.bussantiago.core.RemoveBusStopFavorite
import org.galio.bussantiago.core.model.BusStopFavorite
import org.galio.bussantiago.executor.UseCaseExecutor
import org.galio.bussantiago.framework.analytics.AnalyticsEvents
import org.galio.bussantiago.framework.analytics.AnalyticsParams
import org.galio.bussantiago.framework.analytics.AnalyticsTracker
import org.galio.bussantiago.framework.analytics.Screens
import org.galio.bussantiago.navigation.NavScreen

class FavoritesViewModel(
  private val executor: UseCaseExecutor,
  private val getBusStopFavorites: GetBusStopFavorites,
  private val removeBusStopFavoriteUseCase: RemoveBusStopFavorite,
  private val analyticsTracker: AnalyticsTracker
) : BaseViewModel(executor) {

  private val _favoriteModels = MutableLiveData<Resource<List<FavoriteRow>>>()
  private val _navigationEvent = SingleLiveEvent<NavScreen>()

  val favoriteModels: LiveData<Resource<List<FavoriteRow>>>
    get() = _favoriteModels

  val navigationEvent: LiveData<NavScreen>
    get() = _navigationEvent

  private val pendingDeletions = mutableMapOf<BusStopFavorite, Job>()

  fun init() {
    analyticsTracker.trackScreen(Screens.FAVORITES)

    executor(
      useCase = { getBusStopFavorites() },
      onSuccess = { busStopFavorites ->
        _favoriteModels.value = Resource.success(
          busStopFavorites.map {
            FavoriteRow.Content(favorite = it)
          }
        )
      },
      onError = {
        _favoriteModels.value = Resource.error(it)
      }
    )
  }

  fun onBusStopFavoriteClick(busStopFavorite: BusStopFavorite) {
    analyticsTracker.trackEvent(
      AnalyticsEvents.SELECT_STOP,
      mapOf(
        AnalyticsParams.ORIGIN to Screens.FAVORITES,
        AnalyticsParams.STOP_CODE to busStopFavorite.code,
        AnalyticsParams.STOP_NAME to busStopFavorite.name
      )
    )

    val busStopModel = BusStopModel(busStopFavorite.code, busStopFavorite.name)
    _navigationEvent.value = NavScreen.Times(busStopModel)
  }

  fun onBusStopFavoriteSwipe(busStopFavorite: BusStopFavorite) {
    val currentFavorites = _favoriteModels.value?.data.orEmpty()
    _favoriteModels.value = Resource.success(
      currentFavorites.map {
        if (it is FavoriteRow.Content && it.favorite == busStopFavorite) {
          FavoriteRow.Undo(it.favorite)
        } else {
          it
        }
      }
    )

    // Start the deletion process. The favorite stop will be permanently deleted after 3 seconds.
    pendingDeletions[busStopFavorite] = viewModelScope.launch {
      delay(UNDO_TIMEOUT_MS)
      removeBusStopFavorite(busStopFavorite)
      pendingDeletions.remove(busStopFavorite)
    }
  }

  fun removeBusStopFavorite(busStopFavorite: BusStopFavorite) {
    analyticsTracker.trackEvent(
      AnalyticsEvents.TOGGLE_FAVORITE,
      mapOf(
        AnalyticsParams.STOP_CODE to busStopFavorite.code,
        AnalyticsParams.STOP_NAME to busStopFavorite.name,
        AnalyticsParams.IS_FAVORITE to false
      )
    )

    executor(
      useCase = { removeBusStopFavoriteUseCase(busStopFavorite) },
      onSuccess = {
        val currentFavorites = _favoriteModels.value?.data.orEmpty()
        _favoriteModels.value = Resource.success(
          currentFavorites.filterNot {
            it is FavoriteRow.Undo && it.favorite == busStopFavorite
          }
        )
      }
    )
  }

  fun restoreFavorite(busStopFavorite: BusStopFavorite) {
    // Cancel the pending deletion of the favorite stop initiated by a swipe.
    pendingDeletions.remove(busStopFavorite)?.cancel()

    val currentFavorites = _favoriteModels.value?.data.orEmpty()
    _favoriteModels.value = Resource.success(
      currentFavorites.map {
        if (it is FavoriteRow.Undo && it.favorite == busStopFavorite) {
          FavoriteRow.Content(it.favorite)
        } else {
          it
        }
      }
    )
  }

  private companion object {

    private const val UNDO_TIMEOUT_MS = 3000L
  }
}
