package com.example.managefinances.ui.ranking

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.managefinances.R
import dagger.hilt.android.AndroidEntryPoint

/**
 * 排行榜 Activity
 * 作為獨立頁面展示排行榜功能
 */
@AndroidEntryPoint
class RankingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ranking)

        // 設置標題
        supportActionBar?.apply {
            title = "排行榜"
            setDisplayHomeAsUpEnabled(true)  // 顯示返回按鈕
        }

        // 加載 RankingFragment
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.ranking_container, RankingFragment())
                .commit()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}



