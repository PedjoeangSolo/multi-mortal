package id.pedjoeangsolo.multimortal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class MuseAccount(val id: Int, val label: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MultiMortalApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiMortalApp() {
    var accounts by remember { mutableStateOf(listOf(MuseAccount(1, "Akun Muse 1"))) }
    var selected by remember { mutableIntStateOf(1) }
    var showAdd by remember { mutableStateOf(false) }
    var newLabel by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(topBar = {
            TopAppBar(title = { Text("MULTI MORTAL") }, actions = {
                TextButton(onClick = { showAdd = true }, enabled = accounts.size < 19) { Text("Tambah akun") }
            })
        }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Kelola akun Muse", style = MaterialTheme.typography.headlineSmall)
                    Text("${accounts.size}/19 akun tersimpan di daftar lokal")
                }
                items(accounts) { account ->
                    Card(onClick = { selected = account.id }, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(account.label, style = MaterialTheme.typography.titleMedium)
                                Text(if (selected == account.id) "Dipilih" else "Belum dipilih")
                            }
                            RadioButton(selected == account.id, onClick = { selected = account.id })
                        }
                    }
                }
                item {
                    HorizontalDivider()
                    Text("Ruang diskusi Multi-Agent", style = MaterialTheme.typography.headlineSmall)
                    Text("Mode: Otomatis • Maksimal 5 balasan per putaran")
                    Text("Diskusi bebas dan mention Agent dirancang untuk tahap integrasi berikutnya.")
                    Text("Status: UI prototipe — belum terhubung ke layanan Muse.")
                }
            }
        }
        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("Tambah akun") },
                text = {
                    OutlinedTextField(value = newLabel, onValueChange = { newLabel = it },
                        label = { Text("Label akun") }, singleLine = true)
                },
                confirmButton = {
                    TextButton(onClick = {
                        val label = newLabel.trim()
                        if (label.isNotEmpty() && accounts.size < 19) {
                            val id = (accounts.maxOfOrNull { it.id } ?: 0) + 1
                            accounts = accounts + MuseAccount(id, label)
                        }
                        newLabel = ""
                        showAdd = false
                    }) { Text("Simpan") }
                },
                dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Batal") } }
            )
        }
    }
}
