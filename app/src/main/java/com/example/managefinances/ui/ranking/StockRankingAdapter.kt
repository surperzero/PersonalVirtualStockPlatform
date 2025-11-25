package com.example.managefinances.ui.ranking

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.managefinances.R
import com.example.managefinances.model.StockRanking

/**
 * 股票排行榜適配器
 */
class StockRankingAdapter(
    private val onItemClick: (StockRanking) -> Unit
) : RecyclerView.Adapter<StockRankingAdapter.ViewHolder>() {

    private var items: List<StockRanking> = emptyList()

    fun submitList(newItems: List<StockRanking>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stock_ranking, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvRank: TextView = itemView.findViewById(R.id.tv_rank)
        private val tvStockCode: TextView = itemView.findViewById(R.id.tv_stock_code)
        private val tvStockName: TextView = itemView.findViewById(R.id.tv_stock_name)
        private val tvCurrentPrice: TextView = itemView.findViewById(R.id.tv_current_price)
        private val tvChangeRate: TextView = itemView.findViewById(R.id.tv_change_rate)

        fun bind(ranking: StockRanking) {
            tvRank.text = ranking.rank.toString()
            tvStockCode.text = ranking.stockCode
            tvStockName.text = ranking.stockName
            tvCurrentPrice.text = String.format("%.2f", ranking.currentPrice)

            val changeRate = ranking.changeRate
            tvChangeRate.text = String.format("%+.2f%%", changeRate)
            tvChangeRate.setTextColor(
                when {
                    changeRate > 0 -> Color.parseColor("#F44336") // 紅色（漲）
                    changeRate < 0 -> Color.parseColor("#4CAF50") // 綠色（跌）
                    else -> Color.GRAY
                }
            )

            itemView.setOnClickListener {
                onItemClick(ranking)
            }
        }
    }
}



