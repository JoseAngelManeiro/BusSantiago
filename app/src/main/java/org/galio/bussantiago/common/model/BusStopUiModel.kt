package org.galio.bussantiago.common.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BusStopUiModel(
  val code: String,
  val name: String,
  val lines: List<LineUiModel>,
  val latitude: Double,
  val longitude: Double
) : Parcelable


