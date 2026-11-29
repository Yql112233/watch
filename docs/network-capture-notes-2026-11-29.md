# 吉利 App 网络观察记录（2026-11-29）

## 已确认
- 抓包应用识别到目标应用：`com.geely.consumer`。
- 登录成功期间观察到 HTTPS/TCP 连接至 `api-gw-toc.geely.com:443`。
- 同一主机出现多条短连接；用户提供的连接详情显示每条连接有约 2.2–2.4 KB 发送、约 7.3–7.5 KB 接收。
- TLS ClientHello 中的 SNI 为 `api-gw-toc.geely.com`，ALPN 提供 `http/1.1`。
- 抓包还观察到 `im-web.zeekrlife.com`、`ubpdata.geely.com`、`apmplus.volces.com` 等主机名。

## 不能据此得出的结论
- 连接到 API 网关不等于已经识别出登录 API 路径。
- TLS 握手数据和连接统计不包含 HTTP 请求/响应正文。
- 目前不能确认登录请求参数、密码加密、签名算法、Token 响应字段或请求顺序。
- 这些观察不能证明相关接口对第三方客户端开放，也不能证明适用于手表端。

## 开发约束
- 不在源码、日志、提交或构建产物中保存真实账号、密码、短信验证码、Cookie、Authorization、Token、VIN。
- 不要求用户安装 MITM CA、绕过证书固定或关闭官方 App 的安全保护。
- 在获得官方 API 文档或可合法使用的集成接口前，认证实现保持未接通状态；UI 必须明确提示，不得伪造登录成功。
- 车控命令在获得有效认证与车辆授权、并确认 2025 款星越 L 的车型适配前，不发送真实控制请求。
