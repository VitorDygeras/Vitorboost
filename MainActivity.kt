package com.vitor.boost

import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {
    private val ready = mutableStateOf(false)
    private val binderL = Shizuku.OnBinderReceivedListener { refresh() }
    private val deadL = Shizuku.OnBinderDeadListener { refresh() }
    private val permL = Shizuku.OnRequestPermissionResultListener { _, _ -> refresh() }

    private fun refresh() = runOnUiThread { ready.value = Shell.ready() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("vb", 0)
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            prefs.edit().putString("crash", Log.getStackTraceString(e)).commit()
            android.os.Process.killProcess(android.os.Process.myPid())
        }
        val crash = prefs.getString("crash", null)
        if (crash != null) {
            prefs.edit().remove("crash").commit()
            val tv = TextView(this).apply {
                text = "ERRO (tire print e mande):\n\n" + crash
                setTextIsSelectable(true); textSize = 11f; setPadding(24, 64, 24, 24)
            }
            setContentView(ScrollView(this).apply { addView(tv) })
            return
        }
        try {
            Shizuku.addBinderReceivedListenerSticky(binderL)
            Shizuku.addBinderDeadListener(deadL)
            Shizuku.addRequestPermissionResultListener(permL)
        } catch (_: Throwable) {}
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                App(ready.value, prefs,
                    onAsk = { try { Shizuku.requestPermission(1) } catch (_: Throwable) {} },
                    onOpen = {
                        packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
                            ?.let { startActivity(it) }
                    })
            }
        }
    }

    override fun onResume() { super.onResume(); refresh() }

    override fun onDestroy() {
        try {
            Shizuku.removeBinderReceivedListener(binderL)
            Shizuku.removeBinderDeadListener(deadL)
            Shizuku.removeRequestPermissionResultListener(permL)
        } catch (_: Throwable) {}
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(ready: Boolean, prefs: SharedPreferences, onAsk: () -> Unit, onOpen: () -> Unit) {
    val scope = rememberCoroutineScope()
    var log by remember { mutableStateOf("Pronto.") }
    var tab by remember { mutableIntStateOf(0) }
    val states = remember {
        mutableStateMapOf<String, Boolean>().apply { TWEAKS.forEach { put(it.id, prefs.getBoolean(it.id, false)) } }
    }
    val tabs = TABS + "Jogo"

    fun exec(cmd: String, done: (() -> Unit)? = null) {
        scope.launch {
            log = "Executando..."
            val r = withContext(Dispatchers.IO) { Shell.run(cmd) }
            log = if (r.isEmpty()) "OK" else r
            done?.invoke()
        }
    }
    fun setT(list: List<Tweak>, v: Boolean) {
        val cmd = list.filter { it.off != null }.joinToString("; ") { if (v) it.on else it.off!! }
        if (cmd.isEmpty()) return
        exec(cmd) {
            list.filter { it.off != null }.forEach { states[it.id] = v; prefs.edit().putBoolean(it.id, v).apply() }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Vitor Boost") }) },
        bottomBar = { Surface(tonalElevation = 3.dp) {
            Text(log, maxLines = 4, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(12.dp))
        } }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            if (!ready) {
                Card(Modifier.padding(16.dp).fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Shizuku não está ativo", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFF6B6B))
                        Text("1. Instale e abra o Shizuku.\n2. Inicie ele (Depuração sem fio ou ADB).\n3. Volte aqui e conceda a permissão.")
                        Button(onClick = onOpen) { Text("Abrir Shizuku") }
                        Button(onClick = onAsk) { Text("Conceder permissão") }
                    }
                }
            } else {
                ScrollableTabRow(selectedTabIndex = tab, edgePadding = 8.dp) {
                    tabs.forEachIndexed { i, t -> Tab(tab == i, { tab = i }, text = { Text(t) }) }
                }
                if (tab < TABS.size) {
                    val list = TWEAKS.filter { it.tab == TABS[tab] }
                    Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { setT(list.filter { !it.warn }, true) }) { Text("Ativar seguros") }
                        OutlinedButton(onClick = { setT(list, false) }) { Text("Desativar") }
                    }
                    OutlinedButton(
                        onClick = { exec(TWEAKS.filter { states[it.id] == true && it.off != null }.joinToString("; ") { it.on }.ifEmpty { "echo nada ativo" }) },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) { Text("Reaplicar ativos (após reiniciar)") }
                    LazyColumn(contentPadding = PaddingValues(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(list) { t ->
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(t.title + if (t.warn) "  ⚠" else "", style = MaterialTheme.typography.titleSmall)
                                        Text(t.desc, fontSize = 12.sp)
                                    }
                                    if (t.off == null) Button(onClick = { exec(t.on) }) { Text("Executar") }
                                    else Switch(states[t.id] == true, { setT(listOf(t), it) })
                                }
                            }
                        }
                    }
                } else GameTab(::exec)
            }
        }
    }
}

@Composable
fun GameTab(exec: (String, (() -> Unit)?) -> Unit) {
    var pkg by remember { mutableStateOf("") }
    var pkgs by remember { mutableStateOf(listOf<String>()) }
    LaunchedEffect(Unit) {
        pkgs = withContext(Dispatchers.IO) {
            Shell.run("pm list packages -3").lines().map { it.removePrefix("package:").trim() }.filter { it.isNotBlank() }.sorted()
        }
    }
    val matches = if (pkg.length >= 2 && pkg !in pkgs) pkgs.filter { it.contains(pkg, true) }.take(4) else emptyList()
    LazyColumn(contentPadding = PaddingValues(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            OutlinedTextField(pkg, { pkg = it.trim() }, label = { Text("Pacote do jogo (ex: com.dts.freefireth)") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            matches.forEach { m -> TextButton(onClick = { pkg = m }) { Text(m, fontSize = 12.sp) } }
        }
        items(GAME_ACTIONS) { (name, cmd) ->
            Button(onClick = { if (pkg.isNotBlank()) exec(cmd.replace("%p", pkg), null) },
                enabled = pkg.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text(name) }
        }
    }
}
