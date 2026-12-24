package io.github.shijianjs.ktjs.mermaid

import io.github.shijianjs.ktjs.mermaid.config.MermaidConfig
import kotlin.js.JsAny
import kotlin.js.Promise
import kotlin.js.unsafeCast

/**
 * The context the DOM adapter passes to `bindFunctions` / `afterMount` hooks.
 *
 * Upstream: `MountContext` in `@mermaid-js/core` (`pipeline/extensions.d.ts`). Opaque here: it is
 * produced by mermaid and handed to an extension.
 */
external interface MountContext

/**
 * A lazily loaded third-party diagram: detected eagerly, loaded on first use.
 *
 * Upstream: `LazyDiagram` in `@mermaid-js/mermaid-base` (`registry.d.ts`). `loader()` resolves to
 * the diagram plugin object (`DiagramPlugin` from `@mermaid-js/core`) or to `{ diagram }` wrapping
 * one; the plugin contract is a deep hook interface and stays opaque ([JsAny]) here — a custom
 * diagram supplies the JS object and the wrapper keeps the registration shape typed.
 */
external interface LazyDiagram {
    /** Its plugin kind, `"diagram"`. */
    var kind: String?

    /** The key the diagram is registered under, e.g. `"flowchart-v2"`. */
    var id: String

    /** Decides whether [text] belongs to this diagram. */
    var detector: (String, MermaidConfig?) -> Boolean

    /** Loads the diagram plugin on first use. */
    var loader: () -> Promise<JsAny>

    /** Output formats the diagram supports, e.g. `svg`. */
    var formats: Array<PluginFormat>?
}

/**
 * A diagram type, extension or layout accepted by [Mermaid.registerExternalDiagrams].
 *
 * Upstream is the union `AnyPlugin | LazyDiagram | FirstPartyDiagramLoader | ManifestPlugin`; the
 * wrapper exposes the lazy-diagram route ([LazyDiagram]) and accepts any already-built JS plugin
 * object through the [JsAny] factory.
 */
external interface ExternalDiagram

/** Wraps a lazy diagram descriptor. */
@Suppress("NOTHING_TO_INLINE")
inline fun ExternalDiagram(value: LazyDiagram): ExternalDiagram = value.unsafeCast<ExternalDiagram>()

/** Wraps an already-built upstream plugin object (see `DiagramPlugin` in `@mermaid-js/core`). */
@Suppress("NOTHING_TO_INLINE")
inline fun ExternalDiagram(value: JsAny): ExternalDiagram = value.unsafeCast<ExternalDiagram>()

/**
 * An extension registered with [Mermaid.registerPlugins].
 *
 * Upstream: `ExtensionPlugin` / `LazyExtension` in `@mermaid-js/core`. Its lifecycle hooks are
 * deep, so the wrapper keeps the type opaque and accepts a JS object built by the caller.
 */
external interface ExtensionPlugin

/** Wraps an upstream extension object. */
@Suppress("NOTHING_TO_INLINE")
inline fun ExtensionPlugin(value: JsAny): ExtensionPlugin = value.unsafeCast<ExtensionPlugin>()

/**
 * Anything [Mermaid.registerPlugins] takes: a diagram, an extension or a layout loader.
 *
 * Upstream: `MermaidPlugin = ExternalDiagram | RegisteredExtension | LayoutLoader`.
 */
external interface MermaidPlugin

/** Wraps a diagram for [Mermaid.registerPlugins]. */
@Suppress("NOTHING_TO_INLINE")
inline fun MermaidPlugin(value: ExternalDiagram): MermaidPlugin = value.unsafeCast<MermaidPlugin>()

/** Wraps a layout loader for [Mermaid.registerPlugins]. */
@Suppress("NOTHING_TO_INLINE")
inline fun MermaidPlugin(value: LayoutLoader): MermaidPlugin = value.unsafeCast<MermaidPlugin>()

/** Wraps an extension for [Mermaid.registerPlugins]. */
@Suppress("NOTHING_TO_INLINE")
inline fun MermaidPlugin(value: ExtensionPlugin): MermaidPlugin = value.unsafeCast<MermaidPlugin>()
