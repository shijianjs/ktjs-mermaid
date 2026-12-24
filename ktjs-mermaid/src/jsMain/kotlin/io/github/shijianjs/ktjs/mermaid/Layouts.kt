package io.github.shijianjs.ktjs.mermaid

import kotlin.js.Promise
import kotlin.js.unsafeCast

/**
 * The graph a layout engine lays out.
 *
 * Upstream: `LayoutGraph` in `@mermaid-js/core` (`layout/types.d.ts`). A layout receives it from
 * mermaid and returns a model for it; the wrapper keeps the graph and model opaque rather than
 * mirroring hundreds of lines of layout structure nobody builds by hand.
 */
external interface LayoutGraph

/** The measurement and spacing context of one layout call; see [LayoutGraph]. */
external interface LayoutContext

/** What a layout engine returns; see [LayoutGraph]. */
external interface LayoutModel

/**
 * A layout engine: `(graph, ctx?) => LayoutModel`.
 *
 * Upstream: `LayoutEngine` in `@mermaid-js/core` (`layout/types.d.ts`).
 */
typealias LayoutEngine = (LayoutGraph, LayoutContext?) -> LayoutModel

/**
 * A graph-layout feature a layout may declare it honours.
 *
 * Upstream: `LayoutSupport = 'pin'` in `@mermaid-js/core` (`pipeline/manifest.d.ts`).
 */
sealed external interface LayoutSupport

/** Wraps one of the upstream support names. */
@Suppress("NOTHING_TO_INLINE")
inline fun LayoutSupport(value: String): LayoutSupport = value.unsafeCast<LayoutSupport>()

/** The values [LayoutSupport] accepts. */
object LayoutSupports {
    /** `"pin"`: nodes may ask to stay where they are. */
    inline val pin: LayoutSupport get() = LayoutSupport("pin")
}

/**
 * A layout algorithm mermaid can be told about, e.g. the ELK one.
 *
 * Upstream: `LayoutLoader` in `@mermaid-js/mermaid-base` (`registry.d.ts`). `loader()` resolves to
 * the engine (or to a module object holding it as `layout` / `default`); a custom engine written
 * in Kotlin returns the engine itself. Upstream's `config` and `extension` members are opaque
 * plugin hooks and are not wrapped.
 */
external interface LayoutLoader {
    /** The name the algorithm is selected by, e.g. `"elk"` or `"elk.stress"`. */
    var name: String

    /** Loads the engine on demand. */
    var loader: () -> Promise<LayoutEngine>

    /** Features the engine honours beyond the plain graph. */
    var supports: Array<LayoutSupport>?
}
