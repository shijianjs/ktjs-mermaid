package demo.page.playground

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class PlaygroundTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val editorHeading: String,
    val editorHint: String,
    val presetLabels: List<String>,
    val themeLabel: String,
    val render: String,
    val idle: String,
    val parsing: String,
    val syntaxError: String,
    val unknownDiagram: String,
    val renderFailed: String,
    val renderedPrefix: String,
) : Localized
