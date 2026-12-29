package org.galio.bussantiago.data.local.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_stop")
internal data class RecentStopEntity(
  @PrimaryKey val code: String,
  val selectedAt: Long
)
