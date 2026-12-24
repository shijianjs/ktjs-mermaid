# ktjs-mermaid

[`mermaid`](https://www.npmjs.com/package/mermaid) 13.0.0 的 Kotlin/JS wrapper —— 把
`graph TD; A-->B` 变成 SVG 图表的那个库。这是仓库的 wrapper 模块：一个 npm 包、一个 Gradle 模块、
一个 Kotlin 包。

## 安装

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-mermaid:13.0.0-kt.2")
}
```

`mermaid` 本身通过模块的 `npm(...)` 依赖带进来，不需要另外声明。

## 用法

```kotlin
import io.github.shijianjs.ktjs.mermaid.mermaid
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfig
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigThemes
import js.objects.unsafeJso
import web.html.HtmlSource

mermaid.initialize(
    unsafeJso<MermaidConfig> {
        startOnLoad = false
        theme = MermaidConfigThemes.forest
    },
)

val host = document.createElement("div")
document.body.append(host)
mermaid.render("graph-1", "graph TD; A-->B", host).then { result ->
    host.innerHTML = HtmlSource(result.svg)
    result.bindFunctions?.invoke(host, null)
}
```

- `render(id, text, container?)` 返回 SVG 文本、检测到的图型与可选的 `bindFunctions(Element, MountContext?)`
  钩子；把标记插进 DOM 是调用方的事。容器 id 不要和图 id 相同 —— mermaid 会按那个 id 找回它自己的 svg。
- `prepare` 不依赖 DOM 完成解析与配置解析；`renderSync` 接着画图，`mount(element, text)` 返回可
  `update` / `destroy` 的挂载句柄。
- `parse` 校验文本，失败时抛出带 `code` 的 `MermaidError`（常量见 `MermaidErrorCodes`）；wrapper 额外提供
  `parseOrNull`，把 `suppressErrors` 产生的 `false` 换成 `null`，因为 Kotlin 表达不了联合里的这一支。
- `run(...)` 按选择器渲染页面上已有的元素，适合直接输出 `<pre class="mermaid">` 的页面。
- `MermaidConfig` 是上游完整的配置树，由 mermaid 自己的声明生成；`registerIconPacks`、
  `registerLayoutLoaders` 与 `registerPlugins` 分别接收 Iconify 图标集、布局算法与插件描述。

## 构建与测试

```bash
./gradlew :ktjs-mermaid:jsBrowserTest
```

测试跑在 Chromium 里：一张图只有被量过、排过版才算验证过。

新增或升级 npm 依赖后，刷新共享锁文件：

```bash
./gradlew kotlinUpgradePackageLock
```
