# AGENTS.md

本文件记录跨会话需要保留的项目约定：构建方式、模块结构、上游建模约定、发布流程和容易踩的坑。只与某个
目录强相关的说明放在该目录下的 `AGENTS.md`，这里保留指向它的简短索引。

## 本地开发环境

- 仓库按 `<workspace>/<owner>/<repo>` 存放；目录约定、自有项目清单与可参考的第三方克隆见上级目录的
  `AGENTS.md`，查资料前先读它。
- 上游资料一律读本地克隆，**不要访问 `raw.githubusercontent.com`，也不要用网页抓取 GitHub**：本机所在的
  国内网络访问这些域名经常超时。mermaid 的上游克隆在 `S:\workspace\github\mermaid-js\mermaid`（分支
  `develop`），行为以 `packages/mermaid/src` 为准；声明以 npm 包里的 `.d.ts` 为准。
- 本地还没有需要的仓库时，按 `gh repo clone <owner>/<repo> <workspace>/<owner>/<repo>` 克隆后再读。
- 查上游 API 的语义信息（某个类型的父类型链、谁实现了某个接口、某个方法覆盖了谁）优先走 IDE 的 MCP
  server，而不是只 grep 源码目录：两个 server 的分工、`scope: project_and_libraries` 之类的坑与现成脚本见
  [`.agents/skills/intellij-mcp-plugins/`](.agents/skills/intellij-mcp-plugins/SKILL.md)。
- 本机 JDK 由 scoop 管理，命令行跑 Gradle 前先补环境（`java` 不在默认 PATH 上）：

  ```powershell
  $env:PATH = "S:\software\scoop\shims;C:\Program Files\Git\cmd;S:\software\scoop\apps\temurin-lts-jdk\25.0.3-9.0.LTS\bin;" + $env:PATH
  $env:JAVA_HOME = "S:\software\scoop\apps\temurin-lts-jdk\25.0.3-9.0.LTS"
  ```

  Windows 上 Gradle 用 `.\gradlew.bat`，不是 `./gradlew`；Bash 工具在本机不可用，脚本用 PowerShell 或
  `python <file>`（先 `Write` 出文件，不要用 heredoc）。

## 项目概况与模块结构

本仓库是 [`shijianjs/ktjs-wrapper-template`](https://github.com/shijianjs/ktjs-wrapper-template) 的派生物，
把 npm 包 [`mermaid`](https://www.npmjs.com/package/mermaid) 13.0.0 包装成 Kotlin/JS wrapper。

- `ktjs-mermaid`：发布模块，唯一包装 npm 包的模块（一个 npm 包、一个 Gradle 模块、一个 Kotlin 包
  `io.github.shijianjs.ktjs.mermaid`）。`version = {上游 npm 版本}-kt.{修订号}`。
- `demo`：演示页，发布在 Pages 的 `/demo/`，不发布到 Maven、也不进入 Dokka。
- `docs`：文档站，也是 Pages 的主体。它同样是 Kotlin/JS 模块——站点配置与侧边栏是 Kotlin、页面是
  Markdown，由 [ktjs-docusaurus](https://github.com/shijianjs/ktjs-docusaurus) 的 Gradle 插件组装并调用
  Docusaurus CLI。`pagesSite` 把它放在 Pages **根目录**，demo 在 `/demo/`、API 在 `/api/`：`baseUrl`
  （`/ktjs-mermaid/`）和导航里那两个跳转都由 `Config.kt` 顶部的常量推出来，改布局要一起改。
  版本在 `gradle/libs.versions.toml`：`ktjs-docusaurus` 是 wrapper klib 的，
  `ktjs-docusaurus-gradle-plugin` 是插件的，`ktjs-docusaurus-kit` 是工具箱的；写 SNAPSHOT
  时从 `mavenLocal` 解析。首页的 `<ktjs-hero>` / `<ktjs-features>` / `<ktjs-next-steps>` 来自工具箱：
  浏览器那一半不是独立 Maven 产物，而是 kit klib 里的 `ktjs-client/ktjs-docusaurus-kit-browser.js`，
  `docs/build.gradle.kts` 用 `extractKitBundle` 从 klib 解出来交给插件放到 `static/ktjs-client/`，再由
  `ClientModule.kt` 在 hydrate 之后按 locale 的 `baseUrl` 加载。Node 会读配置文件，所以这个 bundle 绝不能
  进 `docs` 的 Kotlin 依赖图。Logo 只有一份（`docs/src/jsMain/resources/static/img/`），demo 用
  `brandAssets` 任务拷进自己的资源。

Kotlin 包名统一以账号的 GitHub Pages 域名倒写为前缀：`io.github.<owner>.ktjs.<name>`。新增模块时沿用该
前缀，再按 npm 包加子包。仓库按「上游发版节奏」而不是「npm 包数量」划分子模块。

发布与 Dokka 都按 `publishedPrefix`（根 `build.gradle.kts` 的 `ktjs-mermaid`）过滤子模块，新增非发布
模块时沿用该约定。

## 上游 API 建模约定

目标是让 `mermaid` 的公开 API 在 Kotlin/JS 侧都能用，而不是只覆盖几个常用函数。范围来自 npm 包里的
`.d.ts`（v13 起入口是 `dist/index.d.ts`，类型来自 `@mermaid-js/mermaid-base` 与 `@mermaid-js/core`）与上游源码树：

- 入口：`mermaid`（`initialize` / `render` / `renderText` / `renderSync` / `prepare` / `preload` /
  `parse` / `parseOrNull` / `run` / `mount` / `contentLoaded` / `detectType` / `supportsFormat` /
  `registerIconPacks` / `registerExternalDiagrams` / `registerPlugins` / `registerLayoutLoaders` /
  `getRegisteredDiagramsMetadata` / `setParseErrorHandler` / `init` 等）。v13 去掉了 `mermaidAPI`、`Diagram`、
  `defaultConfig` 与 `getDiagramFromText`；配置改用 `prepare(...).config` 读回。
- 结果与错误：`RenderResult`（带 `width` / `height` / `warnings`）、`Prepared`、`Mounted`、`ParseResult`、
  `ParseOptions`、`RunOptions`、`MountOptions`、`PreloadRequest`、`MermaidError` / `MermaidErrorCode`、
  `Warning`、`PluginFormat`。
- 图型注册契约：`LazyDiagram`、`ExternalDiagram`、`MermaidPlugin`、`ExtensionPlugin`；插件对象本身的深层
  生命周期钩子（`DiagramPlugin` / `ExtensionPlugin` 的成员）保持 `JsAny` 不透明，见覆盖率文档。
- 图标与布局：Iconify 的数据结构（按 `@mermaid-js/core` 的 `pipeline/icon-packs.d.ts` 校正，不要凭印象写）与
  `SyncIconLoader` / `AsyncIconLoader`、`LayoutLoader` / `LayoutEngine` / `LayoutGraph` / `LayoutModel`。
- 配置：`MermaidConfig` 整棵树，由生成器产出（见下）。

明确不做的项（深层插件钩子、`themes`、detectType 内部注册表、logger 等）连同理由记在
[`docs/development/coverage.md`](docs/development/coverage.md)，不要在后续会话里反复重新讨论。

文件按领域拆：`Mermaid.kt`（入口接口 + `mermaid` 访问器）、`MermaidDefault.kt`（default 导入）、
`MermaidTypes.kt`（结果/选项/错误类型 + `parseOrNull`）、`DiagramApi.kt`（注册用的插件类型）、`Icons.kt`、
`Layouts.kt`、`config/ConfigTypes.kt`（生成）。不要在入口文件里堆所有声明。

### 配置树由 `scripts/generate-config.py` 生成

`MermaidConfig` 有 45 个声明、数千行，手抄必然漂移。脚本读
`@mermaid-js/core/dist/config/generated/config.type.d.ts`（`build/js/node_modules` 或根 `node_modules` 下；
v12 的 `mermaid/dist/config.type.d.ts` 仍是候选），输出 `config/ConfigTypes.kt`：

```bash
./gradlew kotlinNpmInstall          # 让 mermaid 的声明出现在 node_modules 下
python scripts/generate-config.py    # 重写 ConfigTypes.kt
```

生成器只认识这份文件里出现的写法（`interface`、`extends`、内联对象字面量、`Partial<...>`、
字符串/数字字面量联合、`Record<K,V>`），遇到别的结构**直接报错停下**：扩展生成器而不是在产物里手改。
它已经处理的细节（改生成器时不要回退）：

- 字面量联合里的整族数字只出一个 `(Double)` 工厂；字符串字面量各一个 `(String)` 工厂，外加 `X` 常量对象
  （名字以 `s` 结尾时叫 `XValues`）。
- `type X = 'a'|'b'` 时联合已占用别名，不再生成 `typealias X = X`。
- 父接口成员在子接口被重声明时加 `override`；类型不一致时改名 `typed<Name>` + `@JsName("原名")`。
- `boolean | ('arc'|'gap')` 这类括号内联合先展平，避免同名嵌套联合；同名不同 key 的联合加数字后缀并打日志。
- 25.4 step 的 schema 写法一并支持：双引号成员名 / 双引号字面量、`false | true` 联合按 `boolean` 处理。
- KDoc 里的 `*/` 与 `/*` 都转义（Kotlin 块注释可嵌套）；`@JsName` 里的 `$` 转义成字符串字面量。
- 产物带 `// Generated by scripts/generate-config.py ...` 头；手改会在下次生成时丢掉。

### 手写声明

`.d.ts` 里没有 `any` 的成员一律映射成 Kotlin 类型，退化规则见「类型映射」一节。几个必须记住的写法：

- `@JsModule("mermaid")` 文件**只允许 external 声明**，公开访问器放另一个文件（`Mermaid.kt` 的
  `val mermaid: Mermaid`）。
- mermaid 入口只有一个 `default` 导出：`external object` + `@JsName("default")` 会编译成**具名**导入，
  webpack 报 `export 'X' was not found in 'mermaid' (possible exports: default)`；必须写
  `@JsName("default") internal external val mermaidDefault: Mermaid` 才是 default 导入。
- 对象字面量构造用 `unsafeJso<T> { ... }`；成员需要可写时上游是 `var`（`unsafeJso` 要求属性可写）。
- `Pick<…>` / `Omit<…>` 这类上游工具类型用不透明接口 + 同名工厂落；`Map<string, X>` 因为
  kotlin-wrappers 的 `JsMap` 键上界是 `JsAny?` 收不了 `String`，用不透明类型 + 读单个条目的访问器。
- 每个公开声明都要有 KDoc：上游有说明就翻译，没有就按源码行为写；字面量常量写清对应字符串。

## 类型映射与 `dynamic`

上游 TypeScript 声明了类型的成员必须映射成 Kotlin 类型，`dynamic` 只保留给 Kotlin 无法表达语义的情况：

- `any`、`unknown`、`object`、缺类型的成员：`kotlin.js.JsAny`（可空 `JsAny?`），KDoc 注明原因。
- 数组、集合、字典、日期、Promise：`Array<...>`、`js.collections.JsSet<...>`、`js.objects.Record<...>`、
  `kotlin.js.Date`、`kotlin.js.Promise<T>`。
- 回调按上游签名展开成 Kotlin 函数类型；异步一律 `Promise`。
- 联合类型映射为不透明 `external interface` + 每个成员一个同名工厂（`StringOrDouble`、
  `ParseResultOrFalse` 等），同一语义的联合在所有字段复用同一个类型。
- 字符串字面量用 `sealed external interface` + `X(String)` 工厂 + `Xs` 常量对象；不要 `enum class`、
  不要 `String` 常量。
- `external interface` 不要写 `: JsAny`；CSS 语义字段用 `web.cssom` / `web.canvas` 现成类型。

`kotlin.js.JsAny` 需要 `kotlin.js.ExperimentalWasmJsInterop` opt-in；根构建脚本已对所有 KMP 子模块统一
添加该 `optIn`。

完整对照表、边界写法与反模式在技能 `ktjs-type-mapping`，已安装在
[`.agents/skills/ktjs-type-mapping/`](.agents/skills/ktjs-type-mapping/SKILL.md)（完整规范在其
`references/type-mapping.md`）。新增或修改 wrapper 声明前先读它。该技能由
[`shijianjs/dev-agent-skills`](https://github.com/shijianjs/dev-agent-skills) 统一维护，**不要在本仓库手改
副本**：要改就改 skill 仓库，再 `npx skills update ktjs-type-mapping`。

## 浏览器 DOM 类型体系

统一使用 JetBrains `kotlin-browser` 的 `web.*` 类型，不要在公开 API 或 UI 代码里混用 `org.w3c.dom.*`
（Kotlin/JS 自带）或 `kotlinx.browser.*`：

- DOM 元素：`web.html.HTMLElement` / `HTMLDivElement` / `HTMLTextAreaElement` ……
- 全局 document：`web.dom.document`；创建元素：`document.createElement(HtmlTagName.div)`，无需 `unsafeCast`。
- 类型化属性优先：`element.id = ElementId(...)`、`element.className = ClassName(...)`、
  `element.hidden = true`；`setAttribute` 只用于 `data-*`、自定义 attribute 等没有类型化包装的属性。
- 注意 `Element.innerHTML` 的类型是 `web.html.HtmlSource`（`HtmlSource(String)` 写入、
  `asStringOrNull()` 读回），`Element.id` 是 `ElementId`。
- `document.querySelector` 来自 `web.dom.Element` 的扩展，返回 `Element?`；把它当组件内部状态管理是
  反模式，只用于「从外部挂载点找目标」。

`build` / `check` 会执行 Detekt 的 `ForbiddenImport` 规则：根 `detekt.yml` 禁止 `org.w3c.dom.*` 与
`kotlinx.browser.*`。该规则只拦 import，直接写全限定名不会被发现。

Detekt 版本固定为 `2.0.0-alpha.6`：1.23.8 在 JDK 25 下直接失败，2.0 alpha 支持 Kotlin 2.4 / Gradle 9 /
JDK 25。升级时注意 2.0 的插件 ID 是 `dev.detekt`，规则配置项也已改名（`imports` → `forbiddenImports`）。

## Kotlin/JS 模块格式与测试运行时

- 所有 `js` 目标统一 `useEsModules()`。klib 不携带 moduleKind，消费方在链接时自行选择格式。
- `@JsModule` 按 ESM 语义书写：顶层函数/类生成具名导入；顶层 `external val` 配 `@JsName("default")` 生成
  default 导入。只有 default 导出的包必须走后者（见「手写声明」），只有具名导出的包走 `external object`。
- 同一个 `@JsName("default")` 只保留**一份**声明：两份时编译器只给其中一份混淆别名，另一份引用成裸
  `default`，webpack 直接报 `Module parse failed: Unexpected token`。
- 浏览器测试用新版测试 DSL：`browser { test { chromium() } }`，由 Playwright 驱动并按需安装浏览器。
  Karma 已废弃，不要新增 `testTask { useKarma { ... } }`。
- Node 侧 `jsNodeTest` 在 `ktjs-mermaid/build.gradle.kts` 里被禁用：mermaid 渲染要量 DOM（`getBBox`），
  Node 下没有 DOM，这个套件只会假失败。
- Playwright 默认从官方 CDN 下载浏览器，国内经常 0 速度。本机可设
  `PLAYWRIGHT_DOWNLOAD_HOST=https://npmmirror.com/mirrors/playwright/`（**就用这个地址**，
  `https://cdn.npmmirror.com/binaries/playwright` 实测报错），先 `./gradlew --stop` 再跑安装任务。
  **只在本机生效，不要提交，也不要写进工作流——CI 走官方源。**
- 大文件或网络盘上 Gradle 的文件监听可能漏改动，`compileTestKotlinJs` 误报 UP-TO-DATE；本机加
  `-Dorg.gradle.vfs.watch=false`（同样只是本机 workaround）。
- 根构建脚本用 `NpmExtension.override("webpack", ...)` 固定一份 webpack：npm workspace 会为
  `source-map-loader` 的 peer dependency 装第二份，测试包只引到其中一份时报
  `The 'compilation' argument must be an instance of Compilation`。

## mermaid 专门踩的坑

- **容器 id 不能和图 id 相同**：`mermaid.render(id, text, container)` 用 `id` 在文档里找回自己的 svg；
  容器若已带这个 id，mermaid 量到的是容器，渲染死在 `svg.node(...)?.getBBox is not a function`。测试与
  demo 都让容器用独立 id（`ktjs-mermaid-*-host`）。
- **`render` 的 id 要每次唯一**：同 id 重复渲染会命中上一次的节点，图表互相污染；demo 里用递增计数。
- **`startOnLoad` 关着**：wrapper 不会自动渲染，页面上的 `<pre class="mermaid">` 要显式 `mermaid.run`。
- **`parse` + `suppressErrors` 的上游返回是 `false`**，Kotlin 表达不了这支联合，所以 wrapper 提供
  `parseOrNull` 扩展；不要把它改成 `JsAny`。
- **插入结果要用 `HtmlSource`**：`element.innerHTML = HtmlSource(result.svg)`，读回用
  `asStringOrNull()`。
- **`bindFunctions` 是可选成员**：`result.bindFunctions?.invoke(container)`，插进 DOM 之后才调用。
- 上游 `detectType` 返回 `string`，flowchart 的检测器 id 是 `flowchart-v2`，sequence 是 `sequence`；
  测试与 demo 的状态文案按这些 id 展示。

## 测试约定

目标是「除明确不做的功能外，覆盖全部 wrapper 代码」：

1. `src/jsMain` 里每个包都要有对应测试目录（`src/jsTest/kotlin/...`），覆盖公开 API：入口方法、
   结果类型、注册函数、字面量常量、不透明类型的边界、`parseOrNull` 这类 wrapper 便利。
2. 用例真的调用上游库：渲染进容器并把结果插进 DOM、解析合法与非法文本、`initialize` 后读回配置。
   字面量常量逐条断言 `constant.unsafeCast<String>() == "上游字面量"`。
3. KDoc 注明对应的上游源码/声明文件路径；用例名表达行为，不复述实现。
4. **异步用例直接返回 `Promise<Unit>`**：`return mermaid.render(...).then { ...; Unit }`。不要用自写的
   `promise { resolve -> ... }` 包装 —— 回调里断言抛异常时外层 Promise 永不 settle，Playwright 只报
   `Timeout 30000ms exceeded`，把真实错误盖掉。
5. 测试发现 bug 时修 wrapper（或生成器），不改断言；提交信息里说明原因。
6. 覆盖统计与排除项记在 `docs/development/coverage.md`，「已写出但没跑通」不算完成。

## 库产物的 DCE

Kotlin/JS 的 library 链接默认开 IR DCE，入口只有该模块自己的 `@JsExport`。wrapper 模块通常一个都没有，
于是 `.mjs` 会被削成一百多字节，消费方按文件 import 时拿到 `undefined`。所以在 JS target 上统一加
`freeCompilerArgs.add("-Xir-dce=false")`：库不能假设自己一定被打进最终 bundle，而消费方打包时本来就会
摇树，保留 public API 没有额外风险。

判断信号：`build/compileSync/js/main/productionLibrary/kotlin/<模块>.mjs` 只有一百多字节，而源码里有
非 external 的实现代码。

## 版本约定

每个子模块独立版本，格式为 `{上游 npm 版本}-kt.{修订号}`。上游 npm 版本只在根 `package.json` 的
`dependencies` 里声明；每个模块的修订号在根 `wrapper-revisions.properties` 里维护。根 `build.gradle.kts`
解析这两份数据放进 `extra["npmVersions"]` 与 `extra["wrapperRevisions"]`，禁止在模块脚本里硬编码版本。

- 只发布带 `-kt.N` 后缀的版本；工作树里的版本一律再带 `-SNAPSHOT`（`-Pktjs.release=true` 去掉）。
- 修订号按模块独立递增，永不重置为 `kt.1`。
- 仅上游 npm 版本变化时修订号不变；wrapper 代码或已发布元数据变化时修订号加一。
- 消费方为上游补丁不值得等 wrapper 发版时，在根构建脚本用 `NpmExtension.override(...)` 覆盖 klib 记录的
  npm 版本，并重建锁文件（`overrides` 变化不会让旧锁失效）。
- 提升修订号或新增 npm 依赖都会改生成的 workspace 包版本，必须同时
  `./gradlew kotlinUpgradePackageLock` 并提交 `kotlin-js-store/package-lock.json`。

## 仓库与本地镜像

仓库里提交的构建配置只使用官方源：`settings.gradle.kts` 用 Gradle Plugin Portal 与 Maven Central，
wrapper 配置用 `services.gradle.org`，锁文件里是 `registry.npmjs.org`。这样 GitHub Actions 和任何克隆
仓库的人行为一致。

国内加速只在本机生效：`~/.gradle/init.d/aliyun-mirror.gradle`（Groovy 而不是 `.gradle.kts`，IDEA 同步
Kotlin DSL 的 `init.d` 脚本会报一堆 `Unresolved reference`）、`~/.npmrc` 的
`registry=https://registry.npmmirror.com/`。**都不要提交进仓库。**

已锁定的条目不会因为镜像变脏，例外是锁里没有的包：它们按当前 registry 解析，写进锁就是镜像地址，CI 用
官方源重装后立刻报 `Lock file was changed`。所以刷新锁一律先切回官方源：

```powershell
$env:npm_config_registry = 'https://registry.npmjs.org/'   # 只对本会话生效
./gradlew --stop                                            # daemon 启动时抓环境变量
./gradlew kotlinUpgradePackageLock --rerun-tasks
```

`replace-registry-host` 保持默认的 `npmjs`；改成 `always` 就会把镜像地址写进锁文件。

`kotlin-wrappers` 同步滞后、有时只有 POM 没有 klib，而 Gradle 在某个仓库找到元数据后不会回退。
`settings.gradle.kts` 因此用 `exclusiveContent` 把 `org.jetbrains.kotlin-wrappers` 与
`kotlin-js-plain-objects` 固定到 Maven Central；遇到 `Could not find ... .klib` 时把对应 group 加进去。

## CI 与依赖更新

- `.github/workflows/ci.yml` 只在**所有 PR** 和手动触发时跑 `./gradlew build`（JDK 21，Ubuntu），不被
  push 触发。`pull_request.branches` 同时列了 `main` 和 `master`。需要验证默认分支现状时
  `gh workflow run ci.yml`。
- `.github/workflows/dependabot-auto-merge.yml` 在 CI 成功后自动 squash 合并 Dependabot 的 PR（用
  `workflow_run` 触发，因为 Dependabot PR 拿到的 `GITHUB_TOKEN` 只读）。
- `.github/dependabot.yml` 覆盖 `gradle`、`npm`、`github-actions`；npm 的 `upstream` 分组里列着本项目包装
  的包（`mermaid`）。新增模块时同步这个分组、README 模块表与站点页面。
- Gradle wrapper 固定 `9.4.1` 并在 Dependabot 里忽略 `gradle-wrapper`：IDEA 2026.2.3 同步 Gradle 9.8.x
  会报 `ExternalSystemPartialResolutionException`。
- Dependabot 的 npm PR 不带 Gradle 生成的锁文件：CI 对这类 PR 先 `kotlinUpgradePackageLock` 再构建，并把
  校验过的锁文件作为 `npm-lock` artifact 上传，自动合并 job 下载后提交到 PR 分支再合并。
- `kotlin-js-store` 里只有 Gradle 生成的锁文件，没有也不应该有 `package.json`。
- **新增 npm 依赖**同样要刷锁：`npm(...)` 声明、根 `package.json`、站点主题插件都会改依赖图。只跑
  `kotlinNpmInstall` 不算数——它不写回 `kotlin-js-store`。

## 发布到 Maven Central

发布配置统一在根 `build.gradle.kts` 的 `subprojects {}`，使用 `com.vanniktech.maven.publish`，group 固定
`io.github.shijianjs`（`subprojects` 的 group 要单独设，根项目的 `group` 不自动继承）。

发布是两段式，Central 只在第二段被触及：

1. 本仓库 `.github/workflows/release.yml`（只有 `workflow_dispatch`）：解析版本 → 用仓库签名密钥签名 →
   发布到模块内 `build/hub-staging` → `scripts/hub-release.py` 为每个 Maven 坐标打 `.tar.xz` 并生成注册 →
   创建/更新 GitHub Release 并上传归档 → 把注册推到 hub → 触发 hub 的 `upload=false` dry run 并等待。
2. hub（`shijianjs/maven-central-publishing`）手动 dispatch 且勾 `upload=true`，才真正上传 Central。

```bash
gh workflow run release.yml -f release=release-1 -f modules=ktjs-mermaid
```

- `release`：`release-<数字>`，tag 由工作流创建，不会移动已有 tag。
- `modules`：逗号分隔；留空表示全部发布模块。只列本次修订号变化的模块。
- `register`（默认 true）：把注册推到 hub；`verify`（默认 true）：触发 hub dry run 并等待。

重跑同一 `release` 会得到新的 sha256 并改写注册（Gradle 产物不是逐字节可复现的），覆盖是幂等的。

### 一次性准备

1. 在 [Central Portal](https://central.sonatype.com/) 注册账号并验证 `io.github.shijianjs` namespace。
2. 生成 GPG 密钥并把公钥发到 `keys.openpgp.org` / `keyserver.ubuntu.com`。
3. 本仓库 Settings → Secrets 配 `MAVEN_CENTRAL_SIGNING_KEY`、`MAVEN_CENTRAL_SIGNING_KEY_PASSWORD`、
   `HUB_RELEASE_TOKEN`（fine-grained PAT：hub 的 Contents + Actions 读写）。Central User Token 配在 hub。
4. **新增 KMP 模块（产生新的 `*-js` 坐标）时，先在 hub 的 `artifactOverrides` 补 `jar: false` 并关闭
   `verifyPom`**：JReleaser 的 PomChecker 不认 klib packaging，漏配会让 hub 整批失败。

### 本地预演与额度

```bash
ORG_GRADLE_PROJECT_signingInMemoryKey="$(< ~/central-signing-key.txt)" \
ORG_GRADLE_PROJECT_signingInMemoryKeyPassword=... \
./gradlew :ktjs-mermaid:publishAllPublicationsToHubStagingRepository
```

- **Release Count 按 deployment 计**：所有待发布构件必须在同一次上传里，不要按模块循环调用。
- 只发变更模块；javadoc 用 `JavadocJar.Empty()`（API 文档由 Pages 统一部署）；`excludeSignatureChecksums()`
  保证不为 `.asc` 传 `.md5` / `.sha1`。

## 演示页面与 GitHub Pages

- `demo` 只消费公共 API，不发布、不进 Dokka。UI 代码遵守下面的「UI 编程约定」。
- **页面外壳来自 `ktjs-demo-kit`（`ktjs-dom-kit` 仓库的模块）**，demo 自己只留内容：`index.html` 里只声明一个
  `<ktjs-demo-layout id="demo">`，`demo/Main.kt` 定义标签并挂上 `LayoutConfig`（菜单、语言、主题、文案、
  版本与三个链接、logo）。菜单在 `demo/SiteMenu.kt`（`Group` + `Entry`），外壳文案在 `demo/SiteTexts.kt`
  （每语言一个 `SiteTexts`），页面在 `demo/page/<分组>/`，每页一个 `Translations` + `Binder`：切语言只重写
  文本，不重建节点。
- **demo 的 JS 编译目标必须是 ES2020**：外壳是自定义元素，ES5 下 Kotlin 生成
  `function X() { HTMLElement.call(this) }`，而 DOM 构造函数只能 `new`，标签永远不升级——页面白屏，
  console 里是 `Failed to construct 'HTMLElement'`。
- **`mermaid.render` 的 container 必须在 light DOM**：它用 `document.getElementById` 找自己临时插进去的
  容器，而 shadow root 里的节点 document 看不到。demo 页面整个在外壳的 shadow 树里，所以渲染时传入一个
  挂在 `document.body` 上、`left: -10000px` 的 staging 元素，拿到 `svg` 字符串后再写进画布；直接传画布会
  得到 `Cannot read properties of null (reading 'getAttribute')`。
- 根 `package.json` 的 `browserslist` 是构建必需项：Babel 从生成的站点目录往上找到它才有编译目标。没有它
  `@babel/preset-env` 按 ES5 处理，`@docusaurus/theme-mermaid` 里
  `if (__DOCUSAURUS_MERMAID_LAYOUT_ELK_ENABLED__)` 这个守卫不再是死代码，webpack 会去解析那个**故意没装**
  的可选 peer `@mermaid-js/layout-elk`，`docusaurusBuild` 停在 `Can't resolve '@mermaid-js/layout-elk'`。
- mermaid 12 的节点 tooltip 曾依赖 `d3-transition`，需要在 `Config.kt` 的 `clientModules` 里做副作用导入；
  升级到 mermaid 13 后上游不再依赖 d3，这条导入必须删掉（否则 webpack 找不到模块，`pagesSite` 直接失败）。
  如果以后又出现 `tooltipElem.transition is not a function`，先确认上游是否重新引入了 d3。
- 端到端测试是 `demo` 的 JVM 目标里的 Playwright JUnit 5 套件（`demo/src/jvmTest/kotlin/demo/e2e`）：
  驱动打包后的 `demo/build/dist/js/productionExecutable`，`DemoServer` 用 Hutool 的 `SimpleServer` 在测试
  JVM 内提供静态文件。运行 `./gradlew :demo:e2eTest`；它不在 `check` 里，CI 在 `pagesSite` 之后单独执行。
  `jvmTest` 本身被禁用，避免 `build` 依赖浏览器。Playwright Java 与 KGP 内置的 npm `playwright` 版本必须
  一致（当前 1.61.0）。
- `./gradlew pagesSite` 把文档站、demo 与 `build/dokka/html` 组装到 `build/pages`：文档在根目录、演示页在
  `demo/`、API 在 `api/`。演示页内部链接用相对路径；文档站要跳出去的两个地址是绝对的（相对路径会落到
  locale 前缀下）。
- Dokka 2.2.0 同时应用到根项目和 wrapper 子模块；聚合入口是根项目 `dependencies { dokka(...) }`，任务是
  `dokkaGeneratePublicationHtml`。
- `.github/workflows/pages.yml` 只有 `workflow_dispatch`：内容值得上线后手动
  `gh workflow run pages.yml`。它每次重跑 `pagesSite`，线上内容对应触发时的提交。仓库 Settings → Pages
  的 Source 必须是 **GitHub Actions**（`gh api -X POST repos/shijianjs/ktjs-mermaid/pages -f build_type=workflow`
  或 PUT 更新）。
- 本地预览：`./gradlew pagesSite` 后给 `build/pages` 起任意静态服务器；直接开 `file://` 会因相对路径与
  CORS 出问题。

## UI 编程约定

演示页与任何 UI 代码按以下规则写（摘要，完整规范见
[`.agents/skills/ui-code-style/`](.agents/skills/ui-code-style/SKILL.md)）：

- **保留模式**：DOM 节点长期存在、由字段持有引用，只做局部更新；禁止「状态 → render → 重建 DOM」的模型，
  不引入 React / Vue / Lit 或等价的响应式刷新。禁止 `render()` / `rebuild()` / `rerender()` 这类通用刷新入口。
- **禁止拼 HTML 字符串**：用 `document.createElement` 逐个构造（演示页也照此办；渲染 mermaid 返回的 SVG
  是上游产物，`innerHTML = HtmlSource(svg)` 是唯一例外，因为那段标记就是库的输出）。
- **类型化属性优先**：`element.id = ElementId(...)`、`element.className = ClassName(...)`、
  `element.textContent = ...`；`setAttribute` 只用于 `src` / `alt` / `data-*` 这类没有类型化包装的属性。
- 状态变化用命名的领域 setter 表达（如 `setStatus`），一个方法只碰它负责的节点。
- 样式先落在自己身上：能一条声明表达的内联，否则写成页面自己的小段 CSS；共享样式要有明确理由。

## 长期任务跟踪

跨上下文的长期任务用 [`long-task-tracking`](.agents/skills/long-task-tracking/SKILL.md) 工作流管理：

- 根 [`TODO.md`](TODO.md)：任务目标、总体统计（总数 = 已完成 + 明确不做 + 待完成）、当前待办、注意事项。
- [`docs/development/coverage.md`](docs/development/coverage.md)：API 覆盖的完整清单、统计口径、来源与版本、
  明确不做项及理由。
- [`docs/development/technical-decisions.md`](docs/development/technical-decisions.md)：影响后续实施的技术决策
  与限制（生成器边界、不透明类型的取舍、上游坑）。
- 恢复工作时按顺序读：本文件 → `TODO.md` → 对应专项文档 → `git status`/diff → 实际源码，然后核对文档状态
  与代码状态是否一致。**「已写出但没跑通测试」不算完成。**

## 文档约定

- 需要跨会话、跨上下文感知的信息（环境约定、构建方式、模块结构、容易踩的坑）记录在本文件。
- 只与某个目录强相关的说明放在该目录下的 `AGENTS.md`，根文件保留简短索引。
- 公开声明都要有 KDoc：上游有说明就翻译改写，没有的按实际行为补充。
- 每个模块维护 `README.md` 与 `README.zh-CN.md`；根 README 的模块表、版本与文档链接随发布更新。
- 站点页面在 `docs/src/jsMain/resources`（英文为源语言），`i18n/zh-Hans` 下有同名译文；新增或改名页面要
  同时改 `Config.kt` 的 sidebars 与两边的文件。
- 本仓库源自 [`shijianjs/ktjs-wrapper-template`](https://github.com/shijianjs/ktjs-wrapper-template)：总结出对
  所有 wrapper 项目都成立的通用约定时，回到模板仓库补上，项目专属内容留在本仓库。
