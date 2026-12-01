package com.geely.watch.vehicle

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Rectangular phone cockpit; commands pass through the activity confirmation gate. */
class PhoneVehicleCockpitView(
    context: Context,
    private val vehicle: AccountVehicle,
    private val onCommand: (VehicleCommand) -> Unit,
    private val onBack: () -> Unit
) : ScrollView(context) {
    private val backgroundColor = Color.rgb(12, 18, 28)
    private val panelColor = Color.rgb(25, 34, 49)
    private val accent = Color.rgb(63, 220, 205)
    private val primary = Color.WHITE
    private val secondary = Color.rgb(170, 184, 201)
    private val muted = Color.rgb(100, 112, 129)

    init {
        setBackgroundColor(backgroundColor)
        isFillViewport = true
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(28))
        }
        root.addView(text("‹  返回车辆列表", 15f, accent, true).apply {
            setPadding(0, dp(8), 0, dp(16))
            setOnClickListener { onBack() }
        })
        root.addView(text(vehicle.displayName.ifBlank { "我的吉利汽车" }, 25f, primary, true))
        root.addView(text("车辆控制台 · 已选择车辆", 13f, secondary).apply {
            setPadding(0, dp(5), 0, dp(18))
        })
        root.addView(section("车辆状态"))
        root.addView(statusPanel())
        root.addView(section("车门与安全"))
        addActionRow(root, VehicleCommand.LOCK, VehicleCommand.UNLOCK)
        root.addView(section("空调与座椅"))
        addActionRow(root, VehicleCommand.AIR_CONDITIONING_ON, VehicleCommand.AIR_CONDITIONING_OFF)
        addActionRow(root, VehicleCommand.SEAT_HEATING_ON, VehicleCommand.SEAT_HEATING_OFF)
        root.addView(section("车窗与快捷功能"))
        addActionRow(root, VehicleCommand.WINDOWS_OPEN, VehicleCommand.WINDOWS_CLOSE)
        addActionRow(root, VehicleCommand.WINDOWS_VENT, VehicleCommand.FIND_VEHICLE)
        addActionRow(root, VehicleCommand.TRUNK_OPEN, VehicleCommand.REMOTE_START)
        root.addView(text("功能按钮只有在车辆能力经过验证后才会启用。每项操作（包括状态查询）均需要二次确认。", 12f, secondary).apply {
            setPadding(dp(4), dp(18), dp(4), dp(8))
        })
        addView(root)
    }

    private fun statusPanel() = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(panelColor, 16)
        setPadding(dp(16), dp(14), dp(16), dp(14))
        addView(text("电量       续航       里程       车锁", 12f, secondary))
        addView(text("--          --          --          --", 21f, primary, true).apply {
            setPadding(0, dp(8), 0, dp(8))
        })
        addView(commandButton(VehicleCommand.QUERY_STATUS, "刷新车辆状态"))
    }

    private fun section(title: String) = text(title, 16f, accent, true).apply {
        setPadding(0, dp(22), 0, dp(10))
    }

    private fun addActionRow(root: LinearLayout, first: VehicleCommand, second: VehicleCommand) {
        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(commandButton(first, VehicleCommandConfirmation.displayName(first)),
            LinearLayout.LayoutParams(0, dp(76), 1f).apply { rightMargin = dp(6) })
        row.addView(commandButton(second, VehicleCommandConfirmation.displayName(second)),
            LinearLayout.LayoutParams(0, dp(76), 1f).apply { leftMargin = dp(6) })
        root.addView(row)
    }

    private fun commandButton(command: VehicleCommand, title: String) = TextView(context).apply {
        text = title
        textSize = 15f
        gravity = Gravity.CENTER
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(if (command in vehicle.verifiedCommands) primary else muted)
        isEnabled = command in vehicle.verifiedCommands
        alpha = if (isEnabled) 1f else 0.55f
        background = rounded(panelColor, 14)
        setPadding(dp(8), dp(8), dp(8), dp(8))
        setOnClickListener { if (isEnabled) onCommand(command) }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(context).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), Color.rgb(43, 59, 76))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
