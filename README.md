<div align="center">
<img src="assets/icon.svg" width="96" alt="RuriGram for Android icon">

# RuriGram for Android

**Liquid Glass Telegram client for Android**

[![License: GPL-3.0](https://img.shields.io/badge/License-GPL--3.0-blue.svg)](LICENSE) ![Android](https://img.shields.io/badge/Android-3DDC84) [![Release](https://img.shields.io/github/v/release/kurumiZafkiel12/RuriGram-Android)](https://github.com/kurumiZafkiel12/RuriGram-Android/releases)
</div>

[简体中文](README.zh-CN.md) | English

## About

RuriGram for Android is an unofficial, GPL-3.0 Telegram client for Android, built on [Telegram for Android](https://github.com/DrKLO/Telegram) and [exteraGram](https://github.com/exteraSquad/exteraGram). It brings the **Apple Liquid Glass** look to the phone with GPU AGSL optics (`RuntimeShader` on Android 13+), and mirrors the companion features of [RuriGram Desktop](https://github.com/kurumiZafkiel12/RuriGram).

It uses an independent package ID, `com.kurumizafkiel.rurigram`, so it installs cleanly alongside the official Telegram app without overwriting your existing session.

## Features

### Liquid Glass

- **Translucent glass chat bubbles** with a 1.25dp, 142° directional Fresnel rim highlight that lets the chat wallpaper show through.
- **GPU AGSL optics on Android 13+**: the upgraded `liquid_glass_shader.agsl` adds SDF curved-bezel Snell refraction, subtle RGB dispersion, an iOS 27 dark inner depth ring and a 142° directional Fresnel specular rim, with refraction depth and thickness tuned to match the desktop client's edge highlight and dark inner ring.

### Privacy and message control

- **Ghost Mode**: a master switch plus fine-grained controls — do not send read receipts, do not send typing status, and always appear offline.
- **Anti-recall / message archive**: recall commands in private chats and channels are intercepted; the original message is kept and marked with a "已撤回 ·" (recalled) note next to its time.
- **Keyword and regex filters**: multi-line keywords and regular expressions (case-insensitive); matching messages are folded automatically as "[RuriGram 已过滤]".

### Branding and settings

- A dedicated **RuriGram settings** page pinned to the top of the settings categories.
- Upstream community cards, Crowdin and upstream links removed, along with leftover Simplified/Traditional Chinese title strings.

## Download and install

Download the `arm64-v8a` APK from [Releases](https://github.com/kurumiZafkiel12/RuriGram-Android/releases) and install it directly. Because the package ID is independent, it coexists with the official Telegram app and does not touch its data.

## Building

APKs are built in the cloud: pushing code or a release tag triggers the GitHub Actions pipeline, which produces the `arm64-v8a` package automatically.

## License and credits

Licensed under the **GNU GPL v3.0**; see [`LICENSE`](LICENSE) for the full text. Built upon [Telegram for Android](https://github.com/DrKLO/Telegram) and [exteraGram](https://github.com/exteraSquad/exteraGram) — all upstream copyright and license notices are preserved.
