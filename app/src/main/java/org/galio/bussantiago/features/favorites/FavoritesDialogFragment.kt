package org.galio.bussantiago.features.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.ItemTouchHelper
import org.galio.bussantiago.common.BaseBottomSheetDialogFragment
import org.galio.bussantiago.common.SwipeToDeleteCallback
import org.galio.bussantiago.databinding.FavoritesDialogFragmentBinding
import org.galio.bussantiago.navigation.Navigator
import org.koin.androidx.viewmodel.ext.android.viewModel

class FavoritesDialogFragment : BaseBottomSheetDialogFragment() {

  private var _binding: FavoritesDialogFragmentBinding? = null
  private val binding get() = _binding!!

  private val viewModel: FavoritesViewModel by viewModel()
  private val navigator: Navigator by lazy { Navigator(this) }

  override fun onCreateContentView(
    inflater: LayoutInflater,
    container: ViewGroup
  ): View {
    _binding = FavoritesDialogFragmentBinding.inflate(inflater, container, true)
    return binding.root
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    setupRecyclerView()

    viewModel.favoriteModels.observe(viewLifecycleOwner) { resource ->
      resource.fold { busStopFavorites ->
        with(binding) {
          if (busStopFavorites.isEmpty()) {
            favoritesRecyclerView.visibility = View.GONE
            noFavoritesTextView.visibility = View.VISIBLE
          } else {
            noFavoritesTextView.visibility = View.GONE
            favoritesRecyclerView.visibility = View.VISIBLE
            favoritesRecyclerView.adapter = BusStopFavoritesAdapter(
              items = busStopFavorites,
              onUndoButtonListener = { busStopFavorite ->
                viewModel.restoreFavorite(busStopFavorite)
              },
              onFavoriteClickListener = { busStopFavorite ->
                viewModel.onBusStopFavoriteClick(busStopFavorite)
                dismiss()
              }
            )
          }
        }
      }
    }

    viewModel.navigationEvent.observe(viewLifecycleOwner) { navScreen ->
      navigator.navigate(navScreen)
    }

    viewModel.init()
  }

  private fun setupRecyclerView() {
    val swipeHandler = SwipeToDeleteCallback(
      context = requireContext(),
      isItemSwipable = { position ->
        val adapter = binding.favoritesRecyclerView.adapter as? BusStopFavoritesAdapter
        adapter != null && adapter.isItemSwipable(position)
      },
      onSwipedAction = { position, _ ->
        val adapter = binding.favoritesRecyclerView.adapter as? BusStopFavoritesAdapter
        adapter?.getItem(position)?.let {
          viewModel.onBusStopFavoriteSwipe(it)
        }
      }
    )
    ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.favoritesRecyclerView)
  }

  override fun onDestroyView() {
    super.onDestroyView()
    _binding = null
  }
}
