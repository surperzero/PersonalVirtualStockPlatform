package com.example.managefinances.ui.portfolio

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.managefinances.R
import com.example.managefinances.model.PositionWithPrice
import java.util.Locale

class PortfolioAdapter(
    private var positions: List<PositionWithPrice> = emptyList()
) : RecyclerView.Adapter<PortfolioAdapter.PositionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PositionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_position, parent, false)
        return PositionViewHolder(view)
    }

    override fun onBindViewHolder(holder: PositionViewHolder, position: Int) {
        holder.bind(positions[position])
    }

    override fun getItemCount(): Int = positions.size

    fun updateData(newPositions: List<PositionWithPrice>) {
        this.positions = newPositions
        notifyDataSetChanged()
    }

    class PositionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvStockName: TextView = itemView.findViewById(R.id.tv_stock_name)
        private val tvStockCode: TextView = itemView.findViewById(R.id.tv_stock_code)
        private val tvCurrentPrice: TextView = itemView.findViewById(R.id.tv_current_price)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tv_quantity)
        private val tvCostPrice: TextView = itemView.findViewById(R.id.tv_cost_price)
        private val tvMarketValue: TextView = itemView.findViewById(R.id.tv_market_value)
        private val tvProfitLoss: TextView = itemView.findViewById(R.id.tv_profit_loss)
        private val tvProfitRate: TextView = itemView.findViewById(R.id.tv_profit_rate)

        fun bind(positionWithPrice: PositionWithPrice) {
            // 股票代码和名称
            tvStockCode.text = positionWithPrice.stockCode
            tvStockName.text = positionWithPrice.stockName

            // 当前价格（使用实时价格）
            tvCurrentPrice.text = String.format(Locale.US, "%.2f", positionWithPrice.realCurrentPrice)

            // 持有数量
            tvQuantity.text = String.format(Locale.US, "%d股", positionWithPrice.holdQuantity)

            // 成本价
            tvCostPrice.text = String.format(Locale.US, "%.2f", positionWithPrice.avgCost)

            // 市值（根据实时价格计算）
            tvMarketValue.text = String.format(Locale.US, "%.0f", positionWithPrice.marketValue)

            // 盈亏金额和盈亏率（根据实时价格计算）
            tvProfitLoss.text = String.format(Locale.US, "%+.2f", positionWithPrice.profitLoss)
            tvProfitRate.text = String.format(Locale.US, "%+.2f%%", positionWithPrice.profitLossRate)

            // 调试日志
            android.util.Log.d("PortfolioAdapter", """
                股票: ${positionWithPrice.stockCode}
                当前价格: ${positionWithPrice.realCurrentPrice}
                成本价: ${positionWithPrice.avgCost}
                持有数量: ${positionWithPrice.holdQuantity}
                市值: ${positionWithPrice.marketValue}
                成本: ${positionWithPrice.totalCost}
                盈亏: ${positionWithPrice.profitLoss}
                盈亏率: ${positionWithPrice.profitLossRate}%
            """.trimIndent())

            // 设置盈亏颜色（涨红跌绿）
            val profitColor = when {
                positionWithPrice.isProfit -> Color.parseColor("#F44336") // 红色（盈利）
                positionWithPrice.isLoss -> Color.parseColor("#4CAF50")   // 绿色（亏损）
                else -> Color.GRAY                                         // 持平
            }
            tvProfitLoss.setTextColor(profitColor)
            tvProfitRate.setTextColor(profitColor)
        }
    }
}
