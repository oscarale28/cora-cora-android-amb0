package ufg.amb0.cora_cora_android.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.auth.AuthManager
import ufg.amb0.cora_cora_android.auth.AuthService
import ufg.amb0.cora_cora_android.auth.LoginActivity
import ufg.amb0.cora_cora_android.config.SupabaseClient
import ufg.amb0.cora_cora_android.data.dto.HomeData
import ufg.amb0.cora_cora_android.ui.log.LogOptionsOverlay
import ufg.amb0.cora_cora_android.ui.calendar.CalendarActivity
import ufg.amb0.cora_cora_android.ui.goals.GoalsActivity
import ufg.amb0.cora_cora_android.ui.wallet.WalletActivity
import ufg.amb0.cora_cora_android.ui.movement.CreateMovementActivity
import ufg.amb0.cora_cora_android.ui.product.ProductTypeSelectionActivity
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class HomeActivity : AppCompatActivity() {
    private val viewModel: HomeViewModel by viewModels()

    private lateinit var greetingLabel: TextView
    private lateinit var userName: TextView
    private lateinit var avatarInitial: TextView
    private lateinit var balanceAmount: TextView
    private lateinit var trendChipContainer: LinearLayout
    private lateinit var insightSection: LinearLayout
    private lateinit var goalProgress: LinearProgressIndicator
    private lateinit var goalProgressBadge: TextView
    private lateinit var goalTitle: TextView
    private lateinit var cardBalanceAmount: TextView
    private lateinit var cardDueDate: TextView
    private lateinit var cardBalanceCard: LinearLayout
    private lateinit var rewardsRecycler: RecyclerView
    private lateinit var scheduledRecycler: RecyclerView
    private lateinit var activityRecycler: RecyclerView
    private lateinit var rewardsEmpty: TextView
    private lateinit var scheduledEmpty: TextView
    private lateinit var activityEmpty: TextView
    private lateinit var homeRefresh: SwipeRefreshLayout
    private lateinit var homeLoading: CircularProgressIndicator

    private val rewardAdapter = HomeRewardAdapter()
    private val scheduledAdapter = HomeScheduledPaymentAdapter()
    private val activityAdapter = HomeActivityAdapter()

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    private lateinit var logOverlay: LogOptionsOverlay

    private val flowResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            loadHomeData()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        loadHomeData()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        AuthManager.init(this)
        setupWindowInsets()
        bindViews()
        setupHeader()
        setupRecyclerViews()
        setupBottomNav()
        setupLinkStubs()
        setupRefresh()
        observeHomeState()
        loadHomeData()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home_scroll)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, systemBars.top, 0, 0)
            insets
        }
    }

    private fun bindViews() {
        greetingLabel = findViewById(R.id.greeting_label)
        userName = findViewById(R.id.user_name)
        avatarInitial = findViewById(R.id.avatar_initial)
        balanceAmount = findViewById(R.id.balance_amount)
        trendChipContainer = findViewById(R.id.trend_chip_container)
        insightSection = findViewById(R.id.home_insight_section)
        goalProgress = findViewById(R.id.goal_progress)
        goalProgressBadge = findViewById(R.id.goal_progress_badge)
        goalTitle = findViewById(R.id.goal_title)
        cardBalanceAmount = findViewById(R.id.card_balance_amount)
        cardDueDate = findViewById(R.id.card_due_date)
        cardBalanceCard = findViewById(R.id.card_balance_card)
        rewardsRecycler = findViewById(R.id.rewards_recycler)
        scheduledRecycler = findViewById(R.id.scheduled_recycler)
        activityRecycler = findViewById(R.id.activity_recycler)
        rewardsEmpty = findViewById(R.id.rewards_empty)
        scheduledEmpty = findViewById(R.id.scheduled_empty)
        activityEmpty = findViewById(R.id.activity_empty)
        homeRefresh = findViewById(R.id.home_refresh)
        homeLoading = findViewById(R.id.home_loading)

        trendChipContainer.isVisible = false
        insightSection.isVisible = false
    }

    private fun setupHeader() {
        val displayName = resolveUserDisplayName()
        greetingLabel.setText(resolveGreetingResId())
        userName.text = displayName
        avatarInitial.text = displayName.firstOrNull()?.uppercase() ?: "U"
    }

    private fun setupRecyclerViews() {
        rewardsRecycler.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rewardsRecycler.adapter = rewardAdapter

        scheduledRecycler.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        scheduledRecycler.adapter = scheduledAdapter

        activityRecycler.layoutManager = LinearLayoutManager(this)
        activityRecycler.adapter = activityAdapter
    }

    private fun setupRefresh() {
        homeRefresh.setOnRefreshListener { loadHomeData() }
    }

    private fun observeHomeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        is HomeScreenState.Loading -> showLoading(true)
                        is HomeScreenState.Success -> {
                            showLoading(false)
                            bindHomeData(state.data)
                        }
                        is HomeScreenState.Error -> {
                            showLoading(false)
                            Toast.makeText(
                                this@HomeActivity,
                                state.message,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }
    }

    private fun loadHomeData() {
        val userId = SupabaseClient.auth.currentUserOrNull()?.id
        if (userId == null) {
            navigateToLogin()
            return
        }
        viewModel.loadHomeData(userId)
    }

    private fun showLoading(loading: Boolean) {
        val showOverlay = loading && !homeRefresh.isRefreshing
        homeLoading.isVisible = showOverlay
        if (!loading) {
            homeRefresh.isRefreshing = false
        }
    }

    private fun bindHomeData(data: HomeData) {
        balanceAmount.text = currencyFormat.format(data.totalBalance)

        val rewardItems = HomeMapper.toRewardItems(data.products)
        rewardAdapter.submitItems(rewardItems)
        rewardsRecycler.isVisible = rewardItems.isNotEmpty()
        rewardsEmpty.isVisible = rewardItems.isEmpty()

        val goal = data.topGoal
        if (goal != null) {
            goalTitle.text = goal.nombreMetaAhorro
            val progress = HomeMapper.goalProgressPercent(goal)
            goalProgress.progress = progress
            goalProgressBadge.text = getString(R.string.home_goal_progress_format, progress)
            goalProgressBadge.isVisible = true
            goalProgress.isVisible = true
        } else {
            goalTitle.text = getString(R.string.home_no_goal)
            goalProgressBadge.isVisible = false
            goalProgress.isVisible = false
        }

        val card = data.primaryCard
        if (card != null) {
            cardBalanceCard.isVisible = true
            cardBalanceAmount.text = currencyFormat.format(card.saldoActual ?: 0.0)
            cardDueDate.text = HomeMapper.formatDueDate(card) ?: getString(R.string.home_due_date)
        } else {
            cardBalanceCard.isVisible = true
            cardBalanceAmount.text = currencyFormat.format(0.0)
            cardDueDate.text = getString(R.string.home_no_card)
        }

        val scheduledItems = HomeMapper.toScheduledItems(data.scheduledPayments)
        scheduledAdapter.submitItems(scheduledItems)
        scheduledRecycler.isVisible = scheduledItems.isNotEmpty()
        scheduledEmpty.isVisible = scheduledItems.isEmpty()

        val activityItems = HomeMapper.toActivityItems(data.recentActivity)
        activityAdapter.submitItems(activityItems)
        activityRecycler.isVisible = activityItems.isNotEmpty()
        activityEmpty.isVisible = activityItems.isEmpty()
    }

    private fun resolveGreetingResId(): Int {
        return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 0..11 -> R.string.home_greeting_morning
            in 12..17 -> R.string.home_greeting_afternoon
            else -> R.string.home_greeting_evening
        }
    }

    private fun resolveUserDisplayName(): String {
        val user = SupabaseClient.auth.currentUserOrNull() ?: return getString(R.string.home_default_user)
        val metadata = user.userMetadata
        val nombre = metadata?.get("nombre_usuario")?.toString()?.trim('"')
        if (!nombre.isNullOrBlank()) return nombre
        return user.email?.substringBefore("@") ?: getString(R.string.home_default_user)
    }

    private fun setupBottomNav() {
        val fab = findViewById<FloatingActionButton>(R.id.nav_fab)
        logOverlay = LogOptionsOverlay(
            context = this,
            anchor = fab,
            onProductClick = {
                flowResultLauncher.launch(
                    Intent(this, ProductTypeSelectionActivity::class.java)
                )
            },
            onMovementClick = {
                flowResultLauncher.launch(
                    Intent(this, CreateMovementActivity::class.java)
                )
            }
        )
        fab.setOnClickListener { logOverlay.toggle() }
        findViewById<ImageButton>(R.id.nav_charts).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }
        findViewById<ImageButton>(R.id.nav_wallet).setOnClickListener {
            startActivity(Intent(this, GoalsActivity::class.java))
        }
        findViewById<ImageButton>(R.id.nav_profile).setOnClickListener {
            logout()
        }
        findViewById<ImageButton>(R.id.notifications_button).setOnClickListener {
            showComingSoon()
        }
    }

    private fun setupLinkStubs() {
        val stubClick = View.OnClickListener { showComingSoon() }
        findViewById<TextView>(R.id.rewards_view_details).setOnClickListener {
            startActivity(Intent(this, WalletActivity::class.java))
        }
        findViewById<TextView>(R.id.scheduled_calendar_link).setOnClickListener {
            startActivity(Intent(this, CalendarActivity::class.java))
        }
        findViewById<View>(R.id.card_home_goal).setOnClickListener {
            startActivity(Intent(this, GoalsActivity::class.java))
        }
        findViewById<TextView>(R.id.activity_view_all).setOnClickListener(stubClick)
    }

    private fun showComingSoon() {
        Toast.makeText(this, R.string.home_coming_soon, Toast.LENGTH_SHORT).show()
    }

    private fun logout() {
        AuthManager.getAuthService().signOut(object : AuthService.AuthCallback {
            override fun onSuccess(result: AuthService.AuthResult) {
                AuthManager.setUnauthenticated()
                navigateToLogin()
            }

            override fun onError(message: String) {
                Toast.makeText(this@HomeActivity, message, Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
