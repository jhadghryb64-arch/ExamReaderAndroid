package com.example.examreader

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

class ExmzManager(private val context: Context) {

    private val workDir: File
        get() = File(context.filesDir, "active_exmz").apply {
            if (!exists()) mkdirs()
        }

    fun clearActivePackage() {
        workDir.deleteRecursively()
        workDir.mkdirs()
    }

    fun extractFromUri(uri: Uri): JSONObject {
        clearActivePackage()
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            ZipInputStream(inputStream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val outFile = File(workDir, entry.name)
                    if (!outFile.canonicalPath.startsWith(workDir.canonicalPath)) {
                        throw SecurityException("مسار غير آمن داخل الأرشيف: ${entry.name}")
                    }
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        FileOutputStream(outFile).use { fos ->
                            zis.copyTo(fos)
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        } ?: throw IllegalStateException("تعذر فتح ملف الحزمة")

        return getPackageSummary()
    }

    fun getPackageSummary(): JSONObject {
        val result = JSONObject()
        val assessmentsDir = File(workDir, "assessments")
        val assessmentsList = JSONArray()

        if (assessmentsDir.exists() && assessmentsDir.isDirectory) {
            assessmentsDir.listFiles()?.sortedBy { it.name }?.forEach { file ->
                if (file.isFile) {
                    assessmentsList.put(
                        JSONObject().apply {
                            put("id", file.name)
                            put("size", file.length())
                        }
                    )
                }
            }
        }

        result.put("hasMetadata", File(workDir, "assessments.metadata").exists())
        result.put("hasSecurity", File(workDir, "security.metadata").exists())
        result.put("hasType", File(workDir, "type.metadata").exists())
        result.put("version", readTextIfExists("version.lock").trim())
        result.put("assessmentsCount", assessmentsList.length())
        result.put("assessments", assessmentsList)
        return result
    }

    fun readMetadata(fileName: String): String {
        val allowed = setOf("assessments.metadata", "security.metadata", "type.metadata", "version.lock")
        if (fileName !in allowed) return "{}"
        return readTextIfExists(fileName)
    }

    fun readAssessmentContent(assessmentId: String): String {
        val safeName = File(assessmentId).name
        val target = File(workDir, "assessments/$safeName")
        if (!target.exists()) return ""
        return target.readText(Charsets.UTF_8)
    }

    private fun readTextIfExists(relativePath: String): String {
        val file = File(workDir, relativePath)
        return if (file.exists() && file.isFile) file.readText(Charsets.UTF_8) else ""
    }
}
