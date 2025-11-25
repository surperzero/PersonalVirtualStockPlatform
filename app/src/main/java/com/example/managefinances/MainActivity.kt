package com.example.managefinances

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.managefinances.ui.assets.AssetsFragment
import com.example.managefinances.ui.portfolio.PortfolioFragment
import com.example.managefinances.ui.profile.ProfileFragment
import com.example.managefinances.ui.stock.StockListFragment
import com.example.managefinances.ui.trade.TradeFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private var currentFragmentTag: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNavigation: BottomNavigationView = findViewById(R.id.bottom_navigation)
        bottomNavigation.setOnItemSelectedListener { item ->
            var selectedFragment: Fragment? = null
            var tag: String? = null
            when (item.itemId) {
                R.id.nav_market -> {
                    selectedFragment = StockListFragment()
                    tag = "MARKET"
                }
                R.id.nav_portfolio -> {
                    selectedFragment = PortfolioFragment()
                    tag = "PORTFOLIO"
                }
                R.id.nav_trade -> {
                    selectedFragment = TradeFragment()
                    tag = "TRADE"
                }
                R.id.nav_assets -> {
                    selectedFragment = AssetsFragment()
                    tag = "ASSETS"
                }
                R.id.nav_profile -> {
                    selectedFragment = ProfileFragment()
                    tag = "PROFILE"
                }
            }
            if (selectedFragment != null && tag != null) {
                currentFragmentTag = tag
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, selectedFragment, tag)
                    .commit()
            }
            true
        }

        // Set default fragment
        if (savedInstanceState == null) {
            bottomNavigation.selectedItemId = R.id.nav_market
        }
    }

    /**
     * 刷新持倉和資產頁面
     */
    fun refreshPortfolioAndAssets() {
        // 查找持倉 Fragment 並刷新
        val portfolioFragment = supportFragmentManager.findFragmentByTag("PORTFOLIO") as? PortfolioFragment
        portfolioFragment?.refreshData()
        
        // 查找資產 Fragment 並刷新
        val assetsFragment = supportFragmentManager.findFragmentByTag("ASSETS") as? AssetsFragment
        assetsFragment?.refreshData()
    }
}