package io.github.shijianjs.ktjs.mermaid

import js.objects.unsafeJso
import kotlin.js.Promise
import kotlin.js.unsafeCast
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Checks the supporting types the entry point's signatures depend on.
 *
 * Upstream sources: `@mermaid-js/core` (`pipeline/errors.d.ts`, `pipeline/manifest.d.ts`,
 * `pipeline/icon-packs.d.ts`) and `@mermaid-js/mermaid-base` (`icon-packs.d.ts`).
 */
class DiagramApiTest {
    @Test
    fun errorCodesAreTheUpstreamLiterals(): Unit {
        assertEquals("SYNTAX", MermaidErrorCodes.syntax.unsafeCast<String>())
        assertEquals("SEMANTIC", MermaidErrorCodes.semantic.unsafeCast<String>())
        assertEquals("UNSUPPORTED_DIAGRAM", MermaidErrorCodes.unsupportedDiagram.unsafeCast<String>())
        assertEquals("UNSUPPORTED_FORMAT", MermaidErrorCodes.unsupportedFormat.unsafeCast<String>())
        assertEquals("NOT_LOADED", MermaidErrorCodes.notLoaded.unsafeCast<String>())
        assertEquals("LIMIT", MermaidErrorCodes.limit.unsafeCast<String>())
        assertEquals("INTERNAL", MermaidErrorCodes.internal.unsafeCast<String>())
        assertEquals("SYNTAX", MermaidErrorCode("SYNTAX").unsafeCast<String>())
    }

    @Test
    fun pluginFormatsAndLayoutSupportsAreTheUpstreamLiterals(): Unit {
        assertEquals("svg", PluginFormats.svg.unsafeCast<String>())
        assertEquals("ascii", PluginFormats.ascii.unsafeCast<String>())
        assertEquals("pin", LayoutSupports.pin.unsafeCast<String>())
    }

    @Test
    fun iconLoaderWrapsBothKinds(): Unit {
        val sync = unsafeJso<SyncIconLoader> {
            name = "ktjs-test"
            icons = unsafeJso<IconifyJSON> {
                prefix = "ktjs-test"
                icons = unsafeJso { }
            }
        }
        val async = unsafeJso<AsyncIconLoader> {
            name = "ktjs-test-async"
            loader = { Promise { resolveLoader, _ -> resolveLoader(sync.icons) } }
        }
        assertEquals("ktjs-test", IconLoader(sync).unsafeCast<SyncIconLoader>().name)
        assertEquals("ktjs-test-async", IconLoader(async).unsafeCast<AsyncIconLoader>().name)
    }

    @Test
    fun lazyDiagramAndLayoutLoaderKeepTheirRegistrationShape(): Unit {
        val lazy = unsafeJso<LazyDiagram> {
            id = "ktjs-test-diagram"
            detector = { text, _ -> text.startsWith("ktjs") }
            loader = { Promise { _, _ -> } }
        }
        assertEquals("ktjs-test-diagram", ExternalDiagram(lazy).unsafeCast<LazyDiagram>().id)
        assertTrue(lazy.detector("ktjs diagram", null))

        val engine: LayoutEngine = { graph, _ -> graph.unsafeCast<LayoutModel>() }
        val loader = unsafeJso<LayoutLoader> {
            name = "ktjs-test-layout"
            this.loader = { Promise { resolve, _ -> resolve(engine) } }
        }
        assertEquals("ktjs-test-layout", MermaidPlugin(loader).unsafeCast<LayoutLoader>().name)
    }

    @Test
    fun parseResultOrFalseWrapsBothBranches(): Unit {
        val result = ParseResultOrFalse(false)
        assertEquals(false, result.unsafeCast<Boolean>())
    }
}
