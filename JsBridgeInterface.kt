package com.example.examreader

import android.content.Context
import android.webkit.JavascriptInterface
import org.json.JSONObject

class JsBridgeInterface(
    private val context: Context,
    private val exmzManager: ExmzManager,
    private val onPickFileRequest: () -> Unit,
    private val onOpenActivation: () -> Unit,
    private val onOpenMain: () -> Unit
) {

    private val prefs = context.getSharedPreferences("exam_reader_prefs", Context.MODE_PRIVATE)

    @JavascriptInterface
    fun isActivated(): Boolean = prefs.getBoolean("is_activated", false)

    @JavascriptInterface
    fun activateApp(code: String): String {
        val clean = code.trim()
        val response = JSONObject()
        if (clean.length >= 6) {
            prefs.edit().putBoolean("is_activated", true).putString("activation_code", clean).apply()
            response.put("ok", true)
            response.put("message", "تم تفعيل التطبيق بنجاح")
        } else {
            response.put("ok", false)
            response.put("message", "رمز التفعيل غير صالح (يجب أن يكون 6 أحرف على الأقل)")
        }
        return response.toString()
    }

    @JavascriptInterface
    fun getDeviceId(): String {
        var id = prefs.getString("device_id", null)
        if (id == null) {
            id = "DEV-" + java.util.UUID.randomUUID().toString().substring(0, 8).uppercase()
            prefs.edit().putString("device_id", id).apply()
        }
        return id
    }

    @JavascriptInterface
    fun pickExmzFile() = onPickFileRequest()

    @JavascriptInterface
    fun getPackageSummary(): String = exmzManager.getPackageSummary().toString()

    @JavascriptInterface
    fun getMetadata(fileName: String): String = exmzManager.readMetadata(fileName)

    @JavascriptInterface
    fun getAssessment(assessmentId: String): String = exmzManager.readAssessmentContent(assessmentId)

    @JavascriptInterface
    fun navigateToMain() = onOpenMain()

    @JavascriptInterface
    fun navigateToActivation() = onOpenActivation()
}
