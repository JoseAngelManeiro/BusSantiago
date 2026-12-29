package org.galio.bussantiago.shared

data class LineRemainingTimeModel(
  val synopticModel: SynopticModel,
  // The stop API supplies a line name, which can describe both directions.
  val lineName: String,
  val minutesUntilNextArrival: Int
)
