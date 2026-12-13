package org.galio.bussantiago.features.favorites

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.galio.bussantiago.common.Resource
import org.galio.bussantiago.common.model.BusStopModel
import org.galio.bussantiago.core.GetBusStopFavorites
import org.galio.bussantiago.core.RemoveBusStopFavorite
import org.galio.bussantiago.core.model.BusStopFavorite
import org.galio.bussantiago.framework.analytics.AnalyticsEvents
import org.galio.bussantiago.framework.analytics.AnalyticsParams
import org.galio.bussantiago.framework.analytics.AnalyticsTracker
import org.galio.bussantiago.framework.analytics.Screens
import org.galio.bussantiago.navigation.NavScreen
import org.galio.bussantiago.util.TestUseCaseExecutor
import org.galio.bussantiago.util.mock
import org.galio.bussantiago.util.thenFailure
import org.galio.bussantiago.util.thenSuccess
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.mockito.Mockito.never
import org.mockito.Mockito.timeout
import org.mockito.Mockito.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

  private val testDispatcher = StandardTestDispatcher()

  @get:Rule
  var rule: TestRule = InstantTaskExecutorRule()

  private val executor = TestUseCaseExecutor()
  private val getBusStopFavorites = mock<GetBusStopFavorites>()
  private val removeBusStopFavorite = mock<RemoveBusStopFavorite>()
  private val analyticsTracker = mock<AnalyticsTracker>()
  private val favoritesObserver = mock<Observer<Resource<List<FavoriteRow>>>>()
  private val navEventObserver = mock<Observer<NavScreen>>()

  private lateinit var viewModel: FavoritesViewModel

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    viewModel = FavoritesViewModel(
      executor,
      getBusStopFavorites,
      removeBusStopFavorite,
      analyticsTracker
    )
    viewModel.favoriteModels.observeForever(favoritesObserver)
    viewModel.navigationEvent.observeForever(navEventObserver)
  }

  @Test
  fun `when init is called should track the Favorites screen`() {
    whenever(getBusStopFavorites()).thenSuccess(emptyList())

    viewModel.init()

    verify(analyticsTracker).trackScreen(Screens.FAVORITES)
  }

  @Test
  fun `when use case is invoked successfully should load data as expected`() {
    val favorite = BusStopFavorite("53", "As Pereiras")
    whenever(getBusStopFavorites()).thenSuccess(listOf(favorite))

    viewModel.init()

    verify(favoritesObserver).onChanged(
      Resource.success(listOf(FavoriteRow.Content(favorite)))
    )
  }

  @Test
  fun `when use case fails should return exception receivedf`() {
    val exception = Exception("Fake exception")
    whenever(getBusStopFavorites()).thenFailure(exception)

    viewModel.init()

    verify(favoritesObserver).onChanged(Resource.error(exception))
  }

  @Test
  fun `when bus stop is clicked should navigate to screen expected`() {
    val busStopFavorite = BusStopFavorite("53", "As Pereiras")

    viewModel.onBusStopFavoriteClick(busStopFavorite)

    verify(navEventObserver).onChanged(
      NavScreen.Times(BusStopModel("53", "As Pereiras"))
    )
  }

  @Test
  fun `when bus stop is clicked should track the select stop event`() {
    val busStopFavorite = BusStopFavorite("53", "As Pereiras")

    viewModel.onBusStopFavoriteClick(busStopFavorite)

    verify(analyticsTracker).trackEvent(
      AnalyticsEvents.SELECT_STOP,
      mapOf(
        AnalyticsParams.ORIGIN to Screens.FAVORITES,
        AnalyticsParams.STOP_CODE to "53",
        AnalyticsParams.STOP_NAME to "As Pereiras"
      )
    )
  }

  private fun swipeAndWaitTimeout(favorite: BusStopFavorite) {
    viewModel.onBusStopFavoriteSwipe(favorite)
    testDispatcher.scheduler.advanceTimeBy(3001)
    testDispatcher.scheduler.runCurrent()
  }

  @Test
  fun `when a swiped favorite times out should track toggle favorite event`() {
    val favorite = BusStopFavorite("53", "As Pereiras")
    whenever(getBusStopFavorites()).thenSuccess(listOf(favorite))
    whenever(removeBusStopFavorite(favorite)).thenSuccess(Unit)
    viewModel.init()

    swipeAndWaitTimeout(favorite)

    verify(analyticsTracker).trackEvent(
      AnalyticsEvents.TOGGLE_FAVORITE,
      mapOf(
        AnalyticsParams.STOP_CODE to "53",
        AnalyticsParams.STOP_NAME to "As Pereiras",
        AnalyticsParams.IS_FAVORITE to false
      )
    )
  }

  @Test
  fun `when removal fails should show the favorite as content again`() {
    val favorite = BusStopFavorite("53", "As Pereiras")
    whenever(getBusStopFavorites()).thenSuccess(listOf(favorite))
    whenever(removeBusStopFavorite(favorite)).thenFailure(Exception("Fake exception"))
    viewModel.init()

    swipeAndWaitTimeout(favorite)

    assertEquals(
      listOf<FavoriteRow>(FavoriteRow.Content(favorite)),
      viewModel.favoriteModels.value?.getOrNull()
    )
  }

  @Test
  fun `when view model is cleared should remove pending swiped favorites`() {
    val favorite = BusStopFavorite("53", "As Pereiras")
    whenever(getBusStopFavorites()).thenSuccess(listOf(favorite))
    whenever(removeBusStopFavorite(favorite)).thenSuccess(Unit)
    val store = ViewModelStore()
    val clearableViewModel = ViewModelProvider(
      store,
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return FavoritesViewModel(
            executor,
            getBusStopFavorites,
            removeBusStopFavorite,
            analyticsTracker
          ) as T
        }
      }
    )[FavoritesViewModel::class.java]
    clearableViewModel.init()
    clearableViewModel.onBusStopFavoriteSwipe(favorite)

    store.clear()

    verify(removeBusStopFavorite, timeout(2000)).invoke(favorite)
  }

  @Test
  fun `when a favorite is swiped should show it as undo row`() {
    val favorite = BusStopFavorite("53", "As Pereiras")
    whenever(getBusStopFavorites()).thenSuccess(listOf(favorite))
    viewModel.init()

    viewModel.onBusStopFavoriteSwipe(favorite)

    assertEquals(
      listOf<FavoriteRow>(FavoriteRow.Undo(favorite)),
      viewModel.favoriteModels.value?.getOrNull()
    )
  }

  @Test
  fun `when a swiped favorite is not restored should remove it after timeout`() {
    val favorite = BusStopFavorite("53", "As Pereiras")
    whenever(getBusStopFavorites()).thenSuccess(listOf(favorite))
    whenever(removeBusStopFavorite(favorite)).thenSuccess(Unit)
    viewModel.init()

    viewModel.onBusStopFavoriteSwipe(favorite)
    testDispatcher.scheduler.advanceTimeBy(3001)
    testDispatcher.scheduler.runCurrent()

    verify(removeBusStopFavorite).invoke(favorite)
    assertEquals(emptyList<FavoriteRow>(), viewModel.favoriteModels.value?.getOrNull())
  }

  @Test
  fun `when a swiped favorite is restored should not remove it`() {
    val favorite = BusStopFavorite("53", "As Pereiras")
    whenever(getBusStopFavorites()).thenSuccess(listOf(favorite))
    viewModel.init()
    viewModel.onBusStopFavoriteSwipe(favorite)

    viewModel.restoreFavorite(favorite)
    testDispatcher.scheduler.advanceTimeBy(5000)
    testDispatcher.scheduler.runCurrent()

    verify(removeBusStopFavorite, never()).invoke(favorite)
    assertEquals(
      listOf<FavoriteRow>(FavoriteRow.Content(favorite)),
      viewModel.favoriteModels.value?.getOrNull()
    )
  }

  @Test
  fun `when restoreFavorite is called should keep favorites as content`() {
    val favorite = BusStopFavorite("53", "As Pereiras")
    whenever(getBusStopFavorites()).thenSuccess(listOf(favorite))
    viewModel.init()

    viewModel.restoreFavorite(favorite)

    assertEquals(
      listOf<FavoriteRow>(FavoriteRow.Content(favorite)),
      viewModel.favoriteModels.value?.getOrNull()
    )
  }
}
