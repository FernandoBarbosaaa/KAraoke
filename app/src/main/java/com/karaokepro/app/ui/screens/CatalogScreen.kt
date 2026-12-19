package com.karaokepro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.karaokepro.app.data.local.model.CategoryWithCount
import com.karaokepro.app.domain.export.CatalogExportConfig
import com.karaokepro.app.domain.export.CatalogFormat
import com.karaokepro.app.domain.export.CatalogSortMode
import com.karaokepro.app.ui.theme.KaraokeColors
import com.karaokepro.app.ui.viewmodel.CatalogUiState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogScreen(
    state: CatalogUiState,
    totalSongCount: Int,
    categories: List<CategoryWithCount>,
    onUpdateConfig: ((CatalogExportConfig) -> CatalogExportConfig) -> Unit,
    onGenerateInternal: () -> Unit,
    onSaveToExternalFile: (CatalogFormat) -> Unit,
    onOpenFile: (File) -> Unit,
    onShareFile: (File) -> Unit,
    onDeleteFile: (File) -> Unit
) {
    val config = state.config
    val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Catálogo para Impressão",
            style = MaterialTheme.typography.headlineMedium,
            color = KaraokeColors.TextPrimary
        )
        Text(
            text = "Gere catálogos profissionais em PDF (A4 econômico), Excel (.xlsx) e CSV com numeração em destaque e índice alfabético.",
            style = MaterialTheme.typography.bodyMedium,
            color = KaraokeColors.TextSecondary
        )

        // Configuration Card
        Card(
            colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
            border = BorderStroke(1.dp, KaraokeColors.Border),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = config.titleHeader,
                    onValueChange = { txt -> onUpdateConfig { it.copy(titleHeader = txt) } },
                    label = { Text("Título do cabeçalho do catálogo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("1. Formato de exportação", style = MaterialTheme.typography.labelLarge, color = KaraokeColors.GoldLight)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CatalogFormat.entries.forEach { fmt ->
                            FilterChip(
                                selected = config.format == fmt,
                                onClick = { onUpdateConfig { it.copy(format = fmt) } },
                                label = { Text(fmt.label) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("2. Organização / Ordenação", style = MaterialTheme.typography.labelLarge, color = KaraokeColors.CyanLight)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CatalogSortMode.entries.forEach { sort ->
                            FilterChip(
                                selected = config.sortMode == sort,
                                onClick = { onUpdateConfig { it.copy(sortMode = sort) } },
                                label = { Text(sort.label) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("3. Abrangência (Completo ou Ritmo específico)", style = MaterialTheme.typography.labelLarge, color = KaraokeColors.TextPrimary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = config.categoryId == null,
                            onClick = { onUpdateConfig { it.copy(categoryId = null, categoryName = null) } },
                            label = { Text("Catálogo Completo ($totalSongCount)") }
                        )
                        categories.filter { it.songCount > 0 }.forEach { cat ->
                            FilterChip(
                                selected = config.categoryId == cat.category.id,
                                onClick = {
                                    onUpdateConfig {
                                        it.copy(categoryId = cat.category.id, categoryName = cat.category.name)
                                    }
                                },
                                label = { Text("${cat.category.name} (${cat.songCount})", fontSize = 12.sp) }
                            )
                        }
                    }
                }

                if (config.format == CatalogFormat.PDF) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Incluir índice alfabético (A–Z)", color = KaraokeColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Adiciona página inicial com resumo alfabético e por ritmos", color = KaraokeColors.TextSecondary, fontSize = 12.sp)
                        }
                        Switch(
                            checked = config.includeAlphabeticalIndex,
                            onCheckedChange = { checked -> onUpdateConfig { it.copy(includeAlphabeticalIndex = checked) } }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Layout econômico para impressão (2 colunas)", color = KaraokeColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Comporta ~90 músicas por folha A4, reduzindo consumo de papel e tinta", color = KaraokeColors.TextSecondary, fontSize = 12.sp)
                        }
                        Switch(
                            checked = config.economicalLayout,
                            onCheckedChange = { checked -> onUpdateConfig { it.copy(economicalLayout = checked) } }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onGenerateInternal,
                        enabled = !state.isExporting,
                        colors = ButtonDefaults.buttonColors(containerColor = KaraokeColors.Gold, contentColor = Color(0xFF1A1200)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.3f).height(48.dp)
                    ) {
                        if (state.isExporting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color(0xFF1A1200))
                        } else {
                            Icon(Icons.Default.Print, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GERAR CATÁLOGO", fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    OutlinedButton(
                        onClick = { onSaveToExternalFile(config.format) },
                        enabled = !state.isExporting,
                        border = BorderStroke(1.dp, KaraokeColors.Cyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = KaraokeColors.CyanLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salvar em...", color = KaraokeColors.CyanLight, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Generated Catalogs List
        Text(
            text = "Catálogos Gerados (${state.generatedFiles.size})",
            style = MaterialTheme.typography.titleMedium,
            color = KaraokeColors.TextPrimary
        )

        if (state.generatedFiles.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
                border = BorderStroke(1.dp, KaraokeColors.Border),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Nenhum catálogo gerado ainda. Clique em \"GERAR CATÁLOGO\" acima para criar o PDF, Excel ou CSV.",
                    color = KaraokeColors.TextMuted,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            state.generatedFiles.forEach { file ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = KaraokeColors.Surface),
                    border = BorderStroke(1.dp, KaraokeColors.Border),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = when (file.extension.lowercase()) {
                                "pdf" -> KaraokeColors.Rose
                                "xlsx" -> KaraokeColors.Emerald
                                else -> KaraokeColors.CyanLight
                            },
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = file.name,
                                color = KaraokeColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${(file.length() / 1024).coerceAtLeast(1)} KB  •  ${dateFmt.format(Date(file.lastModified()))}",
                                color = KaraokeColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { onOpenFile(file) }) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Abrir", tint = KaraokeColors.GoldLight)
                        }
                        IconButton(onClick = { onShareFile(file) }) {
                            Icon(Icons.Default.Share, contentDescription = "Compartilhar", tint = KaraokeColors.CyanLight)
                        }
                        IconButton(onClick = { onDeleteFile(file) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = KaraokeColors.Rose)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
