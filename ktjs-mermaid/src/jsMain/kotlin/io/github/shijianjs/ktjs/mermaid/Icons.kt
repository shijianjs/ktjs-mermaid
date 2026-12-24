package io.github.shijianjs.ktjs.mermaid

import js.objects.Record
import kotlin.js.Promise
import kotlin.js.unsafeCast

/**
 * An icon set that is fetched when it is first needed.
 *
 * Upstream: `AsyncIconLoader` in `@mermaid-js/mermaid-base` (`icon-packs.d.ts`). Upstream's
 * `loader` may also return the pack itself; the Kotlin signature keeps the promise form.
 */
external interface AsyncIconLoader {
    /** The prefix the set is addressable by, e.g. `"logos"`. */
    var name: String

    /** Fetches the Iconify JSON of the set. */
    var loader: () -> Promise<IconifyJSON>
}

/**
 * An icon set that is already in memory.
 *
 * Upstream: `SyncIconLoader` in `@mermaid-js/mermaid-base` (`icon-packs.d.ts`).
 */
external interface SyncIconLoader {
    /** The prefix the set is addressable by, e.g. `"mermaid"`. */
    var name: String

    /** The Iconify JSON of the set. */
    var icons: IconifyJSON
}

/**
 * `AsyncIconLoader | SyncIconLoader`: an argument of [Mermaid.registerIconPacks].
 *
 * Upstream: `IconLoader` in `@mermaid-js/mermaid-base` (`icon-packs.d.ts`).
 */
external interface IconLoader

/** Wraps the async half of [IconLoader]. */
@Suppress("NOTHING_TO_INLINE")
inline fun IconLoader(value: AsyncIconLoader): IconLoader = value.unsafeCast<IconLoader>()

/** Wraps the sync half of [IconLoader]. */
@Suppress("NOTHING_TO_INLINE")
inline fun IconLoader(value: SyncIconLoader): IconLoader = value.unsafeCast<IconLoader>()

/**
 * A single icon in Iconify's JSON format.
 *
 * Upstream: `IconifyIcon` in `@mermaid-js/core` (`pipeline/icon-packs.d.ts`).
 */
external interface IconifyIcon {
    /** The SVG body of the icon, e.g. `<path d="..." />`. */
    var body: String

    /** Left edge of the icon's viewBox. Defaults to `0`. */
    var left: Double?

    /** Top edge of the icon's viewBox. Defaults to `0`. */
    var top: Double?

    /** Width of the icon's viewBox. Defaults to the set's [IconifyJSON.width]. */
    var width: Double?

    /** Height of the icon's viewBox. Defaults to the set's [IconifyJSON.height]. */
    var height: Double?

    /** Number of 90° rotations to apply. */
    var rotate: Double?

    /** Flips the icon horizontally. */
    var hFlip: Boolean?

    /** Flips the icon vertically. */
    var vFlip: Boolean?
}

/**
 * An alias of another icon, optionally overriding its dimensions and transformations.
 *
 * Upstream: `IconifyAlias` in `@mermaid-js/core` (`pipeline/icon-packs.d.ts`).
 */
external interface IconifyAlias {
    /** The aliased icon, by name without the prefix. */
    var parent: String

    /** Left edge of the viewBox, when the alias overrides it. */
    var left: Double?

    /** Top edge of the viewBox, when the alias overrides it. */
    var top: Double?

    /** Width of the viewBox, when the alias overrides it. */
    var width: Double?

    /** Height of the viewBox, when the alias overrides it. */
    var height: Double?

    /** Additional 90° rotations, merged with the parent icon's. */
    var rotate: Double?

    /** Flips horizontally, merged with the parent icon's. */
    var hFlip: Boolean?

    /** Flips vertically, merged with the parent icon's. */
    var vFlip: Boolean?
}

/**
 * An icon set in Iconify's JSON format.
 *
 * Upstream: `IconifyJSON` in `@mermaid-js/core` (`pipeline/icon-packs.d.ts`). Pack-wide
 * left/top/width/height are the defaults of its icons.
 */
external interface IconifyJSON {
    /** The prefix every icon of the set is addressed with. */
    var prefix: String

    /** The icons, keyed by name without the prefix. */
    var icons: Record<String, IconifyIcon>

    /** Aliases, keyed by alias name without the prefix. */
    var aliases: Record<String, IconifyAlias>?

    /** Default left edge of every icon's viewBox. */
    var left: Double?

    /** Default top edge of every icon's viewBox. */
    var top: Double?

    /** Default width of every icon's viewBox. */
    var width: Double?

    /** Default height of every icon's viewBox. */
    var height: Double?

    /** When the icon data was last modified, as a Unix timestamp in seconds. */
    var lastModified: Double?

    /** Icons the set references but does not contain. */
    var not_found: Array<String>?
}
