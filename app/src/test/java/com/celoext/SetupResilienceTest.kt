package com.celoext

import com.celoext.runtime.GithubAsset
import com.celoext.runtime.GithubRelease
import com.celoext.runtime.TermuxPkg
import com.celoext.runtime.chooseLatestRelease
import com.celoext.runtime.parseGithubReleases
import com.celoext.runtime.parseSha256Sums
import com.celoext.runtime.pickBundleAsset
import com.celoext.runtime.termuxInstallOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Setup must survive packages being renamed or replaced after the app was built: dependencies
 * come from the live Termux index and the OpenCode bundle is picked by platform pattern.
 */
class SetupResilienceTest {
    @Test fun dependenciesComeBeforeTheirDependents() {
        val index = mapOf(
            "bun" to TermuxPkg("bun", "1.5.0", "p/bun.deb", "a", listOf("libicu")),
            "libicu" to TermuxPkg("libicu", "79.1", "p/libicu.deb", "b", listOf("libc++")),
            "libc++" to TermuxPkg("libc++", "30", "p/libcxx.deb", "c"),
            "ripgrep" to TermuxPkg("ripgrep", "16.0.0", "p/rg.deb", "d", listOf("pcre2")),
            "pcre2" to TermuxPkg("pcre2", "10.50", "p/pcre2.deb", "e"),
        )
        val order = termuxInstallOrder(index, listOf("bun", "ripgrep"))
        assertEquals(listOf("libc++", "libicu", "bun", "pcre2", "ripgrep"), order)
    }

    @Test fun cyclesAndMissingPackagesDoNotLoopForever() {
        val index = mapOf(
            "a" to TermuxPkg("a", "1", "p/a.deb", "a", listOf("b", "ghost")),
            "b" to TermuxPkg("b", "1", "p/b.deb", "b", listOf("a")),
        )
        val order = termuxInstallOrder(index, listOf("a", "not-in-index"))
        assertEquals(listOf("b", "a", "not-in-index"), order)
    }

    @Test fun newAssetNameWithoutBundleSuffixIsFound() {
        val assets = listOf(
            GithubAsset("opencode-2.6.7-android-x86_64.tar.gz", "u1", null),
            GithubAsset("opencode-2.6.7-android-aarch64.tar.gz", "u2", null),
            GithubAsset("opencode_2.6.7-1_aarch64.deb", "u3", null),
        )
        assertEquals("u2", pickBundleAsset(assets, "v2.6.7")?.url)
    }

    @Test fun bundleSuffixedAssetWinsWhenBothNamesExist() {
        val assets = listOf(
            GithubAsset("opencode-2.2.7-android-aarch64.tar.gz", "plain", null),
            GithubAsset("opencode-2.2.7-android-aarch64-bundle.tar.gz", "bundle", null),
        )
        assertEquals("bundle", pickBundleAsset(assets, "v2.2.7")?.url)
    }

    @Test fun noAndroidArm64AssetMeansNoPick() {
        val assets = listOf(GithubAsset("opencode-2.6.7-linux-x64.tar.gz", "u", null))
        assertNull(pickBundleAsset(assets, "v2.6.7"))
    }

    @Test fun latestStableReleaseIsChosen() {
        val json = """
            [
              {"tag_name":"v2.6.7","draft":false,"prerelease":false,"assets":[
                {"name":"opencode-2.6.7-android-aarch64.tar.gz","browser_download_url":"u267","digest":"sha256:${"a".repeat(64)}"}
              ]},
              {"tag_name":"v2.7.0","draft":false,"prerelease":true,"assets":[
                {"name":"opencode-2.7.0-android-aarch64.tar.gz","browser_download_url":"u270","digest":null}
              ]},
              {"tag_name":"v2.6.4","draft":false,"prerelease":false,"assets":[
                {"name":"opencode-2.6.4-android-aarch64-bundle.tar.gz","browser_download_url":"u264","digest":null}
              ]}
            ]
        """.trimIndent()
        val pick = chooseLatestRelease(parseGithubReleases(json))!!
        assertEquals("v2.6.7", pick.first.tag)
        assertEquals("u267", pick.second.url)
    }

    @Test fun sha256SumsParsesPlainAndStarredNames() {
        val sha1 = "1".repeat(64)
        val sha2 = "2".repeat(64)
        val sums = parseSha256Sums("$sha1  opencode-2.6.7-android-aarch64.tar.gz\n$sha2 *./opencode-termux.gpg\nnot-a-line")
        assertEquals(sha1, sums["opencode-2.6.7-android-aarch64.tar.gz"])
        assertEquals(sha2, sums["opencode-termux.gpg"])
        assertEquals(2, sums.size)
    }
}
