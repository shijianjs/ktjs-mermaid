package demo

import io.github.shijianjs.ktjs.demo.layout.DemoLayout
import io.github.shijianjs.ktjs.demo.layout.LayoutConfig
import io.github.shijianjs.ktjs.demo.style.Theme
import io.github.shijianjs.ktjs.dom.i18n.LanguageState
import web.dom.ElementId
import web.dom.document

/**
 * Entry point of the demo page.
 *
 * The `<ktjs-demo-layout>` comes from `index.html`: the markup names it, this file defines the tag
 * and mounts the menu into the already-connected element. Creating a second layout here would leave
 * the declared one empty and the site with two sidebars.
 */
fun main() {
    val language = LanguageState(storageKey = "ktjs-mermaid-language")
    language.init()

    val theme = Theme()
    theme.applyStored()

    // The companion registers the tag in its `init`; reading `NAME` upgrades the element the page already spells.
    DemoLayout.NAME
    val layout = document.getElementById(ElementId("demo")) as? DemoLayout
        ?: error("index.html has no <ktjs-demo-layout id=\"demo\">")

    layout.mount(
        LayoutConfig(
            menu = SiteMenu.menu,
            language = language,
            theme = theme,
            texts = SiteTexts.translations,
            siteVersion = SiteMenu.VERSION,
            docsUrl = SiteMenu.DOCS_URL,
            apiUrl = SiteMenu.API_URL,
            sourceUrl = SiteMenu.SOURCE_URL,
            // The same file the documentation and the README show.
            logoSrc = "img/ktjs-mermaid-logo.png",
        ),
    )
}
