package com.example.managefinances.ui.stock

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.managefinances.MainActivity
import com.example.managefinances.R
import com.example.managefinances.ui.chart.KLineChartHelper
import com.example.managefinances.ui.favorite.FavoriteViewModel
import com.example.managefinances.ui.state.DataState
import com.github.mikephil.charting.charts.CombinedChart
import dagger.hilt.android.AndroidEntryPoint

/**
 * 股票详情页面
 * 显示股票基本信息和K线图
 */
@AndroidEntryPoint
class StockDetailActivity : AppCompatActivity() {

    private val viewModel: StockDetailViewModel by viewModels()
    private val favoriteViewModel: FavoriteViewModel by viewModels()
    private val chartHelper = KLineChartHelper()

    // UI 组件
    private lateinit var tvStockName: TextView
    private lateinit var tvStockCode: TextView
    private lateinit var tvCurrentPrice: TextView
    private lateinit var tvPriceChange: TextView
    private lateinit var btnFavorite: ImageButton
    private lateinit var klineChart: CombinedChart
    private lateinit var progressBar: ProgressBar
    private lateinit var btnDay: Button
    private lateinit var btnWeek: Button
    private lateinit var btnMonth: Button
    private lateinit var btnBuy: Button
    private lateinit var btnSell: Button

    private var currentStockCode: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stock_detail)

        // 获取传入的股票代码
        currentStockCode = intent.getStringExtra("STOCK_CODE") ?: run {
            Toast.makeText(this, "股票代码不能为空", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews()
        setupChart()
        setupObservers()
        setupListeners()

        // 加载数据
        viewModel.loadStockInfo(currentStockCode)
        viewModel.loadKLineData(currentStockCode, "day", 60)
    }

    /**
     * 初始化视图组件
     */
    private fun initViews() {
        tvStockName = findViewById(R.id.tv_stock_name_detail)
        tvStockCode = findViewById(R.id.tv_stock_code_detail)
        tvCurrentPrice = findViewById(R.id.tv_current_price)
        tvPriceChange = findViewById(R.id.tv_price_change)
        btnFavorite = findViewById(R.id.btn_favorite)
        klineChart = findViewById(R.id.kline_chart)
        progressBar = findViewById(R.id.progress_bar)
        btnDay = findViewById(R.id.btn_day)
        btnWeek = findViewById(R.id.btn_week)
        btnMonth = findViewById(R.id.btn_month)
        btnBuy = findViewById(R.id.btn_buy)
        btnSell = findViewById(R.id.btn_sell)

        // 设置默认选中日K
        updatePeriodButtonState("day")
        
        // 检查收藏状态
        favoriteViewModel.checkFavorite(currentStockCode)
    }

    /**
     * 配置K线图
     */
    private fun setupChart() {
        chartHelper.setupChart(klineChart)
    }

    /**
     * 设置监听器
     */
    private fun setupListeners() {
        // 收藏按钮
        btnFavorite.setOnClickListener {
            favoriteViewModel.toggleFavorite(currentStockCode)
        }

        // 周期选择按钮
        btnDay.setOnClickListener {
            viewModel.switchPeriod(currentStockCode, "day")
            updatePeriodButtonState("day")
        }

        btnWeek.setOnClickListener {
            viewModel.switchPeriod(currentStockCode, "week")
            updatePeriodButtonState("week")
        }

        btnMonth.setOnClickListener {
            viewModel.switchPeriod(currentStockCode, "month")
            updatePeriodButtonState("month")
        }

        // 交易按钮
        btnBuy.setOnClickListener {
            // 跳转到交易页面并预填股票代码
            navigateToTradeTab()
            Toast.makeText(this, "请在交易页面进行买入操作", Toast.LENGTH_SHORT).show()
        }

        btnSell.setOnClickListener {
            // 跳转到交易页面并预填股票代码
            navigateToTradeTab()
            Toast.makeText(this, "请在交易页面进行卖出操作", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 设置数据观察者
     */
    private fun setupObservers() {
        // 观察收藏状态
        favoriteViewModel.isFavorite.observe(this) { isFavorite ->
            updateFavoriteButton(isFavorite)
        }

        // 观察收藏操作结果
        favoriteViewModel.operationResult.observe(this) { state ->
            when (state) {
                is DataState.Success -> {
                    Toast.makeText(this, state.data, Toast.LENGTH_SHORT).show()
                }
                is DataState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        // 观察股票基本信息
        viewModel.stockInfo.observe(this) { state ->
            when (state) {
                is DataState.Loading -> {
                    // 加载中
                }
                is DataState.Success -> {
                    val stockInfo = state.data
                    tvStockName.text = stockInfo.stockName
                    tvStockCode.text = stockInfo.stockCode
                    // 注意：这里需要实时价格数据，目前先显示股票名称和代码
                }
                is DataState.Error -> {
                    Toast.makeText(this, "加载股票信息失败: ${state.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        // 观察K线数据
        viewModel.klineData.observe(this) { state ->
            when (state) {
                is DataState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                }
                is DataState.Success -> {
                    progressBar.visibility = View.GONE
                    val klineData = state.data
                    
                    if (klineData.isNotEmpty()) {
                        // 更新K线图
                        chartHelper.setKLineData(klineChart, klineData)
                        
                        // 更新当前价格（使用最后一条K线数据）
                        val lastData = klineData.last()
                        tvCurrentPrice.text = String.format("%.2f", lastData.close)
                        
                        // 更新涨跌幅
                        val changeRate = lastData.changeRate
                        val priceChange = if (klineData.size > 1) {
                            lastData.close - klineData[klineData.size - 2].close
                        } else {
                            0f
                        }
                        
                        val changeText = String.format("%+.2f (%+.2f%%)", priceChange, changeRate)
                        tvPriceChange.text = changeText
                        
                        // 根据涨跌设置颜色
                        val color = when {
                            changeRate > 0 -> Color.rgb(244, 67, 54)  // 红色
                            changeRate < 0 -> Color.rgb(76, 175, 80)  // 绿色
                            else -> Color.GRAY
                        }
                        tvPriceChange.setTextColor(color)
                        tvCurrentPrice.setTextColor(color)
                    } else {
                        Toast.makeText(this, "暂无K线数据", Toast.LENGTH_SHORT).show()
                    }
                }
                is DataState.Error -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this, "加载K线数据失败: ${state.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    /**
     * 更新周期按钮状态
     */
    private fun updatePeriodButtonState(period: String) {
        val selectedColor = Color.rgb(33, 150, 243)  // 蓝色
        val defaultColor = Color.GRAY

        btnDay.setTextColor(if (period == "day") selectedColor else defaultColor)
        btnWeek.setTextColor(if (period == "week") selectedColor else defaultColor)
        btnMonth.setTextColor(if (period == "month") selectedColor else defaultColor)
    }

    /**
     * 更新收藏按钮状态
     */
    private fun updateFavoriteButton(isFavorite: Boolean) {
        btnFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_star_filled
            else R.drawable.ic_star_outline
        )
    }

    /**
     * 跳转到主页面的交易Tab
     */
    private fun navigateToTradeTab() {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("NAVIGATE_TO_TRADE", true)
            putExtra("STOCK_CODE", currentStockCode)
        }
        startActivity(intent)
    }
}

