package io.github.shijianjs.ktjs.mermaid

import io.github.shijianjs.ktjs.mermaid.config.MermaidConfig
import kotlin.js.Promise
import web.dom.Element
import web.html.HTMLElement

/**
 * The mermaid singleton: the module's default export.
 *
 * ```kotlin
 * mermaid.initialize(unsafeJso<MermaidConfig> { startOnLoad = false })
 * val result = mermaid.render("graph1", "graph TD; A-->B").await()
 * ```
 *
 * Upstream: `interface Mermaid` in `@mermaid-js/mermaid-base` (`api.d.ts`), the shape of the
 * default export in `mermaid` (`dist/index.d.ts`).
 */
external interface Mermaid {
    /**
     * When `true`, mermaid renders every `.mermaid` element as soon as the document is loaded.
     *
     * Only meaningful before the module runs; a wrapper that renders explicitly keeps this `false`.
     *
     * @deprecated Upstream prefers `initialize({ startOnLoad: false })`.
     */
    var startOnLoad: Boolean

    /**
     * The handler called when a diagram fails to parse.
     *
     * @deprecated Upstream recommends catching the [MermaidError] that [parse] or [render] rejects
     * with; [setParseErrorHandler] installs the same hook.
     */
    var parseError: ParseErrorHandler?

    /**
     * Parses the text and loads whatever rendering it will need, without drawing.
     *
     * @return what [renderSync] needs; its `config` is the resolved configuration, which is how a
     *   caller reads back what [initialize] applied.
     */
    fun prepare(text: String, options: SvgRenderOptions? = definedExternally): Promise<Prepared>

    /**
     * Renders a diagram to SVG markup.
     *
     * Calls are queued and run one after another.
     *
     * @param id the id the rendered SVG element gets; it has to be unique per document.
     * @param text the diagram definition.
     * @param container where mermaid may draw while measuring; when omitted mermaid inserts a
     *   hidden container into the body and removes it once rendering is done.
     * @return the SVG markup, the detected diagram type, its size and warnings.
     */
    fun render(id: String, text: String, container: Element? = definedExternally): Promise<RenderResult>

    /**
     * Renders a diagram to SVG markup with explicit options (per-call config, output id prefix,
     * width fitting, placeholders), without a container.
     */
    @Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
    fun render(id: String, text: String, options: SvgRenderOptions): Promise<RenderResult>

    /**
     * Renders a diagram to text (`format: 'ascii'`).
     *
     * Same function upstream as [render]; callers reach it through [TextRenderOptions] naming
     * `ascii` as the format.
     */
    fun renderText(id: String, text: String, options: TextRenderOptions): Promise<TextRenderResult>

    /**
     * Draws a diagram synchronously. [prepare] (or [preload]) must have loaded what the text needs,
     * otherwise this throws `NotLoadedError`.
     */
    fun renderSync(text: String, options: SvgRenderOptions? = definedExternally): RenderResult

    /**
     * Loads the resources a later [renderSync] needs: diagram types, layouts, themes, icon packs,
     * text-output hooks or registered extensions.
     */
    fun preload(request: PreloadRequest): Promise<Unit>

    /**
     * Validates a diagram without rendering it.
     *
     * Resolves to [ParseResult] when the text is valid. With `options.suppressErrors = true` it
     * resolves to `false` for invalid text instead of rejecting, which is why the declared result
     * is the opaque [ParseResultOrFalse]; [parseOrNull] is the nullable shortcut.
     */
    fun parse(text: String, options: ParseOptions? = definedExternally): Promise<ParseResultOrFalse>

    /**
     * Renders every element matching `nodes`.
     *
     * Elements that were rendered before are marked with `data-processed` and skipped, so calling
     * this again after adding markup picks up only the new diagrams.
     */
    fun run(options: RunOptions? = definedExternally): Promise<Unit>

    /**
     * Keeps one element rendered: draws [text] into [el], re-renders on resize when
     * `availableWidth` is set, and returns a handle that updates or destroys the mount.
     */
    fun mount(el: HTMLElement, text: String, options: MountOptions? = definedExternally): Mounted

    /**
     * Renders the diagrams of a page that finished loading, using whatever configuration the page
     * declared.
     *
     * Upstream calls it from a `load` listener when `startOnLoad` is set.
     */
    fun contentLoaded()

    /**
     * Registers layout algorithms, e.g. the ELK one.
     *
     * A loader runs lazily when a diagram names the algorithm.
     */
    fun registerLayoutLoaders(loaders: Array<LayoutLoader>)

    /**
     * Registers diagram types, extensions or layouts from outside mermaid.
     */
    fun registerPlugins(plugins: Array<MermaidPlugin>, options: RegisterOptions? = definedExternally): Promise<Unit>

    /**
     * Registers diagram types contributed from outside mermaid.
     *
     * Detectors run in registration order, so register more specific ones first.
     */
    fun registerExternalDiagrams(
        diagrams: Array<ExternalDiagram>,
        options: RegisterOptions? = definedExternally,
    ): Promise<Unit>

    /**
     * Applies the configuration that every later parse and render starts from.
     *
     * Call it before the first render; the wrapper's `startOnLoad` stays `false`, so nothing is
     * rendered implicitly.
     */
    fun initialize(config: MermaidConfig? = definedExternally)

    /**
     * Installs a parse-error handler.
     *
     * @deprecated Upstream recommends catching the [MermaidError] that [parse] or [render] rejects
     * with; the same hook as [parseError].
     */
    fun setParseErrorHandler(handler: ParseErrorHandler)

    /**
     * Detects which diagram type [text] belongs to.
     *
     * @return the v12 diagram type key, e.g. `"flowchart-v2"`, or `""` when nothing matches.
     */
    fun detectType(text: String, config: MermaidConfig? = definedExternally): String

    /**
     * Whether the diagram type [type] can render in [format] (`"svg"` or `"ascii"`).
     */
    fun supportsFormat(type: String, format: PluginFormat): Boolean

    /**
     * @deprecated Upstream prefers `initialize(config)`, then `run({ querySelector, nodes })`.
     */
    fun init(
        config: MermaidConfig? = definedExternally,
        nodes: InitNodes? = definedExternally,
        callback: ((String) -> Unit)? = definedExternally,
    ): Promise<Unit>

    /**
     * Registers icon packs, so diagrams can reference them as `prefix:name`.
     *
     * A loader is either already in memory ([SyncIconLoader]) or fetched on first use
     * ([AsyncIconLoader]).
     */
    fun registerIconPacks(loaders: Array<IconLoader>)

    /**
     * The ids of every registered diagram type.
     *
     * @deprecated Upstream prefers [detectType] and [supportsFormat].
     */
    fun getRegisteredDiagramsMetadata(): Array<RegisteredDiagramMetadata>
}

/**
 * The `mermaid` singleton, imported from the package's default export.
 *
 * Reads as the upstream constant: `mermaid.render(...)`, `mermaid.initialize(...)`.
 */
val mermaid: Mermaid
    get() = mermaidDefault
