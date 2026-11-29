# 吉利车控 Wear OS

Galaxy Watch 6 Classic LTE / Wear OS 独立手表端工程原型。

## 当前状态
- Wear OS 原生 Android 工程骨架
- 手表端车控入口界面
- GitHub Actions 自动构建 Debug APK
- **尚未接入吉利真实账号认证、TSP token 交换、设备签名及车辆授权；按钮不会发送车辆指令。**

## 构建
GitHub Actions -> Android CI -> Run workflow / push 后，在 Actions 的运行记录中下载 `watch-debug-apk` artifact。

## 安全
不要将吉利账号密码、验证码、token、VIN 或私钥提交到仓库。当前版本不保存或传输账号密码。
