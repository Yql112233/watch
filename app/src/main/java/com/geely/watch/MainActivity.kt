package com.geely.watch

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.text.InputType
import android.text.method.HideReturnsTransformationMethod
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

        val title = label("吉利车控", 23f, white)
        val subtitle = label("手表独立登录", 12f, Color.LTGRAY)
        val account = EditText(this).apply {
            hint = "手机号 / 吉利账号"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_PHONE
            setTextColor(white)
            setHintTextColor(Color.LTGRAY)
        }
        val password = EditText(this).apply {
            hint = "密码"
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            transformationMethod = PasswordTransformationMethod.getInstance()
            setTextColor(white)
            setHintTextColor(Color.LTGRAY)
        }
        val toggle = Button(this).apply {
            text = "显示密码"
            isAllCaps = false
            setOnClickListener {
                val showing = password.transformationMethod !is HideReturnsTransformationMethod
                password.transformationMethod = if (showing) HideReturnsTransformationMethod.getInstance()
                    else PasswordTransformationMethod.getInstance()
                text = if (showing) "隐藏密码" else "显示密码"
                password.setSelection(password.text.length)
            }
        }
        val login = Button(this).apply {
            text = "登录吉利账号"
            isAllCaps = false
            setOnClickListener {
                val user = account.text.toString().trim()
                val pass = password.text.toString()
                if (user.isBlank() || pass.isBlank()) {
                    Toast.makeText(this@MainActivity, "请输入账号和密码", Toast.LENGTH_SHORT).show()
                } else {
                    // Authentication is intentionally not attempted until the official
                    // password-encryption, challenge and token-exchange flow is verified.
                    password.text.clear()
                    Toast.makeText(this@MainActivity,
                        "登录接口尚待完成官方认证适配，密码未发送、未保存。", Toast.LENGTH_LONG).show()
                }
            }
        }
        val safety = label("安全提示：认证尚未接通。请勿输入真实密码。", 11f, Color.LTGRAY)

        listOf(title, subtitle, account, password, toggle, login, safety).forEach { view ->
            content.addView(view, params())
        }
        val scroll = ScrollView(this).apply { addView(content) }
        root.addView(scroll, match())
        setContentView(root)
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
