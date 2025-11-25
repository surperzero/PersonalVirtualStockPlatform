package com.example.managefinances.ui.ranking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.example.managefinances.R
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

/**
 * 排行榜主 Fragment
 */
@AndroidEntryPoint
class RankingFragment : Fragment() {

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ranking, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        tabLayout = view.findViewById(R.id.tab_layout)
        viewPager = view.findViewById(R.id.view_pager)
        
        setupViewPager()
    }

    private fun setupViewPager() {
        val adapter = RankingPagerAdapter(this)
        viewPager.adapter = adapter

        // 連接 TabLayout 和 ViewPager2
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "總收益榜"
                1 -> "周收益榜"
                2 -> "月收益榜"
                3 -> "漲幅榜"
                4 -> "跌幅榜"
                5 -> "成交量榜"
                else -> ""
            }
        }.attach()
    }

    /**
     * ViewPager2 適配器
     */
    private inner class RankingPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        
        override fun getItemCount(): Int = 6

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> UserRankingListFragment.newInstance(RankingType.TOTAL)
                1 -> UserRankingListFragment.newInstance(RankingType.WEEK)
                2 -> UserRankingListFragment.newInstance(RankingType.MONTH)
                3 -> StockRankingListFragment.newInstance(StockRankingType.GAINERS)
                4 -> StockRankingListFragment.newInstance(StockRankingType.LOSERS)
                5 -> StockRankingListFragment.newInstance(StockRankingType.VOLUME)
                else -> UserRankingListFragment.newInstance(RankingType.TOTAL)
            }
        }
    }
}



