package com.geely.watch.vehicle

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import java.util.Locale

/**
 * BLE discovery experiment based on the scanner-related code evidence found in G-Panel.
 * It deliberately does not connect to arbitrary GATT services or issue vehicle commands.
 */
class BluetoothKeyExperimentView(
    private val activity: Activity,
    private val onBack: () -> Unit
) : LinearLayout(activity) {

    private val prefs = activity.getSharedPreferences("ble_key_experiment", Context.MODE_PRIVATE)
    private val ink = Color.rgb(25, 29, 38)
    private val muted = Color.rgb(116, 123, 137)
    private val accent = Color.rgb(224, 66, 99)
    private val rows = LinearLayout(activity).apply { orientation = VERTICAL }
    private val status = text("蓝牙扫描尚未开始", 13f, muted)
    private val nearValue = text("-70 dBm", 14f, ink)
    private val farValue = text("-85 dBm", 14f, ink)
    private val autoUnlock: Switch
    private val autoLock: Switch
    private var scanner: BluetoothLeScanner? = null
    private var scanning = false
    private val found = linkedMapOf<String, ScanResult>()

    private val callback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val address = result.device.address ?: return
            found[address] = result
            renderDevices()
        }
        override fun onScanFailed(errorCode: Int) {
            scanning = false
            status.text = "扫描失败，错误码：$errorCode"
        }
    }

    private var nearThreshold = prefs.getInt("near", -70).coerceIn(-95, -40)
    private var farThreshold = prefs.getInt("far", -85).coerceIn(-100, -45)

    init {
        orientation = VERTICAL
        setPadding(dp(12), dp(8), dp(12), dp(8))
        setBackgroundColor(Color.rgb(245, 246, 249))
        addView(text("无感蓝牙钥匙 · 实验版", 21f, ink, true), lp())
        addView(text("参考 G-Panel 中的 BLE 扫描与 RSSI 相关实现线索", 11f, muted), lp())
        addView(card().apply {
            addView(text("状态", 12f, muted), lp())
            addView(status, lp())
            addView(button("开始扫描（低延迟）") { startScan() }, lp())
            addView(button("停止扫描") { stopScan(); status.text = "扫描已停止" }, lp())
        }, lp())
        addView(text("自动解锁 / 锁车", 14f, ink, true), lp())
        autoUnlock = Switch(activity).apply {
            text = "靠近自动解锁"
            isChecked = false
            isEnabled = false
        }
        autoLock = Switch(activity).apply {
            text = "远离自动锁车"
            isChecked = false
            isEnabled = false
        }
        addView(card().apply {
            addView(autoUnlock, lp())
            addView(autoLock, lp())
            addView(text("暂不开放自动控制：当前仅能扫描并测量 RSSI，尚未验证车辆数字钥匙身份、GATT 服务和授权握手。避免把附近任意蓝牙设备当作车钥匙。", 11f, muted), lp())
        }, lp())
        addView(text("感应距离阈值", 14f, ink, true), lp())
        addView(card().apply {
            addView(nearValue, lp())
            addView(SeekBar(activity).apply {
                max = 55
                progress = (nearThreshold + 95).coerceIn(0, 55)
                setOnSeekBarChangeListener(seekListener { value ->
                    nearThreshold = value - 95
                    nearValue.text = "靠近阈值：$nearThreshold dBm"
                    prefs.edit().putInt("near", nearThreshold).apply()
                })
            }, lp())
            addView(farValue, lp())
            addView(SeekBar(activity).apply {
                max = 55
                progress = (farThreshold + 100).coerceIn(0, 55)
                setOnSeekBarChangeListener(seekListener { value ->
                    farThreshold = value - 100
                    farValue.text = "远离阈值：$farThreshold dBm"
                    prefs.edit().putInt("far", farThreshold).apply()
                })
            }, lp())
            addView(text("初始参考值：靠近 -70 dBm，远离 -85 dBm。实际距离会受车身、人体和环境影响。", 10f, muted), lp())
        }, lp())
        nearValue.text = "靠近阈值：$nearThreshold dBm"
        farValue.text = "远离阈值：$farThreshold dBm"
        addView(text("附近设备", 14f, ink, true), lp())
        addView(card().apply {
            addView(rows, lp())
        }, LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
        addView(button("返回车辆主页") { stopScan(); onBack() }, lp())
        renderDevices()
    }

    private fun seekListener(change: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
            if (fromUser) change(progress)
        }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    }

    private fun hasScanPermission(): Boolean =
        Build.VERSION.SDK_INT < 31 ||
            activity.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED &&\n            activity.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")\n    private fun startScan() {
        if (Build.VERSION.SDK_INT >= 31 && !hasScanPermission()) {
            activity.requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT), REQUEST_SCAN)
            status.text = "请允许附近设备权限后再次开始扫描"
            return
        }
        @SuppressLint("MissingPermission")
        try {
            val manager = activity.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val adapter: BluetoothAdapter = manager.adapter ?: run {
                status.text = "设备不支持蓝牙"
                return
            }
            if (!adapter.isEnabled) {
                status.text = "请先在手表系统设置中打开蓝牙"
                return
            }
            scanner = adapter.bluetoothLeScanner
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            found.clear()
            scanner?.startScan(null, settings, callback)
            scanning = true
            status.text = "正在低延迟扫描附近 BLE 设备…"
            renderDevices()
        } catch (_: SecurityException) {
            status.text = "缺少蓝牙扫描权限"
        } catch (error: Exception) {
            status.text = "无法启动扫描：${error.javaClass.simpleName}"
        }
    }

    @SuppressLint("MissingPermission")
    private fun stopScan() {
        if (!scanning) return
        try { scanner?.stopScan(callback) } catch (_: Exception) {}
        scanning = false
    }

    private fun renderDevices() {
        rows.removeAllViews()
        if (found.isEmpty()) {
            rows.addView(text("尚未发现设备。开始扫描后，设备会按信号强度显示。", 11f, muted), lp())
            return
        }
        found.values.sortedByDescending { it.rssi }.forEach { result ->
            val address = runCatching { result.device.address }.getOrDefault("")
            val name = runCatching { result.device.name }.getOrNull()?.takeIf { it.isNotBlank() } ?: "未命名 BLE 设备"
            val selected = prefs.getString("target_address", null) == address
            rows.addView(button("$name  ·  ${result.rssi} dBm${if (selected) "  ✓ 已指定" else ""}") {
                prefs.edit().putString("target_address", address).apply()
                status.text = "已指定设备：$name。当前仅保存本机选择，不代表车辆钥匙已认证。"
                renderDevices()
            }, lp())
        }
    }

    override fun onDetachedFromWindow() {
        stopScan()
        super.onDetachedFromWindow()
    }

    private fun card() = LinearLayout(activity).apply {
        orientation = VERTICAL
        setPadding(dp(12), dp(9), dp(12), dp(9))
        background = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = dp(17).toFloat()
            setStroke(dp(1), Color.rgb(229, 231, 236))
        }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(activity).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(3), 0, dp(3))
        }

    private fun button(value: String, action: () -> Unit) = Button(activity).apply {
        text = value
        isAllCaps = false
        setTextColor(ink)
        setOnClickListener { action() }
    }

    private fun lp() = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
        bottomMargin = dp(6)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()

    companion object { const val REQUEST_SCAN = 7301 }
}
