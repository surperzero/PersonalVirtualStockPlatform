package com.example.managefinances.ui.ranking

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.managefinances.R
import com.example.managefinances.model.UserRanking

/**
 * 用戶排行榜適配器
 */
class UserRankingAdapter(
    private val onItemClick: (UserRanking) -> Unit
) : RecyclerView.Adapter<UserRankingAdapter.ViewHolder>() {

    private var items: List<UserRanking> = emptyList()

    fun submitList(newItems: List<UserRanking>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_ranking, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvRank: TextView = itemView.findViewById(R.id.tv_rank)
        private val tvUsername: TextView = itemView.findViewById(R.id.tv_username)
        private val tvTotalAssets: TextView = itemView.findViewById(R.id.tv_total_assets)
        private val tvProfitRate: TextView = itemView.findViewById(R.id.tv_profit_rate)

        fun bind(ranking: UserRanking) {
            // 排名
            tvRank.text = ranking.rank.toString()
            when (ranking.rank) {
                1 -> {
                    tvRank.setTextColor(Color.parseColor("#FFD700")) // 金色
                    tvRank.textSize = 20f
                }
                2 -> {
                    tvRank.setTextColor(Color.parseColor("#C0C0C0")) // 銀色
                    tvRank.textSize = 18f
                }
                3 -> {
                    tvRank.setTextColor(Color.parseColor("#CD7F32")) // 銅色
                    tvRank.textSize = 18f
                }
                else -> {
                    tvRank.setTextColor(Color.GRAY)
                    tvRank.textSize = 16f
                }
            }

            // 用戶名
            tvUsername.text = ranking.username

            // 總資產
            tvTotalAssets.text = String.format("¥%.2f", ranking.totalAssets)

            // 收益率
            val profitRate = ranking.profitRate
            tvProfitRate.text = String.format("%+.2f%%", profitRate)
            tvProfitRate.setTextColor(
                when {
                    profitRate > 0 -> Color.parseColor("#F44336") // 紅色（漲）
                    profitRate < 0 -> Color.parseColor("#4CAF50") // 綠色（跌）
                    else -> Color.GRAY
                }
            )

            itemView.setOnClickListener {
                onItemClick(ranking)
            }
        }
    }
}



