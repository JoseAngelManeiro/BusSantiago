package org.galio.bussantiago.core

/** Selected stop codes only, newest first. Search text and locations aren't stored. */
interface StopSearchHistory {
  fun recentCodes(): Result<List<String>>
  fun record(code: String): Result<Unit>
  fun remove(code: String): Result<Unit>
  fun clear(): Result<Unit>
}
