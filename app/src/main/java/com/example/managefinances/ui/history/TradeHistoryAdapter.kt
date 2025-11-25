package com.example.managefinances.ui.history

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.managefinances.R
import com.example.managefinances.model.TradeRecord
import java.text.SimpleDateFormat
import java.util.*

/**
 * 交易历史列表适配器
 */
class TradeHistoryAdapter(
    private var records: List<TradeRecord>
) : RecyclerView.Adapter<TradeHistoryAdapter.TradeHistoryViewHolder>() {

    class TradeHistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvStockCode: TextView = view.findViewById(R.id.tv_stock_code)
        val tvStockName: TextView? = view.findViewById(R.id.tv_stock_name) // 可能为null，如果布局中没有
        val tvTradeType: TextView = view.findViewById(R.id.tv_trade_type)
        val tvTime: TextView = view.findViewById(R.id.tv_time)
        val tvPrice: TextView = view.findViewById(R.id.tv_price)
        val tvQuantity: TextView = view.findViewById(R.id.tv_quantity)
        val tvAmount: TextView = view.findViewById(R.id.tv_amount)
        val tvFee: TextView = view.findViewById(R.id.tv_fee)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TradeHistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_trade_record, parent, false)
        return TradeHistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: TradeHistoryViewHolder, position: Int) {
        val record = records[position]

        // 股票代码和名称
        if (record.stockCode.isNotEmpty()) {
            holder.tvStockCode.text = record.stockCode
            holder.tvStockName?.text = record.stockName
        } else {
            // 如果没有股票代码，显示ID（兼容旧数据）
            holder.tvStockCode.text = "股票 #${record.stockId}"
            holder.tvStockName?.text = ""
        }

        // 交易类型
        val tradeTypeText = when (record.tradeType) {
            "buy" -> "买入"
            "sell" -> "卖出"
            else -> record.tradeType
        }
        holder.tvTradeType.text = tradeTypeText
        holder.tvTradeType.setBackgroundColor(
            if (record.tradeType == "buy") Color.parseColor("#F44336")
            else Color.parseColor("#4CAF50")
        )

        // 交易时间
        holder.tvTime.text = formatDate(record.tradeTime)

        // 交易价格
        holder.tvPrice.text = String.format("%.2f", record.tradePrice)

        // 交易数量（格式：100股）
        holder.tvQuantity.text = "${record.tradeQuantity}股"

        // 交易金额（格式：168,500）
        holder.tvAmount.text = String.format("%.0f", record.tradeAmount)
        holder.tvAmount.setTextColor(
            if (record.tradeType == "buy") Color.parseColor("#F44336")
            else Color.parseColor("#4CAF50")
        )

        // 手续费（格式：手续费: ¥8.42）
        holder.tvFee.text = String.format("手续费: ¥%.2f", record.fee)
    }

    override fun getItemCount(): Int = records.size

    /**
     * 更新数据
     */
    fun updateData(newRecords: List<TradeRecord>) {
        records = newRecords
        notifyDataSetChanged()
    }

    /**
     * 格式化日期
     */
    private fun formatDate(date: Date): String {
        val sdf = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
        return sdf.format(date)
    }
}



