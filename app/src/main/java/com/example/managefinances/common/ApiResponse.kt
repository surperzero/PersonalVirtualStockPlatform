package com.example.managefinances.common

/**
 * 通用API响应体
 * @param T 响应数据的类型
 * @property code 状态码 (业务约定)
 * @property message 响应消息
 * @property data 响应数据
 */
data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?
)