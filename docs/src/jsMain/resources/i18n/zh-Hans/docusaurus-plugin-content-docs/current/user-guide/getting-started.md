---
sidebar_position: 2
---

# 快速开始

## 依赖

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-mermaid:13.0.0-kt.2")
}
```

`mermaid` 本身通过模块的 `npm(...)` 声明带进来，Kotlin/JS 应用不需要再声明一次。

## 三个关键调用

```kotlin
import io.github.shijianjs.ktjs.mermaid.mermaid
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfig
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigThemes
import js.objects.unsafeJso

// 1. 配置一次。这里的 startOnLoad 关着：没有任何东西会自己渲染。
mermaid.initialize(
    unsafeJso<MermaidConfig> {
        startOnLoad = false
        theme = MermaidConfigThemes.forest
    },
)

// 2. 渲染成 SVG。id 就是 svg 在 DOM 里的 id，每张图都要唯一。
val host = document.createElement("div")
document.body.append(host)
mermaid.render("graph-1", "graph TD; A-->B", host).then { result ->
    host.innerHTML = HtmlSource(result.svg)
    // 3. 执行已注册扩展的 post-mount 钩子（只有扩展声明了钩子时才存在）。
    result.bindFunctions?.invoke(host, null)
    println(result.diagramType) // "flowchart-v2"
}
```

`render` 返回 `RenderResult`：SVG 文本、检测到的图型、尺寸与警告，以及（仅当已注册扩展带
`afterMount` 钩子时的）绑定函数。插入 DOM 这一步由你完成 —— wrapper 除了传入的测量容器之外不碰你的页面。

## 只解析不渲染

`parse` 校验文本并报告 mermaid 的理解；加 `suppressErrors` 时它用 `false` 代替抛异常，而 Kotlin
没法把这个 `false` 表达进联合类型，所以 wrapper 提供了 `parseOrNull`：

```kotlin
mermaid.parseOrNull("graph TD; A-->[", unsafeJso { suppressErrors = true }).then { parsed ->
    if (parsed == null) {
        println("不是合法的 mermaid 文本")
    } else {
        println("${parsed.diagramType}，主题 ${parsed.config.theme}")
    }
}
```

## 渲染页面上已有的标记

`run` 自己找元素，所以一个直接输出 `<pre class="mermaid">` 的页面只需要一次调用：

```kotlin
mermaid.run(unsafeJso { querySelector = ".mermaid" })
```

渲染过的元素会被标记 `data-processed`，新增标记后再调用 `run` 只会处理新出现的图表。

## 配置

`MermaidConfig` 是上游完整的配置树，由 `@mermaid-js/core` 自己的 schema 声明生成：各图型的配置块
（`flowchart`、`sequence`、`gantt` 等）、带常量对象的字面量联合（`MermaidConfigThemes.dark`、
`MermaidConfigSecurityLevels.loose`）、CSS 长度（`StringOrDouble("12px")`）。用 `unsafeJso` 构造：

```kotlin
mermaid.initialize(
    unsafeJso<MermaidConfig> {
        theme = MermaidConfigThemes.dark
        lineHops = MermaidConfigLineHops("arc")
        flowchart = unsafeJso {
            curve = MermaidConfigCurves.linear
            nodeSpacing = 30.0
        }
    },
)
```

## 图标包与布局

图标包是 Iconify 的图标集：可以随包一起打进产物，也可以在第一次用到时再取。

```kotlin
mermaid.registerIconPacks(
    arrayOf(
        IconLoader(
            unsafeJso<SyncIconLoader> {
                name = "logos"
                icons = unsafeJso<IconifyJSON> {
                    prefix = "logos"
                    icons = unsafeJso { }
                }
            },
        ),
    ),
)
```

自定义布局算法用惰性 loader 注册 —— mermaid 自己也是这么让 ELK 保持可选的：

```kotlin
mermaid.registerLayoutLoaders(
    arrayOf(
        unsafeJso<LayoutLoaderDefinition> {
            name = "elk"
            loader = { importElk().then { elk -> elkLayout(elk) } }
        },
    ),
)
```

