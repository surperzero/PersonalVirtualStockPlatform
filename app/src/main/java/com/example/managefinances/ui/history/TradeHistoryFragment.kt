package com.example.managefinances.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.managefinances.R
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.AndroidEntryPoint

/**
 * 交易歷史 Fragment
 */
@AndroidEntryPoint
class TradeHistoryFragment : Fragment() {

    private val viewModel: TradeHistoryViewModel by viewModels()

    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView
    private lateinit var tvTotalCount: TextView
    private lateinit var tvBuyCount: TextView
    private lateinit var tvSellCount: TextView

    private lateinit var adapter: TradeHistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_trade_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupRecyclerView()
        setupObservers()
        setupListeners()

        // 加載數據
        viewModel.loadTradeHistory()
    }

    private fun initViews(view: View) {
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout)
        recyclerView = view.findViewById(R.id.recycler_view_history)
        progressBar = view.findViewById(R.id.progress_bar)
        tvEmpty = view.findViewById(R.id.tv_empty)
        tvTotalCount = view.findViewById(R.id.tv_total_count)
        tvBuyCount = view.findViewById(R.id.tv_buy_count)
        tvSellCount = view.findViewById(R.id.tv_sell_count)
    }

    private fun setupRecyclerView() {
        adapter = TradeHistoryAdapter(emptyList())
        recyclerView.apply {
            adapter = this@TradeHistoryFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupListeners() {
        swipeRefreshLayout.setOnRefreshListener {
            viewModel.loadTradeHistory()
        }
    }

    private fun setupObservers() {
        viewModel.tradeHistory.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    tvEmpty.visibility = View.GONE
                }
                is DataState.Success -> {
                    progressBar.visibility = View.GONE
                    swipeRefreshLayout.isRefreshing = false

                    if (state.data.isEmpty()) {
                        tvEmpty.visibility = View.VISIBLE
                    } else {
                        tvEmpty.visibility = View.GONE
                        adapter.updateData(state.data)
                        updateStatistics(state.data)
                    }
                }
                is DataState.Error -> {
                    progressBar.visibility = View.GONE
                    swipeRefreshLayout.isRefreshing = false
                    tvEmpty.visibility = View.VISIBLE
                    tvEmpty.text = state.message
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    /**
     * 更新統計信息
     */
    private fun updateStatistics(records: List<com.example.managefinances.model.TradeRecord>) {
        tvTotalCount.text = records.size.toString()
        tvBuyCount.text = records.count { it.tradeType == "buy" }.toString()
        tvSellCount.text = records.count { it.tradeType == "sell" }.toString()
    }
}



