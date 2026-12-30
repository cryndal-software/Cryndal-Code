package com.celoext.runtime

import com.celoext.api.OcJson
import com.celoext.api.str
import com.celoext.data.Updater
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull

/** A release asset from GitHub, with the optional sha-256 GitHub reports in its `digest` field. */
internal data class GithubAsset(val name: String, val url: String, val digest: String?)

internal data class GithubRelease(val tag: String, val draft: Boolean, val prerelease: Boolean, val assets: List<GithubAsset>)

/** The OpenCode bundle that setup will install. [dynamic] is false for the pinned fallback. */
internal data class BundleRelease(val version: String, val assetName: String, val url: String, val sha256: String?, val dynamic: Boolean = false)

internal fun parseGithubReleases(json: String): List<GithubRelease> {
    val arr = runCatching { OcJson.parseToJsonElement(json) as? JsonArray }.getOrNull() ?: return emptyList()
    return arr.mapNotNull { e ->
        val o = e as? JsonObject ?: return@mapNotNull null
        val tag = o.str("tag_name") ?: return@mapNotNull null
        val assets = (o["assets"] as? JsonArray).orEmpty().mapNotNull { a ->
            val ao = a as? JsonObject ?: return@mapNotNull null
            val name = ao.str("name") ?: return@mapNotNull null
            val url = ao.str("browser_download_url") ?: return@mapNotNull null
            GithubAsset(name, url, ao.str("digest"))
        }
        GithubRelease(
            tag = tag,
            draft = (o["draft"] as? JsonPrimitive)?.booleanOrNull ?: false,
            prerelease = (o["prerelease"] as? JsonPrimitive)?.booleanOrNull ?: false,
            assets = assets,
        )
    }
}

/**
 * Picks the Android arm64 bundle from a release. The asset name changed once already
 * (`opencode-<v>-android-aarch64-bundle.tar.gz` became `opencode-<v>-android-aarch64.tar.gz`),
 * so match the platform pattern instead of one exact filename, preferring the bundle suffix.
 */
internal fun pickBundleAsset(assets: List<GithubAsset>, version: String): GithubAsset? {
    val ver = version.trimStart('v').lowercase()
    return assets.filter {
        val n = it.name.lowercase()
        n.endsWith(".tar.gz") && n.contains("android-aarch64") && !n.contains("x86_64")
    }.sortedWith(
        compareByDescending<GithubAsset> { it.name.lowercase().contains("bundle") }
            .thenByDescending { it.name.lowercase().contains(ver) }
            .thenBy { it.name },
    ).firstOrNull()
}

/** Parses `SHA256SUMS` lines: "<64 hex>  <filename>" (the filename may be prefixed with `*` or `./`). */
internal fun parseSha256Sums(text: String): Map<String, String> {
    val out = HashMap<String, String>()
    for (line in text.lineSequence()) {
        val parts = line.trim().split(Regex("\\s+"))
        if (parts.size < 2) continue
        val sha = parts[0].lowercase()
        if (sha.length != 64 || !sha.all { it in "0123456789abcdef" }) continue
        val name = parts[1].removePrefix("*").substringAfterLast('/')
        if (name.isNotEmpty()) out[name] = sha
    }
    return out
}

/** Newest published release that ships an Android arm64 bundle. Drafts and prereleases are skipped. */
internal fun chooseLatestRelease(releases: List<GithubRelease>): Pair<GithubRelease, GithubAsset>? =
    releases.filter { !it.draft && !it.prerelease }
        .sortedWith { a, b -> Updater.compare(b.tag, a.tag) }
        .firstNotNullOfOrNull { r -> pickBundleAsset(r.assets, r.tag)?.let { r to it } }

/**
 * Resolves the bundle to install at setup time. The latest release is looked up live so a fresh
 * install keeps working when packages change names or newer builds are published. Any lookup or
 * checksum problem falls back to the version pinned in the app, never to an unverified download.
 */
internal fun resolveBundle(pinnedVersion: String, pinnedSha: String, pinnedUrl: (String) -> String): BundleRelease {
    val pinned = BundleRelease(
        version = pinnedVersion,
        assetName = "opencode-$pinnedVersion-android-aarch64-bundle.tar.gz",
        url = pinnedUrl(pinnedVersion),
        sha256 = pinnedSha,
    )
    val api = runCatching {
        Downloader.getText("https://api.github.com/repos/${RuntimeController.OCT_REPO}/releases?per_page=10", "application/vnd.github+json")
    }.getOrNull() ?: return pinned
    val (release, asset) = chooseLatestRelease(parseGithubReleases(api)) ?: return pinned
    val version = release.tag.removePrefix("v").trim()
    if (version.isBlank()) return pinned
    val digest = asset.digest?.takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:")?.lowercase()?.takeIf { it.length == 64 }
    val sha = digest ?: run {
        val sums = release.assets.firstOrNull { it.name == "SHA256SUMS" } ?: return pinned
        runCatching { parseSha256Sums(Downloader.getText(sums.url))[asset.name] }.getOrNull()
    } ?: return pinned
    return BundleRelease(version, asset.name, asset.url, sha, dynamic = true)
}
