package com.geely.watch

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20, 24, 20, 24)
            setBackgroundColor(Color.rgb(12, 18, 28))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val title = TextView(this).apply {
            text = "吉利车控"
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Wear OS 独立手表端 · 原型版"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        content.addView(title, params())
        content.addView(subtitle, params())
        content.addView(space())
        listOf("锁车", "解锁", "远程启动", "熄火", "空调", "寻车", "账号登录 / 设置").forEach { label ->
            val button = Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener {
                    Toast.makeText(this@MainActivity,
                        if (label.contains("登录")) "登录模块尚未接入真实吉利认证流程" else "车控接口尚未完成认证与签名适配，暂不会发送指令",
                        Toast.LENGTH_LONG).show()
                }
            }
            content.addView(button, params())
        }
        val note = TextView(this).apply {
            text = "安全提示：当前为可编译界面原型，不会登录账号或向车辆发送指令。"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        content.addView(note, params())
        scroll.addView(content)
        root.addView(scroll, LinearParams())
        setContentView(root)
    }

    private fun params() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
        bottomMargin = 8
    }
    private fun space() = TextView(this).apply { text = ""; height = 8 }
    private fun LinearParams() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
}
