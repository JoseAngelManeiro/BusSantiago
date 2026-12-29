package org.galio.bussantiago.features.times

import android.app.Application
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import org.galio.bussantiago.R
import org.galio.bussantiago.shared.LineRemainingTimeModel
import org.galio.bussantiago.shared.SynopticModel
import org.galio.bussantiago.shared.TimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class TimesAdapterTest {

  @Test
  fun `recycled row shows the line name only when available and keeps the arrival time`() {
    val context = RuntimeEnvironment.getApplication()
    val line = LineRemainingTimeModel(SynopticModel("L5", "#fa8405"), "Vite / Rocha", 5)
    val adapter = TimesAdapter(listOf(line, line.copy(lineName = " ")), TimeFormatter())
    val holder = adapter.onCreateViewHolder(FrameLayout(context), 0)
    val name = holder.itemView.findViewById<TextView>(R.id.lineNameTextView)
    val time = holder.itemView.findViewById<TextView>(R.id.timeTextView)

    adapter.onBindViewHolder(holder, 1)
    assertEquals(View.GONE, name.visibility)
    assertEquals("5 min", time.text.toString())

    adapter.onBindViewHolder(holder, 0)
    assertEquals(View.VISIBLE, name.visibility)
    assertEquals(context.getString(R.string.line_name, line.lineName), name.text.toString())
    assertEquals("5 min", time.text.toString())
  }
}
