package id.pedjoeangsolo.multimortal

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private const val MUSE_URL = "https://muse.ai"
private const val PREFS_NAME = "multi_mortal_accounts"
private const val PREFS_ACCOUNTS = "labels"

data class MuseAccount(val id: Int, val label: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MultiMortalApp() }
    }
}

private fun loadAccounts(context: Context): List<MuseAccount> {
    val labels = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(PREFS_ACCOUNTS, "Akun Muse 1")
        .orEmpty().split("\n").filter { it.isNotBlank() }
    return labels.mapIndexed { index, label -> MuseAccount(index + 1, label) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiMortalApp() {
    val context = LocalContext.current
    var accounts by remember { mutableStateOf(loadAccounts(context)) }
    var selected by remember { mutableIntStateOf(accounts.firstOrNull()?.id ?: 1) }
    var showAdd by remember { mutableStateOf(false) }
    var newLabel by remember { mutableStateOf("") }
    var loginAccount by remember { mutableStateOf<MuseAccount?>(null) }

    LaunchedEffect(accounts) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(PREFS_ACCOUNTS, accounts.joinToString("\n") { it.label })
            .apply()
        if (accounts.none { it.id == selected }) selected = accounts.firstOrNull()?.id ?: 1
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(topBar = {
            TopAppBar(
                title = { Text("MULTI MORTAL") },
                actions = {
                    TextButton(onClick = { showAdd = true }, enabled = accounts.size < 19) {
                        Text("Tambah akun")
                    }
                }
            )
        }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Kelola akun Muse", style = MaterialTheme.typography.headlineSmall)
                    Text("${accounts.size}/19 akun tersimpan di perangkat")
                    Text(
                        "Pilih akun, lalu tekan Login Muse untuk membuka halaman resmi.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                items(accounts, key = { it.id }) { account ->
                    Card(
                        onClick = { selected = account.id },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(account.label, style = MaterialTheme.typography.titleMedium)
                                Text(if (selected == account.id) "Dipilih" else "Belum dipilih")
                            }
                            RadioButton(
                                selected = selected == account.id,
                                onClick = { selected = account.id }
                            )
                        }
                    }
                    if (selected == account.id) {
                        Button(
                            onClick = { loginAccount = account },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Login Muse untuk ${account.label}") }
                    }
                }
                item {
                    HorizontalDivider()
                    Text("Ruang diskusi Multi-Agent", style = MaterialTheme.typography.headlineSmall)
                    Text("Mode: Otomatis • Maksimal 5 balasan per putaran")
                    Text("Integrasi pengiriman pesan dan pembacaan balasan Muse belum tersedia.")
                }
            }
        }

        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("Tambah akun") },
                text = {
                    OutlinedTextField(
                        value = newLabel,
                        onValueChange = { newLabel = it },
                        label = { Text("Nama / label akun") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val label = newLabel.trim().replace("\n", " ")
                        if (label.isNotEmpty() && accounts.size < 19) {
                            val id = (accounts.maxOfOrNull { it.id } ?: 0) + 1
                            accounts = accounts + MuseAccount(id, label)
                            selected = id
                        }
                        newLabel = ""
                        showAdd = false
                    }) { Text("Simpan") }
                },
                dismissButton = {
                    TextButton(onClick = { showAdd = false }) { Text("Batal") }
                }
            )
        }

        loginAccount?.let { account ->
            MuseLoginDialog(
                account = account,
                onClose = { loginAccount = null }
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun MuseLoginDialog(account: MuseAccount, onClose: () -> Unit) {
    val context = LocalContext.current
    var pageTitle by remember { mutableStateOf("Memuat Muse…") }
    var webView by remember { mutableStateOf<WebView?>(null) }

    BackHandler(enabled = true) {
        val current = webView
        if (current?.canGoBack() == true) current.goBack() else onClose()
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(account.label, style = MaterialTheme.typography.titleMedium)
                        Text(pageTitle, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                    TextButton(onClick = { webView?.reload() }) { Text("Muat ulang") }
                    TextButton(onClick = onClose) { Text("Tutup") }
                }
                HorizontalDivider()
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadsImagesAutomatically = true
                            settings.javaScriptCanOpenWindowsAutomatically = false
                            settings.setSupportMultipleWindows(false)
                            settings.safeBrowsingEnabled = true
                            CookieManager.getInstance().setAcceptCookie(true)
                            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                            webChromeClient = object : WebChromeClient() {
                                override fun onReceivedTitle(view: WebView?, title: String?) {
                                    pageTitle = title?.take(80) ?: "Muse"
                                }
                            }
                            webViewClient = WebViewClient()
                            loadUrl(MUSE_URL)
                            webView = this
                        }
                    },
                    update = { webView = it }
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webView?.apply {
                stopLoading()
                destroy()
            }
            webView = null
        }
    }
}
