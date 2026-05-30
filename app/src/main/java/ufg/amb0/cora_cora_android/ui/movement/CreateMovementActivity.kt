package ufg.amb0.cora_cora_android.ui.movement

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
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.progressindicator.CircularProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.MovementRepository
import ufg.amb0.cora_cora_android.data.RecurrenceInterval
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class CreateMovementActivity : AppCompatActivity() {

    private val repository = MovementRepository()
    private var movementType = "EGRESO"

    private val recurrenceOptions = listOf(
        RecurrenceInterval.WEEKLY,
        RecurrenceInterval.BIWEEKLY,
        RecurrenceInterval.MONTHLY,
        RecurrenceInterval.YEARLY
    )

    private var scheduledDate: LocalDate? = null
    private val dateDisplayFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "ES"))

    private lateinit var productAdapter: ExpenseProductAdapter
    private lateinit var categoryAdapter: ExpenseCategoryAdapter
    private lateinit var loading: CircularProgressIndicator
    private lateinit var toolbarTitle: TextView
    private lateinit var saveButton: MaterialButton
    private lateinit var productLabel: TextView
    private lateinit var labelExpense: TextView
    private lateinit var labelIncome: TextView
    private lateinit var movementTypeSwitch: SwitchMaterial
    private lateinit var scheduledSwitch: SwitchMaterial
    private lateinit var scheduledOptions: View
    private lateinit var scheduledDateInput: EditText
    private lateinit var recurrenceSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_movement)

        findViewById<ImageButton>(R.id.btn_nav).apply {
            setImageResource(R.drawable.ic_close)
            setOnClickListener { finish() }
        }
        findViewById<ImageButton>(R.id.btn_nav_end).visibility = View.VISIBLE

        toolbarTitle = findViewById(R.id.text_toolbar_title)
        toolbarTitle.visibility = View.VISIBLE

        saveButton = findViewById(R.id.btn_save_movement)
        productLabel = findViewById(R.id.text_product_label)
        labelExpense = findViewById(R.id.label_expense)
        labelIncome = findViewById(R.id.label_income)
        movementTypeSwitch = findViewById(R.id.switch_movement_type)
        scheduledSwitch = findViewById(R.id.switch_scheduled)
        scheduledOptions = findViewById(R.id.scheduled_options)
        scheduledDateInput = findViewById(R.id.input_scheduled_date)
        recurrenceSpinner = findViewById(R.id.spinner_recurrence)

        loading = findViewById(R.id.loading)

        setupRecurrenceSpinner()
        setupScheduledDatePicker()

        productAdapter = ExpenseProductAdapter { }
        categoryAdapter = ExpenseCategoryAdapter { }

        findViewById<RecyclerView>(R.id.recycler_products).apply {
            layoutManager = LinearLayoutManager(this@CreateMovementActivity, RecyclerView.HORIZONTAL, false)
            adapter = productAdapter
        }
        findViewById<RecyclerView>(R.id.recycler_categories).apply {
            layoutManager = GridLayoutManager(this@CreateMovementActivity, 4)
            adapter = categoryAdapter
        }

        movementTypeSwitch.setOnCheckedChangeListener { _, isChecked ->
            updateMovementTypeUi(isChecked)
        }
        updateMovementTypeUi(movementTypeSwitch.isChecked)

        scheduledSwitch.setOnCheckedChangeListener { _, isChecked ->
            scheduledOptions.isVisible = isChecked
            if (isChecked && scheduledDate == null) {
                val defaultDate = LocalDate.now().plusMonths(1)
                scheduledDate = defaultDate
                scheduledDateInput.setText(dateDisplayFormat.format(defaultDate))
            }
        }

        saveButton.setOnClickListener { handleSave() }

        loadFormData()
    }

    private fun setupRecurrenceSpinner() {
        val labels = recurrenceOptions.map { labelForInterval(it) }
        recurrenceSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            labels
        )
        recurrenceSpinner.setSelection(recurrenceOptions.indexOf(RecurrenceInterval.MONTHLY))
    }

    private fun labelForInterval(interval: RecurrenceInterval): String = when (interval) {
        RecurrenceInterval.WEEKLY -> getString(R.string.recurrence_weekly)
        RecurrenceInterval.BIWEEKLY -> getString(R.string.recurrence_biweekly)
        RecurrenceInterval.MONTHLY -> getString(R.string.recurrence_monthly)
        RecurrenceInterval.YEARLY -> getString(R.string.recurrence_yearly)
        RecurrenceInterval.NONE -> getString(R.string.recurrence_monthly)
    }

    private fun setupScheduledDatePicker() {
        scheduledDateInput.setOnClickListener { showDatePicker() }
    }

    private fun showDatePicker() {
        val initial = scheduledDate ?: LocalDate.now().plusMonths(1)
        DatePickerDialog(
            this,
            { _, year, month, day ->
                scheduledDate = LocalDate.of(year, month + 1, day)
                scheduledDateInput.setText(dateDisplayFormat.format(scheduledDate))
            },
            initial.year,
            initial.monthValue - 1,
            initial.dayOfMonth
        ).show()
    }

    private fun updateMovementTypeUi(isIncome: Boolean) {
        movementType = if (isIncome) "INGRESO" else "EGRESO"

        toolbarTitle.setText(
            if (isIncome) R.string.movement_new_income else R.string.movement_new_expense
        )
        saveButton.setText(
            if (isIncome) R.string.movement_add_income else R.string.movement_add_expense
        )
        productLabel.setText(
            if (isIncome) R.string.movement_received_in else R.string.movement_paying_with
        )

        val activeColor = ContextCompat.getColor(this, R.color.text_main)
        val inactiveColor = ContextCompat.getColor(this, R.color.text_secondary)
        if (isIncome) {
            labelExpense.setTextColor(inactiveColor)
            labelIncome.setTextColor(activeColor)
        } else {
            labelExpense.setTextColor(activeColor)
            labelIncome.setTextColor(inactiveColor)
        }
    }

    private fun loadFormData() {
        lifecycleScope.launch {
            loading.isVisible = true
            try {
                val categories = repository.getCategories()
                val products = repository.getUserProducts()
                categoryAdapter.submitList(categories)
                productAdapter.submitList(products)
                if (products.isEmpty()) {
                    Toast.makeText(this@CreateMovementActivity, R.string.error_no_products, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@CreateMovementActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading.isVisible = false
            }
        }
    }

    private fun handleSave() {
        val category = categoryAdapter.selectedCategory()
        val product = productAdapter.selectedProduct()
        if (category == null || product == null) {
            Toast.makeText(this, R.string.error_no_products, Toast.LENGTH_SHORT).show()
            return
        }

        val amount = findViewById<EditText>(R.id.input_amount).text
            ?.toString()?.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(this, R.string.error_required_amount, Toast.LENGTH_SHORT).show()
            return
        }

        val categoryId = category.id
        if (categoryId.isNullOrBlank()) {
            Toast.makeText(this, R.string.error_required_category, Toast.LENGTH_SHORT).show()
            return
        }

        val descripcion = findViewById<EditText>(R.id.input_description).text
            ?.toString()?.trim()?.takeIf { it.isNotEmpty() }

        val isScheduled = scheduledSwitch.isChecked
        val recurrence = if (isScheduled) {
            recurrenceOptions.getOrNull(recurrenceSpinner.selectedItemPosition)
                ?: RecurrenceInterval.MONTHLY
        } else {
            RecurrenceInterval.NONE
        }

        val fechaIso = if (isScheduled) {
            val date = scheduledDate
            if (date == null) {
                Toast.makeText(this, R.string.error_required_scheduled_date, Toast.LENGTH_SHORT).show()
                return
            }
            date.atStartOfDay().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        } else {
            LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        }

        lifecycleScope.launch {
            loading.isVisible = true
            saveButton.isEnabled = false
            try {
                repository.createMovement(
                    tipo = movementType,
                    categoriaId = categoryId,
                    productoId = product.idProducto,
                    monto = amount,
                    fechaIso = fechaIso,
                    descripcion = descripcion,
                    isScheduled = isScheduled,
                    recurrenceInterval = recurrence
                )
                setResult(RESULT_OK)
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@CreateMovementActivity,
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
