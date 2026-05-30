package ufg.amb0.cora_cora_android.ui.goals

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.progressindicator.LinearProgressIndicator
import ufg.amb0.cora_cora_android.R
import ufg.amb0.cora_cora_android.data.dto.MetaAhorroDto

class GoalsCompactAdapter(
    private val onGoalClick: (MetaAhorroDto) -> Unit,
    private val onNewGoalClick: () -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val goals = mutableListOf<MetaAhorroDto>()

    fun submitGoals(list: List<MetaAhorroDto>) {
        goals.clear()
        goals.addAll(list)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int =
        if (position < goals.size) VIEW_GOAL else VIEW_NEW

    override fun getItemCount(): Int = goals.size + 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_GOAL -> GoalViewHolder(
                inflater.inflate(R.layout.item_goal_compact, parent, false)
            )
            else -> NewGoalViewHolder(
                inflater.inflate(R.layout.item_goal_new, parent, false),
                onNewGoalClick
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is GoalViewHolder) {
            holder.bind(goals[position])
        }
    }

    inner class GoalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val name: TextView = itemView.findViewById(R.id.text_goal_compact_name)
        private val percent: TextView = itemView.findViewById(R.id.text_goal_compact_percent)
        private val progress: LinearProgressIndicator = itemView.findViewById(R.id.progress_goal_compact)

        fun bind(goal: MetaAhorroDto) {
            name.text = goal.nombreMetaAhorro
            val pct = GoalUiMapper.progressPercent(goal)
            percent.text = itemView.context.getString(R.string.goals_progress_format, pct)
            progress.progress = pct
            itemView.setOnClickListener { onGoalClick(goal) }
        }
    }

    inner class NewGoalViewHolder(
        itemView: View,
        onClick: () -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        init {
            itemView.setOnClickListener { onClick() }
        }
    }

    companion object {
        private const val VIEW_GOAL = 0
        private const val VIEW_NEW = 1
    }
}
