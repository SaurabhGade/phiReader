package com.phireader.data

import android.content.Context
import android.net.Uri
import com.phireader.domain.model.Book
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

object BookParser {
    suspend fun parseBook(context: Context, uri: Uri, fileName: String): Book? = withContext(Dispatchers.IO) {
        try {
            val lower = fileName.lowercase()
            val text = when {
                lower.endsWith(".pdf") -> parsePdf(context, uri)
                lower.endsWith(".epub") -> parseEpub(context, uri)
                lower.endsWith(".txt") -> parseText(context, uri)
                else -> parseText(context, uri)
            }
            val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
            Book(
                id = UUID.randomUUID().toString(),
                fileName = fileName,
                uri = uri.toString(),
                importedAt = System.currentTimeMillis(),
                extractedText = text,
                wordCount = words.size,
                lastWordIndex = 0,
                lastOpenedAt = 0L,
                lastWpm = 300,
                highlightColor = "#FF0000"
            )
        } catch (error: Exception) {
            null
        }
    }

    private fun parseText(context: Context, uri: Uri): String {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            return BufferedReader(InputStreamReader(stream)).use { reader ->
                reader.readText()
            }
        }
        return ""
    }

    private fun parsePdf(context: Context, uri: Uri): String {
        PDFBoxResourceLoader.init(context)
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            PDDocument.load(inputStream).use { document ->
                val stripper = PDFTextStripper()
                return stripper.getText(document)
            }
        }
        return ""
    }

    private fun parseEpub(context: Context, uri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return ""
        ZipInputStream(inputStream).use { zip ->
            val builder = StringBuilder()
            var entry: ZipEntry? = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && (entry.name.endsWith(".xhtml") || entry.name.endsWith(".html") || entry.name.endsWith(".htm"))) {
                    BufferedReader(InputStreamReader(zip)).use { reader ->
                        val html = reader.readText()
                        builder.append(extractTextFromHtml(html)).append(' ')
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
            return builder.toString()
        }
    }

    private fun extractTextFromHtml(html: String): String {
        return html.replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ").trim()
    }
}
