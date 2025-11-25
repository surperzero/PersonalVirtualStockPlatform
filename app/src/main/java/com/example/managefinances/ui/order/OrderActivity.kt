package com.example.managefinances.ui.order

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.managefinances.R
import dagger.hilt.android.AndroidEntryPoint

/**
 * 委託管理 Activity
 * 作為獨立頁面展示委託管理功能
 */
@AndroidEntryPoint
class OrderActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order)

        // 設置標題
        supportActionBar?.apply {
            title = "我的委託"
            setDisplayHomeAsUpEnabled(true)  // 顯示返回按鈕
        }

        // 加載 OrderFragment
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.order_container, OrderFragment())
                .commit()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}



