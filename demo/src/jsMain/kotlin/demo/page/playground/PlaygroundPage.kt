package demo.page.playground

import demo.dataEditorAttr
import io.github.shijianjs.ktjs.demo.marker.dataCanvasAttr
import io.github.shijianjs.ktjs.demo.marker.dataStatusAttr
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.style.Palette
import io.github.shijianjs.ktjs.dom.css.cssSheet
import io.github.shijianjs.ktjs.dom.css.dsl.className
import io.github.shijianjs.ktjs.dom.css.dsl.descendant
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.css.dsl.tag
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfig
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigTheme
import io.github.shijianjs.ktjs.mermaid.mermaid
import io.github.shijianjs.ktjs.mermaid.parseOrNull
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import io.github.shijianjs.ktjs.vaadin.horizontallayout.HorizontalLayoutElement
import io.github.shijianjs.ktjs.vaadin.horizontallayout.HorizontalLayoutVariants
import io.github.shijianjs.ktjs.vaadin.select.SelectElement
import io.github.shijianjs.ktjs.vaadin.select.SelectEvents
import io.github.shijianjs.ktjs.vaadin.select.SelectItemData
import io.github.shijianjs.ktjs.vaadin.splitlayout.SplitLayoutElement
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.vaadin.verticallayout.VerticalLayoutElement
import io.github.shijianjs.ktjs.vaadin.verticallayout.VerticalLayoutVariants
import js.objects.unsafeJso
import web.animations.requestAnimationFrame
import web.cssom.AlignItems
import web.cssom.Border
import web.cssom.CSSStyleSheet
import web.cssom.ClassName
import web.cssom.Display
import web.cssom.FlexWrap
import web.cssom.FontFamily
import web.cssom.JustifyContent
import web.cssom.LineStyle
import web.cssom.Overflow
import web.cssom.Padding
import web.cssom.Position
import web.cssom.absolute
import web.cssom.block
import web.cssom.center
import web.cssom.constants.auto
import web.cssom.flex
import web.cssom.hidden
import web.cssom.important
import web.cssom.monospace
import web.cssom.number
import web.cssom.pct
import web.cssom.px
import web.cssom.solid
import web.cssom.vh
import web.cssom.wrap
import web.dom.Element
import web.dom.TagName
import web.dom.clickEvent
import web.dom.document
import web.events.addEventHandler
import web.events.addHandler
import web.html.HTMLElement
import web.html.HTMLTextAreaElement
import web.html.HtmlSource
import web.html.HtmlTagName

/** The preview box; its sheet scales the rendered `svg` up to the full width of the pane. */
private val CANVAS: ClassName = ClassName("playground-canvas")

/** `svg` has no `HtmlTagName` entry, so the type selector names it once here. */
private val SVG: TagName<Element> = TagName("svg")

private val PLAYGROUND_SHEET: CSSStyleSheet = cssSheet {
    // mermaid writes `width` / `style="max-width: …px"` on the root svg for a column-sized embed; the
    // playground is a canvas, so the svg fills the whole canvas box. Its `viewBox` plus the default
    // `preserveAspectRatio="xMidYMid meet"` scale the drawing to fit both width and height.
    (className(CANVAS) descendant tag(SVG)) {
        width = important(100.pct)
        height = important(100.pct)
        maxWidth = important(100.pct)
        maxHeight = important(100.pct)
        display = Display.block
    }
}

/**
 * The playground: an editor on the left, the preview on the right, split by a draggable divider.
 *
 * Nodes are fields and the renderer is called in place; a language switch only rewrites the labels,
 * so the diagram already on the canvas survives it.
 */
internal class PlaygroundPage : DemoPage() {

    /** The strings the status line reads; kept in step with the language switch. */
    private var renders = 0

    /**
     * The element mermaid measures in. It has to live in the light DOM: mermaid looks its temporary
     * container up with `document.getElementById`, which does not see into a shadow root, and the
     * demo page sits inside the shell`s — rendering against the canvas fails with
     * `Cannot read properties of null (reading `getAttribute`)`. Off-screen, so nothing flashes.
     */
    private val staging: HTMLElement = HtmlTagName.div {
        inlineStyle.apply {
            position = Position.absolute
            left = (-10000).px
            top = 0.px
        }
    }

    private val canvas: HTMLElement = HtmlTagName.div {
        dataCanvasAttr.value = true
        classList.add(CANVAS)
        inlineStyle.apply {
            width = 100.pct
            flexGrow = number(1.0)
            minHeight = 0.px
            padding = Padding(16.px, 16.px)
            border = Border(1.px, LineStyle.solid, Palette.border)
            borderRadius = 12.px
            overflow = auto
            display = Display.flex
            alignItems = AlignItems.center
            justifyContent = JustifyContent.center
        }
    }

    /** The status line, marked for the end-to-end suite: its text is the renderer's state. */
    private val status: HTMLElement = HtmlTagName.p { dataStatusAttr.value = true }

    private val editor: HTMLTextAreaElement = HtmlTagName.textarea {
        dataEditorAttr.value = true
        value = PRESET_SOURCES.first()
        inlineStyle.apply {
            width = 100.pct
            flexGrow = number(1.0)
            minHeight = 240.px
            padding = Padding(12.px, 12.px)
            fontFamily = FontFamily.monospace
            fontSize = 13.px
            border = Border(1.px, LineStyle.solid, Palette.border)
            borderRadius = 8.px
        }
    }

    private val themeSelect: SelectElement = VaadinTagName.select {
        dataTestAttr.value = "theme-select"
        items = THEMES.map { theme ->
            unsafeJso<SelectItemData> {
                label = theme
                value = theme
            }
        }.toTypedArray()
        value = THEMES.first()
    }

    private val renderButton: ButtonElement = VaadinTagName.button()

    private val presetButtons: List<ButtonElement> = PRESET_SOURCES.mapIndexed { index, source ->
        VaadinTagName.button().also { button ->
            playgroundTexts.bind(button) { textContent = it.presetLabels.getOrNull(index).orEmpty() }
            button.clickEvent.addHandler {
                editor.value = source
                renderNow()
            }
        }
    }

    private val presetRow: HorizontalLayoutElement = VaadinTagName.horizontalLayout {
        addTheme(HorizontalLayoutVariants.spacing)
        inlineStyle.apply {
            width = 100.pct
            flexWrap = FlexWrap.wrap
        }
        append(*presetButtons.toTypedArray())
    }

    private val controlsRow: HorizontalLayoutElement = VaadinTagName.horizontalLayout {
        addTheme(HorizontalLayoutVariants.spacing)
        inlineStyle.apply {
            width = 100.pct
            alignItems = AlignItems.center
            flexWrap = FlexWrap.wrap
        }
        append(themeSelect, renderButton)
    }

    private val editorPane: VerticalLayoutElement = VaadinTagName.verticalLayout {
        addTheme(VerticalLayoutVariants.spacing, VerticalLayoutVariants.padding)
        inlineStyle.apply {
            width = 36.pct
            minWidth = 0.px
            height = 100.pct
            overflow = auto
        }
    }

    private val canvasPane: VerticalLayoutElement = VaadinTagName.verticalLayout {
        addTheme(VerticalLayoutVariants.padding)
        inlineStyle.apply {
            width = 64.pct
            minWidth = 0.px
            height = 100.pct
            overflow = Overflow.hidden
        }
    }

    private val split: SplitLayoutElement = VaadinTagName.splitLayout {
        inlineStyle.apply {
            width = 100.pct
            height = 70.vh
            minHeight = 480.px
        }
    }

    init {
        addSheet(PLAYGROUND_SHEET)
        playgroundTexts.bind(renderButton) { textContent = it.render }
        playgroundTexts.bind(themeSelect) { label = it.themeLabel }
        status.textContent = playgroundTexts.current.idle

        editorPane.append(presetRow, controlsRow, editor, status)
        canvasPane.append(canvas)
        split.append(editorPane, canvasPane)

        val section = SectionBlock.NAME { show() }
        playgroundTexts.bind(section.heading) { textContent = it.editorHeading }
        playgroundTexts.bind(section.hint) { textContent = it.editorHint }
        section.body.append(split)

        body.append(section.root)

        renderButton.clickEvent.addHandler { renderNow() }
        themeSelect.addEventHandler(SelectEvents.valueChanged) {
            applyTheme(themeSelect.value)
            renderNow()
        }

        // The staging element has to be in the light DOM before the first render; see [staging].
        document.body.append(staging)
        applyTheme(themeSelect.value)
        // `mermaid.render` measures through the element, so the first render waits until the router
        // has mounted the page: the initialiser runs before the node is in the document.
        renderOnceMounted()
        playgroundTexts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
        }
    }

    /** Renders the initial diagram as soon as the canvas is in the document. */
    private fun renderOnceMounted() {
        if (canvas.isConnected) {
            renderNow()
            return
        }
        requestAnimationFrame { _ -> renderOnceMounted() }
    }

    /** Renders the editor's text into [canvas]; ids are unique per call, mermaid keys the svg by them. */
    private fun renderNow() {
        status.textContent = playgroundTexts.current.parsing
        val text = editor.value
        mermaid.parseOrNull(text, unsafeJso { suppressErrors = true }).then(
            { parsed ->
                if (parsed == null) {
                    status.textContent = playgroundTexts.current.syntaxError
                } else {
                    renders += 1
                    mermaid.render("ktjs-mermaid-demo-$renders", text, staging).then(
                        { result ->
                            canvas.innerHTML = HtmlSource(result.svg)
                            result.bindFunctions?.invoke(canvas, null)
                            status.textContent = playgroundTexts.current.renderedPrefix + result.diagramType
                            Unit
                        },
                        {
                            status.textContent = playgroundTexts.current.renderFailed
                            Unit
                        },
                    )
                }
                Unit
            },
            {
                status.textContent = playgroundTexts.current.unknownDiagram
                Unit
            },
        )
    }

    private fun applyTheme(theme: String) {
        mermaid.initialize(
            unsafeJso<MermaidConfig> {
                startOnLoad = false
                this.theme = MermaidConfigTheme(theme)
            },
        )
    }

    companion object : PlaygroundPageDefaultReference() {

        /** The diagrams the playground offers: the source each preset writes into the editor. */
        private val PRESET_SOURCES: List<String> = listOf(
            """
                graph TD
                    A[call mermaid.render] --> B{does it parse?}
                    B -->|yes| C[insert the svg]
                    B -->|no| D[show the error]
                    C --> E[bindFunctions]
            """.trimIndent(),
            """
                sequenceDiagram
                    participant K as Kotlin
                    participant M as mermaid
                    K->>M: render(id, text)
                    M-->>K: RenderResult(svg, bindFunctions)
            """.trimIndent(),
            """
                classDiagram
                    class Mermaid {
                        +initialize(config)
                        +render(id, text) Promise
                        +parse(text) Promise
                    }
                    class RenderResult {
                        +svg
                        +diagramType
                    }
                    Mermaid --> RenderResult
            """.trimIndent(),
            """
                stateDiagram-v2
                    [*] --> Idle
                    Idle --> Parsing: press Render
                    Parsing --> Rendered: the syntax passes
                    Parsing --> Broken: the syntax fails
                    Rendered --> [*]
            """.trimIndent(),
            """
                gantt
                    title wrapper schedule
                    dateFormat YYYY-MM-DD
                    section Declarations
                    generate the config types :done, a1, 2026-11-10, 3d
                    hand-write the entry points :active, a2, after a1, 2d
                    section Verification
                    browser tests :a3, after a2, 2d
            """.trimIndent(),
            """
                pie title diagram types in use
                    "flowchart" : 40
                    "sequence" : 30
                    "other" : 30
            """.trimIndent(),
        )
        /** The themes the selector offers; `mermaid` validates the value itself. */
        private val THEMES: List<String> = listOf("default", "dark", "forest", "neutral", "base", "neo")
        private val playgroundEnglish: PlaygroundTexts = PlaygroundTexts(
            i18nLang = Langs.EN,
            title = "Playground",
            summary = "One editor and one canvas: a preset fills the source, Render hands it to mermaid and " +
                "the result lands on the canvas — the same three steps a consumer performs.",
            editorHeading = "Source and result",
            editorHint = "Pick a preset, edit the text, then press Render. Switching the theme re-renders " +
                "the same source.",
            presetLabels = listOf("Flowchart", "Sequence", "Class", "State", "Gantt", "Pie"),
            themeLabel = "Theme",
            render = "Render",
            idle = "Not rendered yet",
            parsing = "Parsing…",
            syntaxError = "Syntax error: mermaid cannot parse this text",
            unknownDiagram = "Unknown diagram type — check the first line",
            renderFailed = "Render failed — see the console",
            renderedPrefix = "Rendered: ",
        )
        private val playgroundChinese: PlaygroundTexts = PlaygroundTexts(
            i18nLang = Langs.ZH_HANS,
            title = "演练场",
            summary = "一个编辑器加一块画布：预设填入图源，点「渲染」交给 mermaid，结果画在画布上——" +
                "就是消费方的三步。",
            editorHeading = "图源与结果",
            editorHint = "选一个预设、改文本、再点「渲染」。换主题会用同一段图源重新渲染。",
            presetLabels = listOf("流程图", "时序图", "类图", "状态图", "甘特图", "饼图"),
            themeLabel = "主题",
            render = "渲染",
            idle = "尚未渲染",
            parsing = "解析中…",
            syntaxError = "语法错误：mermaid 无法解析这段文本",
            unknownDiagram = "无法识别的图型，请检查第一行",
            renderFailed = "渲染失败，见控制台",
            renderedPrefix = "已渲染：",
        )
        private val playgroundTexts: Translations<PlaygroundTexts> = Translations(playgroundEnglish, playgroundChinese)
    }
}
