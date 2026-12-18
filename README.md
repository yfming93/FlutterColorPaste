<!--
/// @Author: 袁凤鸣
/// @Date: 2026-12-18
/// @LastEditors: 袁凤鸣
/// @LastEditTime: 2026-12-18 18:03:00
/// @FilePath: README.md
/// @Description: 安装、使用与构建 Flutter Color Paste
-->
# Flutter Color Paste 1.0.0

在设计网站点击色值，在 Android Studio 的 Dart 编辑器中直接按 ⌘V 或 Ctrl+V。复制内容仍是原始文本。插件只在粘贴时工作，不需要浏览器扩展，也不联网。

[下载 v1.0.0 安装包](https://github.com/yfming93/FlutterColorPaste/releases/download/v1.0.0/FlutterColorPaste-1.0.0.zip) · [版本记录](https://github.com/yfming93/FlutterColorPaste/releases) · [MIT 许可证](LICENSE)

## 安装

1. 确认 Android Studio 的 Dart 插件已启用。本版面向 262 系列，在 macOS 的 Android Studio 2026.2.2 Patch 1 和 Dart 511.0.0 验证。
2. 打开 Settings → Plugins，点击齿轮，选择 Install Plugin from Disk…。
3. 选择 `FlutterColorPaste-1.0.0.zip`，无需解压。若 IDE 提示重启，按提示操作。
4. 在 Tools 菜单确认 Flutter Color Paste 已勾选。取消勾选即可暂停，设置会保留。

## 快速试用

在 Flutter 工程中打开已导入 material.dart 的 Dart 文件。在 `Container(color: ┃,)` 的光标处粘贴 `#F8F8F8`，应得到 `Container(color: Color(0xFFF8F8F8),)`。竖线表示光标。插件不添加 import 或 const。IDE 自身的粘贴格式化设置仍会生效。

| 复制 | 作为新颜色粘贴 |
|---|---|
| `#ABC` | `Color(0xFFAABBCC)` |
| `#f8f8f8` | `Color(0xFFF8F8F8)` |
| `#11223344` | `Color(0x11223344)` |
| `rgb(255,0,0)` | `Color(0xFFFF0000)` |
| `rgba(255,0,0,0.5)` | `Color(0x80FF0000)` |

八位值固定保留输入顺序，Flutter 将前两位解释为透明度。若来源把透明度放在末尾，请留意显示效果。rgb 和 rgba 支持逗号分隔的整数通道，透明度范围为 0 至 1。

在 `Color(0x80AABBCC)` 中选中 `AABBCC`，粘贴 `#123456` 得到 `Color(0x80123456)`。同一选区粘贴 `#11223344` 得到 `Color(0x11223344)`。显式透明度也适用于 rgba。按一次撤销即可恢复原色。

## 保留原文

需要临时原样粘贴时，在 Find Action 中查找 Paste Simple（原样粘贴，动作 ID 为 EditorPasteSimple）。快捷键以当前 Keymap 为准。系统剪贴板历史或第三方工具的特殊粘贴入口可能不经过普通粘贴动作，自动扩选请使用普通粘贴。

仅处理单个带标记的色值。在字符串、注释、多光标、列模式、非 Dart 文件、.g.dart、.freezed.dart、包含常见生成标记的文件及不明确的选区，保留 IDE 原生行为。纯数字、无井号的 HEX、多行和夹杂其他文字的内容不转换。请在表达式位置粘贴，或选中完整颜色、十六进制数值、八位数字或后六位 RGB。

## 源码构建

克隆仓库或解压源码包，进入包含 build.gradle 的目录。使用 Gradle 9.2.0 和 Android Studio 自带的 JBR 25，无需下载额外插件依赖。将 STUDIO_HOME 指向包含 lib 和 jbr 的目录。下列命令会执行规则测试并生成 build/distributions 下的安装包。

macOS

```sh
export STUDIO_HOME="/Applications/Android Studio.app/Contents"
export JAVA_HOME="$STUDIO_HOME/jbr/Contents/Home"
gradle --offline buildPlugin
```

Windows PowerShell

```powershell
$env:STUDIO_HOME = "C:\Program Files\Android\Android Studio"
$env:JAVA_HOME = "$env:STUDIO_HOME\jbr"
gradle --offline buildPlugin
```

Windows CMD

```bat
set "STUDIO_HOME=C:\Program Files\Android\Android Studio"
set "JAVA_HOME=%STUDIO_HOME%\jbr"
gradle --offline buildPlugin
```

## 验证范围

38 个解析和选区用例通过。在本机隔离的无界面 Android Studio 中对内存文件执行 17 个编辑器用例，覆盖普通和原样粘贴、八位扩选与正反向选区、撤销重做、连续粘贴、剪贴板、开关、字符串、注释、生成文件、多光标及非 Dart 文本。JetBrains Plugin Verifier 1.411 对 AI-262.10968.63.2622.16840690 返回 Compatible。尚未在 Windows 或设计网站到 IDE 的完整操作流程中实测。
