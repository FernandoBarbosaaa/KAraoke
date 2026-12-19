package com.karaokepro.app.domain.export

import android.content.Context
import com.karaokepro.app.data.local.KaraokeDatabase
import com.karaokepro.app.data.local.model.SongWithCategories
import com.karaokepro.app.domain.util.TextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class CatalogFormat(val label: String, val extension: String, val mimeType: String) {
    PDF("PDF (A4 para impressão)", "pdf", "application/pdf"),
    EXCEL_XLSX("Excel (.xlsx)", "xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
    CSV("CSV (Planilha)", "csv", "text/csv")
}

enum class CatalogSortMode(val label: String) {
    BY_NUMBER("Ordem numérica"),
    BY_TITLE("Nome da música (A–Z)"),
    BY_ARTIST("Artista (A–Z)"),
    BY_RHYTHM("Separado por ritmos")
}

data class CatalogExportConfig(
    val format: CatalogFormat = CatalogFormat.PDF,
    val sortMode: CatalogSortMode = CatalogSortMode.BY_NUMBER,
    val categoryId: Long? = null,
    val categoryName: String? = null,
    val includeAlphabeticalIndex: Boolean = true,
    val economicalLayout: Boolean = true,
    val titleHeader: String = "CATÁLOGO DE KARAOKÊ"
)

data class CatalogExportResult(
    val file: File,
    val format: CatalogFormat,
    val songCount: Int,
    val pageCount: Int,
    val fileSizeBytes: Long
)

/**
 * Generates print-ready A4 PDF (pure vector ISO 32000-1 PDF 1.4 with WinAnsi PT-BR accents),
 * native OOXML Excel (.xlsx), and UTF-8 BOM CSV catalogs completely offline,
 * supporting 10,000+ songs cleanly and fast.
 */
class CatalogExporter(
    private val context: Context,
    private val database: KaraokeDatabase
) {
    private sealed class PdfItem {
        data class Section(val title: String) : PdfItem()
        data class SongRow(val song: SongWithCategories, val rowIndex: Int) : PdfItem()
    }

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
    private val fileTimestampFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT)

    fun catalogDirectory(): File {
        return File(context.filesDir, "catalogs").apply { mkdirs() }
    }

    fun listGeneratedCatalogs(): List<File> {
        return catalogDirectory()
            .listFiles()
            ?.filter {
                it.isFile && (
                    it.extension.equals("pdf", true) ||
                        it.extension.equals("xlsx", true) ||
                        it.extension.equals("csv", true)
                    )
            }
            ?.sortedByDescending { it.lastModified() }
            .orEmpty()
    }

    suspend fun exportToFile(
        config: CatalogExportConfig,
        targetFile: File? = null
    ): CatalogExportResult = withContext(Dispatchers.IO) {
        val songs = loadOrderedSongs(config)
        val outFile = targetFile ?: buildDefaultOutputFile(config)
        outFile.parentFile?.mkdirs()

        val pages = FileOutputStream(outFile).use { fos ->
            BufferedOutputStream(fos).use { bos ->
                exportToStream(songs, config, bos)
            }
        }

        CatalogExportResult(
            file = outFile,
            format = config.format,
            songCount = songs.size,
            pageCount = pages,
            fileSizeBytes = outFile.length()
        )
    }

    suspend fun exportToStream(
        config: CatalogExportConfig,
        outputStream: OutputStream
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        val songs = loadOrderedSongs(config)
        val pages = exportToStream(songs, config, outputStream)
        songs.size to pages
    }

    private fun exportToStream(
        songs: List<SongWithCategories>,
        config: CatalogExportConfig,
        outputStream: OutputStream
    ): Int {
        return when (config.format) {
            CatalogFormat.PDF -> writePdf(songs, config, outputStream)
            CatalogFormat.EXCEL_XLSX -> {
                writeXlsx(songs, config, outputStream)
                1
            }
            CatalogFormat.CSV -> {
                writeCsv(songs, config, outputStream)
                1
            }
        }
    }

    private suspend fun loadOrderedSongs(config: CatalogExportConfig): List<SongWithCategories> {
        val raw = if (config.categoryId != null) {
            database.songDao().getSongsByCategory(config.categoryId)
        } else {
            database.songDao().getAllSongsWithCategories()
        }

        return when (config.sortMode) {
            CatalogSortMode.BY_NUMBER -> raw.sortedBy { it.song.songNumber }
            CatalogSortMode.BY_TITLE -> raw.sortedWith(
                compareBy<SongWithCategories> { it.song.normalizedTitle }.thenBy { it.song.songNumber }
            )
            CatalogSortMode.BY_ARTIST -> raw.sortedWith(
                compareBy<SongWithCategories> { it.song.normalizedArtist }
                    .thenBy { it.song.normalizedTitle }
                    .thenBy { it.song.songNumber }
            )
            CatalogSortMode.BY_RHYTHM -> raw.sortedWith(
                compareBy<SongWithCategories> { TextNormalizer.normalize(it.primaryCategoryName) }
                    .thenBy { it.song.normalizedTitle }
                    .thenBy { it.song.songNumber }
            )
        }
    }

    private fun buildDefaultOutputFile(config: CatalogExportConfig): File {
        val stamp = fileTimestampFormat.format(Date())
        val scopeSlug = config.categoryName
            ?.let { TextNormalizer.normalize(it).replace(' ', '_') }
            ?.take(20)
            ?.ifBlank { "completo" }
            ?: "completo"
        val fileName = "catalogo_karaoke_${scopeSlug}_$stamp.${config.format.extension}"
        return File(catalogDirectory(), fileName)
    }

    // =========================================================================
    // PURE VECTOR A4 PDF 1.4 GENERATOR (595 x 842 pt, WinAnsi PT-BR, 100% offline)
    // =========================================================================
    private fun writePdf(
        songs: List<SongWithCategories>,
        config: CatalogExportConfig,
        outputStream: OutputStream
    ): Int {
        val pageWidth = 595f
        val pageHeight = 842f
        val marginX = 28f
        val topHeaderHeight = 52f
        val footerHeight = 26f
        val contentTop = marginX + topHeaderHeight
        val contentBottom = pageHeight - marginX - footerHeight
        val nowStr = dateFormat.format(Date())
        val scopeLabel = config.categoryName?.let { "Ritmo: $it" } ?: "Catálogo Completo"

        val items = ArrayList<PdfItem>(songs.size + 40)
        if (config.sortMode == CatalogSortMode.BY_RHYTHM) {
            val grouped = songs.groupBy { it.primaryCategoryName }
            var idx = 0
            for ((rhythm, list) in grouped) {
                items.add(PdfItem.Section("$rhythm (${list.size} músicas)"))
                for (s in list) {
                    items.add(PdfItem.SongRow(s, idx++))
                }
            }
        } else if (config.sortMode == CatalogSortMode.BY_TITLE) {
            var currentLetter = ""
            var idx = 0
            for (s in songs) {
                val letter = firstIndexLetter(s.song.normalizedTitle)
                if (letter != currentLetter) {
                    currentLetter = letter
                    items.add(PdfItem.Section("Letra $letter"))
                }
                items.add(PdfItem.SongRow(s, idx++))
            }
        } else {
            songs.forEachIndexed { idx, s -> items.add(PdfItem.SongRow(s, idx)) }
        }

        val pages = ArrayList<PdfPageCanvas>()

        fun newPage(): PdfPageCanvas {
            val p = PdfPageCanvas(pageWidth, pageHeight)
            pages.add(p)
            // Top Header
            p.drawText(config.titleHeader, marginX, marginX + 14f, font = "F2", size = 15f, r = 0.08f, g = 0.10f, b = 0.14f)
            val metaLine = "$scopeLabel  -  ${config.sortMode.label}  -  ${songs.size} música(s)  -  Atualizado em $nowStr"
            p.drawText(metaLine, marginX, marginX + 28f, font = "F1", size = 8.2f, r = 0.35f, g = 0.38f, b = 0.42f)
            p.drawLine(marginX, marginX + 35f, pageWidth - marginX, marginX + 35f, 0.7f, 0.75f, 0.78f, 0.82f)
            return p
        }

        // Optional Alphabetical Index Page (A–Z + Rhythm Summary)
        if (config.includeAlphabeticalIndex && songs.isNotEmpty()) {
            val indexPage = newPage()
            var y = contentTop
            indexPage.fillRect(marginX, y, pageWidth - marginX * 2, 18f, 0.12f, 0.15f, 0.22f)
            indexPage.drawText("ÍNDICE ALFABÉTICO (A-Z)", marginX + 8f, y + 12.5f, font = "F2", size = 9f, r = 1f, g = 1f, b = 1f)
            y += 24f

            val byLetter = songs
                .sortedWith(compareBy<SongWithCategories> { it.song.normalizedTitle }.thenBy { it.song.songNumber })
                .groupBy { firstIndexLetter(it.song.normalizedTitle) }
                .toSortedMap()

            val colGap = 16f
            val colWidth = (pageWidth - marginX * 2 - colGap) / 2f
            val letters = byLetter.entries.toList()
            val half = (letters.size + 1) / 2

            for (i in 0 until half) {
                val left = letters[i]
                val right = letters.getOrNull(i + half)
                val rowY = y + i * 22f
                if (rowY + 20f > contentBottom) break

                drawPdfIndexEntry(indexPage, marginX, rowY, left.key, left.value)
                if (right != null) {
                    drawPdfIndexEntry(indexPage, marginX + colWidth + colGap, rowY, right.key, right.value)
                }
            }

            val rhythmStartY = y + half * 22f + 16f
            if (rhythmStartY + 46f < contentBottom) {
                indexPage.fillRect(marginX, rhythmStartY, pageWidth - marginX * 2, 18f, 0.12f, 0.15f, 0.22f)
                indexPage.drawText("RESUMO POR RITMO / CATEGORIA", marginX + 8f, rhythmStartY + 12.5f, font = "F2", size = 9f, r = 1f, g = 1f, b = 1f)
                var ry = rhythmStartY + 30f
                val rhythmCounts = songs.groupBy { it.primaryCategoryName }
                    .mapValues { it.value.size }
                    .entries
                    .sortedByDescending { it.value }
                var col = 0
                for ((rName, rCount) in rhythmCounts) {
                    if (ry > contentBottom - 10f) break
                    val rx = marginX + col * (colWidth + colGap)
                    indexPage.drawText("- ${ellipsize(rName, 26)}: $rCount música(s)", rx + 4f, ry, font = "F1", size = 8.2f, r = 0.12f, g = 0.12f, b = 0.12f)
                    col++
                    if (col >= 2) {
                        col = 0
                        ry += 13.5f
                    }
                }
            }
        }

        // Catalog pages
        if (items.isEmpty()) {
            val emptyPage = newPage()
            emptyPage.drawText(
                "Nenhuma música cadastrada para os filtros selecionados.",
                marginX,
                contentTop + 24f,
                font = "F2",
                size = 10f,
                r = 0.2f,
                g = 0.2f,
                b = 0.2f
            )
        } else if (config.economicalLayout) {
            // Print-economical 2-column A4 layout (~90 songs per page)
            val gap = 12f
            val colWidth = (pageWidth - marginX * 2 - gap) / 2f
            val colHeaderHeight = 15f
            val rowHeight = 15.2f
            val sectionHeight = 16.5f

            fun drawColumnHeaders(p: PdfPageCanvas) {
                for (c in 0..1) {
                    val x = marginX + c * (colWidth + gap)
                    p.fillRect(x, contentTop, colWidth, colHeaderHeight, 0.14f, 0.17f, 0.24f)
                    p.drawText("Nº", x + 3f, contentTop + 10.5f, font = "F2", size = 8f, r = 1f, g = 1f, b = 1f)
                    p.drawText("Música / Artista", x + 34f, contentTop + 10.5f, font = "F2", size = 8f, r = 1f, g = 1f, b = 1f)
                    p.drawText("Ritmo", x + colWidth - 50f, contentTop + 10.5f, font = "F2", size = 8f, r = 1f, g = 1f, b = 1f)
                }
            }

            var currentPage = newPage()
            drawColumnHeaders(currentPage)
            var colIndex = 0
            var y = contentTop + colHeaderHeight

            for (item in items) {
                val needed = if (item is PdfItem.Section) sectionHeight else rowHeight
                if (y + needed > contentBottom) {
                    if (colIndex == 0) {
                        colIndex = 1
                        y = contentTop + colHeaderHeight
                    } else {
                        currentPage = newPage()
                        drawColumnHeaders(currentPage)
                        colIndex = 0
                        y = contentTop + colHeaderHeight
                    }
                }

                val x = marginX + colIndex * (colWidth + gap)
                when (item) {
                    is PdfItem.Section -> {
                        currentPage.fillRect(x, y, colWidth, sectionHeight - 1f, 0.91f, 0.93f, 0.95f)
                        currentPage.drawText(ellipsize(item.title, 40), x + 4f, y + 11.5f, font = "F2", size = 8.4f, r = 0.08f, g = 0.10f, b = 0.14f)
                        y += sectionHeight
                    }
                    is PdfItem.SongRow -> {
                        if (item.rowIndex % 2 == 1) {
                            currentPage.fillRect(x, y, colWidth, rowHeight, 0.965f, 0.97f, 0.98f)
                        }
                        val song = item.song
                        val baseY = y + 10.5f
                        currentPage.drawText(song.formattedNumber, x + 3f, baseY, font = "F3", size = 8f, r = 0.05f, g = 0.05f, b = 0.05f)
                        val titleArtist = "${song.song.title} - ${song.song.artist}"
                        currentPage.drawText(ellipsize(titleArtist, 32), x + 34f, baseY, font = "F1", size = 7.4f, r = 0.10f, g = 0.10f, b = 0.10f)
                        currentPage.drawText(ellipsize(song.primaryCategoryName, 11), x + colWidth - 50f, baseY, font = "F1", size = 6.8f, r = 0.35f, g = 0.35f, b = 0.35f)
                        currentPage.drawLine(x, y + rowHeight, x + colWidth, y + rowHeight, 0.4f, 0.85f, 0.87f, 0.90f)
                        y += rowHeight
                    }
                }
            }
        } else {
            // Classic 1-column A4 table: | Nº | Música | Artista | Ritmo |
            val tableWidth = pageWidth - marginX * 2
            val colNumX = marginX + 4f
            val colTitleX = marginX + 52f
            val colArtistX = marginX + 275f
            val colRhythmX = marginX + 435f
            val tableHeaderHeight = 18f
            val rowHeight = 17.2f
            val sectionHeight = 19f

            fun drawTableHeader(p: PdfPageCanvas) {
                p.fillRect(marginX, contentTop, tableWidth, tableHeaderHeight, 0.14f, 0.17f, 0.24f)
                p.drawText("Nº", colNumX, contentTop + 12.5f, font = "F2", size = 8.5f, r = 1f, g = 1f, b = 1f)
                p.drawText("Música", colTitleX, contentTop + 12.5f, font = "F2", size = 8.5f, r = 1f, g = 1f, b = 1f)
                p.drawText("Artista", colArtistX, contentTop + 12.5f, font = "F2", size = 8.5f, r = 1f, g = 1f, b = 1f)
                p.drawText("Ritmo", colRhythmX, contentTop + 12.5f, font = "F2", size = 8.5f, r = 1f, g = 1f, b = 1f)
            }

            var currentPage = newPage()
            drawTableHeader(currentPage)
            var y = contentTop + tableHeaderHeight

            for (item in items) {
                val needed = if (item is PdfItem.Section) sectionHeight else rowHeight
                if (y + needed > contentBottom) {
                    currentPage = newPage()
                    drawTableHeader(currentPage)
                    y = contentTop + tableHeaderHeight
                }

                when (item) {
                    is PdfItem.Section -> {
                        currentPage.fillRect(marginX, y, tableWidth, sectionHeight - 1f, 0.91f, 0.93f, 0.95f)
                        currentPage.drawText(item.title, marginX + 6f, y + 13f, font = "F2", size = 9.5f, r = 0.08f, g = 0.10f, b = 0.14f)
                        y += sectionHeight
                    }
                    is PdfItem.SongRow -> {
                        if (item.rowIndex % 2 == 1) {
                            currentPage.fillRect(marginX, y, tableWidth, rowHeight, 0.965f, 0.97f, 0.98f)
                        }
                        val song = item.song
                        val baseY = y + 12f
                        currentPage.drawText(song.formattedNumber, colNumX, baseY, font = "F3", size = 9.2f, r = 0.05f, g = 0.05f, b = 0.05f)
                        currentPage.drawText(ellipsize(song.song.title, 38), colTitleX, baseY, font = "F1", size = 8.6f, r = 0.10f, g = 0.10f, b = 0.10f)
                        currentPage.drawText(ellipsize(song.song.artist, 26), colArtistX, baseY, font = "F1", size = 8.2f, r = 0.30f, g = 0.30f, b = 0.30f)
                        currentPage.drawText(ellipsize(song.primaryCategoryName, 17), colRhythmX, baseY, font = "F1", size = 8.2f, r = 0.30f, g = 0.30f, b = 0.30f)
                        currentPage.drawLine(marginX, y + rowHeight, marginX + tableWidth, y + rowHeight, 0.4f, 0.85f, 0.87f, 0.90f)
                        y += rowHeight
                    }
                }
            }
        }

        // Stamp exact "Página X de Y" footers on every page
        val totalPages = pages.size
        val footerY = pageHeight - marginX + 4f
        pages.forEachIndexed { idx, p ->
            p.drawLine(marginX, footerY - 11f, pageWidth - marginX, footerY - 11f, 0.5f, 0.78f, 0.80f, 0.84f)
            p.drawText("Karaokê Pro - Catálogo para Impressão (A4)", marginX, footerY, font = "F1", size = 7.5f, r = 0.35f, g = 0.38f, b = 0.42f)
            val label = "Página ${idx + 1} de $totalPages"
            p.drawText(label, pageWidth - marginX - 64f, footerY, font = "F2", size = 7.5f, r = 0.25f, g = 0.28f, b = 0.32f)
        }

        PdfDocumentSerializer.write(pages, pageWidth.toInt(), pageHeight.toInt(), outputStream)
        return totalPages
    }

    private fun drawPdfIndexEntry(
        page: PdfPageCanvas,
        x: Float,
        y: Float,
        letter: String,
        songs: List<SongWithCategories>
    ) {
        page.fillRect(x, y, 22f, 17f, 0.91f, 0.93f, 0.96f)
        page.drawText(letter, x + 6f, y + 12f, font = "F2", size = 9f, r = 0.08f, g = 0.10f, b = 0.15f)
        val firstSong = songs.first()
        val info = "${songs.size} música(s) - Ex: #${firstSong.formattedNumber} ${ellipsize(firstSong.song.title, 25)}"
        page.drawText(info, x + 27f, y + 12f, font = "F1", size = 7.8f, r = 0.18f, g = 0.20f, b = 0.24f)
    }

    // =========================================================================
    // NATIVE OOXML EXCEL (.xlsx) GENERATOR (Zero POI bloat, 100% Excel compliant)
    // =========================================================================
    private fun writeXlsx(
        songs: List<SongWithCategories>,
        @Suppress("UNUSED_PARAMETER") config: CatalogExportConfig,
        outputStream: OutputStream
    ) {
        ZipOutputStream(outputStream).use { zip ->
            fun addEntry(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            addEntry(
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>"""
            )

            addEntry(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
            )

            addEntry(
                "xl/workbook.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Catalogo" sheetId="1" r:id="rId1"/>
    <sheet name="Resumo por Ritmo" sheetId="2" r:id="rId2"/>
  </sheets>
</workbook>"""
            )

            addEntry(
                "xl/_rels/workbook.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""
            )

            addEntry(
                "xl/styles.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font>
  </fonts>
  <fills count="3">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
    <fill><patternFill patternType="solid"><fgColor rgb="FF1E293B"/></patternFill></fill>
  </fills>
  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>
  </cellXfs>
</styleSheet>"""
            )

            // Sheet 1: Full Catalog
            zip.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
            val writer = OutputStreamWriter(zip, Charsets.UTF_8)
            writer.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetViews><sheetView workbookViewId="0"><pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews>
  <cols>
    <col min="1" max="1" width="12" customWidth="1"/>
    <col min="2" max="2" width="42" customWidth="1"/>
    <col min="3" max="3" width="32" customWidth="1"/>
    <col min="4" max="4" width="24" customWidth="1"/>
    <col min="5" max="5" width="12" customWidth="1"/>
    <col min="6" max="6" width="10" customWidth="1"/>
  </cols>
  <sheetData>
"""
            )
            writer.write("<row r=\"1\">")
            val headers = listOf("Nº", "Música", "Artista", "Ritmo", "Duração", "Tipo")
            headers.forEachIndexed { idx, h ->
                val colRef = ('A' + idx).toString() + "1"
                writer.write("<c r=\"$colRef\" t=\"inlineStr\" s=\"1\"><is><t>${xmlEscape(h)}</t></is></c>")
            }
            writer.write("</row>\n")

            songs.forEachIndexed { i, item ->
                val r = i + 2
                writer.write("<row r=\"$r\">")
                writer.write("<c r=\"A$r\" t=\"inlineStr\"><is><t>${xmlEscape(item.formattedNumber)}</t></is></c>")
                writer.write("<c r=\"B$r\" t=\"inlineStr\"><is><t>${xmlEscape(item.song.title)}</t></is></c>")
                writer.write("<c r=\"C$r\" t=\"inlineStr\"><is><t>${xmlEscape(item.song.artist)}</t></is></c>")
                writer.write("<c r=\"D$r\" t=\"inlineStr\"><is><t>${xmlEscape(item.categoriesDisplay)}</t></is></c>")
                writer.write("<c r=\"E$r\" t=\"inlineStr\"><is><t>${xmlEscape(TextNormalizer.formatDuration(item.song.durationMs))}</t></is></c>")
                writer.write("<c r=\"F$r\" t=\"inlineStr\"><is><t>${if (item.song.isVideo) "Vídeo" else "Áudio"}</t></is></c>")
                writer.write("</row>\n")
            }

            writer.write("</sheetData></worksheet>")
            writer.flush()
            zip.closeEntry()

            // Sheet 2: Rhythm Summary
            val rhythmSummary = songs.groupBy { it.primaryCategoryName }
                .mapValues { it.value.size }
                .entries
                .sortedByDescending { it.value }

            zip.putNextEntry(ZipEntry("xl/worksheets/sheet2.xml"))
            val s2 = OutputStreamWriter(zip, Charsets.UTF_8)
            s2.write(
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <cols>
    <col min="1" max="1" width="30" customWidth="1"/>
    <col min="2" max="2" width="18" customWidth="1"/>
  </cols>
  <sheetData>
    <row r="1">
      <c r="A1" t="inlineStr" s="1"><is><t>Ritmo / Categoria</t></is></c>
      <c r="B1" t="inlineStr" s="1"><is><t>Quantidade</t></is></c>
    </row>
"""
            )
            rhythmSummary.forEachIndexed { idx, (name, count) ->
                val r = idx + 2
                s2.write("<row r=\"$r\">")
                s2.write("<c r=\"A$r\" t=\"inlineStr\"><is><t>${xmlEscape(name)}</t></is></c>")
                s2.write("<c r=\"B$r\"><v>$count</v></c>")
                s2.write("</row>\n")
            }
            s2.write("</sheetData></worksheet>")
            s2.flush()
            zip.closeEntry()
        }
    }

    // =========================================================================
    // UTF-8 BOM CSV GENERATOR (Excel PT-BR friendly)
    // =========================================================================
    private fun writeCsv(
        songs: List<SongWithCategories>,
        @Suppress("UNUSED_PARAMETER") config: CatalogExportConfig,
        outputStream: OutputStream
    ) {
        outputStream.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
        val writer = OutputStreamWriter(outputStream, Charsets.UTF_8)
        writer.write("Nº;Música;Artista;Ritmo;Duração;Tipo\r\n")
        for (item in songs) {
            val cols = listOf(
                item.formattedNumber,
                item.song.title,
                item.song.artist,
                item.categoriesDisplay,
                TextNormalizer.formatDuration(item.song.durationMs),
                if (item.song.isVideo) "Vídeo" else "Áudio"
            )
            writer.write(cols.joinToString(";") { csvEscape(it) })
            writer.write("\r\n")
        }
        writer.flush()
    }

    private fun csvEscape(value: String): String {
        val needsQuotes = value.contains(';') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    private fun xmlEscape(value: String): String {
        val sb = StringBuilder(value.length + 16)
        for (ch in value) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&apos;")
                else -> if (ch.code >= 0x20 || ch == '\t' || ch == '\n' || ch == '\r') sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun firstIndexLetter(normalized: String): String {
        val first = normalized.firstOrNull()?.uppercaseChar() ?: '#'
        return if (first in 'A'..'Z') first.toString() else "0-9"
    }

    private fun ellipsize(text: String, maxChars: Int): String {
        return if (text.length <= maxChars) text else text.take(maxChars - 1) + "..."
    }
}

/**
 * Lightweight vector page canvas using top-left coordinates (automatically flipped to PDF bottom-left).
 */
private class PdfPageCanvas(
    private val pageWidth: Float,
    private val pageHeight: Float
) {
    private val commands = StringBuilder(4096)

    fun fillRect(x: Float, topY: Float, width: Float, height: Float, r: Float, g: Float, b: Float) {
        val pdfY = pageHeight - topY - height
        commands.append(
            String.format(
                Locale.US,
                "q %.3f %.3f %.3f rg %.2f %.2f %.2f %.2f re f Q\n",
                r, g, b, x, pdfY, width, height
            )
        )
    }

    fun drawLine(x1: Float, topY1: Float, x2: Float, topY2: Float, strokeWidth: Float, r: Float, g: Float, b: Float) {
        val y1 = pageHeight - topY1
        val y2 = pageHeight - topY2
        commands.append(
            String.format(
                Locale.US,
                "q %.2f w %.3f %.3f %.3f RG %.2f %.2f m %.2f %.2f l S Q\n",
                strokeWidth, r, g, b, x1, y1, x2, y2
            )
        )
    }

    fun drawText(text: String, x: Float, baselineTopY: Float, font: String, size: Float, r: Float, g: Float, b: Float) {
        val pdfY = pageHeight - baselineTopY
        commands.append(
            String.format(
                Locale.US,
                "BT /%s %.2f Tf %.3f %.3f %.3f rg 1 0 0 1 %.2f %.2f Tm (%s) Tj ET\n",
                font, size, r, g, b, x, pdfY, encodeWinAnsiPdfLiteral(text)
            )
        )
    }

    fun contentBytes(): ByteArray = commands.toString().toByteArray(Charsets.ISO_8859_1)

    companion object {
        private val CP1252: Charset = Charset.forName("windows-1252")

        private fun encodeWinAnsiPdfLiteral(text: String): String {
            val sanitized = text
                .replace('\u2013', '-')
                .replace('\u2014', '-')
                .replace('\u2026', '.')
                .replace('\u2022', '-')
            val bytes = sanitized.toByteArray(CP1252)
            val sb = StringBuilder(bytes.size + 16)
            for (b in bytes) {
                val u = b.toInt() and 0xFF
                when {
                    u == '('.code || u == ')'.code || u == '\\'.code -> {
                        sb.append('\\').append(u.toChar())
                    }
                    u in 32..126 -> sb.append(u.toChar())
                    else -> sb.append(String.format(Locale.US, "\\%03o", u))
                }
            }
            return sb.toString()
        }
    }
}

/**
 * Serializes [PdfPageCanvas] pages into a standards-compliant PDF 1.4 file with exact xref table.
 */
private object PdfDocumentSerializer {
    fun write(pages: List<PdfPageCanvas>, width: Int, height: Int, out: OutputStream) {
        val buf = ByteArrayOutputStream(65536)
        fun writeAscii(s: String) = buf.write(s.toByteArray(Charsets.ISO_8859_1))

        val offsets = mutableListOf<Int>()
        writeAscii("%PDF-1.4\n%\u00E2\u00E3\u00CF\u00D3\n")

        fun beginObj(objNum: Int) {
            while (offsets.size < objNum) offsets.add(0)
            offsets[objNum - 1] = buf.size()
            writeAscii("$objNum 0 obj\n")
        }

        fun endObj() = writeAscii("endobj\n")

        // 1: Catalog, 2: Pages, 3: Helvetica (F1), 4: Helvetica-Bold (F2), 5: Courier-Bold (F3)
        val firstPageObj = 6
        val pageObjIds = pages.indices.map { firstPageObj + it * 2 }

        beginObj(1)
        writeAscii("<< /Type /Catalog /Pages 2 0 R >>\n")
        endObj()

        beginObj(2)
        val kids = pageObjIds.joinToString(" ") { "$it 0 R" }
        writeAscii("<< /Type /Pages /Kids [$kids] /Count ${pages.size} >>\n")
        endObj()

        beginObj(3)
        writeAscii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\n")
        endObj()

        beginObj(4)
        writeAscii("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\n")
        endObj()

        beginObj(5)
        writeAscii("<< /Type /Font /Subtype /Type1 /BaseFont /Courier-Bold /Encoding /WinAnsiEncoding >>\n")
        endObj()

        pages.forEachIndexed { idx, page ->
            val pageObj = firstPageObj + idx * 2
            val contentObj = pageObj + 1
            val contentBytes = page.contentBytes()

            beginObj(pageObj)
            writeAscii(
                "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 $width $height] " +
                    "/Resources << /Font << /F1 3 0 R /F2 4 0 R /F3 5 0 R >> >> " +
                    "/Contents $contentObj 0 R >>\n"
            )
            endObj()

            beginObj(contentObj)
            writeAscii("<< /Length ${contentBytes.size} >>\nstream\n")
            buf.write(contentBytes)
            writeAscii("\nendstream\n")
            endObj()
        }

        val xrefStart = buf.size()
        val totalObjs = offsets.size + 1
        writeAscii("xref\n0 $totalObjs\n")
        writeAscii("0000000000 65535 f \n")
        for (offset in offsets) {
            writeAscii(String.format(Locale.US, "%010d 00000 n \n", offset))
        }
        writeAscii("trailer\n<< /Size $totalObjs /Root 1 0 R >>\nstartxref\n$xrefStart\n%%EOF\n")

        out.write(buf.toByteArray())
        out.flush()
    }
}
