package com.example.managefinances.ui.assets

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.managefinances.R
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.AndroidEntryPoint

/**
 * 資產統計 Fragment
 */
@AndroidEntryPoint
class AssetStatisticsFragment : Fragment() {

    private val viewModel: AssetsViewModel by viewModels()

    // UI 組件
    private lateinit var tvTotalAssets: TextView
    private lateinit var tvTotalProfit: TextView
    private lateinit var tvTotalProfitRate: TextView
    private lateinit var tvAvailableFunds: TextView
    private lateinit var tvFrozenFunds: TextView
    private lateinit var tvPositionValue: TextView
    private lateinit var tvPositionProfit: TextView
    private lateinit var tvPositionProfitRate: TextView
    private lateinit var tvStockCount: TextView
    private lateinit var tvTradeCount: TextView
    private lateinit var tvWinTradeCount: TextView
    private lateinit var tvWinRate: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnRefresh: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_asset_statistics, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupListeners()
        setupObservers()
        loadData()
    }

    private fun initViews(view: View) {
        tvTotalAssets = view.findViewById(R.id.tv_total_assets)
        tvTotalProfit = view.findViewById(R.id.tv_total_profit)
        tvTotalProfitRate = view.findViewById(R.id.tv_total_profit_rate)
        tvAvailableFunds = view.findViewById(R.id.tv_available_funds)
        tvFrozenFunds = view.findViewById(R.id.tv_frozen_funds)
        tvPositionValue = view.findViewById(R.id.tv_position_value)
        tvPositionProfit = view.findViewById(R.id.tv_position_profit)
        tvPositionProfitRate = view.findViewById(R.id.tv_position_profit_rate)
        tvStockCount = view.findViewById(R.id.tv_stock_count)
        tvTradeCount = view.findViewById(R.id.tv_trade_count)
        tvWinTradeCount = view.findViewById(R.id.tv_win_trade_count)
        tvWinRate = view.findViewById(R.id.tv_win_rate)
        progressBar = view.findViewById(R.id.progress_bar)
        btnRefresh = view.findViewById(R.id.btn_refresh)
    }

    private fun setupListeners() {
        btnRefresh.setOnClickListener {
            loadData()
        }
    }

    private fun setupObservers() {
        viewModel.statistics.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                }
                is DataState.Success -> {
                    progressBar.visibility = View.GONE
                    displayStatistics(state.data)
                }
                is DataState.Error -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun displayStatistics(stats: com.example.managefinances.model.AssetStatistics) {
        //总资产
        tvTotalAssets.text = String.format("¥%.2f", stats.totalAssets)

        // 总收益
        tvTotalProfit.text = String.format("%+.2f", stats.totalProfit)
        tvTotalProfitRate.text = String.format("(%+.2f%%)", stats.totalProfitRate)
        
        val profitColor = when {
            stats.totalProfitRate > 0 -> Color.parseColor("#F44336") // 紅色
            stats.totalProfitRate < 0 -> Color.parseColor("#4CAF50") // 綠色
            else -> Color.GRAY
        }
        tvTotalProfit.setTextColor(profitColor)
        tvTotalProfitRate.setTextColor(profitColor)

        // 资金金明細
        tvAvailableFunds.text = String.format("¥%.2f", stats.availableFunds)
        tvFrozenFunds.text = String.format("¥%.2f", stats.frozenFunds)
        tvPositionValue.text = String.format("¥%.2f", stats.positionValue)

        // 持倉盈虧
        tvPositionProfit.text = String.format("%+.2f", stats.positionProfit)
        tvPositionProfitRate.text = String.format("(%+.2f%%)", stats.positionProfitRate)
        
        val positionColor = when {
            stats.positionProfitRate > 0 -> Color.parseColor("#F44336")
            stats.positionProfitRate < 0 -> Color.parseColor("#4CAF50")
            else -> Color.GRAY
        }
        tvPositionProfit.setTextColor(positionColor)
        tvPositionProfitRate.setTextColor(positionColor)

        // 持倉股票數
        tvStockCount.text = "${stats.stockCount} 支"

        // 交易統計
        tvTradeCount.text = "${stats.tradeCount} 次"
        tvWinTradeCount.text = "${stats.winTradeCount} 次"
        tvWinRate.text = String.format("%.1f%%", stats.winRate)
    }

    private fun loadData() {
        viewModel.loadStatistics()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}



