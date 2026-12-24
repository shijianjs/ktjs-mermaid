# Wrapper Coverage

`ktjs-mermaid` 的包装范围清单与状态。统计规则：总数 = 已完成 + 明确不做 + 待完成，每项只属于一个状态。

## 来源与范围

- 上游 npm 包：`mermaid@13.0.0`（`package.json` 锁定，`wrapper-revisions.properties` 的
  `ktjs-mermaid=2`）。
- 声明来源：`mermaid/dist/index.d.ts`（入口）、`@mermaid-js/mermaid-base/dist/*.d.ts`
  （`api.d.ts`、`api-types.d.ts`、`dom.d.ts`、`registry.d.ts`、`icon-packs.d.ts`）与
  `@mermaid-js/core/dist/**/*.d.ts`（配置 schema、错误、图标、布局、插件类型）。
- 核对日期：2026-12-24（以 `build/js/node_modules` 里实际发布的 13.0.0 包为准）。
- 纳入统计：
  1. 入口对象 `mermaid`（默认导出）的全部成员；
  2. 入口文件导出的全部类型；
  3. 入口文件导出的值/函数；
  4. 这些成员签名依赖、虽未从入口 re-export 但消费方必须能表达的类型；
  5. 为上表服务、但上游没有的便利 API（单独列出，不计入上游项）。
- 不纳入统计：mermaid 内部 diagram 实现（`@mermaid-js/diagram-*` 各图型的 DB / renderer）、
  `themes` 内部模块、只服务内部管线的工具函数 —— 它们不在包入口导出，消费方拿不到。

## 统计

| 状态 | 数量 |
|---|---:|
| 总计 | 87 |
| 已完成 | 63 |
| 明确不做 | 24 |
| 待完成 | 0 |

分类明细（每类列条目名，便于核对）：

| 类别 | 条目数 | 状态 | 出处 |
|---|---:|---|---|
| 入口成员 | 21 | 已完成 | `Mermaid.kt` 的 `Mermaid` 接口 |
| 入口 re-export 类型 | 49 | 已完成 29 / 明确不做 20 | 见下「re-export 类型」 |
| 入口值/函数 | 5 | 已完成 1 / 明确不做 4 | 见下「入口值/函数」 |
| 签名依赖与 wrapper 便利 API | 12 | 已完成 | `MermaidTypes.kt`、`DiagramApi.kt`、`Layouts.kt` |
| 明确不做 | 24 | —— | 见「明确不做」 |

> 「已完成」的判定：声明存在、`./gradlew :ktjs-mermaid:jsBrowserTest` 通过，且测试里实际调用了
> 上游库（渲染 / 解析 / `prepare` 读配置 / `renderSync` / `mount` / 注册 / 错误码）。仅写出声明不算完成。

## 入口成员（21）

`startOnLoad`、`parseError`、`prepare`、`render`、`renderText`、`renderSync`、`preload`、`parse`、`run`、
`mount`、`contentLoaded`、`registerLayoutLoaders`、`registerPlugins`、`registerExternalDiagrams`、
`initialize`、`setParseErrorHandler`、`detectType`、`supportsFormat`、`init`、`registerIconPacks`、
`getRegisteredDiagramsMetadata`。

## re-export 类型（49）

已完成（29）：`AsyncIconLoader`、`ExtensionPlugin`、`ExternalDiagram`、`IconifyAlias`、`IconifyIcon`、
`IconifyJSON`、`IconLoader`、`LayoutLoader`、`LazyDiagram`、`Mermaid`、`MermaidConfig`（生成的整棵树）、
`MermaidErrorCode`、`MermaidPlugin`、`Mounted`、`MountOptions`、`ParseErrorHandler`、`ParseOptions`、
`ParseResult`、`PreloadRequest`、`Prepared`、`RegisterOptions`、`RenderOptions`、`RenderResult`、`RunOptions`、
`SvgRenderOptions`、`SyncIconLoader`、`TextRenderOptions`、`TextRenderResult`、`Warning`。

明确不做（20）：`DiagramPlugin`、`ExtensionClaim`、`HookContext`、`LaidOut`、`LazyExtension`、
`FirstPartyDiagramId`、`FirstPartyDiagramLoader`、`ManifestPlugin`、`PluginManifest`、`IconPacks`、
`IconPackState`、`InitializeConfig`、`IntegratorOptions`、`FontRange`、`FontTable`、`Resource`、
`TextRenderContext`、`StyledTextRenderResult`、`StyledTextRun`、`TextRole`。

## 入口值/函数（5）

已完成（1）：`MermaidError`（`external interface` + `MermaidErrorCode` 常量对象；构造由 mermaid 完成）。

明确不做（4）：`NotLoadedError`、`UnsupportedFormatError`、`renderErrorSvg`、`readManifest`。

## 签名依赖与 wrapper 便利 API（12）

`ParseResultOrFalse`、`InitNodes`、`RegisteredDiagramMetadata`、`PluginFormat`、`LayoutSupport`、
`LayoutEngine`、`LayoutGraph`、`LayoutContext`、`LayoutModel`、`MountContext`、`Diagnostic`，以及
wrapper 便利 `parseOrNull`。

## 明确不做（24）

| 名称 | 出处 | 排除理由 |
|---|---|---|
| `DiagramPlugin`、`ExtensionClaim`、`HookContext`、`LaidOut`、`LazyExtension`（5） | `@mermaid-js/core` 插件契约 | 生命周期钩子与渲染上下文是数百行的内部结构；wrapper 用 `external interface` 句柄 + `JsAny` 工厂接受已构造好的 JS 插件对象，不逐字段镜像。 |
| `FirstPartyDiagramId`、`FirstPartyDiagramLoader`、`ManifestPlugin`、`PluginManifest`（4） | `@mermaid-js/mermaid-base` `registry.d.ts` / `exports.d.ts` | 第一方加载表与 package.json manifest 是给外部插件包用的；Kotlin 侧注册图型的公开路径是 `LazyDiagram` + `registerExternalDiagrams`。 |
| `IconPacks`、`IconPackState`、`Resource`（3） | `@mermaid-js/core` `pipeline/icon-packs.d.ts`、`pipeline/errors.d.ts` | 只有扩展插件与 `NotLoadedError.missing` 读它们；扩展钩子与本表都不包装。 |
| `InitializeConfig`、`IntegratorOptions`、`FontRange`、`FontTable`（4） | `@mermaid-js/mermaid-base` `config-snapshot.d.ts`、`@mermaid-js/core` `text/font-tables.d.ts` | `IntegratorOptions` 全部可选，`initialize` 接收 `MermaidConfig` 已覆盖实际用法；字体表 / 自定义 measurer 留待有明确需求再补。 |
| `TextRenderContext`、`StyledTextRenderResult`、`StyledTextRun`、`TextRole`（4） | `@mermaid-js/core` `pipeline/types.d.ts`、`@mermaid-js/mermaid-base` `api-types.d.ts` | 只服务 ASCII 文本输出的扩展钩子与 styled 文本行；`renderText` 只包装普通 `TextRenderResult`。 |
| `NotLoadedError`、`UnsupportedFormatError`、`renderErrorSvg`、`readManifest`（4） | `@mermaid-js/core` | 错误构造器、错误 SVG 与 manifest 解析器是插件作者工具，wrapper 只把抛出的 `MermaidError` 按类型暴露。 |

## 以不透明类型建模（已完成，但有取舍）

以下类型在上游是几百行、且只用于内部管线的结构，Kotlin 侧以不透明 `external interface` 建模：

- `LayoutGraph` / `LayoutContext` / `LayoutModel`：布局从 mermaid 收到图数据并返回模型，消费方不手写。
- `MountContext` / `Diagnostic` / `Warning.range` / `Warning.related`：由 mermaid 产生、交给扩展或错误
  处理器；`Diagnostic` 的字段不在入口导出。
- `ExternalDiagram` / `ExtensionPlugin` / `MermaidPlugin` 背后的插件对象：注册形状类型化，插件对象本身
  通过 `JsAny` 工厂传入。
- `TextRenderOptions.ascii`：逐调用文本选项是嵌套对象，暂按 `JsAny` 接受。

这些取舍的理由与「以后要不要收紧」记在 [technical-decisions.md](technical-decisions.md)。
