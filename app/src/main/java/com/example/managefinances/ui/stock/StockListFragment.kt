package com.example.managefinances.ui.stock

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.managefinances.R
import com.example.managefinances.model.MarketIndex
import com.example.managefinances.ui.market.MarketViewModel
import com.example.managefinances.ui.ranking.RankingActivity
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StockListFragment : Fragment() {

    private val viewModel: StockViewModel by viewModels()
    private val marketViewModel: MarketViewModel by viewModels()

    private lateinit var marketIndicesContainer: LinearLayout
    private lateinit var btnRanking: Button
    private lateinit var etSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var stockAdapter: StockAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stock_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        marketIndicesContainer = view.findViewById(R.id.market_indices_container)
        btnRanking = view.findViewById(R.id.btn_ranking)
        etSearch = view.findViewById(R.id.et_search)
        btnSearch = view.findViewById(R.id.btn_search)
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout)
        recyclerView = view.findViewById(R.id.recycler_view_stocks)
        progressBar = view.findViewById(R.id.progress_bar)
        tvError = view.findViewById(R.id.tv_error)

        setupRecyclerView()
        setupListeners()
        setupObservers()
        setupMarketIndicesObserver()

        viewModel.fetchStockListWithPrice()
        marketViewModel.loadAllIndices()
    }

    private fun setupRecyclerView() {
        stockAdapter = StockAdapter()
        stockAdapter.onItemClick = { stockCode ->
            val intent = Intent(requireContext(), StockDetailActivity::class.java).apply {
                putExtra("STOCK_CODE", stockCode)
            }
            startActivity(intent)
        }
        recyclerView.apply {
            adapter = stockAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupListeners() {
        // 排行榜按钮
        btnRanking.setOnClickListener {
            val intent = Intent(requireContext(), RankingActivity::class.java)
            startActivity(intent)
        }

        // 下拉刷新
        swipeRefreshLayout.setOnRefreshListener {
            etSearch.text.clear()
            viewModel.fetchStockListWithPrice()
            marketViewModel.loadAllIndices()
        }

        // 搜索按钮
        btnSearch.setOnClickListener {
            performSearch()
        }

        // 键盘搜索按钮
        etSearch.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
            ) {
                performSearch()
                true
            } else {
                false
            }
        }
    }

    private fun performSearch() {
        val keyword = etSearch.text.toString().trim()
        if (keyword.isEmpty()) {
            Toast.makeText(requireContext(), "请输入搜索关键词", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.searchStocksWithPrice(keyword)
    }

    private fun setupObservers() {
        viewModel.stockListWithPrice.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    tvError.visibility = View.GONE
                    swipeRefreshLayout.isRefreshing = true
                }
                is DataState.Success -> {
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.GONE
                    swipeRefreshLayout.isRefreshing = false
                    stockAdapter.updateData(state.data)
                }
                is DataState.Error -> {
                    progressBar.visibility = View.GONE
                    swipeRefreshLayout.isRefreshing = false
                    tvError.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupMarketIndicesObserver() {
        marketViewModel.indices.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Success -> {
                    displayMarketIndices(state.data)
                }
                is DataState.Error -> {
                    // 大盘指数加载失败不影响主要功能，静默处理
                }
                is DataState.Loading -> {
                    // 显示加载状态（可选）
                }
            }
        }
    }

    private fun displayMarketIndices(indices: List<MarketIndex>) {
        marketIndicesContainer.removeAllViews()
        
        indices.forEach { index ->
            val indexView = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_market_index_compact, marketIndicesContainer, false) as CardView
            
            indexView.findViewById<TextView>(R.id.tv_index_name).text = index.indexName
            indexView.findViewById<TextView>(R.id.tv_current_value).text = 
                String.format("%.2f", index.currentValue)
            
            val changeRateView = indexView.findViewById<TextView>(R.id.tv_change_rate)
            changeRateView.text = String.format("%+.2f%%", index.changeRate)
            
            // 根据涨跌设置颜色
            val color = when {
                index.changeRate > 0 -> Color.parseColor("#F44336") // 红色（涨）
                index.changeRate < 0 -> Color.parseColor("#4CAF50") // 绿色（跌）
                else -> Color.GRAY
            }
            changeRateView.setTextColor(color)
            
            marketIndicesContainer.addView(indexView)
        }
    }
}
