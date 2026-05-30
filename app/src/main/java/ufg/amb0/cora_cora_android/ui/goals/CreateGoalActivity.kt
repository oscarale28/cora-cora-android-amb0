package ufg.amb0.cora_cora_android.ui.goals

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.GoalRepository
import ufg.amb0.cora_cora_android.data.dto.CuentaForGoalDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class CreateGoalActivity : AppCompatActivity() {

    private val repository = GoalRepository()
    private var cuentas: List<CuentaForGoalDto> = emptyList()
    private var startDate: LocalDate = LocalDate.now()
    private var endDate: LocalDate = LocalDate.now().plusMonths(6)

    private val dateDisplayFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "ES"))
    private val isoDateTimeFormat = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    private lateinit var loading: CircularProgressIndicator
    private lateinit var saveButton: MaterialButton
    private lateinit var startDateInput: EditText
    private lateinit var endDateInput: EditText
    private lateinit var accountSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_goal)

        findViewById<ImageButton>(R.id.btn_nav).apply {
            setImageResource(R.drawable.ic_close)
            setOnClickListener { finish() }
        }
        findViewById<TextView>(R.id.text_toolbar_title).apply {
            visibility = View.VISIBLE
            setText(R.string.goals_create_title)
        }

        loading = findViewById(R.id.goal_form_loading)
        saveButton = findViewById(R.id.btn_create_goal)
        startDateInput = findViewById(R.id.input_goal_start_date)
        endDateInput = findViewById(R.id.input_goal_end_date)
        accountSpinner = findViewById(R.id.spinner_goal_account)

        startDateInput.setText(dateDisplayFormat.format(startDate))
        endDateInput.setText(dateDisplayFormat.format(endDate))

        startDateInput.setOnClickListener { showDatePicker(true) }
        endDateInput.setOnClickListener { showDatePicker(false) }

        saveButton.setOnClickListener { handleSave() }
        loadCuentas()
    }

    private fun showDatePicker(isStart: Boolean) {
        val initial = if (isStart) startDate else endDate
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val picked = LocalDate.of(year, month + 1, day)
                if (isStart) {
                    startDate = picked
                    startDateInput.setText(dateDisplayFormat.format(picked))
                    if (!endDate.isAfter(startDate)) {
                        endDate = startDate.plusMonths(1)
                        endDateInput.setText(dateDisplayFormat.format(endDate))
                    }
                } else {
                    endDate = picked
                    endDateInput.setText(dateDisplayFormat.format(picked))
                }
            },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        ).show()
    }

    private fun loadCuentas() {
        lifecycleScope.launch {
            loading.isVisible = true
            try {
                cuentas = repository.getUserCuentasForGoals()
                if (cuentas.isEmpty()) {
                    Toast.makeText(
                        this@CreateGoalActivity,
                        R.string.error_no_accounts_for_goal,
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                    return@launch
                }
                val labels = cuentas.map { cuentaLabel(it) }
                accountSpinner.adapter = ArrayAdapter(
                    this@CreateGoalActivity,
                    android.R.layout.simple_spinner_dropdown_item,
                    labels
                )
            } catch (e: Exception) {
                Toast.makeText(
                    this@CreateGoalActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
                finish()
            } finally {
                loading.isVisible = false
            }
        }
    }

    private fun cuentaLabel(cuenta: CuentaForGoalDto): String {
        val name = cuenta.producto?.nombreProducto?.trim().orEmpty()
        val tipo = cuenta.tipoCuenta?.trim().orEmpty()
        val saldo = cuenta.saldo ?: 0.0
        val base = when {
            name.isNotEmpty() && tipo.isNotEmpty() -> "$name ($tipo)"
            name.isNotEmpty() -> name
            tipo.isNotEmpty() -> tipo
            else -> cuenta.idCuenta.take(8)
        }
        return "$base — $${"%.2f".format(saldo)}"
    }

    private fun handleSave() {
        val nombre = findViewById<EditText>(R.id.input_goal_name).text?.toString()?.trim().orEmpty()
        if (nombre.isEmpty()) {
            Toast.makeText(this, R.string.error_goal_name, Toast.LENGTH_SHORT).show()
            return
        }

        val montoObjetivo = findViewById<EditText>(R.id.input_goal_target).text
            ?.toString()?.toDoubleOrNull()
        if (montoObjetivo == null || montoObjetivo <= 0) {
            Toast.makeText(this, R.string.error_goal_target, Toast.LENGTH_SHORT).show()
            return
        }

        val montoActual = findViewById<EditText>(R.id.input_goal_current).text
            ?.toString()?.toDoubleOrNull() ?: 0.0
        if (montoActual < 0) {
            Toast.makeText(this, R.string.error_goal_target, Toast.LENGTH_SHORT).show()
            return
        }

        if (cuentas.isEmpty()) {
            Toast.makeText(this, R.string.error_goal_account, Toast.LENGTH_SHORT).show()
            return
        }

        if (!endDate.isAfter(startDate)) {
            Toast.makeText(this, R.string.error_goal_dates, Toast.LENGTH_SHORT).show()
            return
        }

        val cuenta = cuentas.getOrNull(accountSpinner.selectedItemPosition)
        if (cuenta == null) {
            Toast.makeText(this, R.string.error_goal_account, Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            loading.isVisible = true
            saveButton.isEnabled = false
            try {
                repository.createGoal(
                    nombre = nombre,
                    montoObjetivo = montoObjetivo,
                    montoActual = montoActual,
                    fechaInicioIso = startDate.atStartOfDay().format(isoDateTimeFormat),
                    fechaFinIso = endDate.atStartOfDay().format(isoDateTimeFormat),
                    idCuentaOrigen = cuenta.idCuenta
                )
                setResult(RESULT_OK)
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@CreateGoalActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading.isVisible = false
                saveButton.isEnabled = true
            }
        }
    }
}
