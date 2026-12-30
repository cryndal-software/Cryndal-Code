package com.celoext.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.celoext.Graph
import com.celoext.api.AllProvider
import com.celoext.api.AuthMethod
import com.celoext.api.str
import com.celoext.data.CustomProviders
import com.celoext.runtime.RuntimeState
import com.celoext.ui.Nav
import com.celoext.ui.components.Chip
import com.celoext.ui.components.IconBtn
import com.celoext.ui.components.OcDialog
import com.celoext.ui.components.OcSheet
import com.celoext.ui.components.OcTextField
import com.celoext.ui.components.Pill
import com.celoext.ui.components.SectionLabel
import com.celoext.ui.components.SettingsGroup
import com.celoext.ui.components.SettingsRow
import com.celoext.ui.components.SmallButton
import com.celoext.ui.components.Spinner
import com.celoext.ui.components.TopBar
import com.celoext.ui.components.Txt
import com.celoext.ui.theme.Ic
import com.celoext.ui.theme.Oc
import com.celoext.ui.theme.screenBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Curated built-in server providers shown first; every other server provider follows. */
private val curatedServerProviders = listOf("opencode", "opencode-go", "google")

private fun serverUp(): Boolean = Graph.devices.isRemote || Graph.runtime.state.value is RuntimeState.Running

@Composable
fun ProvidersScreen(nav: Nav) {
    val c = Oc.c
    val scope = rememberCoroutineScope()
    val connected by Graph.catalog.providers.collectAsState()
    var all by remember { mutableStateOf<List<AllProvider>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var connect by remember { mutableStateOf<AllProvider?>(null) }
    var disconnect by remember { mutableStateOf<String?>(null) }
    var customSheet by remember { mutableStateOf<CustomProviders.Preset?>(null) }
    var query by remember { mutableStateOf("") }

    suspend fun load() { all = runCatching { Graph.api.allProviders().all }.getOrDefault(emptyList()); loading = false }
    LaunchedEffect(Unit) { load() }

    val rt by Graph.runtime.state.collectAsState()
    LaunchedEffect(rt) {
        if (rt !is RuntimeState.Running) return@LaunchedEffect
        var tries = 0
        while (all.isEmpty() && tries < 5) { delay(600); load(); tries++ }
    }
    val serverDown = !serverUp()

    val connectedIds = connected.map { it.id }.toSet()
    val xiangphi = CustomProviders.XIANGPHI
    val dkey = CustomProviders.DKEY
    val zrouter = CustomProviders.ZROUTER
    val mavy = CustomProviders.MAVY

    val serverAvailable = buildList {
        curatedServerProviders.forEach { id ->
            if (id !in connectedIds) {
                add(all.firstOrNull { it.id == id } ?: AllProvider(
                    id = id,
                    name = when (id) {
                        "opencode" -> "OpenCode"
                        "opencode-go" -> "OpenCode Go"
                        "google" -> "Google"
                        else -> id
                    },
                ))
            }
        }
        all.filter { it.id !in connectedIds && it.id !in curatedServerProviders }
            .sortedBy { it.name.lowercase() }
            .forEach { add(it) }
    }
    val q = query.trim()
    fun matches(name: String, id: String) = q.isBlank() || name.contains(q, true) || id.contains(q, true)
    val visibleServer = serverAvailable.filter { matches(it.name.ifBlank { it.id }, it.id) }
    val visibleCustom = listOf(xiangphi, dkey, zrouter, mavy)
        .filter { it.id !in connectedIds && matches(it.name, it.id) }

    Column(Modifier.fillMaxSize().screenBackdrop("ProvidersScreen1")) {
        TopBar("Providers", left = { IconBtn(Ic.Back, { nav.pop() }) })
        LazyColumn(Modifier.weight(1f).navigationBarsPadding(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 32.dp)) {
            item {
                OcTextField(
                    query, { query = it },
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = "Search providers",
                )
            }
            item { SectionLabel("Connected") }
            item {
                if (connected.isEmpty()) Txt("Nothing connected yet", Modifier.padding(horizontal = 20.dp), size = 16.sp, color = c.textDim)
                else SettingsGroup {
                    connected.forEach { p ->
                        SettingsRow(p.name.ifBlank { p.id }, subtitle = "${p.models.size} models", icon = Ic.Key, trailing = {
                            if (p.id == "opencode-go") Chip("Go", color = c.bg, bg = c.text)
                            SmallButton("Disconnect", { disconnect = p.id }, danger = true)
                        })
                    }
                }
            }
            item { SectionLabel("Providers") }
            if (loading) item { Box(Modifier.fillMaxWidth().padding(24.dp)) { Spinner(26.dp) } }
            if (!loading && all.isEmpty() && serverDown) item {
                Txt(
                    "The local server is not running yet. Start it in Settings → OpenCode → Local server, then come back.",
                    Modifier.padding(horizontal = 20.dp, vertical = 6.dp), size = 15.sp, color = c.textDim, lineHeight = 21.sp,
                )
            }
            if (!loading && visibleServer.isEmpty() && visibleCustom.isEmpty() && (q.isNotBlank() || !serverDown)) item {
                Txt(
                    if (q.isNotBlank()) "No providers match \"$q\"." else "No more providers to connect.",
                    Modifier.padding(horizontal = 20.dp, vertical = 12.dp), size = 15.sp, color = c.textDim,
                )
            }
            if (visibleServer.isNotEmpty() || visibleCustom.isNotEmpty()) item {
                SettingsGroup {
                    visibleServer.forEach { p ->
                        SettingsRow(p.name.ifBlank { p.id }, subtitle = p.id, icon = Ic.Plus, chevron = true, onClick = { connect = p })
                    }
                    visibleCustom.forEach { preset ->
                        val subtitle = when (preset.id) {
                            xiangphi.id -> "api.xingchiapi.com · ${preset.explicitModels.size} GPT models"
                            dkey.id -> "dkey.my.id · ${preset.explicitModels.size} models"
                            zrouter.id -> "api.zrouter.dev · OpenAI-compatible"
                            else -> "bansos.mavy.me · OpenAI-compatible"
                        }
                        val icon = if (preset.id == dkey.id) Ic.Key else if (preset.id == zrouter.id) Ic.Router else Ic.Sparkle
                        SettingsRow(preset.name, subtitle = subtitle, icon = icon, chevron = true, onClick = { customSheet = preset })
                    }
                }
            }
        }
    }

    connect?.let { p ->
        ConnectSheet(p, onDone = { connect = null; scope.launch { load() } })
    }
    customSheet?.let { preset ->
        CustomPresetSheet(preset, onDone = { customSheet = null; scope.launch { load() } })
    }
    disconnect?.let { id ->
        OcDialog("Disconnect $id?", { disconnect = null }, "Disconnect", {
            disconnect = null
            scope.launch {
                runCatching { Graph.api.removeProvider(id) }
                Graph.catalog.refresh(); load()
            }
        }, danger = true) { Txt("Stored credentials for this provider are removed from the phone.", size = 16.sp, color = Oc.c.textDim) }
    }
}

@Composable
private fun CustomPresetSheet(p: CustomProviders.Preset, onDone: () -> Unit) {
    val c = Oc.c
    val scope = rememberCoroutineScope()
    var key by remember(p.id) { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    OcSheet(onDone, p.name, skipHalf = false) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Txt("Gateway: ${p.baseUrl}" + if (p.explicitModels.isEmpty()) " (models are fetched from /models)" else " (${p.explicitModels.size} models)", size = 14.sp, color = c.textDim)
            Txt("API key", size = 16.sp, color = c.textDim)
            OcTextField(key, { key = it }, placeholder = "Paste API key", password = true, mono = true)
            Pill(if (busy) "Connecting…" else "Connect", {
                busy = true; error = null
                scope.launch {
                    runCatching { CustomProviders.connect(p, key) }.onSuccess { r ->
                        Graph.chats.toasts.tryEmit("${p.name} connected (${r.count} models)")
                        onDone()
                    }.onFailure { e ->
                        error = if (serverUp()) e.message else "Local server is not running yet."
                    }
                    busy = false
                }
            }, enabled = key.isNotBlank() && !busy, modifier = Modifier.fillMaxWidth())
            error?.let { Txt(it, size = 15.sp, color = c.danger) }
        }
    }
}

@Composable
private fun ConnectSheet(p: AllProvider, onDone: () -> Unit) {
    val c = Oc.c
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var methods by remember { mutableStateOf<List<AuthMethod>?>(null) }
    var key by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var oauthIndex by remember { mutableStateOf<Int?>(null) }
    var oauthHint by remember { mutableStateOf<String?>(null) }
    var oauthMode by remember { mutableStateOf("code") }
    var code by remember { mutableStateOf("") }

    LaunchedEffect(p.id) {
        methods = runCatching { Graph.api.providerAuthMethods()[p.id] }.getOrNull().orEmpty().ifEmpty { listOf(AuthMethod("key", "API key")) }
    }

    fun finish() { scope.launch { runCatching { Graph.api.disposeAll() }; Graph.catalog.awaitProvider(p.id); Graph.chats.toasts.tryEmit("${p.name} connected"); onDone() } }

    OcSheet(onDone, p.name.ifBlank { p.id }, skipHalf = false) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (methods == null) Box(Modifier.fillMaxWidth().padding(24.dp)) { Spinner(26.dp) }
            methods?.forEachIndexed { i, m ->
                if (m.type == "key" || m.type == "api") {
                    Txt(m.label.ifBlank { "API key" }, size = 16.sp, color = c.textDim)
                    OcTextField(key, { key = it }, placeholder = "Paste key", password = true, mono = true)
                    if (p.id == "opencode-go" || p.id == "opencode") {
                        Txt("Get a key at opencode.ai/console.", size = 14.sp, color = c.textDim)
                        SmallButton("Open console", { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://opencode.ai/console")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) })
                    }
                    Pill(if (busy) "Connecting…" else "Connect", {
                        busy = true; error = null
                        scope.launch {
                            runCatching { Graph.api.setApiKey(p.id, key.trim()) }.onSuccess { finish() }.onFailure { e ->
                                error = if (serverUp()) e.message else "Local server is not running yet."
                            }
                            busy = false
                        }
                    }, enabled = key.isNotBlank() && !busy, modifier = Modifier.fillMaxWidth())
                } else {
                    Pill(m.label.ifBlank { "Sign in" }, {
                        busy = true; error = null
                        scope.launch {
                            runCatching { Graph.api.oauthAuthorize(p.id, i) }.onSuccess { r ->
                                oauthIndex = i
                                oauthMode = r.str("method") ?: "code"
                                oauthHint = r.str("instructions")
                                r.str("url")?.let { u -> ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                                if (oauthMode == "auto") {
                                    runCatching { Graph.api.oauthCallback(p.id, i, null) }.onSuccess { finish() }.onFailure { error = it.message }
                                }
                            }.onFailure { error = it.message }
                            busy = false
                        }
                    }, filled = false, modifier = Modifier.fillMaxWidth(), enabled = !busy)
                }
            }
            oauthHint?.let { Txt(it, size = 15.sp, color = c.textDim) }
            if (oauthIndex != null && oauthMode == "code") {
                OcTextField(code, { code = it }, placeholder = "Paste the code from the browser", mono = true)
                Pill("Complete sign-in", {
                    busy = true
                    scope.launch {
                        runCatching { Graph.api.oauthCallback(p.id, oauthIndex!!, code.trim()) }.onSuccess { finish() }.onFailure { error = it.message }
                        busy = false
                    }
                }, enabled = code.isNotBlank() && !busy, modifier = Modifier.fillMaxWidth())
            }
            error?.let { Txt(it, size = 15.sp, color = c.danger) }
        }
    }
}

