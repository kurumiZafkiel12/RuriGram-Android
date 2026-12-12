<div align="center">
<img src="assets/icon.svg" width="96" alt="RuriGram 安卓版 icon">

# RuriGram 安卓版

**Apple Liquid Glass 液态玻璃风格 Telegram 安卓客户端**

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](LICENSE) ![Android](https://img.shields.io/badge/Android-3DDC84) [![Release](https://img.shields.io/github/v/release/kurumiZafkiel12/RuriGram-Android)](https://github.com/kurumiZafkiel12/RuriGram-Android/releases)
</div>

简体中文 | [English](README.md)

## 简介

RuriGram 安卓版是一款非官方的 Telegram 安卓客户端，遵循 GPL-3.0，基于 [Telegram for Android](https://github.com/DrKLO/Telegram) 与 [exteraGram](https://github.com/exteraSquad/exteraGram) 打造。它把 **Apple Liquid Glass** 液态玻璃外观带到手机上（Android 13+ 使用 GPU AGSL `RuntimeShader` 光学），并与桌面端 [RuriGram](https://github.com/kurumiZafkiel12/RuriGram) 的配套功能对齐。

它使用独立包名 `com.kurumizafkiel.rurigram`，可与官方 Telegram 同时安装、互不覆盖，不影响原有登录状态。

## 功能

### 液态玻璃

- **半透明液态玻璃聊天气泡**：带 1.25dp、142° 方向性菲涅尔高光边缘，透出聊天壁纸。
- **Android 13+ GPU AGSL 光学**：升级内置 `liquid_glass_shader.agsl`，支持 SDF 曲面法线实时折射、边缘微量 RGB 色散、iOS 27 深色细内边与 142° 方向性菲涅尔高光；折射深度与厚度已强化，对齐桌面端的高光描边与暗色内环。

### 隐私与消息控制

- **隐身模式（Ghost Mode）**：独立总开关 + 细项控制——不发送已读回执、不发送正在输入状态、始终保持离线。
- **防撤回 / 消息留档**：拦截私聊与频道撤回指令，保留原消息并在时间旁自动标注「已撤回 ·」。
- **关键词与正则过滤**：支持多行关键词与正则表达式（忽略大小写），命中后自动折叠为「[RuriGram 已过滤]」。

### 品牌与设置界面

- 新增 **RuriGram 专属设置**页面，置顶于设置分类首位。
- 全面移除 exteraGram 社群卡片、Crowdin 与上游链接，清理简/繁中标题残留。

## 下载与安装

从 [Releases](https://github.com/kurumiZafkiel12/RuriGram-Android/releases) 下载 `arm64-v8a` APK 直接安装即可。独立包名与官方 Telegram 并存，不会动到官方应用的数据。

## 构建

APK 走云端构建：推送代码或发布标签即触发 GitHub Actions 流水线，自动产出 `arm64-v8a` 安装包。

## 开源协议与致谢

遵循 **GNU GPL v3.0** 协议，完整条款见 [`LICENSE`](LICENSE)。上游基于 [Telegram for Android](https://github.com/DrKLO/Telegram) 与 [exteraGram](https://github.com/exteraSquad/exteraGram)，上游版权与许可证声明均予保留。
