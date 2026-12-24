package io.github.shijianjs.ktjs.mermaid

import io.github.shijianjs.ktjs.mermaid.config.MermaidConfig
import js.array.ArrayLike
import kotlin.js.JsAny
import kotlin.js.Promise
import kotlin.js.unsafeCast
import web.dom.Element
import web.dom.NodeList
import web.html.HTMLElement

/**
 * The handler called when a diagram fails to parse.
 *
 * Upstream declares `(error: MermaidError) => void`.
 */
typealias ParseErrorHandler = (MermaidError) -> Unit

/**
 * One diagnostic of a [MermaidError].
 *
 * Upstream types the element as core's `Diagnostic` (source range, message, severity); the
 * wrapper keeps it opaque because a consumer only inspects the error itself.
 */
external interface Diagnostic

/**
 * The structured error [Mermaid.parse] and [Mermaid.render] reject with.
 *
 * Upstream: `class MermaidError extends Error` in `@mermaid-js/core` (`pipeline/errors.d.ts`).
 */
external interface MermaidError {
    /** The error category, e.g. [MermaidErrorCodes.syntax]. */
    val code: MermaidErrorCode

    /** The error class name, `"MermaidError"`. */
    val name: String

    /** The full message, possibly with the offending snippet and caret. */
    val message: String

    /** Single-line summary of the error: the first diagnostic or the first line of [message]. */
    val shortMessage: String

    /** The 1-based line in the original source (front matter included). */
    val line: Double

    /** The 1-based column. */
    val column: Double

    /** The offset in the original source text. */
    val offset: Double

    /** The length of the offending range. */
    val length: Double

    /** What the parser expected at the error position, when known. */
    val expected: Array<String>?

    /** Every diagnostic; the first is the primary one. */
    val diagnostics: Array<Diagnostic>

    /** For [MermaidErrorCodes.limit]: which limit was breached. */
    val limit: String?
}

/**
 * Categories a [MermaidError] can carry.
 *
 * Upstream: `MermaidErrorCode = 'SYNTAX' | 'SEMANTIC' | 'UNSUPPORTED_DIAGRAM' |
 * 'UNSUPPORTED_FORMAT' | 'NOT_LOADED' | 'LIMIT' | 'INTERNAL'`.
 */
sealed external interface MermaidErrorCode

/** Wraps one of the upstream error codes. */
@Suppress("NOTHING_TO_INLINE")
inline fun MermaidErrorCode(value: String): MermaidErrorCode = value.unsafeCast<MermaidErrorCode>()

/** The values [MermaidErrorCode] accepts. */
object MermaidErrorCodes {
    inline val syntax: MermaidErrorCode get() = MermaidErrorCode("SYNTAX")
    inline val semantic: MermaidErrorCode get() = MermaidErrorCode("SEMANTIC")
    inline val unsupportedDiagram: MermaidErrorCode get() = MermaidErrorCode("UNSUPPORTED_DIAGRAM")
    inline val unsupportedFormat: MermaidErrorCode get() = MermaidErrorCode("UNSUPPORTED_FORMAT")
    inline val notLoaded: MermaidErrorCode get() = MermaidErrorCode("NOT_LOADED")
    inline val limit: MermaidErrorCode get() = MermaidErrorCode("LIMIT")
    inline val internal: MermaidErrorCode get() = MermaidErrorCode("INTERNAL")
}

/**
 * Output formats a diagram type can render.
 *
 * Upstream: `PluginFormat = 'svg' | 'ascii'` in `@mermaid-js/core` (`pipeline/manifest.d.ts`).
 */
sealed external interface PluginFormat

/** Wraps one of the upstream formats. */
@Suppress("NOTHING_TO_INLINE")
inline fun PluginFormat(value: String): PluginFormat = value.unsafeCast<PluginFormat>()

/** The values [PluginFormat] accepts. */
object PluginFormats {
    /** `"svg"`: SVG markup. */
    inline val svg: PluginFormat get() = PluginFormat("svg")

    /** `"ascii"`: text drawn in character cells. */
    inline val ascii: PluginFormat get() = PluginFormat("ascii")
}

/**
 * A warning attached to a [RenderResult], a [TextRenderResult] or a [Prepared] diagram.
 *
 * Upstream: `Warning` in `@mermaid-js/core` (`pipeline/types.d.ts`). The range and related
 * locations are opaque source spans.
 */
external interface Warning {
    /** The warning code, e.g. `"ELK_NOT_INSTALLED"`. */
    val code: String

    /** The human-readable message. */
    val message: String

    /** The UTF-16 offset range in the source text, when there is one. */
    val range: JsAny?

    /** Secondary source locations, when present. */
    val related: Array<JsAny>?

    /** Config key path, for config warnings. */
    val path: String?

    /** Where the config value came from: `initialize`, `frontMatter` or `directive`. */
    val source: String?

    /** The text-output feature an `ASCII_DROPPED` warning is about. */
    val feature: String?
}

/**
 * Options shared by [Mermaid.prepare], [Mermaid.render] and [Mermaid.renderSync].
 *
 * Upstream: `RenderOptions` in `@mermaid-js/mermaid-base` (`api-types.d.ts`).
 */
external interface RenderOptions {
    /** The root `<svg id>` and prefix of the other ids in the output. */
    var id: String?

    /** Per-call integrator config, merged over `initialize()`'s. */
    var config: MermaidConfig?

    /** Draw placeholders for missing resources, with a warning, instead of throwing. */
    var placeholders: Boolean?

    /** Output format: `svg` (default) or `ascii`. */
    var format: PluginFormat?

    /** Width in px the drawing should fit; `null` when unset. */
    var availableWidth: Double?

    /** The instant the diagram treats as now (a number or a `Date`). */
    var now: JsAny?
}

/** Options of an SVG render (`format` absent or `"svg"`). */
external interface SvgRenderOptions : RenderOptions

/**
 * Options of a text render (`format: "ascii"`).
 *
 * Upstream: `TextRenderOptions` in `@mermaid-js/mermaid-base` (`api-types.d.ts`).
 */
external interface TextRenderOptions : RenderOptions {
    /** Include semantic runs for each output row. */
    var styled: Boolean?

    /** Per-call overrides of the `ascii` config keys. */
    var ascii: JsAny?
}

/**
 * A text render: `\n` line ends, no trailing spaces, byte-deterministic.
 *
 * Upstream: `TextRenderResult` in `@mermaid-js/mermaid-base` (`api-types.d.ts`).
 */
external interface TextRenderResult {
    /** Always `"ascii"`. */
    val format: String

    /** The rendered text. */
    val text: String

    /** The widest line in cells. */
    val columns: Double

    /** The line count. */
    val rows: Double

    /** The detected diagram type. */
    val diagramType: String

    /** Warnings produced while drawing. */
    val warnings: Array<Warning>
}

/**
 * What [Mermaid.prepare] resolves to: the parse result a following [Mermaid.renderSync] reuses.
 *
 * Upstream: `Prepared` in `@mermaid-js/mermaid-base` (`api-types.d.ts`).
 */
external interface Prepared {
    /** The detected diagram type, e.g. `"flowchart-v2"`. */
    val diagramType: String

    /** The resolved configuration the diagram was parsed with. */
    val config: MermaidConfig

    /** The diagram plugin's own parse result (model, AST, diagnostics, symbols). */
    val parse: JsAny

    /** Warnings produced while parsing. */
    val warnings: Array<Warning>
}

/**
 * A mounted diagram returned by [Mermaid.mount].
 *
 * Upstream: `Mounted` in `@mermaid-js/mermaid-base` (`dom.d.ts`).
 */
external interface Mounted {
    /** The element the diagram is drawn into. */
    val element: HTMLElement

    /** The last successful render, if any. */
    val result: RenderResult?

    /** The error of the last render, when it failed. */
    val error: MermaidError?

    /** Settles with the first render. */
    val ready: Promise<RenderResult>

    /** Renders new text into the element. */
    fun update(text: String): Promise<RenderResult>

    /** Stops listening for resizes and font loads. The element keeps its content. */
    fun destroy()
}

/**
 * Options of [Mermaid.mount].
 *
 * Upstream: `MountOptions` in `@mermaid-js/mermaid-base` (`dom.d.ts`).
 */
external interface MountOptions {
    /** Prefix of the ids in the output. */
    var id: String?

    /** Per-mount integrator config, merged over `initialize()`'s. */
    var config: MermaidConfig?

    /** Draw placeholders for missing resources instead of failing. */
    var placeholders: Boolean?

    /** Fit the drawing to a width: `true` for the element's width, or a fixed pixel width. */
    var availableWidth: JsAny?
}

/**
 * Options of [Mermaid.run].
 *
 * Upstream: `RunOptions` in `@mermaid-js/mermaid-base` (`dom.d.ts`).
 */
external interface RunOptions {
    /**
     * The query selector used to find the elements to render. Default: `".mermaid"`.
     */
    var querySelector: String?

    /**
     * The nodes to render. When set, `querySelector` is ignored.
     */
    var nodes: ArrayLike<HTMLElement>?

    /**
     * Called after each diagram is rendered, with the diagram's id.
     *
     * Upstream types the return value as `unknown` and ignores it, so the Kotlin side takes a
     * `Unit` callback: a Kotlin lambda returns `undefined`, which is a valid `unknown`.
     */
    var postRenderCallback: ((String) -> Unit)?

    /**
     * When `true`, errors are logged to the console instead of thrown. Default: `false`.
     */
    var suppressErrors: Boolean?
}

/**
 * What [Mermaid.render] returns.
 *
 * Upstream: `RenderResult` in `@mermaid-js/mermaid-base` (`api-types.d.ts`).
 */
external interface RenderResult {
    /**
     * The SVG markup of the rendered diagram, ready to be inserted into the DOM.
     */
    val svg: String

    /**
     * The diagram type that was detected, e.g. `"flowchart-v2"`, `"sequence"`.
     */
    val diagramType: String

    /** The width of the rendered diagram in px. */
    val width: Double

    /** The height of the rendered diagram in px. */
    val height: Double

    /** Warnings produced while drawing. */
    val warnings: Array<Warning>

    /**
     * Runs the post-mount hooks of registered extensions. Only set when an extension registers an
     * `afterMount` hook, so plain diagrams leave this `null`; the DOM adapter
     * ([Mermaid.run]/[Mermaid.mount]) calls it after inserting the SVG.
     */
    val bindFunctions: ((Element, MountContext?) -> Unit)?
}

/**
 * Options of [Mermaid.parse].
 *
 * Upstream: `ParseOptions` in `@mermaid-js/mermaid-base` (`api-types.d.ts`).
 */
external interface ParseOptions {
    /**
     * When `true`, a syntax error resolves to `false` instead of rejecting and instead of calling
     * the parse-error handler.
     */
    var suppressErrors: Boolean?
}

/**
 * The result of a successful [Mermaid.parse].
 *
 * Upstream: `ParseResult` (declared `ParseResult12` for v12 compatibility) in
 * `@mermaid-js/mermaid-base` (`api-types.d.ts`).
 */
external interface ParseResult {
    /**
     * The detected diagram type, e.g. `"flowchart-v2"`.
     */
    val diagramType: String

    /**
     * The configuration mermaid ended up with, including YAML frontmatter and directives found in
     * the diagram text.
     */
    val config: MermaidConfig

    /** Warnings produced while parsing. */
    val warnings: Array<Warning>
}

/**
 * `ParseResult | false`: what [Mermaid.parse] resolves to.
 *
 * Upstream resolves to `false` only when `options.suppressErrors` is `true`; otherwise it rejects.
 * Kotlin cannot express a union of an object and a literal, so the result is opaque and callers
 * either cast it or use the [Mermaid.parseOrNull] extension, which turns `false` into `null`.
 */
external interface ParseResultOrFalse

/** Wraps the successful half of [ParseResultOrFalse]. */
@Suppress("NOTHING_TO_INLINE")
inline fun ParseResultOrFalse(value: ParseResult): ParseResultOrFalse =
    value.unsafeCast<ParseResultOrFalse>()

/** Wraps the `false` half of [ParseResultOrFalse]. */
@Suppress("NOTHING_TO_INLINE")
inline fun ParseResultOrFalse(value: Boolean): ParseResultOrFalse =
    value.unsafeCast<ParseResultOrFalse>()

/**
 * What [Mermaid.preload] loads.
 *
 * Upstream: `PreloadRequest` in `@mermaid-js/mermaid-base` (`api-types.d.ts`).
 */
external interface PreloadRequest {
    /** Diagram types or plugin ids. */
    var types: Array<String>?

    /** Layout names. */
    var layouts: Array<String>?

    /** Theme names. */
    var themes: Array<String>?

    /** Output formats to load, e.g. `"ascii"`. */
    var formats: Array<PluginFormat>?

    /** Icon pack names whose loaders should run. */
    var iconPacks: Array<String>?

    /** Load what a registered math extension provides. */
    var math: Boolean?

    /** Lazy registered extensions, by id. */
    var extensions: Array<String>?
}

/** Options of [Mermaid.registerPlugins] and [Mermaid.registerExternalDiagrams]. */
external interface RegisterOptions {
    /** `false` loads each lazy diagram now instead of on first use. */
    var lazyLoad: Boolean?

    /** `true` lets a diagram take over a first-party id or v12 type. */
    var replace: Boolean?
}

/**
 * What [Mermaid.getRegisteredDiagramsMetadata] returns: the id of every registered diagram.
 *
 * Upstream is `Pick<ExternalDiagram, "id">`.
 */
external interface RegisteredDiagramMetadata {
    /** The diagram type key, e.g. `"flowchart-v2"`. */
    val id: String
}

/**
 * `string | HTMLElement | ArrayLike<HTMLElement>`: the `nodes` argument of [Mermaid.init].
 */
external interface InitNodes

/** Wraps the CSS-selector form of [InitNodes]. */
@Suppress("NOTHING_TO_INLINE")
inline fun InitNodes(value: String): InitNodes = value.unsafeCast<InitNodes>()

/** Wraps the single-element form of [InitNodes]. */
@Suppress("NOTHING_TO_INLINE")
inline fun InitNodes(value: HTMLElement): InitNodes = value.unsafeCast<InitNodes>()

/** Wraps the node-list form of [InitNodes]. */
@Suppress("NOTHING_TO_INLINE")
inline fun InitNodes(value: NodeList<HTMLElement>): InitNodes = value.unsafeCast<InitNodes>()

/**
 * Resolves [text] or `null` instead of failing, mirroring `parse(text, {suppressErrors: true})`.
 *
 * A wrapper convenience: upstream already offers this through [ParseOptions], but the union it
 * returns is not usable as a Kotlin type, so the common case gets a nullable result.
 */
fun Mermaid.parseOrNull(text: String, options: ParseOptions? = null): Promise<ParseResult?> =
    parse(text, options).then { result ->
        // `false` is the only non-object the union can hold; `== false` compiles to `=== false`.
        if (result.unsafeCast<Boolean?>() == false) null else result.unsafeCast<ParseResult>()
    }
