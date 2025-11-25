package com.example.managefinances.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.managefinances.R
import com.example.managefinances.ui.state.DataState
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint

/**
 * 修改密碼 Activity
 */
@AndroidEntryPoint
class ChangePasswordActivity : AppCompatActivity() {

    private val viewModel: ChangePasswordViewModel by viewModels()

    private lateinit var etOldPassword: TextInputEditText
    private lateinit var etNewPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var btnSubmit: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        initViews()
        setupObservers()
        setupListeners()
    }

    private fun initViews() {
        etOldPassword = findViewById(R.id.et_old_password)
        etNewPassword = findViewById(R.id.et_new_password)
        etConfirmPassword = findViewById(R.id.et_confirm_password)
        btnSubmit = findViewById(R.id.btn_submit)
        progressBar = findViewById(R.id.progress_bar)
    }

    private fun setupListeners() {
        btnSubmit.setOnClickListener {
            val oldPassword = etOldPassword.text.toString().trim()
            val newPassword = etNewPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (validateInput(oldPassword, newPassword, confirmPassword)) {
                viewModel.changePassword(oldPassword, newPassword)
            }
        }
    }

    private fun setupObservers() {
        viewModel.changePasswordResult.observe(this) { state ->
            when (state) {
                is DataState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    btnSubmit.isEnabled = false
                }
                is DataState.Success -> {
                    progressBar.visibility = View.GONE
                    btnSubmit.isEnabled = true
                    Toast.makeText(this, "密碼修改成功", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is DataState.Error -> {
                    progressBar.visibility = View.GONE
                    btnSubmit.isEnabled = true
                    Toast.makeText(this, "密碼修改失敗: ${state.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun validateInput(oldPassword: String, newPassword: String, confirmPassword: String): Boolean {
        if (oldPassword.isEmpty()) {
            Toast.makeText(this, "請輸入舊密碼", Toast.LENGTH_SHORT).show()
            return false
        }

        if (newPassword.isEmpty()) {
            Toast.makeText(this, "請輸入新密碼", Toast.LENGTH_SHORT).show()
            return false
        }

        if (newPassword.length < 6) {
            Toast.makeText(this, "新密碼至少需要6個字符", Toast.LENGTH_SHORT).show()
            return false
        }

        if (newPassword != confirmPassword) {
            Toast.makeText(this, "兩次輸入的密碼不一致", Toast.LENGTH_SHORT).show()
            return false
        }

        if (oldPassword == newPassword) {
            Toast.makeText(this, "新密碼不能與舊密碼相同", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }
}

