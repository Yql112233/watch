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
import com.geely.watch.auth.AuthRepository
import com.geely.watch.auth.AuthResult
import com.geely.watch.auth.UnavailableAuthRepository
import com.geely.watch.security.TokenStore

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 18, 28)
    private val white = Color.WHITE
    private val authRepository: AuthRepository by lazy { UnavailableAuthRepository() }
    private val tokenStore: TokenStore by lazy { TokenStore(applicationContext) }
    private lateinit var content: LinearLayout
    private lateinit var account: EditText
    private lateinit var password: EditText
    private lateinit var code: EditText
    private lateinit var status: TextView
    private var smsMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val hasSavedSession = runCatching {
            !tokenStore.readAccessToken().isNullOrBlank()
        }.getOrDefault(false)
        if (hasSavedSession) showVehicleHome() else showLogin()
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
            val user = account.text.toString().trim()
            if (user.isBlank()) {
                showMessage("请输入手机号或吉利账号")
            } else {
                handleAuthResult(authRepository.requestSmsCode(user))
            }
        }, params())

        content.addView(actionButton("登录吉利账号") {
            val user = account.text.toString().trim()
            if (user.isBlank()) {
                showMessage("请输入手机号或吉利账号")
            } else if (smsMode && code.text.isNullOrBlank()) {
                showMessage("请输入短信验证码")
            } else if (!smsMode && password.text.isNullOrBlank()) {
                showMessage("请输入密码")
            } else if (smsMode) {
                val secret = code.text.toString().toCharArray()
                try {
                    handleAuthResult(authRepository.loginWithSmsCode(user, secret))
                } finally {
                    secret.fill('\\u0000')
                    code.text.clear()
                }
            } else {
                val secret = password.text.toString().toCharArray()
                try {
                    handleAuthResult(authRepository.loginWithPassword(user, secret))
                } finally {
                    secret.fill('\\u0000')
                    password.text.clear()
                }
            }
        }, params())

        status = label("", 11f, Color.LTGRAY)
        content.addView(status, params())

        content.addView(label(
            "认证接口尚未配置。当前不会发送账号信息；请勿输入真实密码或验证码。",
            10f, Color.LTGRAY
        ), params())

        root.addView(ScrollView(this).apply { addView(content) }, match())
        setContentView(root)
        refreshMode()
    }

    private fun handleAuthResult(result: AuthResult) {
        when (result) {
            AuthResult.NotConfigured -> {
                status.text = "认证服务未配置：未发送任何网络请求"
                showMessage("吉利认证接口尚未接入")
            }
            AuthResult.SmsCodeSent -> {
                status.text = "验证码请求已由认证服务确认"
                showMessage("验证码请求已提交")
            }
            is AuthResult.Rejected -> {
                status.text = result.message
                showMessage(result.message)
            }
            is AuthResult.Authenticated -> {
                try {
                    tokenStore.save(
                        result.tokens.accessToken,
                        result.tokens.refreshToken
                    )
                    showMessage("登录成功")
                    showVehicleHome()
                } catch (_: Exception) {
                    runCatching { tokenStore.clear() }
                    status.text = "Token 安全保存失败"
                    showMessage("安全保存失败，请重新登录")
                }
            }
        }
    }

    /**
     * Generic account home. Vehicle discovery is intentionally shown as pending
     * until the authorized account-vehicle endpoint is implemented.
     */
    private fun showVehicleHome() {
        val root = baseLayout()
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }
        panel.addView(label("吉利车控", 22f, white), params())
        panel.addView(label("账号会自动导入已绑定车辆", 13f, Color.LTGRAY), params())
        panel.addView(label("车辆列表服务尚未接通", 16f, white), params())
        panel.addView(label(
            "车辆信息将在登录后从账号获取。当前不会猜测车型，也不会发送车控指令。",
            11f, Color.LTGRAY
        ), params())
        listOf("车辆状态", "锁车 / 解锁", "远程启动", "空调控制").forEach { title ->
            val button = actionButton(title) {
                showMessage("车控接口尚未接通，未发送请求")
            }
            button.isEnabled = false
            panel.addView(button, params())
        }
        panel.addView(actionButton("退出登录") {
            runCatching { tokenStore.clear() }
            showLogin()
        }, params())
        root.addView(ScrollView(this).apply { addView(panel) }, match())
        setContentView(root)
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun refreshMode() {
        password.visibility = if (smsMode) android.view.View.GONE else android.view.View.VISIBLE
        code.visibility = if (smsMode) android.view.View.VISIBLE else android.view.View.GONE
        status.text = if (smsMode) "短信登录模式"
            else "账号密码登录模式"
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
