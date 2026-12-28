# Nova Player 全能影音播放器（第一阶段，尚未编译验证）

## 生成 APK
1. 在 GitHub 新建仓库，上传本目录全部内容（包括隐藏的 .github 文件夹）。
2. 打开 Actions → Build APK，等待完成。
3. 下载 NovaPlayer-debug，解压后安装 APK。
也可用 Android Studio 打开后直接运行。

## 本阶段包含（待编译和真机测试）
MediaStore 视频扫描、列表、全屏播放、进度条、倍速菜单、内嵌字幕选择、
记忆播放位置、音频焦点、硬件解码器失败时尝试备用解码器、错误提示。

## 未实现
首页与底部导航、缩略图、音乐、文件夹/SAF、手势、画中画、外挂字幕、
音轨增强、FFmpeg、网络与 SMB、设置页、Room、Release 签名。

## 格式支持
本阶段没有 FFmpeg，能否解码取决于设备的系统解码器。WMA、部分 AVI、DTS 等可能无法播放。

## 测试报告
尚无。

## 依赖许可证
AndroidX、Jetpack Compose、Media3、Kotlin：Apache-2.0。
