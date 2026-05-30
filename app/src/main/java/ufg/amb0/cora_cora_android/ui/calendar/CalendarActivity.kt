package ufg.amb0.cora_cora_android.ui.calendar

import android.util.Log
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.CalendarRepository
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class CalendarActivity : AppCompatActivity() {

    private val repository = CalendarRepository()
    private val tag = "CalendarActivity"
    private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es", "ES"))

    private var currentMonth = YearMonth.now()
    private var selectedDate = LocalDate.now()
    private var monthData: CalendarMonthData = CalendarMonthData(emptyMap())

    private lateinit var monthYearText: TextView
    private lateinit var dayAdapter: CalendarDayAdapter
    private lateinit var eventAdapter: CalendarEventAdapter
    private lateinit var emptyDayText: TextView
    private lateinit var loading: CircularProgressIndicator
    private lateinit var daysRecycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        findViewById<ImageButton>(R.id.btn_nav).setOnClickListener { finish() }
        findViewById<TextView>(R.id.text_toolbar_title).apply {
            visibility = android.view.View.VISIBLE
            setText(R.string.calendar_title)
        }

        monthYearText = findViewById(R.id.text_month_year)
        emptyDayText = findViewById(R.id.text_empty_day)
        loading = findViewById(R.id.calendar_loading)

        dayAdapter = CalendarDayAdapter { cell ->
            cell.date?.let { date ->
                selectedDate = date
                refreshDaySelection()
                showEventsForDay(date)
            }
        }
        eventAdapter = CalendarEventAdapter()

        daysRecycler = findViewById(R.id.recycler_calendar_days)
        daysRecycler.apply {
            layoutManager = GridLayoutManager(this@CalendarActivity, 7)
            adapter = dayAdapter
            setHasFixedSize(true)
        }
        findViewById<RecyclerView>(R.id.recycler_day_events).apply {
            layoutManager = LinearLayoutManager(this@CalendarActivity)
            adapter = eventAdapter
        }

        findViewById<ImageButton>(R.id.btn_prev_month).setOnClickListener {
            currentMonth = currentMonth.minusMonths(1)
            loadMonth()
        }
        findViewById<ImageButton>(R.id.btn_next_month).setOnClickListener {
            currentMonth = currentMonth.plusMonths(1)
            loadMonth()
        }

        loadMonth()
    }

    private fun loadMonth() {
        monthYearText.text = monthFormat.format(currentMonth).replaceFirstChar { it.uppercase() }
        lifecycleScope.launch {
            loading.isVisible = true
            try {
                monthData = repository.loadMonth(currentMonth)
                if (!YearMonth.from(selectedDate).equals(currentMonth)) {
                    selectedDate = currentMonth.atDay(1)
                }
                refreshDaySelection()
                showEventsForDay(selectedDate)
            } catch (e: Exception) {
                Log.e(tag, "Error cargando calendario", e)
                monthData = CalendarMonthData(emptyMap())
                eventAdapter.submitEvents(emptyList())
                emptyDayText.isVisible = true
                refreshDaySelection()
            } finally {
                loading.isVisible = false
            }
        }
    }

    private fun refreshDaySelection() {
        val cells = CalendarMonthBuilder.buildCells(
            month = currentMonth,
            eventsByDate = monthData.eventsByDate,
            selectedDate = selectedDate
        )
        dayAdapter.submitCells(cells)
        val rows = (cells.size + 6) / 7
        val cellHeight = resources.getDimensionPixelSize(R.dimen.calendar_day_cell_height)
        daysRecycler.layoutParams.height = rows * cellHeight
        daysRecycler.requestLayout()
    }

    private fun showEventsForDay(date: LocalDate) {
        val events = monthData.eventsByDate[date].orEmpty()
        eventAdapter.submitEvents(events)
        emptyDayText.isVisible = events.isEmpty()
    }
}
