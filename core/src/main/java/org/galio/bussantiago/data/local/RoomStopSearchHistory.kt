package org.galio.bussantiago.data.local

import org.galio.bussantiago.core.StopSearchHistory
import org.galio.bussantiago.data.exception.DatabaseException
import org.galio.bussantiago.data.local.room.RecentStopDao
import org.galio.bussantiago.data.local.room.entity.RecentStopEntity

internal class RoomStopSearchHistory(
  private val dao: RecentStopDao
) : StopSearchHistory {

  override fun recentCodes() = query { dao.recentCodes() }

  override fun record(code: String) = query {
    dao.record(RecentStopEntity(code, System.currentTimeMillis()))
  }

  override fun remove(code: String) = query { dao.remove(code) }

  override fun clear() = query { dao.clear() }

  private fun <T> query(block: () -> T): Result<T> = try {
    Result.success(block())
  } catch (_: Exception) {
    Result.failure(DatabaseException())
  }
}
