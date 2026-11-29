package com.geely.watch

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 18, 28)
    private val white = Color.WHITE
    private lateinit var content: LinearLayout
    private lateinit var account: EditText
    private lateinit var password: EditText
    private lateinit var code: EditText
    private lateinit var status: TextView
    private var smsMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showLogin()
    }

    private fun showLogin() {
        val root = baseLayout()
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }

        content.addView(label("吉利车控", 23f, white), params())
        content.addView(label("Wear OS 独立登录", 12f, Color.LTGRAY), params())

        val modes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        modes.addView(actionButton("账号密码登录") {
            smsMode = false
            refreshMode()
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        modes.addView(actionButton("短信验证码登录") {
            smsMode = true
            refreshMode()
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        content.addView(modes, params())

        account = editField("手机号 / 吉利账号", InputType.TYPE_CLASS_TEXT)
        password = editField("密码", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD).apply {
            transformationMethod = PasswordTransformationMethod.getInstance()
        }
        code = editField("短信验证码", InputType.TYPE_CLASS_NUMBER)
        content.addView(account, params())
        content.addView(password, params())
        content.addView(code, params())

        content.addView(actionButton("发送验证码") {
            Toast.makeText(this, "验证码服务尚未接入，未发送请求。", Toast.LENGTH_LONG).show()
        }, params())

        content.addView(actionButton("登录吉利账号") {
            val user = account.text.toString().trim()
            if (user.isBlank()) {
                Toast.makeText(this, "请输入手机号或吉利账号", Toast.LENGTH_SHORT).show()
            } else if (smsMode && code.text.isNullOrBlank()) {
                Toast.makeText(this, "请输入短信验证码", Toast.LENGTH_SHORT).show()
            } else if (!smsMode && password.text.isNullOrBlank()) {
                Toast.makeText(this, "请输入密码", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this,
                    "吉利认证接口尚未接通，未发送账号、密码或验证码。", Toast.LENGTH_LONG).show()
            }
        }, params())

        status = label("", 11f, Color.LTGRAY)
        content.addView(status, params())

        val safety = label(
            "开发测试界面：真实认证尚未接通。请勿输入真实密码或验证码。",
            10f, Color.LTGRAY
        )
        content.addView(safety, params())

        root.addView(ScrollView(this).apply { addView(content) }, match())
        setContentView(root)
        refreshMode()
    }

    private fun refreshMode() {
        password.visibility = if (smsMode) android.view.View.GONE else android.view.View.VISIBLE
        code.visibility = if (smsMode) android.view.View.VISIBLE else android.view.View.GONE
        status.text = if (smsMode) "短信登录界面预览（发送/验证接口待接入）"
            else "密码登录界面预览（认证接口待接入）"
    }

    private fun editField(hintText: String, type: Int) = EditText(this).apply {
        hint = hintText
        setSingleLine(true)
        inputType = type
        setTextColor(white)
        setHintTextColor(Color.LTGRAY)
    }

    private fun actionButton(title: String, action: () -> Unit) = Button(this).apply {
        text = title
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun baseLayout() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(14, 18, 14, 18)
        setBackgroundColor(bg)
    }

    private fun label(value: String, size: Float, color: Int) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
    }

    private fun params() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 8 }

    private fun match() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
    )
}
