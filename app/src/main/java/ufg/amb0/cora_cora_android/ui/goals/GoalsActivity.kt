package ufg.amb0.cora_cora_android.ui.goals

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.GoalRepository
import ufg.amb0.cora_cora_android.data.dto.MetaAhorroDto
import java.text.NumberFormat
import java.util.Locale

class GoalsActivity : AppCompatActivity() {

    private val repository = GoalRepository()
    private val moneyFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }

    private lateinit var refreshLayout: SwipeRefreshLayout
    private lateinit var content: View
    private lateinit var emptyState: View
    private lateinit var loading: CircularProgressIndicator
    private lateinit var compactAdapter: GoalsCompactAdapter
    private val createGoalLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            loadGoals()
        }
    }

    private val contributeLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            loadGoals()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_goals)

        refreshLayout = findViewById(R.id.goals_refresh)
        content = findViewById(R.id.goals_content)
        emptyState = findViewById(R.id.goals_empty)
        loading = findViewById(R.id.goals_loading)

        findViewById<ImageButton>(R.id.btn_goals_back).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btn_goals_add).setOnClickListener { openCreateGoal() }
        findViewById<MaterialButton>(R.id.btn_empty_create_goal).setOnClickListener { openCreateGoal() }

        compactAdapter = GoalsCompactAdapter(
            onGoalClick = { openContribute(it) },
            onNewGoalClick = { openCreateGoal() }
        )
        findViewById<RecyclerView>(R.id.recycler_goals_compact).apply {
            layoutManager = LinearLayoutManager(this@GoalsActivity, RecyclerView.HORIZONTAL, false)
            adapter = compactAdapter
        }

        refreshLayout.setOnRefreshListener { loadGoals() }
        loadGoals()
    }

    private fun openCreateGoal() {
        createGoalLauncher.launch(Intent(this, CreateGoalActivity::class.java))
    }

    private fun openContribute(goal: MetaAhorroDto) {
        contributeLauncher.launch(
            Intent(this, ContributeGoalActivity::class.java)
                .putExtra(ContributeGoalActivity.EXTRA_GOAL_ID, goal.idMetaAhorro)
        )
    }

    private fun loadGoals() {
        lifecycleScope.launch {
            if (!refreshLayout.isRefreshing) {
                loading.isVisible = true
            }
            try {
                val goals = repository.getUserGoals()
                bindGoals(goals)
            } catch (e: Exception) {
                Toast.makeText(
                    this@GoalsActivity,
                    e.message ?: getString(R.string.home_load_error),
                    Toast.LENGTH_LONG
                ).show()
                bindGoals(emptyList())
            } finally {
                loading.isVisible = false
                refreshLayout.isRefreshing = false
            }
        }
    }

    private fun bindGoals(goals: List<MetaAhorroDto>) {
        val hasGoals = goals.isNotEmpty()
        content.isVisible = hasGoals
        emptyState.isVisible = !hasGoals

        if (!hasGoals) return

        val featured = goals.first()
        val others = goals.drop(1)

        bindFeatured(featured)
        compactAdapter.submitGoals(others)
    }

    private fun bindFeatured(goal: MetaAhorroDto) {
        val featuredRoot = findViewById<View>(R.id.featured_goal)
        val canContribute = goal.montoActual < goal.montoObjetivo
        val pct = GoalUiMapper.progressPercent(goal)
        val onTrack = GoalUiMapper.isOnTrack(goal)

        featuredRoot.findViewById<TextView>(R.id.text_goal_status).text =
            getString(if (onTrack) R.string.goals_on_track else R.string.goals_pending)
        featuredRoot.findViewById<TextView>(R.id.text_goal_featured_name).text =
            goal.nombreMetaAhorro
        featuredRoot.findViewById<TextView>(R.id.text_goal_featured_percent).text =
            getString(R.string.goals_progress_format, pct)
        featuredRoot.findViewById<TextView>(R.id.text_goal_saved).text =
            getString(R.string.goals_saved_format, moneyFormat.format(goal.montoActual))
        featuredRoot.findViewById<TextView>(R.id.text_goal_target).text =
            getString(R.string.goals_target_format, moneyFormat.format(goal.montoObjetivo))
        featuredRoot.findViewById<LinearProgressIndicator>(R.id.progress_goal_featured).progress = pct

        featuredRoot.findViewById<MaterialButton>(R.id.btn_goal_contribute).apply {
            isVisible = canContribute
            isEnabled = canContribute
            setOnClickListener { openContribute(goal) }
        }
    }
}
