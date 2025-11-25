package com.example.managefinances.ui.trade

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.managefinances.R
import com.example.managefinances.ui.order.OrderActivity
import com.example.managefinances.ui.state.DataState
import com.google.android.material.textfield.TextInputLayout
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TradeFragment : Fragment() {

    private val viewModel: TradeViewModel by viewModels()

    private lateinit var btnMyOrders: Button
    private lateinit var etStockCode: EditText
    private lateinit var rgOrderType: RadioGroup
    private lateinit var tilPrice: TextInputLayout
    private lateinit var etPrice: EditText
    private lateinit var etQuantity: EditText
    private lateinit var btnBuy: Button
    private lateinit var btnSell: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_trade, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnMyOrders = view.findViewById(R.id.btn_my_orders)
        etStockCode = view.findViewById(R.id.et_stock_code)
        rgOrderType = view.findViewById(R.id.rg_order_type)
        tilPrice = view.findViewById(R.id.til_price)
        etPrice = view.findViewById(R.id.et_price)
        etQuantity = view.findViewById(R.id.et_quantity)
        btnBuy = view.findViewById(R.id.btn_buy)
        btnSell = view.findViewById(R.id.btn_sell)
        progressBar = view.findViewById(R.id.progress_bar)

        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        // 我的委託按鈕
        btnMyOrders.setOnClickListener {
            val intent = Intent(requireContext(), OrderActivity::class.java)
            startActivity(intent)
        }

        rgOrderType.setOnCheckedChangeListener { _, checkedId ->
            tilPrice.visibility = if (checkedId == R.id.rb_limit_order) View.VISIBLE else View.GONE
        }

        btnBuy.setOnClickListener {
            handleTrade(isBuy = true)
        }

        btnSell.setOnClickListener {
            handleTrade(isBuy = false)
        }
    }

    private fun handleTrade(isBuy: Boolean) {
        val stockCode = etStockCode.text.toString().trim()
        val quantityStr = etQuantity.text.toString().trim()
        val isLimitOrder = rgOrderType.checkedRadioButtonId == R.id.rb_limit_order
        val priceStr = etPrice.text.toString().trim()

        if (stockCode.isEmpty() || quantityStr.isEmpty()) {
            Toast.makeText(requireContext(), "股票代码和数量不能为空", Toast.LENGTH_SHORT).show()
            return
        }

        val quantity = quantityStr.toIntOrNull()
        if (quantity == null || quantity <= 0) {
            Toast.makeText(requireContext(), "请输入有效的数量", Toast.LENGTH_SHORT).show()
            return
        }

        val orderType = if (isLimitOrder) "limit" else "market"
        var price: Double? = null
        if (isLimitOrder) {
            price = priceStr.toDoubleOrNull()
            if (price == null || price <= 0) {
                Toast.makeText(requireContext(), "请输入有效的限价价格", Toast.LENGTH_SHORT).show()
                return
            }
        }

        if (isBuy) {
            viewModel.buyStock(stockCode, quantity, price, orderType)
        } else {
            viewModel.sellStock(stockCode, quantity, price, orderType)
        }
    }

    private fun setupObservers() {
        viewModel.tradeResult.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                }
                is DataState.Success -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "委托成功！订单号: ${state.data.orderId}", Toast.LENGTH_LONG).show()
                    // Clear fields
                    etStockCode.text.clear()
                    etQuantity.text.clear()
                    etPrice.text.clear()
                    
                    // 通知其他頁面刷新數據
                    refreshOtherFragments()
                }
                is DataState.Error -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "委托失败: ${state.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    
    /**
     * 刷新其他 Fragment 的數據（持倉、資產等）
     */
    private fun refreshOtherFragments() {
        // 使用 LocalBroadcastManager 或 EventBus 通知其他 Fragment
        // 這裡使用簡單的方式：直接調用 MainActivity 的刷新方法
        (activity as? com.example.managefinances.MainActivity)?.refreshPortfolioAndAssets()
    }
}
