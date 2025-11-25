package com.example.managefinances.ui.favorite

import android.content.Intent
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
import com.example.managefinances.ui.stock.StockDetailActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * 自選股列表 Fragment
 */
@AndroidEntryPoint
class FavoriteStocksFragment : Fragment() {

    private val viewModel: FavoriteViewModel by viewModels()
    
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var emptyView: View
    
    private lateinit var adapter: FavoriteStocksAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_favorite_stocks, container, false)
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
        emptyView = view.findViewById(R.id.empty_view)

        swipeRefresh.setOnRefreshListener {
            loadData()
        }
    }

    private fun setupRecyclerView() {
        adapter = FavoriteStocksAdapter(
            onItemClick = { stock ->
                // 跳轉到股票詳情頁
                val intent = Intent(requireContext(), StockDetailActivity::class.java)
                intent.putExtra("STOCK_CODE", stock.stockCode)
                startActivity(intent)
            },
            onRemoveClick = { stock ->
                // 移除收藏
                viewModel.removeFavorite(stock.stockCode)
            }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        // 自選股列表
        viewModel.favoriteList.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Loading -> {
                    if (!swipeRefresh.isRefreshing) {
                        progressBar.visibility = View.VISIBLE
                    }
                    tvError.visibility = View.GONE
                    emptyView.visibility = View.GONE
                }
                is DataState.Success -> {
                    swipeRefresh.isRefreshing = false
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.GONE
                    
                    if (state.data.isEmpty()) {
                        emptyView.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        emptyView.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                        adapter.submitList(state.data)
                    }
                }
                is DataState.Error -> {
                    swipeRefresh.isRefreshing = false
                    progressBar.visibility = View.GONE
                    tvError.visibility = View.VISIBLE
                    emptyView.visibility = View.GONE
                    tvError.text = state.message
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 移除操作結果
        viewModel.operationResult.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Success -> {
                    Toast.makeText(requireContext(), state.data, Toast.LENGTH_SHORT).show()
                    // 刷新列表
                    loadData()
                }
                is DataState.Error -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    private fun loadData() {
        viewModel.loadFavoriteList()
    }

    override fun onResume() {
        super.onResume()
        // 從股票詳情頁返回時刷新列表
        loadData()
    }
}



