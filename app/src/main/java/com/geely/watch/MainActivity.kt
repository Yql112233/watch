package com.geely.watch

import android.app.Activity
import android.content.Intent
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import com.geely.watch.auth.AuthRepository
import com.geely.watch.nativebridge.NativeLibraryLoader
import com.carctrl.assistant.LibVehicleNative
import com.geely.watch.auth.AuthResult
import com.geely.watch.auth.UnavailableAuthRepository
import com.geely.watch.security.TokenStore
import com.geely.watch.vehicle.AccountVehicle
import com.geely.watch.vehicle.AccountVehicleResult
import com.geely.watch.vehicle.UnavailableVehicleAccountRepository
import com.geely.watch.vehicle.UnavailableVehicleControlRepository
import com.geely.watch.vehicle.VehicleAccountRepository
import com.geely.watch.vehicle.VehicleCommand
import com.geely.watch.vehicle.VehicleCommandConfirmation
import com.geely.watch.vehicle.VehicleControlRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : Activity() {
    private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val bg = Color.rgb(12, 18, 28)
    private val white = Color.WHITE
    private val authRepository: AuthRepository by lazy { UnavailableAuthRepository() }
    private val vehicleAccountRepository: VehicleAccountRepository by lazy { UnavailableVehicleAccountRepository() }
    private val vehicleControlRepository: VehicleControlRepository by lazy { UnavailableVehicleControlRepository() }
    private val tokenStore: TokenStore by lazy { TokenStore(applicationContext) }
    private lateinit var account: EditText
    private lateinit var password: EditText
    private lateinit var code: EditText
    private lateinit var status: TextView
    private lateinit var vehicleContent: LinearLayout
    private var smsMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val hasSavedSession = runCatching { !tokenStore.readAccessToken().isNullOrBlank() }.getOrDefault(false)
        if (hasSavedSession) showVehicleHome() else showLogin()
    }

    override fun onDestroy() {
        mainScope.cancel()
        super.onDestroy()
    }

    private fun showLogin() {
        val root = baseLayout()
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }
        panel.addView(label("吉利车控", 23f, white), params())
        panel.addView(label(if (isWatchDevice()) "Wear OS 独立登录" else "Android 手机独立登录", 12f, Color.LTGRAY), params())
        val modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        modes.addView(actionButton("账号密码登录") { smsMode = false; refreshMode() },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        modes.addView(actionButton("短信验证码登录") { smsMode = true; refreshMode() },
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        panel.addView(modes, params())
        account = editField("手机号 / 吉利账号", InputType.TYPE_CLASS_TEXT)
        password = editField("密码", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD).apply {
            transformationMethod = PasswordTransformationMethod.getInstance()
        }
        code = editField("短信验证码", InputType.TYPE_CLASS_NUMBER)
        panel.addView(account, params())
        panel.addView(password, params())
        panel.addView(code, params())
        panel.addView(actionButton("导入已授权的车控助手 APK 模块") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/vnd.android.package-archive"
            }
            startActivityForResult(intent, 7101)
        }, params())
        panel.addView(actionButton("发送验证码") {
            val user = account.text.toString().trim()
            if (user.isBlank()) showMessage("请输入手机号或吉利账号")
            else handleAuthResult(authRepository.requestSmsCode(user))
        }, params())
        panel.addView(actionButton("登录吉利账号") {
            val user = account.text.toString().trim()
            if (user.isBlank()) showMessage("请输入手机号或吉利账号")
            else if (smsMode && code.text.isNullOrBlank()) showMessage("请输入短信验证码")
            else if (!smsMode && password.text.isNullOrBlank()) showMessage("请输入密码")
            else if (smsMode) {
                val secret = code.text.toString().toCharArray()
                try { handleAuthResult(authRepository.loginWithSmsCode(user, secret)) }
                finally { secret.fill('\u0000'); code.text.clear() }
            } else {
                val secret = password.text.toString().toCharArray()
                try { handleAuthResult(authRepository.loginWithPassword(user, secret)) }
                finally { secret.fill('\u0000'); password.text.clear() }
            }
        }, params())
        status = label("", 11f, Color.LTGRAY)
        panel.addView(status, params())
        panel.addView(label("大陆版认证与点选图形验证尚未接入。当前登录按钮不会发送账号信息；请勿输入真实密码或验证码。需要验证过的认证及验证码协议才能启用登录。", 10f, Color.LTGRAY), params())
        root.addView(ScrollView(this).apply { addView(panel) }, match())
        setContentView(root)
        refreshMode()
    }


    @Deprecated("Uses the platform document picker for compatibility with older Android builds")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 7101 || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        status.text = "正在导入并初始化授权模块…"
        mainScope.launch {
            val outcome = withContext(Dispatchers.IO) {
                runCatching {
                    contentResolver.openInputStream(uri)?.use {
                        NativeLibraryLoader.extractAndLoad(applicationContext, it)
                    } ?: error("无法读取所选 APK")
                    LibVehicleNative().midInitialize(applicationContext)
                }
            }
            if (outcome.isSuccess && outcome.getOrNull() == true) {
                status.text = "原生模块已加载并完成初始化；登录流程仍需接线验证。"
                showMessage("授权模块初始化成功")
            } else {
                val message = outcome.exceptionOrNull()?.message ?: "原生模块初始化未确认"
                status.text = "模块初始化失败：$message"
                showMessage("模块初始化失败")
            }
        }
    }

    private fun handleAuthResult(result: AuthResult) {
        when (result) {
            AuthResult.NotConfigured -> { status.text = "认证服务未配置：未发送任何网络请求"; showMessage("吉利认证接口尚未接入") }
            AuthResult.SmsCodeSent -> { status.text = "验证码请求已由认证服务确认"; showMessage("验证码请求已提交") }
            is AuthResult.Rejected -> { status.text = result.message; showMessage(result.message) }
            is AuthResult.Authenticated -> try {
                tokenStore.save(result.tokens.accessToken, result.tokens.refreshToken)
                showMessage("登录成功")
                showVehicleHome()
            } catch (_: Exception) {
                runCatching { tokenStore.clear() }
                status.text = "Token 安全保存失败"
                showMessage("安全保存失败，请重新登录")
            }
        }
    }

    private fun showVehicleHome() {
        val root = baseLayout()
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }
        panel.addView(label("吉利车控", 22f, white), params())
        panel.addView(label("账号绑定车辆", 13f, Color.LTGRAY), params())
        vehicleContent = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        panel.addView(vehicleContent, params())
        panel.addView(actionButton("车辆管理") { showVehicleManagementMenu() }, params())
        panel.addView(actionButton("无感蓝牙钥匙（实验版）") { showBluetoothKeyExperiment() }, params())
        panel.addView(actionButton("退出登录") { runCatching { tokenStore.clear() }; showLogin() }, params())
        root.addView(ScrollView(this).apply { addView(panel) }, match())
        setContentView(root)
        loadAccountVehicles()
    }

    private fun showBluetoothKeyExperiment() {
        setContentView(com.geely.watch.vehicle.BluetoothKeyExperimentView(this) { showVehicleHome() })
    }

    private fun loadAccountVehicles() {
        vehicleContent.removeAllViews()
        vehicleContent.addView(label("正在读取账号绑定车辆…", 13f, Color.LTGRAY), params())
        val token = runCatching { tokenStore.readAccessToken() }.getOrNull()
        if (token.isNullOrBlank()) {
            vehicleContent.removeAllViews()
            vehicleContent.addView(label("登录状态已失效，请重新登录", 12f, Color.LTGRAY), params())
            return
        }
        mainScope.launch {
            val result = withContext(Dispatchers.IO) { vehicleAccountRepository.loadVehicles(token) }
            if (!isFinishing && !isDestroyed) renderAccountVehicles(result)
        }
    }

    private fun renderAccountVehicles(result: AccountVehicleResult) {
        vehicleContent.removeAllViews()
        when (result) {
            AccountVehicleResult.NotConfigured ->
                vehicleContent.addView(label("车辆列表接口尚未配置，未发送请求。", 12f, Color.LTGRAY), params())
            AccountVehicleResult.NotAuthenticated ->
                vehicleContent.addView(label("账号认证已失效，请重新登录", 12f, Color.LTGRAY), params())
            AccountVehicleResult.NoVehicles ->
                vehicleContent.addView(label("该账号暂未查询到绑定车辆", 12f, Color.LTGRAY), params())
            is AccountVehicleResult.Failed ->
                vehicleContent.addView(label(result.message, 12f, Color.LTGRAY), params())
            is AccountVehicleResult.Loaded -> {
                if (result.vehicles.isEmpty()) {
                    vehicleContent.addView(label("该账号暂未查询到绑定车辆", 12f, Color.LTGRAY), params())
                } else {
                    vehicleContent.addView(label("已读取车辆：${result.vehicles.size} 辆", 12f, Color.LTGRAY), params())
                    result.vehicles.forEach { vehicle ->
                        val suffix = vehicle.maskedVin?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""
                        vehicleContent.addView(actionButton(vehicle.displayName.ifBlank { "未命名车辆" } + suffix) {
                            renderSelectedVehicle(vehicle)
                        }, params())
                    }
                }
            }
        }
    }


    private fun showVehicleManagementMenu() {
        vehicleContent.removeAllViews()
        vehicleContent.addView(label("车辆管理", 18f, white), params())
        vehicleContent.addView(actionButton("添加车辆信息") { showAddVehicleInfoForm() }, params())
        val saved = readLocalVehicleInfo()
        vehicleContent.addView(label("本地添加的车辆：${saved.length()}", 12f, Color.LTGRAY), params())
        for (i in 0 until saved.length()) {
            val item = saved.optJSONObject(i) ?: continue
            val name = item.optString("name", "未命名车辆")
            val model = item.optString("model", "")
            val series = item.optString("series", "")
            val vinSuffix = item.optString("vinSuffix", "")
            val detail = listOf(model, series, vinSuffix.takeIf { it.isNotBlank() }?.let { "车架号尾号 $it" })
                .filterNotNull().filter { it.isNotBlank() }.joinToString(" · ")
            vehicleContent.addView(label(name, 14f, white), params())
            if (detail.isNotBlank()) vehicleContent.addView(label(detail, 10f, Color.LTGRAY), params())
            vehicleContent.addView(actionButton("编辑") { showAddVehicleInfoForm(i) }, params())
            vehicleContent.addView(actionButton("删除") {
                AlertDialog.Builder(this)
                    .setTitle("删除车辆信息")
                    .setMessage("确定删除「$name」吗？")
                    .setNegativeButton("取消", null)
                    .setPositiveButton("删除") { _, _ ->
                        val updated = readLocalVehicleInfo()
                        if (i in 0 until updated.length()) updated.remove(i)
                        getSharedPreferences("local_vehicle_info", MODE_PRIVATE).edit()
                            .putString("vehicles", updated.toString()).apply()
                        showVehicleManagementMenu()
                        showMessage("车辆信息已删除")
                    }.show()
            }, params())
        }
        vehicleContent.addView(actionButton("返回车辆主页") { showVehicleHome() }, params())
    }

    private fun showAddVehicleInfoForm(editIndex: Int? = null) {
        vehicleContent.removeAllViews()
        val editing = editIndex != null
        vehicleContent.addView(label(if (editing) "编辑车辆信息" else "添加车辆信息", 18f, white), params())
        val existing = editIndex?.let { readLocalVehicleInfo().optJSONObject(it) }
        val name = editField("车辆名称（例如：我的星越L）", InputType.TYPE_CLASS_TEXT).apply {
            setText(existing?.optString("name", "") ?: "")
        }
        val model = editField("车型名称（例如：星越L）", InputType.TYPE_CLASS_TEXT).apply {
            setText(existing?.optString("model", "") ?: "")
        }
        val series = editField("车型代码（可选，以官方车辆资料为准）", InputType.TYPE_CLASS_TEXT).apply {
            setText(existing?.optString("series", "") ?: "")
        }
        val vinSuffix = editField("车架号后六位（可选）", InputType.TYPE_CLASS_TEXT).apply {
            setText(existing?.optString("vinSuffix", "") ?: "")
        }
        vehicleContent.addView(name, params())
        vehicleContent.addView(model, params())
        vehicleContent.addView(series, params())
        vehicleContent.addView(vinSuffix, params())
        vehicleContent.addView(label("此处保存的是本机备注信息，不会自动绑定吉利账号，也不会因此开放远程控制。", 10f, Color.LTGRAY), params())
        vehicleContent.addView(actionButton("保存车辆信息") {
            val title = name.text.toString().trim()
            val modelText = model.text.toString().trim()
            val seriesText = series.text.toString().trim()
            val suffixText = vinSuffix.text.toString().trim()
            if (title.isBlank() || modelText.isBlank()) {
                showMessage("请填写车辆名称和车型名称")
                return@actionButton
            }
            if (suffixText.isNotBlank() && (suffixText.length != 6 || !suffixText.all { it.isLetterOrDigit() })) {
                showMessage("车架号尾号请填写六位字母或数字")
                return@actionButton
            }
            val list = readLocalVehicleInfo()
            val updated = JSONObject().apply {
                put("name", title)
                put("model", modelText)
                put("series", seriesText)
                put("vinSuffix", suffixText)
            }
            if (editIndex != null && editIndex in 0 until list.length()) list.put(editIndex, updated)
            else list.put(updated)
            getSharedPreferences("local_vehicle_info", MODE_PRIVATE).edit()
                .putString("vehicles", list.toString()).apply()
            showMessage(if (editing) "车辆信息已更新" else "车辆信息已保存在手表")
            showVehicleManagementMenu()
        }, params())
        vehicleContent.addView(actionButton("取消") { showVehicleManagementMenu() }, params())
    }

    private fun readLocalVehicleInfo(): JSONArray {
        val raw = getSharedPreferences("local_vehicle_info", MODE_PRIVATE)
            .getString("vehicles", "[]") ?: "[]"
        return runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
    }

    private fun renderSelectedVehicle(vehicle: AccountVehicle) {
        val commandHandler: (VehicleCommand) -> Unit = { command -> runVehicleCommand(vehicle, command) }
        val backHandler: () -> Unit = { showVehicleHome() }
        val cockpit = if (isWatchDevice()) {
            com.geely.watch.vehicle.VehicleCockpitView(
                context = this, vehicle = vehicle,
                onCommand = commandHandler, onBack = backHandler
            )
        } else {
            com.geely.watch.vehicle.PhoneVehicleCockpitView(
                context = this, vehicle = vehicle,
                onCommand = commandHandler, onBack = backHandler
            )
        }
        setContentView(cockpit)
    }

    private fun isWatchDevice(): Boolean =
        packageManager.hasSystemFeature("android.hardware.type.watch")

    private fun addVehicleCommand(vehicle: AccountVehicle, title: String, command: VehicleCommand) {
        val button = actionButton(title) { runVehicleCommand(vehicle, command) }
        button.isEnabled = command in vehicle.verifiedCommands
        vehicleContent.addView(button, params())
    }

    private fun runVehicleCommand(vehicle: AccountVehicle, command: VehicleCommand) {
        if (!VehicleCommandConfirmation.requiresConfirmation(command)) {
            executeVehicleCommand(vehicle, command)
            return
        }

        val actionName = VehicleCommandConfirmation.displayName(command)
        val warning = VehicleCommandConfirmation.warning(command)
            .takeIf { it.isNotBlank() }
            ?.let { "\n\n$it" }
            .orEmpty()

        AlertDialog.Builder(this)
            .setTitle("二次确认")
            .setMessage("即将对「${vehicle.displayName}」执行：${actionName}。\n\n只有点击“确认执行”才会发送车控请求；取消不会发送请求。${warning}")
            .setNegativeButton("取消", null)
            .setPositiveButton("确认执行") { _, _ -> executeVehicleCommand(vehicle, command) }
            .show()
    }

    private fun executeVehicleCommand(vehicle: AccountVehicle, command: VehicleCommand) {
        val token = runCatching { tokenStore.readAccessToken() }.getOrNull()
        if (token.isNullOrBlank()) { showMessage("登录状态已失效"); return }
        mainScope.launch {
            val result = withContext(Dispatchers.IO) {
                if (command == VehicleCommand.QUERY_STATUS)
                    vehicleControlRepository.queryStatus(vehicle.toProfile(), token)
                else vehicleControlRepository.execute(vehicle.toProfile(), command, token)
            }
            if (!isFinishing && !isDestroyed) showMessage("${result.state}：${result.message}")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun refreshMode() {
        password.visibility = if (smsMode) View.GONE else View.VISIBLE
        code.visibility = if (smsMode) View.VISIBLE else View.GONE
        status.text = if (smsMode) "短信登录模式" else "账号密码登录模式"
    }

    private fun editField(hintText: String, type: Int) = EditText(this).apply {
        hint = hintText; setSingleLine(true); inputType = type
        setTextColor(white); setHintTextColor(Color.LTGRAY)
    }

    private fun actionButton(title: String, action: () -> Unit) = Button(this).apply {
        text = title; isAllCaps = false; setOnClickListener { action() }
    }

    private fun baseLayout() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
        setPadding(14, 18, 14, 18); setBackgroundColor(bg)
    }

    private fun label(value: String, size: Float, color: Int) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER
    }

    private fun params() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 8 }

    private fun match() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
    )
}
