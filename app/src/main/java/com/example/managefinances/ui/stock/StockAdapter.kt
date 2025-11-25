package com.example.managefinances.ui.stock

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.managefinances.R
import com.example.managefinances.model.StockInfo
import com.example.managefinances.model.StockWithPrice

class StockAdapter(
    private var stocks: List<StockWithPrice> = emptyList()
) : RecyclerView.Adapter<StockAdapter.StockViewHolder>() {

    var onItemClick: ((String) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_stock, parent, false)
        return StockViewHolder(view)
    }

    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        val stock = stocks[position]
        holder.bind(stock)
        holder.itemView.setOnClickListener {
            onItemClick?.invoke(stock.stockCode)
        }
    }

    override fun getItemCount(): Int = stocks.size

    fun updateData(newStocks: List<StockWithPrice>) {
        this.stocks = newStocks
        notifyDataSetChanged()
    }

    class StockViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.tv_stock_name)
        private val codeTextView: TextView = itemView.findViewById(R.id.tv_stock_code)
        private val priceTextView: TextView = itemView.findViewById(R.id.tv_current_price)
        private val changeValueTextView: TextView = itemView.findViewById(R.id.tv_change_value)
        private val changeRateTextView: TextView = itemView.findViewById(R.id.tv_change_rate)
        private val volumeTextView: TextView = itemView.findViewById(R.id.tv_volume)
        private val turnoverTextView: TextView = itemView.findViewById(R.id.tv_turnover)

        fun bind(stock: StockWithPrice) {
            // 基本信息
            nameTextView.text = stock.stockName
            codeTextView.text = stock.stockCode
            
            // 价格信息
            if (stock.price != null) {
                val price = stock.price
                
                // 当前价格
                priceTextView.text = String.format("%.2f", price.currentPrice)
                
                // 涨跌值
                val changeValue = price.currentPrice - price.openPrice
                changeValueTextView.text = String.format("%+.2f", changeValue)
                
                // 涨跌幅
                changeRateTextView.text = String.format("%+.2f%%", price.changeRate)
                
                // 成交量（格式化为万手）
                val volumeInWan = price.volume / 10000.0
                volumeTextView.text = if (volumeInWan >= 10000) {
                    String.format("%.2f亿手", volumeInWan / 10000)
                } else {
                    String.format("%.2f万手", volumeInWan)
                }
                
                // 成交额（格式化为亿）
                val turnoverInYi = price.turnover / 100000000.0
                turnoverTextView.text = String.format("%.2f亿", turnoverInYi)
                
                // 设置涨跌颜色（涨红跌绿）
                val color = when {
                    stock.isUp -> Color.parseColor("#F44336")    // 红色（涨）
                    stock.isDown -> Color.parseColor("#4CAF50")  // 绿色（跌）
                    else -> Color.GRAY                            // 平盘
                }
                priceTextView.setTextColor(color)
                changeValueTextView.setTextColor(color)
                changeRateTextView.setTextColor(color)
                
            } else {
                // 无价格数据时显示占位符
                priceTextView.text = "--"
                changeValueTextView.text = "--"
                changeRateTextView.text = "--"
                volumeTextView.text = "--"
                turnoverTextView.text = "--"
                
                // 设置默认颜色
                priceTextView.setTextColor(Color.GRAY)
                changeValueTextView.setTextColor(Color.GRAY)
                changeRateTextView.setTextColor(Color.GRAY)
            }
        }
    }
}
