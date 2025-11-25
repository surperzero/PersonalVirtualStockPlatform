package com.example.managefinances.ui.profile

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.managefinances.R
import com.example.managefinances.ui.LoginActivity
import com.example.managefinances.ui.state.DataState
import com.example.managefinances.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

/**
 * 個人中心 Fragment
 */
@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private val viewModel: ProfileViewModel by viewModels()

    @Inject
    lateinit var sessionManager: SessionManager

    private lateinit var tvUsername: TextView
    private lateinit var tvUserId: TextView
    private lateinit var tvDays: TextView
    private lateinit var tvStockCount: TextView
    private lateinit var tvTradeCount: TextView
    private lateinit var layoutChangePassword: LinearLayout
    private lateinit var layoutTradeHistory: LinearLayout
    private lateinit var layoutFavorite: LinearLayout
    private lateinit var btnLogout: View
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupObservers()
        setupListeners()

        // 加載用戶信息
        viewModel.loadUserProfile()
    }

    private fun initViews(view: View) {
        tvUsername = view.findViewById(R.id.tv_username)
        tvUserId = view.findViewById(R.id.tv_user_id)
        tvDays = view.findViewById(R.id.tv_days)
        tvStockCount = view.findViewById(R.id.tv_stock_count)
        tvTradeCount = view.findViewById(R.id.tv_trade_count)
        layoutChangePassword = view.findViewById(R.id.layout_change_password)
        layoutTradeHistory = view.findViewById(R.id.layout_trade_history)
        layoutFavorite = view.findViewById(R.id.layout_favorite)
        btnLogout = view.findViewById(R.id.btn_logout)
        progressBar = view.findViewById(R.id.progress_bar)
    }

    private fun setupListeners() {
        // 修改密碼
        layoutChangePassword.setOnClickListener {
            val intent = Intent(requireContext(), ChangePasswordActivity::class.java)
            startActivity(intent)
        }

        // 交易記錄
        layoutTradeHistory.setOnClickListener {
            // 跳轉到交易記錄頁面
            val fragment = com.example.managefinances.ui.history.TradeHistoryFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        // 我的自選
        layoutFavorite.setOnClickListener {
            // 跳轉到自選股頁面
            val fragment = com.example.managefinances.ui.favorite.FavoriteStocksFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        // 登出
        btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun setupObservers() {
        viewModel.userProfile.observe(viewLifecycleOwner) { state ->
            when (state) {
                is DataState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                }
                is DataState.Success -> {
                    progressBar.visibility = View.GONE
                    val user = state.data
                    
                    // 顯示用戶信息
                    tvUsername.text = user.username
                    tvUserId.text = "ID: ${user.userId}"
                    
                    // 計算註冊天數
                    val days = calculateDaysSince(user.createdTime)
                    tvDays.text = days.toString()
                    
                    // 持倉股票數（暫時設為0，需要從持倉數據獲取）
                    tvStockCount.text = "0"
                    
                    // 交易次數（暫時設為0，需要從交易記錄獲取）
                    tvTradeCount.text = "0"
                }
                is DataState.Error -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "加載失敗: ${state.message}", Toast.LENGTH_LONG).show()
                    
                    // 顯示錯誤狀態
                    tvUsername.text = "加載失敗"
                    tvUserId.text = "請重試"
                }
            }
        }
    }

    private fun calculateDaysSince(date: Date): Long {
        val now = Date()
        val diff = now.time - date.time
        return diff / (1000 * 60 * 60 * 24)
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("確認登出")
            .setMessage("確定要登出嗎？")
            .setPositiveButton("確定") { _, _ ->
                logout()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun logout() {
        // 清除登錄狀態
        sessionManager.clearAuthToken()
        
        // 跳轉到登錄頁面
        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun formatDate(date: Date): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(date)
    }
}

