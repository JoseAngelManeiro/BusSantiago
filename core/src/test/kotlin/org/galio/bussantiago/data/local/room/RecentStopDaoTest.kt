package org.galio.bussantiago.data.local.room

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import org.galio.bussantiago.core.model.BusStopFavorite
import org.galio.bussantiago.data.local.FavoriteDataSourceImpl
import org.galio.bussantiago.data.local.RoomStopSearchHistory
import org.galio.bussantiago.data.local.room.entity.RecentStopEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RecentStopDaoTest {

  private val context: Context = ApplicationProvider.getApplicationContext()

  private fun BusSantiagoDatabase.withDatabase(block: (BusSantiagoDatabase) -> Unit) {
    try {
      block(this)
    } finally {
      close()
    }
  }

  @Test
  fun `reselecting a code moves it to the front and only ten entries are stored`() {
    Room.inMemoryDatabaseBuilder(context, BusSantiagoDatabase::class.java)
      .allowMainThreadQueries().build().withDatabase { db ->
        val dao = db.recentStopDao()
        (1..11).forEach { dao.record(RecentStopEntity(it.toString(), 100L)) }
        dao.record(RecentStopEntity("3", 101L))

        assertEquals(listOf("3", "11", "10", "9", "8", "7", "6", "5", "4", "2"), dao.recentCodes())
        dao.remove("3")
        assertEquals(9, dao.recentCodes().size)
      }
  }

  @Test
  fun `upgrading keeps cached stops and clearing history leaves favorites untouched`() {
    val name = "history-migration.db"
    context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
      db.execSQL(
        """CREATE TABLE bus_stop (id INTEGER NOT NULL PRIMARY KEY, code TEXT NOT NULL,
          name TEXT NOT NULL, zone TEXT, latitude REAL NOT NULL, longitude REAL NOT NULL,
          linesJson TEXT NOT NULL)"""
      )
      db.execSQL(
        """CREATE TABLE line (id INTEGER NOT NULL PRIMARY KEY, code TEXT NOT NULL,
          synoptic TEXT NOT NULL, name TEXT NOT NULL, company TEXT NOT NULL,
          incidents INTEGER NOT NULL, style TEXT NOT NULL)"""
      )
      db.execSQL(
        """CREATE TABLE line_details (id INTEGER NOT NULL PRIMARY KEY, code TEXT NOT NULL,
          synoptic TEXT NOT NULL, name TEXT NOT NULL, information TEXT NOT NULL,
          style TEXT NOT NULL, routesJson TEXT NOT NULL)"""
      )
      db.execSQL("INSERT INTO bus_stop VALUES (1, '7', 'Parque', NULL, 42, -8, '[]')")
      db.version = 1
    }

    fun openDatabase() = Room.databaseBuilder(context, BusSantiagoDatabase::class.java, name)
      .addMigrations(BusSantiagoDatabase.MIGRATION_1_2)
      .allowMainThreadQueries()
      .build()

    val favorite = BusStopFavorite("7", "Parque")
    FavoriteDataSourceImpl(context).use { favorites ->
      favorites.save(favorite).getOrThrow()
      openDatabase().withDatabase { db ->
        assertEquals("7", db.busStopDao().getAll().single().code)
        RoomStopSearchHistory(db.recentStopDao()).record("7").getOrThrow()
      }
      openDatabase().withDatabase { db ->
        val history = RoomStopSearchHistory(db.recentStopDao())
        assertEquals(listOf("7"), history.recentCodes().getOrThrow())
        history.clear().getOrThrow()
      }
      openDatabase().withDatabase { db ->
        assertEquals(emptyList<String>(), db.recentStopDao().recentCodes())
        assertEquals(listOf(favorite), favorites.getAll().getOrThrow())
        assertEquals("7", db.busStopDao().getAll().single().code)
      }
    }
  }
}
