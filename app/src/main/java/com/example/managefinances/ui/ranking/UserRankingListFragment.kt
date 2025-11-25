package com.example.managefinances.ui.ranking

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.managefinances.R
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.AndroidEntryPoint

/**
 * 用戶排行榜列表 Fragment
 */
@AndroidEntryPoint
class UserRankingListFragment : Fragment() {

    private val viewModel: RankingViewModel by activityViewModels()
    
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var cardMyRanking: CardView
    private lateinit var tvMyRank: TextView
    private lateinit var tvMyProfitRate: TextView
    
    private lateinit var adapter: UserRankingAdapter
    private var rankingType: RankingType = RankingType.TOTAL

    companion object {
        private const val ARG_TYPE = "ranking_type"

        fun newInstance(type: RankingType): UserRankingListFragment {
            return UserRankingListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TYPE, type.name)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        rankingType = arguments?.getString(ARG_TYPE)?.let {
            RankingType.valueOf(it)
        } ?: RankingType.TOTAL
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
        cardMyRanking = view.findViewById(R.id.card_my_ranking)
        tvMyRank = view.findViewById(R.id.tv_my_rank)
        tvMyProfitRate = view.findViewById(R.id.tv_my_profit_rate)

        swipeRefresh.setOnRefreshListener {
            loadData()
        }
    }

    private fun setupRecyclerView() {
        adapter = UserRankingAdapter { ranking ->
            // 點擊查看用戶持倉
            Toast.makeText(requireContext(), "查看 ${ranking.username} 的持倉", Toast.LENGTH_SHORT).show()
            viewModel.loadUserPositions(ranking.userId)
        }
        
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.userRanking.observe(viewLifecycleOwner) { state ->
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

        // 我的排名
        viewModel.myRanking.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Success -> {
                    cardMyRanking.visibility = View.VISIBLE
                    tvMyRank.text = "第 ${state.data.rank} 名"
                    tvMyProfitRate.text = String.format("%+.2f%%", state.data.profitRate)
                    tvMyProfitRate.setTextColor(
                        when {
                            state.data.profitRate > 0 -> Color.parseColor("#F44336")
                            state.data.profitRate < 0 -> Color.parseColor("#4CAF50")
                            else -> Color.GRAY
                        }
                    )
                }
                is DataState.Error -> {
                    cardMyRanking.visibility = View.GONE
                }
                else -> {}
            }
        }
    }

    private fun loadData() {
        viewModel.loadUserRanking(rankingType)
        viewModel.loadMyRanking()
    }
}



