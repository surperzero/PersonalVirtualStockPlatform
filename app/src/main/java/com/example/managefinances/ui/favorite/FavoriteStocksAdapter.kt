package com.example.managefinances.ui.favorite

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.managefinances.R
import com.example.managefinances.model.FavoriteStock

/**
 * 自選股列表適配器
 */
class FavoriteStocksAdapter(
    private val onItemClick: (FavoriteStock) -> Unit,
    private val onRemoveClick: (FavoriteStock) -> Unit
) : RecyclerView.Adapter<FavoriteStocksAdapter.ViewHolder>() {

    private var items: List<FavoriteStock> = emptyList()

    fun submitList(newItems: List<FavoriteStock>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_stock, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvStockCode: TextView = itemView.findViewById(R.id.tv_stock_code)
        private val tvStockName: TextView = itemView.findViewById(R.id.tv_stock_name)
        private val tvCurrentPrice: TextView = itemView.findViewById(R.id.tv_current_price)
        private val tvChangeRate: TextView = itemView.findViewById(R.id.tv_change_rate)
        private val btnRemove: ImageButton = itemView.findViewById(R.id.btn_remove)

        fun bind(stock: FavoriteStock) {
            tvStockCode.text = stock.stockCode
            tvStockName.text = stock.stockName
            tvCurrentPrice.text = String.format("%.2f", stock.currentPrice)

            val changeRate = stock.changeRate
            tvChangeRate.text = String.format("%+.2f%%", changeRate)
            tvChangeRate.setTextColor(
                when {
                    changeRate > 0 -> Color.parseColor("#F44336") // 紅色（漲）
                    changeRate < 0 -> Color.parseColor("#4CAF50") // 綠色（跌）
                    else -> Color.GRAY
                }
            )

            itemView.setOnClickListener {
                onItemClick(stock)
            }

            btnRemove.setOnClickListener {
                onRemoveClick(stock)
            }
        }
    }
}



