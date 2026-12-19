package com.karaokepro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.karaokepro.app.data.local.dao.SongDao
import com.karaokepro.app.data.local.entity.SongEntity
import com.karaokepro.app.data.local.model.CategoryWithCount
import com.karaokepro.app.data.local.model.SongWithCategories
import com.karaokepro.app.domain.importer.ImportProgress
import com.karaokepro.app.ui.components.EditSongDialog
import com.karaokepro.app.ui.components.ImportProgressBanner
import com.karaokepro.app.ui.components.SongRowCard
import com.karaokepro.app.ui.theme.KaraokeColors
import com.karaokepro.app.ui.viewmodel.LibraryFilterState

@Composable
fun LibraryScreen(
    songs: List<SongWithCategories>,
    totalSongCount: Int,
    categories: List<CategoryWithCount>,
    filter: LibraryFilterState,
    importProgress: ImportProgress,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (Long?) -> Unit,
    onSelectMediaType: (String?) -> Unit,
    onSelectSort: (SongDao.Companion.SortOrder) -> Unit,
    onLoadMore: () -> Unit,
    onImportFilesClick: () -> Unit,
    onImportFolderClick: () -> Unit,
    onScanDeviceClick: () -> Unit,
    onCancelImport: () -> Unit,
    onEnqueue: (SongWithCategories) -> Unit,
    onPlayNow: (SongWithCategories) -> Unit,
    onUpdateSong: (Long, String, String, String, Int?, List<Long>) -> Unit,
    onDeleteSong: (Long) -> Unit,
    onCreateCategory: (String, String) -> Unit
) {
    var editingSong by remember { mutableStateOf<SongWithCategories?>(null) }
    var deletingSong by remember { mutableStateOf<SongWithCategories?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header + Import Action Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Biblioteca de Músicas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = KaraokeColors.TextPrimary
                )
                Text(
                    text = "Mostrando ${songs.size} de $totalSongCount músicas cadastradas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KaraokeColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Import Buttons Row (Individual files, Folder / SD Card, Device Scan)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Button(
                    onClick = onImportFolderClick,
                    colors = ButtonDefaults.buttonColors(containerColor = KaraokeColors.Gold, contentColor = Color(0xFF1A1200)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Importar Pasta / SD", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            item {
                OutlinedButton(
                    onClick = onImportFilesClick,
                    border = BorderStroke(1.dp, KaraokeColors.Cyan),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null, tint = KaraokeColors.CyanLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Selecionar Arquivos", color = KaraokeColors.CyanLight, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
            item {
                OutlinedButton(
                    onClick = onScanDeviceClick,
                    border = BorderStroke(1.dp, KaraokeColors.Border),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = KaraokeColors.TextPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Escanear Aparelho", color = KaraokeColors.TextPrimary, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        ImportProgressBanner(
            progress = importProgress,
            onCancel = onCancelImport,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Real-Time Search Bar
        OutlinedTextField(
            value = filter.query,
            onValueChange = onQueryChange,
            placeholder = { Text("Buscar por nº, música, artista ou ritmo (sem acentos)...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = KaraokeColors.CyanLight) },
            trailingIcon = {
                if (filter.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpar")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Media Type & Sort Filter Row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = filter.mediaType == null,
                    onClick = { onSelectMediaType(null) },
                    label = { Text("Todos", fontSize = 12.sp) }
                )
            }
            item {
                FilterChip(
                    selected = filter.mediaType == SongEntity.MEDIA_TYPE_VIDEO,
                    onClick = { onSelectMediaType(SongEntity.MEDIA_TYPE_VIDEO) },
                    label = { Text("Vídeos", fontSize = 12.sp) }
                )
            }
            item {
                FilterChip(
                    selected = filter.mediaType == SongEntity.MEDIA_TYPE_AUDIO,
                    onClick = { onSelectMediaType(SongEntity.MEDIA_TYPE_AUDIO) },
                    label = { Text("Áudios", fontSize = 12.sp) }
                )
            }
            item { Spacer(modifier = Modifier.width(6.dp)) }
            item {
                FilterChip(
                    selected = filter.sortOrder == SongDao.Companion.SortOrder.NUMBER_ASC,
                    onClick = { onSelectSort(SongDao.Companion.SortOrder.NUMBER_ASC) },
                    label = { Text("Nº 001→", fontSize = 12.sp) }
                )
            }
            item {
                FilterChip(
                    selected = filter.sortOrder == SongDao.Companion.SortOrder.TITLE_ASC,
                    onClick = { onSelectSort(SongDao.Companion.SortOrder.TITLE_ASC) },
                    label = { Text("Música A–Z", fontSize = 12.sp) }
                )
            }
            item {
                FilterChip(
                    selected = filter.sortOrder == SongDao.Companion.SortOrder.ARTIST_ASC,
                    onClick = { onSelectSort(SongDao.Companion.SortOrder.ARTIST_ASC) },
                    label = { Text("Artista A–Z", fontSize = 12.sp) }
                )
            }
        }

        // Category Filter Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            item {
                FilterChip(
                    selected = filter.categoryId == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("Todos os ritmos", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KaraokeColors.GoldContainer,
                        selectedLabelColor = KaraokeColors.GoldLight
                    )
                )
            }
            items(categories, key = { it.category.id }) { cat ->
                FilterChip(
                    selected = filter.categoryId == cat.category.id,
                    onClick = { onSelectCategory(cat.category.id) },
                    label = { Text("${cat.category.name} (${cat.songCount})", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = KaraokeColors.CyanContainer,
                        selectedLabelColor = KaraokeColors.CyanLight
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (songs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (totalSongCount == 0) {
                        "Nenhuma música importada ainda.\nUse os botões acima para importar pastas, arquivos ou cartão SD."
                    } else {
                        "Nenhuma música corresponde aos filtros atuais."
                    },
                    color = KaraokeColors.TextMuted
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(songs, key = { it.song.id }) { song ->
                    SongRowCard(
                        song = song,
                        onEnqueue = { onEnqueue(song) },
                        onPlayNow = { onPlayNow(song) },
                        onEdit = { editingSong = song },
                        onDelete = { deletingSong = song }
                    )
                }

                if (songs.size >= filter.limit && songs.size < totalSongCount) {
                    item {
                        OutlinedButton(
                            onClick = onLoadMore,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Carregar mais músicas (+300)")
                        }
                    }
                }
            }
        }
    }

    editingSong?.let { target ->
        EditSongDialog(
            song = target,
            allCategories = categories.map { it.category },
            onDismiss = { editingSong = null },
            onSave = { title, artist, album, year, catIds ->
                onUpdateSong(target.song.id, title, artist, album, year, catIds)
                editingSong = null
            },
            onDelete = {
                deletingSong = target
                editingSong = null
            },
            onCreateCategory = onCreateCategory
        )
    }

    deletingSong?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingSong = null },
            containerColor = KaraokeColors.Surface,
            title = { Text("Excluir música?", color = KaraokeColors.TextPrimary) },
            text = {
                Text(
                    text = "Remover #${target.formattedNumber} - ${target.song.title} (${target.song.artist}) da biblioteca? O arquivo no aparelho não será apagado e o número #${target.formattedNumber} não será reaproveitado.",
                    color = KaraokeColors.TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSong(target.song.id)
                        deletingSong = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KaraokeColors.Rose)
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingSong = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
