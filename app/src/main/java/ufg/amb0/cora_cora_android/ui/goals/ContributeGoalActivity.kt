package ufg.amb0.cora_cora_android.ui.goals

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.GoalRepository
import ufg.amb0.cora_cora_android.data.dto.MetaAhorroDto
import java.text.NumberFormat
import java.util.Locale

class ContributeGoalActivity : AppCompatActivity() {

    private val repository = GoalRepository()
    private val moneyFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }

    private val quickAmounts = listOf(50.0, 100.0, 250.0, 500.0)
    private val quickChipIds = listOf(
        R.id.chip_amount_50,
        R.id.chip_amount_100,
        R.id.chip_amount_250,
        R.id.chip_amount_500
    )

    private var goal: MetaAhorroDto? = null
    private var suppressChipClear = false

    private lateinit var loading: CircularProgressIndicator
    private lateinit var saveButton: MaterialButton
    private lateinit var amountInput: EditText
    private lateinit var chipGroup: ChipGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contribute_goal)

        val goalId = intent.getStringExtra(EXTRA_GOAL_ID)
        if (goalId.isNullOrBlank()) {
            finish()
            return
        }

        findViewById<ImageButton>(R.id.btn_nav).apply {
            setImageResource(R.drawable.ic_close)
            setOnClickListener { finish() }
        }
        findViewById<TextView>(R.id.text_toolbar_title).apply {
            visibility = View.VISIBLE
            setText(R.string.goals_contribute_title)
        }

        loading = findViewById(R.id.contribute_loading)
        saveButton = findViewById(R.id.btn_contribute_goal)
        amountInput = findViewById(R.id.input_contribute_amount)
        chipGroup = findViewById(R.id.chip_contribute_amounts)

        setupQuickChips()
        amountInput.doAfterTextChanged {
            if (!suppressChipClear) {
                chipGroup.clearCheck()
            }
        }

        saveButton.setOnClickListener { handleContribute(goalId) }
        loadGoal(goalId)
    }

    private fun setupQuickChips() {
        quickChipIds.zip(quickAmounts).forEach { (chipId, amount) ->
            findViewById<Chip>(chipId).setOnCheckedChangeListener { chip, isChecked ->
                if (isChecked) {
                    suppressChipClear = true
                    amountInput.setText(formatAmountForInput(amount))
                    suppressChipClear = false
                    quickChipIds.forEach { otherId ->
                        if (otherId != chip.id) {
                            findViewById<Chip>(otherId).isChecked = false
                        }
                    }
                }
            }
        }
    }

    private fun formatAmountForInput(amount: Double): String =
        if (amount % 1.0 == 0.0) amount.toLong().toString() else "%.2f".format(amount)

    private fun loadGoal(goalId: String) {
        lifecycleScope.launch {
            loading.isVisible = true
            try {
                goal = repository.getGoalById(goalId)
                val meta = goal
                if (meta == null) {
                    Toast.makeText(this@ContributeGoalActivity, R.string.home_load_error, Toast.LENGTH_LONG).show()
                    finish()
                    return@launch
                }
                bindGoal(meta)
            } catch (e: Exception) {
                Toast.makeText(
                    this@ContributeGoalActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
                finish()
            } finally {
                loading.isVisible = false
            }
        }
    }

    private fun bindGoal(meta: MetaAhorroDto) {
        val pct = GoalUiMapper.progressPercent(meta)
        val remaining = (meta.montoObjetivo - meta.montoActual).coerceAtLeast(0.0)

        findViewById<TextView>(R.id.text_contribute_goal_name).text = meta.nombreMetaAhorro
        findViewById<TextView>(R.id.text_contribute_progress).text = getString(
            R.string.goals_contribute_current,
            moneyFormat.format(meta.montoActual),
            moneyFormat.format(meta.montoObjetivo)
        )
        findViewById<TextView>(R.id.text_contribute_remaining).text = getString(
            R.string.goals_contribute_remaining,
            moneyFormat.format(remaining)
        )
        findViewById<LinearProgressIndicator>(R.id.progress_contribute_goal).progress = pct

        if (remaining <= 0) {
            saveButton.isEnabled = false
            findViewById<TextView>(R.id.text_contribute_remaining).text =
                getString(R.string.goals_progress_format, 100)
        }
    }

    private fun handleContribute(goalId: String) {
        val amount = amountInput.text?.toString()?.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(this, R.string.error_goal_contribute_amount, Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            loading.isVisible = true
            saveButton.isEnabled = false
            try {
                repository.contributeToGoal(goalId, amount)
                Toast.makeText(this@ContributeGoalActivity, R.string.goals_contribute_success, Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@ContributeGoalActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading.isVisible = false
                saveButton.isEnabled = goal?.let { g ->
                    g.montoActual < g.montoObjetivo
                } ?: true
            }
        }
    }

    companion object {
        const val EXTRA_GOAL_ID = "extra_goal_id"
    }
}
