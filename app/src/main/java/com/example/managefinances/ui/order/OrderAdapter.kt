package com.example.managefinances.ui.order

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.managefinances.R
import com.example.managefinances.model.EntrustOrder
import java.text.SimpleDateFormat
import java.util.*

/**
 * 委託訂單列表適配器
 */
class OrderAdapter(
    private var orders: List<EntrustOrder>,
    private val isCurrent: Boolean = true,
    private val onCancelClick: (Long) -> Unit = {}
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    class OrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvStockCode: TextView = view.findViewById(R.id.tv_stock_code)
        val tvOrderType: TextView = view.findViewById(R.id.tv_order_type)
        val tvStatus: TextView = view.findViewById(R.id.tv_status)
        val tvPrice: TextView = view.findViewById(R.id.tv_price)
        val tvQuantity: TextView = view.findViewById(R.id.tv_quantity)
        val tvDealQuantity: TextView = view.findViewById(R.id.tv_deal_quantity)
        val tvTime: TextView = view.findViewById(R.id.tv_time)
        val btnCancel: Button = view.findViewById(R.id.btn_cancel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]

        // 股票代碼（這裡需要通過 stockId 查詢，暫時顯示ID）
        holder.tvStockCode.text = "股票 #${order.stockId}"

        // 委託類型
        val orderTypeText = when (order.orderType) {
            "buy" -> "買入"
            "sell" -> "賣出"
            else -> order.orderType
        }
        holder.tvOrderType.text = orderTypeText
        holder.tvOrderType.setBackgroundColor(
            if (order.orderType == "buy") Color.parseColor("#F44336")
            else Color.parseColor("#4CAF50")
        )

        // 狀態
        val statusText = when (order.status) {
            "pending" -> "待成交"
            "partial" -> "部分成交"
            "completed" -> "已成交"
            "cancelled" -> "已撤銷"
            else -> order.status
        }
        holder.tvStatus.text = statusText
        holder.tvStatus.setTextColor(
            when (order.status) {
                "pending" -> Color.parseColor("#2196F3")
                "partial" -> Color.parseColor("#FF9800")
                "completed" -> Color.parseColor("#4CAF50")
                "cancelled" -> Color.parseColor("#999999")
                else -> Color.GRAY
            }
        )

        // 委托价格
        holder.tvPrice.text = String.format("%.2f", order.entrustPrice)

        // 委托数量
        holder.tvQuantity.text = order.entrustQuantity.toString()

        // 已成交数量
        holder.tvDealQuantity.text = order.dealQuantity.toString()

        // 委托时间
        holder.tvTime.text = formatDate(order.createdTime)

        // 撤单按钮
        if (isCurrent && (order.status == "pending" || order.status == "partial")) {
            holder.btnCancel.visibility = View.VISIBLE
            holder.btnCancel.setOnClickListener {
                onCancelClick(order.orderId)
            }
        } else {
            holder.btnCancel.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = orders.size

    /**
     * 更新数据
     */
    fun updateData(newOrders: List<EntrustOrder>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    /**
     * 格式化日期
     */
    private fun formatDate(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(date)
    }
}



