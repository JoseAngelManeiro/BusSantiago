package org.galio.bussantiago.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import org.galio.bussantiago.data.local.room.entity.RecentStopEntity

// REPLACE gives the last selection the newest rowid even within the same millisecond.
private const val RECENT_CODES =
  "SELECT code FROM recent_stop ORDER BY selectedAt DESC, rowid DESC LIMIT 10"

@Dao
internal interface RecentStopDao {

  @Query(RECENT_CODES)
  fun recentCodes(): List<String>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  fun insert(stop: RecentStopEntity)

  @Query("DELETE FROM recent_stop WHERE code NOT IN (" + RECENT_CODES + ")")
  fun trim()

  @Transaction
  fun record(stop: RecentStopEntity) {
    insert(stop)
    trim()
  }

  @Query("DELETE FROM recent_stop WHERE code = :code")
  fun remove(code: String)

  @Query("DELETE FROM recent_stop")
  fun clear()
}
