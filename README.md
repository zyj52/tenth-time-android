# 《第十次》APK 构建仓库

这个仓库只用来在 GitHub Actions 里出**签名 APK**，不是 TapTap 上架包体本身。

## 第 0 步：先登录 GitHub（只能你自己做）

1. 浏览器打开 **https://github.com/login** → 输你的账号、密码，有二次验证就过一下。
2. 还没有账号 → 打开 **https://github.com/signup**，用 `19524033818@163.com` 注册，去邮箱收验证码。
3. 密码 / 邮箱验证码 / 2FA **只有本人能输**，任何工具都代替不了；也别把密码发给任何人。

> 登录后在同一个浏览器里接着做下面 4 步，别关页面。

## 只要点 4 下

1. GitHub 右上角 **+** → **New repository**，名字填 `tenth-time-android`，Public / Private 都行，其它一律不勾 → **Create repository**。
2. 新仓库页点 **uploading an existing file**（或 Add file → Upload files），把本 zip **解压后的全部文件**拖进去 → **Commit changes**。
   ⚠️ 别把 zip 本身传上去，GitHub 不会自动解压；`.github` 目录要一起传。
3. 顶部 **Actions** → 左侧「构建《第十次》签名 APK」→ 右侧 **Run workflow** → 再点一次绿色 **Run workflow**。等约 3–8 分钟。
4. 跑完进那次运行页，最下面 Artifacts 下载两个：`tenth-time-apk`（提审包）、`tenth-time-keystore`（签名）。

## ⚠️ 立刻做的一件事

`release.keystore` **异地备份两份**（网盘 + U 盘/另一台设备）。丢了以后永远无法更新版本，只能换包名重新上架。
随后按 `第十次_Android壳/签名与备份说明.md` 把三个 Secret 配好，以后 CI 才会复用同一份签名。

## 本机已装好的本地工具（可选，网页流程不需要）

| 工具 | 位置 / 版本 |
|---|---|
| Git | 2.55.0（WorkBuddy 自带 PortableGit） |
| GitHub CLI | `C:\Users\bajin\.local\gh-cli\bin\gh.exe` · 2.105.0，已加入用户 PATH |
| git 提交身份 | `涔涔工作室 <19524033818@163.com>` |

新开一个终端输 `gh --version` 可验证。以后想用命令行建仓 / 推送 / 触发构建，先跑一次 `gh auth login` 按提示在浏览器授权即可。

## 之后回 TapTap 后台

上传 APK → 等「解析成功」→ 真机 WebView 实测（`真机实测与QA检查表.md`）→ 发布状态改「正式上线（试玩版）」→ 提交审核。
