package com.example.managefinances.ui.ranking

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.managefinances.R
import com.example.managefinances.ui.state.DataState
import com.example.managefinances.ui.stock.StockDetailActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * 股票排行榜列表 Fragment
 */
@AndroidEntryPoint
class StockRankingListFragment : Fragment() {

    private val viewModel: RankingViewModel by activityViewModels()
    
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    
    private lateinit var adapter: StockRankingAdapter
    private var rankingType: StockRankingType = StockRankingType.GAINERS

    companion object {
        private const val ARG_TYPE = "stock_ranking_type"

        fun newInstance(type: StockRankingType): StockRankingListFragment {
            return StockRankingListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TYPE, type.name)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        rankingType = arguments?.getString(ARG_TYPE)?.let {
            StockRankingType.valueOf(it)
        } ?: StockRankingType.GAINERS
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ranking_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupRecyclerView()
        setupObservers()
        loadData()
    }

    private fun initViews(view: View) {
        swipeRefresh = view.findViewById(R.id.swipe_refresh)
        recyclerView = view.findViewById(R.id.recycler_view)
        progressBar = view.findViewById(R.id.progress_bar)
        tvError = view.findViewById(R.id.tv_error)
        
        // 隱藏「我的排名」卡片（僅用於用戶排行）
        view.findViewById<View>(R.id.card_my_ranking).visibility = View.GONE

        swipeRefresh.setOnRefreshListener {
            loadData()
        }
    }

    private fun setupRecyclerView() {
        adapter = StockRankingAdapter { ranking ->
            // 點擊跳轉到股票詳情頁
            val intent = Intent(requireContext(), StockDetailActivity::class.java)
            intent.putExtra("stock_code", ranking.stockCode)
            startActivity(intent)
        }
        
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.stockRanking.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Loading -> {
                    if (!swipeRefresh.isRefreshing) {
                        progressBar.visibility = View.VISIBLE
                    }
                    tvError.visibility = View.GONE
                }
                is DataState.Success -> {
                    swipeRefresh.isRefreshing = false
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.GONE
                    adapter.submitList(state.data)
                }
                is DataState.Error -> {
                    swipeRefresh.isRefreshing = false
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.VISIBLE
                    tvError.text = state.message
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadData() {
        viewModel.loadStockRanking(rankingType)
    }
}

