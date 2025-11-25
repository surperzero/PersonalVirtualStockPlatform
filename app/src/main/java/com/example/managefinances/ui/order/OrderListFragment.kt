package com.example.managefinances.ui.order

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.managefinances.R
import com.example.managefinances.ui.state.DataState
import dagger.hilt.android.AndroidEntryPoint

/**
 * 委託列表 Fragment
 */
@AndroidEntryPoint
class OrderListFragment : Fragment() {

    private val viewModel: OrderViewModel by activityViewModels()

    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmpty: TextView

    private lateinit var orderAdapter: OrderAdapter
    private var isCurrent: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCurrent = arguments?.getBoolean(ARG_IS_CURRENT, true) ?: true
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_order_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupRecyclerView()
        setupObservers()
        setupListeners()

        // 加載數據
        loadOrders()
    }

    private fun initViews(view: View) {
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout)
        recyclerView = view.findViewById(R.id.recycler_view_orders)
        progressBar = view.findViewById(R.id.progress_bar)
        tvEmpty = view.findViewById(R.id.tv_empty)
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(
            orders = emptyList(),
            isCurrent = isCurrent,
            onCancelClick = { orderId ->
                showCancelDialog(orderId)
            }
        )
        recyclerView.apply {
            adapter = orderAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupListeners() {
        swipeRefreshLayout.setOnRefreshListener {
            loadOrders()
        }
    }

    private fun setupObservers() {
        if (isCurrent) {
            // 观察当前委托
            viewModel.currentOrders.observe(viewLifecycleOwner) { state ->
                handleOrderState(state)
            }
        } else {
            // 观察历史委托
            viewModel.historyOrders.observe(viewLifecycleOwner) { state ->
                handleOrderState(state)
            }
        }

        // 观察撤单结果
        viewModel.cancelResult.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Loading -> {
                    // 显示加载中
                }
                is DataState.Success -> {
                    Toast.makeText(requireContext(), "撤单成功", Toast.LENGTH_SHORT).show()
                    viewModel.resetCancelResult()
                }
                is DataState.Error -> {
                    Toast.makeText(requireContext(), "撤单失败: ${state.message}", Toast.LENGTH_LONG).show()
                    viewModel.resetCancelResult()
                }
                else -> {}
            }
        }
    }

    private fun handleOrderState(state: DataState<List<com.example.managefinances.model.EntrustOrder>>) {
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
                    tvEmpty.text = if (isCurrent) "暂无当前委托" else "暂无历史委托"
                } else {
                    tvEmpty.visibility = View.GONE
                    orderAdapter.updateData(state.data)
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

    private fun loadOrders() {
        if (isCurrent) {
            viewModel.loadCurrentOrders()
        } else {
            viewModel.loadHistoryOrders()
        }
    }

    private fun showCancelDialog(orderId: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle("确认撤单")
            .setMessage("确定要撤销此委托吗？")
            .setPositiveButton("确定") { _, _ ->
                viewModel.cancelOrder(orderId)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    companion object {
        private const val ARG_IS_CURRENT = "is_current"

        fun newInstance(isCurrent: Boolean): OrderListFragment {
            return OrderListFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_IS_CURRENT, isCurrent)
                }
            }
        }
    }
}



