package com.example.managefinances.ui.assets

import android.content.Intent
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
import com.example.managefinances.model.Balance
import com.example.managefinances.ui.history.TradeHistoryFragment
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class AssetsFragment : Fragment() {

    private val viewModel: AssetsViewModel by viewModels()

    private lateinit var tvTotalAssets: TextView
    private lateinit var tvAvailable: TextView
    private lateinit var tvFrozen: TextView
    private lateinit var tvTotalAssetsDetail: TextView
    private lateinit var tvPositionValue: TextView
    private lateinit var tvTodayProfit: TextView
    private lateinit var tvTotalProfit: TextView
    private lateinit var btnStatistics: Button
    private lateinit var btnHistory: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_assets, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 初始化视图
        tvTotalAssets = view.findViewById(R.id.tv_total_assets)
        tvAvailable = view.findViewById(R.id.tv_available)
        tvFrozen = view.findViewById(R.id.tv_frozen)
        tvTotalAssetsDetail = view.findViewById(R.id.tv_total_assets_detail)
        tvPositionValue = view.findViewById(R.id.tv_position_value)
        tvTodayProfit = view.findViewById(R.id.tv_today_profit)
        tvTotalProfit = view.findViewById(R.id.tv_total_profit)
        btnStatistics = view.findViewById(R.id.btn_statistics)
        btnHistory = view.findViewById(R.id.btn_history)
        progressBar = view.findViewById(R.id.progress_bar)

        setupListeners()
        setupObservers()
        viewModel.fetchBalance()
    }

    override fun onResume() {
        super.onResume()
        // 页面可见时刷新数据
        viewModel.fetchBalance()
    }

    /**
     * 供外部调用的刷新方法
     */
    fun refreshData() {
        viewModel.fetchBalance()
    }

    private fun setupListeners() {
        // 资产统计按钮
        btnStatistics.setOnClickListener {
            // 跳转到资产统计详情页面
            val fragment = AssetStatisticsFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        // 交易记录按钮
        btnHistory.setOnClickListener {
            val fragment = TradeHistoryFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupObservers() {
        viewModel.balance.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                }
                is DataState.Success -> {
                    progressBar.visibility = View.GONE
                    updateUI(state.data)
                }
                is DataState.Error -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun updateUI(balance: Balance) {
        // 顶部卡片 - 总资产和资金信息
        tvTotalAssets.text = String.format(Locale.US, "%.2f", balance.totalAsset)
        tvAvailable.text = String.format(Locale.US, "%.2f", balance.currentCapital)
        tvFrozen.text = String.format(Locale.US, "%.2f", balance.frozenCapital)

        // 计算持仓市值 = 总资产 - 可用资金 - 冻结资金
        val positionValue = balance.totalAsset - balance.currentCapital - balance.frozenCapital

        // 统计卡片 - 总资产和持仓市值
        tvTotalAssetsDetail.text = String.format(Locale.US, "%.0f", balance.totalAsset)
        tvPositionValue.text = String.format(Locale.US, "%.0f", positionValue)

        // 盈亏信息
        val totalProfitLoss = balance.totalProfitLoss
        tvTotalProfit.text = String.format(Locale.US, "%+.2f", totalProfitLoss)
        
        // 设置盈亏颜色
        val profitColor = when {
            totalProfitLoss > 0 -> Color.parseColor("#F44336") // 红色（涨）
            totalProfitLoss < 0 -> Color.parseColor("#4CAF50") // 绿色（跌）
            else -> Color.GRAY
        }
        tvTotalProfit.setTextColor(profitColor)
        
        // 今日盈亏默认为0（后续可以从后端获取）
        tvTodayProfit.text = "+0.00"
        tvTodayProfit.setTextColor(Color.GRAY)
    }
}
