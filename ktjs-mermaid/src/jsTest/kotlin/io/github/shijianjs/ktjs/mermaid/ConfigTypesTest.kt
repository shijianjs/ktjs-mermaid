package io.github.shijianjs.ktjs.mermaid

import io.github.shijianjs.ktjs.mermaid.config.CSSFontSize
import io.github.shijianjs.ktjs.mermaid.config.FlowchartDiagramConfig
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfig
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigCurves
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigLineHops
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigLogLevel
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigLogLevels
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigLooks
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigSecurityLevels
import io.github.shijianjs.ktjs.mermaid.config.MermaidConfigThemes
import io.github.shijianjs.ktjs.mermaid.config.SankeyLabelStyles
import io.github.shijianjs.ktjs.mermaid.config.StringOrDouble
import js.objects.unsafeJso
import kotlin.js.Promise
import kotlin.js.unsafeCast
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Checks the generated `MermaidConfig` declarations against the literals upstream declares and
 * against what mermaid accepts at runtime. The literals come from
 * `@mermaid-js/core/dist/config/generated/config.type.d.ts`, the same file
 * `scripts/generate-config.py` reads.
 */
class ConfigTypesTest {
    @Test
    fun literalConstantsCarryTheUpstreamStrings(): Unit {
        assertEquals("default", MermaidConfigThemes.default.unsafeCast<String>())
        assertEquals("neo-dark", MermaidConfigThemes.neoDark.unsafeCast<String>())
        assertEquals("null", MermaidConfigThemes.`null`.unsafeCast<String>())
        assertEquals("classic", MermaidConfigLooks.classic.unsafeCast<String>())
        assertEquals("handDrawn", MermaidConfigLooks.handDrawn.unsafeCast<String>())
        assertEquals("fatal", MermaidConfigLogLevels.fatal.unsafeCast<String>())
        assertEquals("trace", MermaidConfigLogLevels.trace.unsafeCast<String>())
        assertEquals("strict", MermaidConfigSecurityLevels.strict.unsafeCast<String>())
        assertEquals("sandbox", MermaidConfigSecurityLevels.sandbox.unsafeCast<String>())
        assertEquals("legacy", SankeyLabelStyles.legacy.unsafeCast<String>())
        assertEquals("basis", MermaidConfigCurves.basis.unsafeCast<String>())
        assertEquals("linear", MermaidConfigCurves.linear.unsafeCast<String>())
    }

    @Test
    fun unionsWithNumbersAcceptBothBranches(): Unit {
        // `logLevel` upstream is `'trace' | 0 | 'debug' | 1 | … | 'fatal' | 5`.
        assertEquals("info", MermaidConfigLogLevel("info").unsafeCast<String>())
        assertEquals(2.0, MermaidConfigLogLevel(2.0).unsafeCast<Double>())
        // `lineHops` upstream is `boolean | ('arc' | 'gap')`: a three-way union.
        assertEquals(false, MermaidConfigLineHops(false).unsafeCast<Boolean>())
        assertEquals("arc", MermaidConfigLineHops("arc").unsafeCast<String>())
    }

    @Test
    fun stringOrDoubleCarriesCssLengths(): Unit {
        assertEquals("12px", StringOrDouble("12px").unsafeCast<String>())
        assertEquals(18.0, StringOrDouble(18.0).unsafeCast<Double>())
    }

    @Test
    fun nestedConfigIsAppliedByInitialize(): Promise<Unit> {
        mermaid.initialize(
            unsafeJso<MermaidConfig> {
                startOnLoad = false
                theme = MermaidConfigThemes.forest
                lineHops = MermaidConfigLineHops("arc")
                flowchart = unsafeJso<FlowchartDiagramConfig> {
                    curve = MermaidConfigCurves.linear
                    nodeSpacing = 30.0
                }
            },
        )
        return mermaid.prepare("flowchart TD; A-->B").then { prepared ->
            val config = prepared.config
            assertEquals("forest", config.theme.unsafeCast<String>())
            assertEquals("arc", config.lineHops.unsafeCast<String>())
            val flowchart = config.flowchart
            assertNotNull(flowchart, "resolved config carries the flowchart section")
            assertEquals(30.0, flowchart.nodeSpacing)
            assertEquals("linear", flowchart.curve.unsafeCast<String>())
            Unit
        }
    }

    @Test
    fun resolvedConfigExposesTheTypedTree(): Promise<Unit> {
        // `prepare` returns the resolved configuration: the section types are what the generated
        // tree declares, so a missing declaration would surface as a null section here.
        mermaid.initialize(unsafeJso<MermaidConfig> { startOnLoad = false })
        return mermaid.prepare("flowchart TD; A-->B").then { prepared ->
            val config = prepared.config
            assertNotNull(config.theme)
            assertNotNull(config.securityLevel)
            assertNotNull(config.flowchart)
            Unit
        }
    }
}
