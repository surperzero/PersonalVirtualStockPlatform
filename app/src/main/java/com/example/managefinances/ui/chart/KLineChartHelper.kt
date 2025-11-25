package com.example.managefinances.ui.chart

import android.graphics.Color
import android.graphics.Paint
import com.github.mikephil.charting.charts.CombinedChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import com.example.managefinances.model.KLineData
import java.text.SimpleDateFormat
import java.util.*

/**
 * K線圖配置工具類
 */
class KLineChartHelper {

    companion object {
        private const val COLOR_RED = 0xFFF44336.toInt()    // 紅色（漲）
        private const val COLOR_GREEN = 0xFF4CAF50.toInt()   // 綠色（跌）
        private const val COLOR_GRAY = 0xFF9E9E9E.toInt()
        private const val COLOR_GRID = 0xFFE6E6E6.toInt()
        private const val COLOR_TEXT = 0xFF666666.toInt()
    }

    /**
     * 配置K線圖
     */
    fun setupChart(chart: CombinedChart) {
        chart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setScaleEnabled(true)
            setPinchZoom(true)
            setNoDataText("暂无数据")
            legend.isEnabled = false
            isDoubleTapToZoomEnabled = true
            
            // 设置图表绘制顺序：先绘制成交量，再绘制K线
            drawOrder = arrayOf(
                CombinedChart.DrawOrder.BAR,
                CombinedChart.DrawOrder.CANDLE
            )
            
            // 配置X轴
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(true)
                gridColor = COLOR_GRID
                textColor = COLOR_TEXT
                textSize = 10f
                granularity = 1f
                setAvoidFirstLastClipping(true)
            }
            
            // 配置左侧Y轴（价格）
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = COLOR_GRID
                textColor = COLOR_TEXT
                textSize = 10f
                setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART)
            }
            
            // 配置右侧Y轴（成交量）
            axisRight.apply {
                setDrawGridLines(false)
                textColor = COLOR_TEXT
                textSize = 10f
            }
        }
    }

    /**
     * 设置K线数据
     */
    fun setKLineData(chart: CombinedChart, klineDataList: List<KLineData>) {
        if (klineDataList.isEmpty()) {
            chart.clear()
            chart.invalidate()
            return
        }

        // 准备K线数据
        val candleEntries = ArrayList<CandleEntry>()
        val volumeEntries = ArrayList<BarEntry>()
        val timestamps = ArrayList<String>()

        klineDataList.forEachIndexed { index, data ->
            // K线数据（开、高、低、收）
            candleEntries.add(
                CandleEntry(
                    index.toFloat(),
                    data.high,
                    data.low,
                    data.open,
                    data.close
                )
            )
            
            // 成交量数据
            volumeEntries.add(BarEntry(index.toFloat(), data.volume.toFloat()))
            
            // 时间标签
            timestamps.add(formatTimestamp(data.timestamp))
        }

        // 创建K线数据集
        val candleDataSet = CandleDataSet(candleEntries, "K线").apply {
            shadowWidth = 1f
            shadowColorSameAsCandle = true
            decreasingColor = COLOR_GREEN        // 下跌颜色
            decreasingPaintStyle = Paint.Style.FILL
            increasingColor = COLOR_RED          // 上涨颜色
            increasingPaintStyle = Paint.Style.FILL
            neutralColor = COLOR_GRAY
            setDrawValues(false)
            axisDependency = YAxis.AxisDependency.LEFT
        }

        // 创建成交量数据集（根据K线涨跌设置颜色）
        val volumeDataSet = BarDataSet(volumeEntries, "成交量").apply {
            setDrawValues(false)
            axisDependency = YAxis.AxisDependency.RIGHT
            
            // 根据K线涨跌设置成交量颜色
            val volumeColors = ArrayList<Int>()
            candleEntries.forEach { candle ->
                val color = if (candle.close >= candle.open) COLOR_RED else COLOR_GREEN
                volumeColors.add(color)
            }
            colors = volumeColors
        }

        // 组合数据
        val combinedData = CombinedData().apply {
            setData(CandleData(candleDataSet))
            setData(BarData(volumeDataSet))
        }

        // 设置X轴标签格式化
        chart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index >= 0 && index < timestamps.size) {
                    timestamps[index]
                } else {
                    ""
                }
            }
        }

        // 设置数据并刷新
        chart.data = combinedData
        
        // 设置可见范围（显示最近30个数据点）
        if (combinedData.entryCount > 30) {
            chart.setVisibleXRangeMaximum(30f)
            chart.moveViewToX((combinedData.entryCount - 30).toFloat())
        } else {
            chart.setVisibleXRangeMaximum(combinedData.entryCount.toFloat())
        }
        
        chart.invalidate()
    }

    /**
     * 格式化時間戳
     * 輸入格式: "2024-01-15 09:30:00"
     * 輸出格式: "01-15"
     */
    private fun formatTimestamp(timestamp: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MM-dd", Locale.getDefault())
            val date = inputFormat.parse(timestamp)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            // 備用方案：直接截取月-日
            if (timestamp.length >= 10) {
                timestamp.substring(5, 10)
            } else {
                timestamp
            }
        }
    }
}



