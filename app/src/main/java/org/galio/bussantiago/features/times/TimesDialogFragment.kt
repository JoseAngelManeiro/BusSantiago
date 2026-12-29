package org.galio.bussantiago.features.times

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.navArgs
import org.galio.bussantiago.R
import org.galio.bussantiago.common.handleException
import org.galio.bussantiago.common.model.BusStopModel
import org.galio.bussantiago.databinding.TimesDialogFragmentBinding
import org.galio.bussantiago.framework.ReviewsHelper
import org.galio.bussantiago.shared.SystemBarsHelper
import org.galio.bussantiago.shared.TimeFormatter
import org.galio.bussantiago.shared.R as sharedR
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class TimesDialogFragment : DialogFragment() {

  private var _binding: TimesDialogFragmentBinding? = null
  private val binding get() = _binding!!
  private val args: TimesDialogFragmentArgs by navArgs()
  private val viewModel: TimesViewModel by viewModel()
  private val reviewsHelper: ReviewsHelper by inject()
  private val timeFormatter: TimeFormatter by inject()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setStyle(STYLE_NORMAL, R.style.FullScreenDialogStyle)
  }

  override fun onStart() {
    super.onStart()
    dialog?.let { dialog ->
      val width = ViewGroup.LayoutParams.MATCH_PARENT
      val height = ViewGroup.LayoutParams.MATCH_PARENT
      dialog.window?.let { window ->
        window.setLayout(width, height)
        SystemBarsHelper.applyEdgeToEdgeWithScrims(window, binding.root)
      }
    }
  }

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View {
    _binding = TimesDialogFragmentBinding.inflate(inflater, container, false)
    val view = binding.root
    return view
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    val busStopModel = BusStopModel(args.busStopCode, args.busStopName)

    if (busStopModel.isNotValid()) {
      Log.w("TimesDialogFragment", "Argument BusStopModel was not sent correctly.")
      return
    }

    setUpToolbar(busStopModel)

    setUpFavoriteButton()

    setUpSwipeRefresh()

    viewModel.setArgs(busStopModel.code, busStopModel.name)

    setUpObservers()

    viewModel.init()
  }

  private fun setUpToolbar(busStopModel: BusStopModel) {
    with(binding) {
      toolbar.run {
        title = busStopModel.code
        subtitle = busStopModel.name
        setNavigationIcon(R.drawable.ic_back_button)
        setNavigationOnClickListener { dismiss() }
        inflateMenu(R.menu.times_menu)
        setOnMenuItemClickListener {
          if (it.itemId == R.id.share_action) {
            viewModel.stopShare.value?.let { stop -> startActivity(stop.chooser(requireContext())) }
            true
          } else if (it.itemId == R.id.sync_action) {
            if (!timesAreLoading()) {
              binding.swipeRefreshLayout.isRefreshing = true
              viewModel.loadTimes()
            }
            true
          } else {
            false
          }
        }
      }
    }
  }

  private fun setUpFavoriteButton() {
    binding.favoriteFAB.setOnClickListener {
      viewModel.changeFavoriteState()
    }
  }

  private fun setUpSwipeRefresh() {
    with(binding.swipeRefreshLayout) {
      setColorSchemeResources(sharedR.color.colorPrimary, sharedR.color.colorAccent)
      setOnRefreshListener {
        viewModel.loadTimes()
      }
    }
  }

  private fun setUpObservers() {
    viewModel.lineRemainingTimeModels.observe(viewLifecycleOwner) { resource ->
      resource.fold(
        onLoading = {
          if (!binding.swipeRefreshLayout.isRefreshing) {
            binding.progressBar.visibility = View.VISIBLE
          }
        },
        onError = {
          binding.progressBar.visibility = View.GONE
          binding.swipeRefreshLayout.isRefreshing = false
          handleException(it) { viewModel.loadTimes() }
        },
        onSuccess = { times ->
          with(binding) {
            progressBar.visibility = View.GONE
            swipeRefreshLayout.isRefreshing = false
            if (times.isEmpty()) {
              timesRecyclerView.visibility = View.GONE
              noInfoTextView.visibility = View.VISIBLE
            } else {
              noInfoTextView.visibility = View.GONE
              timesRecyclerView.visibility = View.VISIBLE
              timesRecyclerView.adapter = TimesAdapter(times, timeFormatter)
              reviewsHelper.launchReviews(requireActivity())
            }
          }
        }
      )
    }

    viewModel.stopShare.observe(viewLifecycleOwner) { stop ->
      binding.toolbar.menu.findItem(R.id.share_action).isVisible = stop != null
    }

    viewModel.lastUpdatedTime.observe(viewLifecycleOwner) { time ->
      with(binding) {
        lastUpdatedContainer.visibility = View.VISIBLE
        lastUpdatedTextView.text = getString(R.string.last_updated, time)
      }
    }

    viewModel.isFavorite.observe(viewLifecycleOwner) { isFavorite ->
      with(binding) {
        if (isFavorite) {
          favoriteFAB.setImageResource(R.drawable.ic_fab_favorite)
          favoriteFAB.contentDescription = getString(R.string.favorite_stop)
        } else {
          favoriteFAB.setImageResource(R.drawable.ic_fab_favorite_border)
          favoriteFAB.contentDescription = getString(R.string.no_favorite_stop)
        }
      }
    }
  }

  private fun timesAreLoading(): Boolean {
    return binding.progressBar.isVisible || binding.swipeRefreshLayout.isRefreshing
  }

  override fun onDestroyView() {
    super.onDestroyView()
    _binding = null
  }
}
