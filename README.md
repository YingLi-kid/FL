# FL音坊 · Fluentic Audio Workshop

<img src="branding/fl-fox.png" alt="FL音坊" width="128" />

**English** | [Download APK](https://github.com/YingLi-kid/FL/releases/tag/v1.2.1) | [Official user guide](https://www.fluentic.cn/config/soft/)

<details>
<summary><strong>简体中文</strong></summary>

[单独打开简体中文版](README.zh-CN.md)

基于 Kotlin、Jetpack Compose 和 Material 3 的 Android 声音复刻与文字转语音客户端。支持本地离线模型，也可使用自己的 API Key 调用阿里云百炼 CosyVoice。

> 早期版本：核心流程已在 Android 模拟器验证，仍在完善真机兼容性与异常场景处理。仓库名称为 FL。

## 下载

[**下载 FL音坊 1.2.1 APK**](https://github.com/YingLi-kid/FL/releases/download/v1.2.1/FLYinFang.apk) · [发布说明及历史版本](https://github.com/YingLi-kid/FL/releases) · [SHA-256 校验文件](https://github.com/YingLi-kid/FL/releases/download/v1.2.1/SHA256SUMS.txt)

> [!CAUTION]
> **安卓配置要求**
>
> - 安装 APK 需要 **ARM64（arm64-v8a）** 设备和 **Android 7.0 或更高版本**。
> - 使用离线音色克隆和文字转语音需要 **Android 12 或更高版本**。

请下载发布附件中的 `FLYinFang.apk`。模型权重在安装后单独下载或导入。

如果手机此前安装了开发用 Debug 包，可能因签名不同而无法直接覆盖。请在卸载前保存所需音频和必要配置。卸载会删除应用本地数据。

### 离线模型下载

| 本地模型 | 应用内下载体积约 | 生成速度 | 官方下载 |
| --- | --- | --- | --- |
| 阿里云千问 Qwen3-TTS 1.7B | 1.47 GB | **最快 · 优先推荐** | [前往官方下载页](https://huggingface.co/Qwen/Qwen3-TTS-12Hz-1.7B-Base/tree/main) |
| 阿里云千问 Qwen3-TTS 0.6B | 884 MB | 快 | [前往官方下载页](https://huggingface.co/Qwen/Qwen3-TTS-12Hz-0.6B-Base/tree/main) |
| OmniVoice 0.6B | 1.39 GB | 慢 | [前往官方下载页](https://huggingface.co/k2-fsa/OmniVoice/tree/main) |
| 哔哩哔哩 IndexTTS 2.5 | 3.50 GB | 慢 | [前往官方下载页](https://huggingface.co/IndexTeam/IndexTTS-2.5/tree/main) |
| 阿里云 Fun-CosyVoice 3.0 | 2.26 GB | 慢 | [前往官方下载页](https://huggingface.co/FunAudioLLM/Fun-CosyVoice3-0.5B-2512/tree/main) |

官方链接提供原始模型文件。FL音坊使用适配过的 GGUF 权重。要获取可导入的文件，请在「设置 → 本地模型」里选择对应型号，使用应用内下载或查看文件下载链接。

## 名称由来

「FL音坊」的名字源于作者个人网站域名中的 `fluentic`，寓意「流利的音色处理工坊」。

## 功能

- **音色克隆**：现场录音或通过系统文件选择器导入音频；本地校验实际时长为 5～30 秒、大小不超过 10 MB。
- **审核状态恢复**：服务返回音色 ID 后立即持久化；APP 运行且服务商已配置、启用时，自动查询待审核音色。
- **文字转语音**：输入最多 2000 字符，语言和发音参数随所选模型变化。
- **播放、记录与导出**：在生成记录中播放、导出或删除结果。本地模型导出 WAV，阿里云导出 MP3。
- **草稿保留**：切换标签页、打开设置或发生可恢复的界面重建时保留表单；音频缓存被清理后需要重新选择样本。
- **服务商配置**：选择「联网」后使用已保存的密钥。缺少密钥时，应用会提示配置。
- **深色界面**：霓虹渐变与玻璃风格组件。

目前仅阿里云服务商已接入，数据模型为后续扩展保留了入口。当前源码支持在「设置 → 界面语言」切换简体中文和 English，应用会记住选择。首次启动的免责声明也可直接切换语言。

## 使用方法

完整教程请查看[FL音坊官方使用文档](https://www.fluentic.cn/config/soft/)，APP 设置页也提供入口。

**本地离线**：在「设置 → 本地模型」选定模型，直接下载，或导入对应的 ZIP。安装完成后在主页选择「本地离线」，即可录制或导入样本、创建音色并合成语音。支持千问 0.6B、千问 1.7B、OmniVoice、IndexTTS 2.5 和离线 CosyVoice 3.0。模型说明见 [千问](QWEN_PROTOTYPE.md)、[OmniVoice](OMNIVOICE_PREVIEW.md) 和 [IndexTTS / CosyVoice](AUDIOCPP_PREVIEW.md)。

**联网**：

1. 在[阿里云百炼控制台](https://bailian.console.aliyun.com/)开通所需语音模型服务，创建可访问相应模型的 API Key。当前代码使用北京地域接口。
2. 打开 APP → 右上角「设置」→「服务商管理」→「阿里云 · 百炼 CosyVoice」，保存密钥后在主页选择「联网」。
3. 在「克隆音色」页确认声音授权、填写名称、选择样本语言，然后录音或上传清晰的单人语音。
4. 点击「开始克隆音色」。音色将显示在「我的音色」中，等待状态变为「可使用」。查询中断时可重新打开 APP 继续查询。
5. 点击已可用音色，或切换到「文字转语音」选择音色；输入文字并生成，使用播放按钮试听或下载按钮保存。

### 模型、语言与费用

- 当前复刻与合成均使用 `cosyvoice-v3-flash`。复刻音色绑定模型，不能任意换到其他模型使用。
- 界面可选中文、英语、日语、韩语、法语、德语、西班牙语、俄语和粤语。具体语言效果受模型与音色能力影响；语言选择不会翻译输入文字，也不保证所有组合可用。建议先使用与样本相同的语言合成。
- APP 不提供免费 API Key，也不代收服务费用。克隆与合成的实际价格、额度、开通条件以阿里云控制台为准，费用由使用者承担。
- 官方参考：[声音复刻](https://help.aliyun.com/zh/model-studio/voice-clone-design-http-api)。

## 隐私与声音授权

- 仅克隆本人声音或已获得明确授权的声音。
- 联网模式会将克隆样本或合成文字、音色 ID 和参数发送到阿里云。本地离线模式在手机上处理音频和文字。
- 密钥和音色档案保存在应用私有目录的 DataStore 中。合成成功的音频保存在本机生成记录中，也可以导出到用户选择的位置。
- 服务商密钥由 Android Keystore 加密保护，凭据文件已排除出系统备份。
- 仓库不包含可用密钥、账号配置、签名文件、测试录音或生成音频。不要把这些内容提交到 Git。

## 构建

当前版本配置如下，以下版本来自仓库配置，并非通用的最低版本建议：

| 项目 | 当前配置 |
| --- | --- |
| Android Gradle Plugin | 9.4.0 |
| Gradle Wrapper | 9.8.0 |
| Gradle daemon JDK | 25 |
| Compose compiler plugin | 2.2.10 |
| Compose BOM | 2026.02.01 |
| compileSdk / targetSdk | 37 / 37 |
| minSdk | 24（Android 7.0） |

准备支持上述工具链的 Android Studio，安装 Android SDK Platform 37，并配置 JDK 25。Gradle daemon 的 Java 版本由 `gradle/gradle-daemon-jvm.properties` 指定；Java 源码兼容级别仍为 11，这与运行 Gradle 所需的 JDK 版本不同。

Android Studio 会生成本机 `local.properties`。也可手动创建该文件，指定 SDK，例如：

```properties
# 示例；替换为本机 SDK 路径。不要提交此文件。
sdk.dir=/path/to/Android/Sdk
```

如果 Gradle 无法定位 JDK 25，可在**用户级** `~/.gradle/gradle.properties` 中配置 `org.gradle.java.installations.paths`。Windows 示例：`org.gradle.java.installations.paths=C\:/path/to/jdk-25`。不要把个人绝对路径写进仓库。

Windows PowerShell：

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest lintDebug
```

macOS / Linux：

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
```

首次构建需要联网下载 Gradle、插件和依赖；JDK 自动解析也可能需要联网。APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。通过 Android Studio 安装到模拟器或手机，或执行 `adb install -r <APK路径>`。

## 正式签名打包

Debug APK 用于开发测试。公开分发时应使用你自己长期保管的签名文件构建 Release APK。

构建带离线功能的签名版时，先按上方模型说明准备三套运行库，再为 `assembleRelease` 加上 `-PflOfflineRelease=true`。

1. 准备自己的 Android 发布密钥，将其放在本机 `signing/` 目录。
2. 将 `keystore.properties.example` 复制为根目录的 `keystore.properties`，填写本地密钥路径、别名和密码。
3. 执行 `gradlew.bat assembleRelease`（macOS/Linux 使用 `./gradlew assembleRelease`）。配置完整时，签名 APK 输出为 `app/build/outputs/apk/release/app-release.apk`。

未提供本地签名配置时，Release 构建仍会生成未签名安装包，不能直接作为公开安装包使用。`signing/` 和 `keystore.properties` 已被 Git 忽略；请独立备份签名文件及密码，后续更新应使用同一签名。不要把签名材料或真实密钥上传到仓库。

## 测试

- `RegressionTest` 覆盖草稿恢复、无密钥提示、密钥输入、返回导航、缓存清理、真实媒体时长、音色存储与列表更新、音频暂停及重播。
- 已实际验证：上传约 18.9 秒的官方示例 → 创建真实音色 → 审核 `OK` → 克隆音色中文合成 → 播放、暂停、继续及重播。
- 云端测试 `CloudSmokeTest` **默认跳过**。若要手动复现，先在 APP 中配置密钥，并上传克隆一个名为 `UploadTest1120` 的音色，等待审核通过；然后显式运行：

```powershell
.\gradlew.bat assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r -e class com.example.myapplication.CloudSmokeTest -e runCloudSmoke true com.example.myapplication.test/androidx.test.runner.AndroidJUnitRunner
```

该测试会发起真实合成并可能计费。Gradle 设备测试可能重新安装或卸载测试目标；如需保留已配置数据，建议构建测试 APK 后用 `adb install -r` 覆盖安装，并通过 `adb shell am instrument` 运行。普通回归测试也会清理应用缓存，请在专用测试设备上运行。

## 代码结构

```text
app/src/main/java/com/example/myapplication/
├── MainActivity.kt
├── data/       # 服务商、音色模型与 DataStore 持久化
├── service/    # CosyVoice HTTP 请求、样本校验、播放
└── ui/         # 克隆、合成、设置、服务商配置及主题
```

## 已知限制

- 尚未充分覆盖不同品牌真机、弱网、后台切换和系统终止进程等场景。表单恢复不等于云端任务在所有情况下都能继续执行。
- 待审核音色在 APP 运行时轮询，尚未实现后台任务调度；本地删除音色记录不会删除服务商云端音色。
- 打开应用并通过免责声明后，会向 GitHub 检查更新。有新版时可选择下载 APK 或稍后处理。已是最新版或网络不可用时直接使用应用，也可进入「设置 → 检查更新」手动重试。
- 当前应用 ID 为 `com.example.myapplication`。正式安装包使用独立发布签名，维护者应按上方说明备份签名材料。密钥加密和备份策略仍需完善。
- 语言选择、预设音色与模型的全部组合尚未逐项验证。费用说明与服务能力应以服务商最新文档为准。

欢迎通过 [Issues](https://github.com/YingLi-kid/FL/issues)反馈问题。请附上设备型号、Android 版本、复现步骤与脱敏后的错误提示，不要附带 API Key 或未经授权的录音。

## 许可证

[GNU General Public License v3.0](LICENSE)。修改和分发时请遵守许可证。

Copyright © 2026 影篱 YingLi

</details>

An Android voice cloning and text-to-speech client built with Kotlin, Jetpack Compose, and Material 3. Use a local model offline or connect to Alibaba Cloud Model Studio CosyVoice with your own API key.

> Early version: the core workflow has been verified on an Android emulator. Device compatibility and failure handling are still being improved. The repository is named FL.

## Download

[**Download FL音坊 1.2.1 APK**](https://github.com/YingLi-kid/FL/releases/download/v1.2.1/FLYinFang.apk) · [Release notes and previous versions](https://github.com/YingLi-kid/FL/releases) · [SHA-256 checksums](https://github.com/YingLi-kid/FL/releases/download/v1.2.1/SHA256SUMS.txt)

> [!CAUTION]
> **Android device requirements**
>
> - Installing the APK requires an **ARM64 (arm64-v8a)** device running **Android 7.0 or later**.
> - Offline voice cloning and text-to-speech require **Android 12 or later**.

Download `FLYinFang.apk` from the release assets, then download or import model weights from the app.

An existing development Debug build may have a different signing certificate and cannot necessarily be updated in place. Save important audio and configuration before deciding to uninstall it; uninstalling deletes local app data.

### Offline model downloads

| Local model | Approx. in-app download size | Generation speed | Official download |
| --- | --- | --- | --- |
| Alibaba Cloud Qwen3-TTS 1.7B | 1.47 GB | **Fastest · Recommended** | [Official model page](https://huggingface.co/Qwen/Qwen3-TTS-12Hz-1.7B-Base/tree/main) |
| Alibaba Cloud Qwen3-TTS 0.6B | 884 MB | Fast | [Official model page](https://huggingface.co/Qwen/Qwen3-TTS-12Hz-0.6B-Base/tree/main) |
| OmniVoice 0.6B | 1.39 GB | Slow | [Official model page](https://huggingface.co/k2-fsa/OmniVoice/tree/main) |
| Bilibili IndexTTS 2.5 | 3.50 GB | Slow | [Official model page](https://huggingface.co/IndexTeam/IndexTTS-2.5/tree/main) |
| Alibaba Cloud Fun-CosyVoice 3.0 | 2.26 GB | Slow | [Official model page](https://huggingface.co/FunAudioLLM/Fun-CosyVoice3-0.5B-2512/tree/main) |

The official links provide the original model files. FL Voice Workshop uses compatible GGUF weights. To get files you can import, select the model in Settings → Local models and use the in-app download or file links.

## About the name

“FL音坊” takes its name from `fluentic`, the domain name of the author's personal website. It conveys the idea of a workshop for fluent voice and timbre processing.

## Features

- **Voice cloning:** record audio or import it through the system picker. The app checks the actual media duration (5–30 seconds) and a 10 MB size limit.
- **Persistent review status:** voice IDs are stored as soon as the provider returns them. Pending voices are checked while the app is running and the provider is configured and enabled.
- **Text to speech:** enter up to 2,000 characters. Languages and speech controls vary by model.
- **Playback, history, and export:** play, export, or delete generated audio from history. Local models export WAV and Alibaba Cloud exports MP3.
- **Draft retention:** preserve forms across tab changes, settings navigation, and supported UI state restoration. Samples must be selected again if their cache files are cleared.
- **Provider configuration:** save your own key and select online mode on the home screen. The app prompts for missing credentials.
- **Dark interface:** neon gradients and glass-style components.

Alibaba Cloud is the current cloud provider. In builds from the current source, open **Settings → App language** to select Simplified Chinese or English. The app remembers your choice. You can also switch languages from the first-launch disclaimer.

## Getting started

See the [official FL音坊 user guide](https://www.fluentic.cn/config/soft/) for the full tutorial. It is also accessible from the app settings.

**Offline**: Open **设置 → 本地模型** (Settings → Local models). Download a model in the app or import its matching ZIP. Then select **本地离线** (Offline) on the home screen to create a voice and generate speech. Available models are Qwen 0.6B, Qwen 1.7B, OmniVoice, IndexTTS 2.5, and local CosyVoice 3.0. See [Qwen](QWEN_PROTOTYPE.md), [OmniVoice](OMNIVOICE_PREVIEW.md), and [IndexTTS / CosyVoice](AUDIOCPP_PREVIEW.md).

**Online**:

1. Enable the required speech model services in the [Alibaba Cloud Model Studio console](https://bailian.console.aliyun.com/) and create an API key with access to them. The current code uses the Beijing-region endpoint.
2. Open the app → **设置** (Settings) → **服务商管理** (Providers) → **阿里云 · 百炼 CosyVoice**. Save the key, then select **联网** (Online) on the home screen.
3. Open **克隆音色** (Clone voice), confirm voice authorization, enter a name, select the sample language, and record or upload clear speech from a single speaker.
4. Start cloning. The entry appears under **我的音色** (My voices); wait for **可使用** (Ready). Reopen the app to resume status checks after an interruption.
5. Tap a ready voice, or select one in **文字转语音** (Text to speech). Enter text, generate speech, and use the playback or download control.

### Models, languages, and billing

- Cloning and synthesis currently use `cosyvoice-v3-flash`. A cloned voice is bound to its target model and cannot be switched to an arbitrary model.
- The interface offers Chinese, English, Japanese, Korean, French, German, Spanish, Russian, and Cantonese. Actual support depends on the model and voice. Selecting a language does not translate text or guarantee that every combination works. Start with the same language as the reference sample.
- The app does not provide API keys or collect provider fees. Actual cloning/synthesis prices, quotas, and activation requirements are determined by Alibaba Cloud. Users pay their own provider charges.
- Provider reference: [voice cloning HTTP API](https://help.aliyun.com/zh/model-studio/voice-clone-design-http-api).

## Privacy and voice authorization

- Clone only your own voice or voices for which you have explicit permission.
- Online mode sends reference audio or the synthesis text, voice ID, and parameters to Alibaba Cloud. Offline mode processes audio and text on the device.
- API keys and voice profiles are saved in app-private DataStore. Generated audio is saved in on-device history and can be exported to a location you choose.
- Provider credentials are protected by Android Keystore encryption and excluded from system backups.
- This repository contains no usable keys, account configuration, signing files, test recordings, or generated audio. Do not commit these files to Git.

## Build

These are the versions configured in this repository, not general minimum-version recommendations:

| Component | Current configuration |
| --- | --- |
| Android Gradle Plugin | 9.4.0 |
| Gradle Wrapper | 9.8.0 |
| Gradle daemon JDK | 25 |
| Compose compiler plugin | 2.2.10 |
| Compose BOM | 2026.02.01 |
| compileSdk / targetSdk | 37 / 37 |
| minSdk | 24 (Android 7.0) |

Use an Android Studio version compatible with this toolchain, install Android SDK Platform 37, and configure JDK 25. The Gradle daemon Java version is declared in `gradle/gradle-daemon-jvm.properties`. Java source compatibility remains 11; that is separate from the JDK used to run Gradle.

Android Studio generates your local `local.properties`. Alternatively, create it with your SDK location:

```properties
# Example only: replace with your SDK path. Do not commit this file.
sdk.dir=/path/to/Android/Sdk
```

If Gradle cannot locate JDK 25, configure `org.gradle.java.installations.paths` in your **user-level** `~/.gradle/gradle.properties`. Windows example: `org.gradle.java.installations.paths=C\:/path/to/jdk-25`. Do not put machine-specific absolute paths in the repository.

Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest lintDebug
```

macOS / Linux:

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
```

The first build needs network access to download Gradle, plugins, and dependencies; JDK auto-resolution may also require network access. The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it through Android Studio or with `adb install -r <APK-path>`.

## Signed release builds

To build a signed APK with offline support, prepare all three runtimes using the model guides above and add `-PflOfflineRelease=true` to `assembleRelease`.

Debug APKs are for development. For public distribution, build a Release APK using a signing key that you will retain for future updates.

1. Prepare your own Android release keystore and keep it in your local `signing/` directory.
2. Copy `keystore.properties.example` to the root `keystore.properties` and fill in the local keystore path, alias, and passwords.
3. Run `gradlew.bat assembleRelease` (or `./gradlew assembleRelease` on macOS/Linux). With valid signing configuration, the signed APK is written to `app/build/outputs/apk/release/app-release.apk`.

Without local signing configuration, the Release build produces an unsigned APK that is not ready for public installation. Git ignores `signing/` and `keystore.properties`. Back up the keystore and passwords separately and use the same signing key for later updates. Never upload signing material or real credentials to the repository.

## Tests

- `RegressionTest` covers draft restoration, missing-key prompts, credential input, back navigation, cache removal, actual media duration, voice persistence and menu updates, and audio pause/replay.
- Verified with real requests: upload an approximately 18.9-second official sample → create a voice → review status `OK` → synthesize new Chinese text using that cloned voice → play, pause, resume, and replay.
- `CloudSmokeTest` is **skipped by default**. To reproduce it manually, configure a key in the app, upload and clone a voice named `UploadTest1120`, wait for approval, then explicitly run:

```powershell
.\gradlew.bat assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w -r -e class com.example.myapplication.CloudSmokeTest -e runCloudSmoke true com.example.myapplication.test/androidx.test.runner.AndroidJUnitRunner
```

This test makes a real synthesis request and may incur charges. Gradle device tests may reinstall or uninstall the target app. To preserve configured data, build the test APK, install it with `adb install -r`, and run it with `adb shell am instrument`. Regular regression tests also clear the app cache; use a dedicated test device.

## Source layout

```text
app/src/main/java/com/example/myapplication/
├── MainActivity.kt
├── data/       # Provider/voice models and DataStore persistence
├── service/    # CosyVoice HTTP calls, sample validation, playback
└── ui/         # Cloning, synthesis, settings, providers, and theme
```

## Known limitations

- Coverage across device manufacturers, unreliable networks, background transitions, and process termination is incomplete. Restoring a form does not guarantee that a cloud task continues in every situation.
- Pending voice status is polled while the app runs; no background scheduler is implemented. Removing a local voice entry does not delete the provider's cloud voice.
- After the startup disclaimer, the app checks GitHub for updates. If a newer APK is available, choose Download APK or Later. When you are up to date or offline, startup stays quiet. You can retry in Settings → Check for updates.
- The application ID is `com.example.myapplication`. The APK uses a dedicated release signing key, which maintainers must back up as described above.
- Not every combination of language, preset voice, and model has been validated. Refer to current provider documentation for pricing and capabilities.

Report problems through [Issues](https://github.com/YingLi-kid/FL/issues), including device model, Android version, reproduction steps, and redacted errors. Do not attach API keys or recordings without permission.

## License

[GNU General Public License v3.0](LICENSE). Follow its terms when modifying or distributing the project.

Copyright © 2026 影篱 YingLi
