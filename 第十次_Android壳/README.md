# 《第十次》Android WebView 壳工程

> 目的：把零联网单文件 HTML 变成 TapTap 可上传的签名 APK。
> 本机实测没有 `java` / `gradle` / Android SDK，所以**用 GitHub Actions 云构建**，本地不需要装任何东西。

## 目录结构

```
仓库根/
├── .github/workflows/build.yml      ← CI（必须在仓库根，GitHub 才识别）
├── 第十次_浏览器试玩.html            ← 游戏本体（唯一内容来源）
└── 第十次_Android壳/
    ├── build.gradle / settings.gradle / gradle.properties
    ├── app/build.gradle             ← versionCode 1 / versionName 1.0.0
    ├── app/src/main/AndroidManifest.xml   ← 不声明 INTERNET 权限
    ├── app/src/main/java/cn/taptap/tenth/MainActivity.java
    ├── app/src/main/res/layout/activity_main.xml
    ├── app/src/main/res/drawable-nodpi/icon.png
    └── app/src/main/assets/game.html     ← 由 CI 从根目录复制，勿手改
```

## 首次构建（约 5–10 分钟）

1. 把**整个工作目录**作为一个 Git 仓库推到 GitHub（根目录要包含 `.github/`、HTML、`第十次_Android壳/`）。
2. 打开仓库 → Actions →「构建《第十次》签名 APK」→ **Run workflow**。
3. 构建结束下载两个 artifact：
   - `tenth-time-apk` → `app-release.apk`（上传 TapTap 用）
   - `tenth-time-keystore` → `release.keystore`（**立刻异地备份两份**）
4. 把 keystore 转成 Base64 存进仓库 Secrets，之后每次构建都用同一签名：

```bash
# Windows PowerShell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release.keystore")) | Set-Clipboard
# macOS / Linux
base64 -i release.keystore -o keystore.b64
```

在 GitHub → Settings → Secrets and variables → Actions 新建 `KEYSTORE_BASE64`，粘贴内容；
另建 `KEYSTORE_PASSWORD` / `KEY_PASSWORD`（默认 `tenth2026`，建议改掉）。

> ⚠️ **签名丢了 = 这个包永远无法更新**。TapTap 用签名校验升级，换签名只能换包名重新上架。详见 `签名与备份说明.md`。

## 更新版本

改 `app/build.gradle` 的 `versionCode`（每次 +1）与 `versionName`，重跑 workflow。游戏内容改动只需重新推 `第十次_浏览器试玩.html`，CI 会自动注入最新 HTML。

## 关键实现（为什么这么写）

| 配置 | 原因 |
|---|---|
| 不声明 `android.permission.INTERNET` | 系统层保证零联网，隐私表单「是否收集」选「否」有据可查 |
| `setDomStorageEnabled(true)` | 否则 `localStorage` 不可用，v1.12 自动档 / 3 手动槽全失效 |
| `setBlockNetworkLoads(true)` | 双保险，禁止页面加载任何网络资源 |
| `onPause` / 返回键 `saveCheckpoint(true)` | Android 回收 WebView 时不触发 `pagehide`，需主动落盘 |
| `screenOrientation="portrait"` + `configChanges` | 旋转不重建 Activity，避免 WebView 重载丢状态 |
| `minSdk 21 / targetSdk 34` | 覆盖绝大多数在用安卓机，满足平台当期 targetSdk 要求 |
| `minifyEnabled false` | 无第三方依赖，不引入混淆导致的 WebView JS 兼容风险 |
| `android:allowBackup="true"` | 系统备份可能带走存档；若不希望，改为 `false` 并同步隐私政策 |

## 上传 TapTap 前对照

- [ ] 后台包体状态从「解析中」变「解析成功」
- [ ] 后台自测通过；按 8.28 走 **TapPlay 免安装 + 平台托管防沉迷**，端侧选「未接入」
- [ ] 至少 1 台真机安装，按 `真机实测与QA检查表.md` 过一遍（闪退 / 白屏是硬驳回）
- [ ] 版本号 > 0 且递增；签名已备份
- [ ] 隐私政策链接与游戏内「◇ 隐私」正文一致，主体名三处统一

## 已知限制

- CI 里 `android-actions/setup-android` 会下载 SDK，首次构建较慢。
- 若 GitHub 访问不稳，可把 `app/src/main/assets/game.html` + 全部 gradle 文件拷到任意带 Android SDK 的机器本地执行 `gradle assembleRelease`。
- 本壳不含启动页 /  splash，直接进游戏启动弹窗，符合「前 5 秒展示核心玩法」的录屏口径。
