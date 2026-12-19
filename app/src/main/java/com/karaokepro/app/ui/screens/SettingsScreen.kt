package com.karaokepro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karaokepro.app.domain.player.ExternalDisplayState
import com.karaokepro.app.ui.theme.KaraokeColors

@Composable
fun SettingsScreen(
    totalSongCount: Int,
    includeQueueInBackup: Boolean,
    isBusy: Boolean,
    externalDisplayState: ExternalDisplayState,
    onToggleIncludeQueue: (Boolean) -> Unit,
    onExportBackupJson: () -> Unit,
    onRestoreBackupJson: () -> Unit,
    onExportSqliteDb: () -> Unit,
    onImportSqliteDb: () -> Unit,
    onExportSettings: () -> Unit,
    onImportSettings: () -> Unit,
    onToggleHdmi: (Boolean) -> Unit,
    onRefreshHdmi: () -> Unit,
    onRebuildSearchIndex: () -> Unit,
    onReclassifyUnidentified: () -> Unit
) {
    var showManualDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Configurações, Backup e Segurança",
            style = MaterialTheme.typography.headlineMedium,
            color = KaraokeColors.TextPrimary
        )
        Text(
            text = "Funcionamento 100% offline • Banco SQLite/Room local com $totalSongCount música(s)",
            style = MaterialTheme.typography.bodyMedium,
            color = KaraokeColors.TextSecondary
        )

        // 1. Backup & Restore Card
        Card(
            colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
            border = BorderStroke(1.dp, KaraokeColors.Gold.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Backup, contentDescription = null, tint = KaraokeColors.Gold)
                    Text("Backup Completo da Biblioteca", style = MaterialTheme.typography.titleMedium, color = KaraokeColors.TextPrimary)
                }
                Text(
                    text = "Preserva integralmente os números permanentes das músicas, a sequência de numeração, todas as categorias personalizadas e as configurações.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KaraokeColors.TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Preservar fila de espera no backup", color = KaraokeColors.TextPrimary, fontSize = 14.sp)
                    Switch(checked = includeQueueInBackup, onCheckedChange = onToggleIncludeQueue)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onExportBackupJson,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = KaraokeColors.Gold, contentColor = Color(0xFF1A1200)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Fazer Backup", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onRestoreBackupJson,
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, KaraokeColors.Cyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, tint = KaraokeColors.CyanLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Restaurar", color = KaraokeColors.CyanLight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Raw SQLite & Settings Card
        Card(
            colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
            border = BorderStroke(1.dp, KaraokeColors.Border),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Storage, contentDescription = null, tint = KaraokeColors.CyanLight)
                    Text("Banco de Dados SQLite e Configurações", style = MaterialTheme.typography.titleMedium, color = KaraokeColors.TextPrimary)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExportSqliteDb, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                        Text("Exportar .db", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onImportSqliteDb, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                        Text("Importar .db", fontSize = 12.sp)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExportSettings, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Exportar Config.", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onImportSettings, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                        Text("Importar Config.", fontSize = 12.sp)
                    }
                }
            }
        }

        // 3. Second Screen / HDMI TV Card
        Card(
            colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
            border = BorderStroke(1.dp, KaraokeColors.Cyan.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Tv, contentDescription = null, tint = KaraokeColors.CyanLight)
                    Text("Segunda Tela / TV via HDMI", style = MaterialTheme.typography.titleMedium, color = KaraokeColors.TextPrimary)
                }
                Text(
                    text = if (externalDisplayState.isDisplayConnected) {
                        "Conectada: ${externalDisplayState.displayName} (${if (externalDisplayState.isPresentationActive) "Ativa" else "Em pausa"})"
                    } else {
                        "Nenhuma TV ou projetor externo detectado. Conecte um adaptador USB-C/HDMI ou espelhamento de apresentação."
                    },
                    color = if (externalDisplayState.isDisplayConnected) KaraokeColors.Emerald else KaraokeColors.TextSecondary,
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Exibir vídeo do karaokê na TV automaticamente", color = KaraokeColors.TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Switch(checked = externalDisplayState.isEnabledByUser, onCheckedChange = onToggleHdmi)
                }
                OutlinedButton(onClick = onRefreshHdmi) {
                    Text("Verificar telas HDMI conectadas")
                }
            }
        }

        // 4. Library Maintenance & Manual
        Card(
            colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
            border = BorderStroke(1.dp, KaraokeColors.Border),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Sync, contentDescription = null, tint = KaraokeColors.TextPrimary)
                    Text("Manutenção e Ajuda", style = MaterialTheme.typography.titleMedium, color = KaraokeColors.TextPrimary)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onRebuildSearchIndex, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                        Text("Reindexar Busca", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onReclassifyUnidentified, enabled = !isBusy, modifier = Modifier.weight(1f)) {
                        Text("Classificar Pendentes", fontSize = 12.sp)
                    }
                }
                Button(
                    onClick = { showManualDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = KaraokeColors.SurfaceElevated, contentColor = KaraokeColors.TextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = KaraokeColors.GoldLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Abrir Manual Básico de Utilização")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            containerColor = KaraokeColors.Surface,
            title = { Text("Manual Rápido — Karaokê Pro", color = KaraokeColors.GoldLight) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = """
1. IMPORTAR MÚSICAS
• Vá em Biblioteca e clique em "Importar Pasta / SD" para carregar pastas completas (memória interna ou cartão SD), "Selecionar Arquivos" para arquivos individuais ou "Escanear Aparelho".
• Formatos aceitos: MP3, MP4, MKV, AVI, WAV, FLAC, M4A, WEBM e outros.
• Duplicadas são ignoradas automaticamente e cada música ganha um número exclusivo e permanente (001, 002, 003...).

2. ESCOLHER E FILA DE ESPERA
• Na tela Início, digite o número da música no teclado (ex.: 001) ou pesquise pelo nome/artista/ritmo sem precisar de acentos.
• Enquanto uma música toca, adicione quantas quiser à fila! Ao terminar a música atual, a próxima começa automaticamente.
• Na aba Fila, segure e arraste um item ou use as setas para mudar a ordem.

3. SEGUNDA TELA / TV VIA HDMI
• Conecte o tablet/celular à TV via cabo USB-C/HDMI.
• O vídeo do karaokê abre automaticamente em tela cheia na TV com o número em destaque e o aviso "A SEGUIR", deixando o aparelho livre para você operar a fila!

4. CATÁLOGO PARA IMPRESSÃO
• Na aba Catálogo, escolha PDF (A4 com modo econômico de 2 colunas e índice A–Z), Excel (.xlsx) ou CSV, ordene por número, nome ou ritmo e clique em "Gerar Catálogo".

5. BACKUP SEGURO
• Em Configurações, faça backup completo (JSON ou .db) preservando todos os números permanentes, categorias e fila.
                        """.trimIndent(),
                        color = KaraokeColors.TextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showManualDialog = false }) {
                    Text("Entendi")
                }
            }
        )
    }
}
