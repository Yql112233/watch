package com.geely.watch.vehicle

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.ViewFlipper
import kotlin.math.abs

/**
 * Round-screen vehicle cockpit inspired by the supplied watch screenshots.
 * Values remain placeholders until a verified vehicle-status transport exists.
 */
class VehicleCockpitView(
    context: Context,
    private val vehicle: AccountVehicle,
    private val onCommand: (VehicleCommand) -> Unit,
    private val onBack: () -> Unit
) : FrameLayout(context) {

    private val backgroundColor = Color.rgb(8, 12, 21)
    private val panelColor = Color.rgb(18, 25, 42)
    private val panelMuted = Color.rgb(14, 19, 32)
    private val accent = Color.rgb(0, 190, 235)
    private val textPrimary = Color.rgb(242, 246, 255)
    private val textSecondary = Color.rgb(130, 145, 180)
    private val borderColor = Color.rgb(40, 54, 82)
    private val disabledColor = Color.rgb(83, 94, 119)

    private val pageTitles = listOf("车辆概览", "车锁控制", "空调与座椅", "快捷功能", "远程启动")
    private val pageFlipper = ViewFlipper(context)
    private val pageIndicator = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
    }
    private val pageTitle = TextView(context)
    private var currentPage = 0

    init {
        setBackgroundColor(backgroundColor)
        val swipeRoot = SwipeFrameLayout(context).apply {
            setBackgroundColor(backgroundColor)
            onPageSwipe = { direction -> changePage(direction) }
        }
        val shell = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(7), dp(5), dp(7), dp(5))
            setBackgroundColor(backgroundColor)
        }

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = TextView(context).apply {
            text = "‹ 返回"
            textSize = 11f
            setTextColor(accent)
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            setPadding(dp(2), dp(7), dp(5), dp(7))
            setOnClickListener { onBack() }
        }
        header.addView(back, LinearLayout.LayoutParams(dp(55), dp(34)))
        val vehicleTitle = TextView(context).apply {
            text = vehicle.displayName.ifBlank { "我的车辆" }
            textSize = 15f
            setTextColor(textPrimary)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }
        header.addView(vehicleTitle, LinearLayout.LayoutParams(0, dp(34), 1f))
        val spacer = View(context)
        header.addView(spacer, LinearLayout.LayoutParams(dp(55), dp(34)))
        shell.addView(header, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(36)
        ))

        shell.addView(pageIndicator, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(18)
        ).apply { topMargin = dp(1) })

        pageTitle.apply {
            text = pageTitles[0]
            textSize = 13f
            setTextColor(accent)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        shell.addView(pageTitle, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(28)
        ))

        pageFlipper.isMeasureAllChildren = false
        pageFlipper.addView(buildOverviewPage(), matchParams())
        pageFlipper.addView(buildLockPage(), matchParams())
        pageFlipper.addView(buildClimatePage(), matchParams())
        pageFlipper.addView(buildShortcutsPage(), matchParams())
        pageFlipper.addView(buildRemoteStartPage(), matchParams())
        shell.addView(pageFlipper, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val hint = TextView(context).apply {
            text = "左右滑动切换页面"
            textSize = 9f
            setTextColor(textSecondary)
            gravity = Gravity.CENTER
        }
        shell.addView(hint, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(18)
        ))

        swipeRoot.addView(shell, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        addView(swipeRoot, LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        renderIndicator()
    }

    private fun buildOverviewPage(): View {
        val content = pageContent()
        val grid = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        val rowOne = horizontalRow()
        rowOne.addView(infoTile("ϟ", "--%", "电量"), weightedParams())
        rowOne.addView(infoTile("↗", "-- km", "续航"), weightedParams())
        val rowTwo = horizontalRow()
        rowTwo.addView(infoTile("◷", "-- km", "里程"), weightedParams())
        rowTwo.addView(infoTile("P", "—", "挡位"), weightedParams())
        grid.addView(rowOne)
        grid.addView(rowTwo)
        content.addView(grid, matchWrapParams())

        val lockPanel = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = surface(panelColor)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        val lockIcon = TextView(context).apply {
            text = "▣"
            textSize = 26f
            setTextColor(accent)
            gravity = Gravity.CENTER
        }
        lockPanel.addView(lockIcon, LinearLayout.LayoutParams(dp(48), dp(48)))
        val lockText = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
        }
        lockText.addView(makeText("车锁状态待查询", 14f, accent, true))
        lockText.addView(makeText("车辆连接后显示实时状态", 10f, textSecondary))
        lockPanel.addView(lockText, LinearLayout.LayoutParams(0, dp(48), 1f))
        content.addView(lockPanel, matchWrapParams().apply {
            topMargin = dp(7)
            leftMargin = dp(3)
            rightMargin = dp(3)
        })
        content.addView(actionCard("刷新车辆状态", "↻", VehicleCommand.QUERY_STATUS, "查询电量、续航与车锁"), matchWrapParams().apply {
            topMargin = dp(8)
            leftMargin = dp(3)
            rightMargin = dp(3)
        })
        content.addView(makeText("未接入车辆状态服务时，数值显示为“—”，不会虚构数据。", 9f, textSecondary), matchWrapParams().apply {
            topMargin = dp(5)
        })
        return makeScrollPage(content)
    }

    private fun buildLockPage(): View {
        val content = pageContent()
        content.addView(makeText("▣", 48f, accent, true), matchWrapParams().apply {
            topMargin = dp(14)
        })
        content.addView(makeText("车锁状态待同步", 17f, textPrimary, true), matchWrapParams().apply {
            topMargin = dp(3)
        })
        content.addView(makeText("锁车 / 解锁", 11f, textSecondary), matchWrapParams())
        val row = horizontalRow()
        row.addView(actionCard("锁车", "▣", VehicleCommand.LOCK), weightedParams())
        row.addView(actionCard("解锁", "⌑", VehicleCommand.UNLOCK), weightedParams())
        content.addView(row, matchWrapParams().apply { topMargin = dp(15) })
        content.addView(makeText("点按后还会弹出二次确认；未验证的车型指令保持禁用。", 9f, textSecondary), matchWrapParams().apply {
            topMargin = dp(12)
        })
        return makeScrollPage(content)
    }

    private fun buildClimatePage(): View {
        val content = pageContent()
        content.addView(makeText("❄  空调", 17f, textPrimary, true), matchWrapParams().apply {
            topMargin = dp(5)
        })
        val temperature = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = surface(panelColor)
            setPadding(dp(8), dp(12), dp(8), dp(12))
        }
        temperature.addView(makeText("车内温度", 10f, textSecondary))
        temperature.addView(makeText("--.-", 39f, accent, true))
        temperature.addView(makeText("°C", 12f, textSecondary))
        temperature.addView(makeText("温度调节接口尚未验证", 9f, textSecondary))
        content.addView(temperature, matchWrapParams().apply {
            topMargin = dp(8)
            leftMargin = dp(3)
            rightMargin = dp(3)
        })
        val acRow = horizontalRow()
        acRow.addView(actionCard("开启空调", "❄", VehicleCommand.AIR_CONDITIONING_ON), weightedParams())
        acRow.addView(actionCard("关闭空调", "×", VehicleCommand.AIR_CONDITIONING_OFF), weightedParams())
        content.addView(acRow, matchWrapParams().apply { topMargin = dp(8) })
        val seatRow = horizontalRow()
        seatRow.addView(actionCard("座椅加热", "♨", VehicleCommand.SEAT_HEATING_ON), weightedParams())
        seatRow.addView(actionCard("关闭加热", "○", VehicleCommand.SEAT_HEATING_OFF), weightedParams())
        content.addView(seatRow, matchWrapParams().apply { topMargin = dp(7) })
        return makeScrollPage(content)
    }

    private fun buildShortcutsPage(): View {
        val content = pageContent()
        content.addView(makeText("常用车控", 16f, textPrimary, true), matchWrapParams().apply {
            topMargin = dp(5)
        })
        val first = horizontalRow()
        first.addView(actionCard("寻车", "◎", VehicleCommand.FIND_VEHICLE, "灯光 / 鸣笛"), weightedParams())
        first.addView(actionCard("车窗透气", "≋", VehicleCommand.WINDOWS_VENT), weightedParams())
        content.addView(first, matchWrapParams().apply { topMargin = dp(10) })
        val second = horizontalRow()
        second.addView(actionCard("打开后备箱", "▱", VehicleCommand.TRUNK_OPEN), weightedParams())
        second.addView(actionCard("关窗", "▤", VehicleCommand.WINDOWS_CLOSE), weightedParams())
        content.addView(second, matchWrapParams().apply { topMargin = dp(8) })
        content.addView(makeText("具体可用功能由车辆实际支持能力决定。", 9f, textSecondary), matchWrapParams().apply {
            topMargin = dp(10)
        })
        return makeScrollPage(content)
    }

    private fun buildRemoteStartPage(): View {
        val content = pageContent()
        content.addView(makeText("远程启动", 17f, textPrimary, true), matchWrapParams().apply {
            topMargin = dp(5)
        })
        val start = actionCard("远程启动", "⏻", VehicleCommand.REMOTE_START, "启动发动机")
        start.minimumHeight = dp(126)
        start.textSize = 18f
        content.addView(start, matchWrapParams().apply {
            topMargin = dp(12)
            leftMargin = dp(12)
            rightMargin = dp(12)
        })
        content.addView(makeText("启动前请确认车辆周围安全。远程启动不代表车辆已解锁。", 9f, textSecondary), matchWrapParams().apply {
            topMargin = dp(10)
            leftMargin = dp(8)
            rightMargin = dp(8)
        })
        val windows = horizontalRow()
        windows.addView(actionCard("开窗", "▱", VehicleCommand.WINDOWS_OPEN), weightedParams())
        windows.addView(actionCard("车窗透气", "≋", VehicleCommand.WINDOWS_VENT), weightedParams())
        content.addView(windows, matchWrapParams().apply { topMargin = dp(14) })
        return makeScrollPage(content)
    }

    private fun pageContent() = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(3), dp(2), dp(3), dp(10))
    }

    private fun makeScrollPage(content: View): View = ScrollView(context).apply {
        isFillViewport = true
        clipToPadding = false
        addView(content, ScrollView.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun horizontalRow() = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
    }

    private fun infoTile(icon: String, value: String, caption: String): View {
        val tile = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = surface(panelColor)
            setPadding(dp(4), dp(7), dp(4), dp(7))
            minimumHeight = dp(91)
        }
        tile.addView(makeText(icon, 22f, accent, true))
        tile.addView(makeText(value, 18f, textPrimary, true))
        tile.addView(makeText(caption, 10f, textSecondary))
        return tile
    }

    private fun actionCard(
        title: String,
        glyph: String,
        command: VehicleCommand,
        detail: String = ""
    ): TextView {
        val enabled = command in vehicle.verifiedCommands
        return TextView(context).apply {
            text = glyph + "\n" + title + (if (detail.isBlank()) "" else "\n" + detail)
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(if (enabled) textPrimary else disabledColor)
            typeface = Typeface.DEFAULT_BOLD
            minHeight = dp(78)
            setPadding(dp(5), dp(7), dp(5), dp(7))
            background = surface(if (enabled) panelColor else panelMuted, if (enabled) borderColor else Color.rgb(31, 38, 55))
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.72f
            setOnClickListener { if (isEnabled) onCommand(command) }
        }
    }

    private fun makeText(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) = TextView(context).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun surface(fill: Int, stroke: Int = borderColor) = GradientDrawable().apply {
        setColor(fill)
        setStroke(dp(1), stroke)
        cornerRadius = dp(19).toFloat()
    }

    private fun renderIndicator() {
        pageIndicator.removeAllViews()
        for (index in pageTitles.indices) {
            val marker = View(context).apply {
                background = GradientDrawable().apply {
                    setColor(if (index == currentPage) accent else Color.rgb(67, 78, 111))
                    cornerRadius = dp(5).toFloat()
                }
            }
            pageIndicator.addView(marker, LinearLayout.LayoutParams(
                if (index == currentPage) dp(20) else dp(6),
                dp(6)
            ).apply {
                leftMargin = dp(3)
                rightMargin = dp(3)
            })
        }
        pageTitle.text = pageTitles[currentPage]
    }

    private fun changePage(direction: Int) {
        currentPage = (currentPage + direction + pageTitles.size) % pageTitles.size
        pageFlipper.displayedChild = currentPage
        renderIndicator()
    }

    private fun weightedParams() = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        .apply { leftMargin = dp(4); rightMargin = dp(4) }

    private fun matchWrapParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun matchParams() = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private class SwipeFrameLayout(context: Context) : FrameLayout(context) {
        var onPageSwipe: ((Int) -> Unit)? = null
        private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
        private val swipeDistance = (48 * resources.displayMetrics.density).toInt()
        private var downX = 0f
        private var downY = 0f
        private var interceptingSwipe = false

        override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.x
                    downY = event.y
                    interceptingSwipe = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.x - downX
                    val dy = event.y - downY
                    if (abs(dx) > touchSlop && abs(dx) > abs(dy) * 1.25f) {
                        interceptingSwipe = true
                        return true
                    }
                }
            }
            return super.onInterceptTouchEvent(event)
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.actionMasked) {
                MotionEvent.ACTION_UP -> {
                    val dx = event.x - downX
                    if (interceptingSwipe && abs(dx) >= swipeDistance) {
                        onPageSwipe?.invoke(if (dx < 0) 1 else -1)
                    }
                    interceptingSwipe = false
                    performClick()
                    return true
                }
                MotionEvent.ACTION_CANCEL -> {
                    interceptingSwipe = false
                    return true
                }
            }
            return true
        }

        override fun performClick(): Boolean {
            super.performClick()
            return true
        }
    }
}
