---
sidebar_position: 2
---

# Getting started

## Dependency

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-mermaid:13.0.0-kt.2")
}
```

`mermaid` itself comes in through the module's `npm(...)` dependency, so a Kotlin/JS application does
not declare it a second time.

## The three calls

```kotlin
import io.github.shijianjs.ktjs.mermaid.mermaid
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfig
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigThemes
import js.objects.unsafeJso

// 1. Configure once. `startOnLoad` is off by default here: nothing renders on its own.
mermaid.initialize(
    unsafeJso<MermaidConfig> {
        startOnLoad = false
        theme = MermaidConfigThemes.forest
    },
)

// 2. Render into SVG. The id is the DOM id the svg gets; keep it unique per diagram.
val host = document.createElement("div")
document.body.append(host)
mermaid.render("graph-1", "graph TD; A-->B", host).then { result ->
    host.innerHTML = HtmlSource(result.svg)
    // 3. Run registered extensions' post-mount hooks (only present when an extension has one).
    result.bindFunctions?.invoke(host, null)
    println(result.diagramType) // "flowchart-v2"
}
```

`render` returns `RenderResult`: the markup, the detected diagram type, its size and warnings, and —
when a registered extension has an `afterMount` hook — the bind function. Insert the markup
yourself: the wrapper does not touch your DOM beyond the container it measures in.

## Parsing without rendering

`parse` validates the text and reports what mermaid understood; with `suppressErrors` it resolves to
`false` instead of throwing, which Kotlin cannot type as part of the union, so the wrapper adds
`parseOrNull`:

```kotlin
mermaid.parseOrNull("graph TD; A-->[", unsafeJso { suppressErrors = true }).then { parsed ->
    if (parsed == null) {
        println("not valid mermaid")
    } else {
        println("${parsed.diagramType} with theme ${parsed.config.theme}")
    }
}
```

## Rendering what is already on the page

`run` finds the elements itself, so a page that ships `<pre class="mermaid">` markup needs one call:

```kotlin
mermaid.run(unsafeJso { querySelector = ".mermaid" })
```

Rendered elements are marked with `data-processed`, so calling `run` again after adding markup picks
up only the new diagrams.

## Configuration

`MermaidConfig` is the whole upstream configuration tree, generated from `@mermaid-js/core`'s own
schema declarations:
diagram-specific blocks (`flowchart`, `sequence`, `gantt`, …), string-literal unions with their
constants (`MermaidConfigThemes.dark`, `MermaidConfigSecurityLevels.loose`), and CSS lengths
(`StringOrDouble("12px")`). Build it with `unsafeJso`:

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

## Icons and layouts

Icon packs are Iconify sets; a set either travels with the bundle or is fetched on first use:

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

Custom layout algorithms are registered with a lazy loader, which is how mermaid itself keeps ELK
optional:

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

