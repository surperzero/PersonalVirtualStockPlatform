package com.example.managefinances.ui.market

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.managefinances.R
import com.example.managefinances.model.MarketIndex

/**
 * 大盘指数适配器
 */
class MarketIndexAdapter : RecyclerView.Adapter<MarketIndexAdapter.ViewHolder>() {

    private var items: List<MarketIndex> = emptyList()

    fun submitList(newItems: List<MarketIndex>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_market_index, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvIndexName: TextView = itemView.findViewById(R.id.tv_index_name)
        private val tvIndexCode: TextView = itemView.findViewById(R.id.tv_index_code)
        private val tvCurrentValue: TextView = itemView.findViewById(R.id.tv_current_value)
        private val tvChangeValue: TextView = itemView.findViewById(R.id.tv_change_value)
        private val tvChangeRate: TextView = itemView.findViewById(R.id.tv_change_rate)
        private val tvOpenValue: TextView = itemView.findViewById(R.id.tv_open_value)
        private val tvHighValue: TextView = itemView.findViewById(R.id.tv_high_value)
        private val tvLowValue: TextView = itemView.findViewById(R.id.tv_low_value)

        fun bind(index: MarketIndex) {
            tvIndexName.text = index.indexName
            tvIndexCode.text = index.indexCode
            tvCurrentValue.text = String.format("%.2f", index.currentValue)
            tvOpenValue.text = String.format("%.2f", index.openValue)
            tvHighValue.text = String.format("%.2f", index.highValue)
            tvLowValue.text = String.format("%.2f", index.lowValue)

            // 涨跌值
            tvChangeValue.text = String.format("%+.2f", index.changeValue)

            // 涨跌幅
            val changeRate = index.changeRate
            tvChangeRate.text = String.format("(%+.2f%%)", changeRate)

            // 根据涨跌设置颜色
            val color = when {
                changeRate > 0 -> Color.parseColor("#F44336") // 红色（涨）
                changeRate < 0 -> Color.parseColor("#4CAF50") // 绿色（跌）
                else -> Color.GRAY
            }
            tvCurrentValue.setTextColor(color)
            tvChangeValue.setTextColor(color)
            tvChangeRate.setTextColor(color)
        }
    }
}



