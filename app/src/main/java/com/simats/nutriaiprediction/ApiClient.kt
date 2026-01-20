package com.simats.nutriaiprediction

import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.ProtocolException
import java.net.URL

object ApiClient {

    data class ApiResult(
        val ok: Boolean,
        val httpCode: Int,
        val json: JSONObject?,
        val errorMessage: String?,
        val url: String
    )

    private const val BASE_URL = ApiConfig.BASE_URL
    private const val DEFAULT_TIMEOUT_MS = 15_000

    fun postJson(path: String, body: JSONObject): ApiResult {
        return postJsonInternal(path, body, DEFAULT_TIMEOUT_MS, retryOnEof = true, headers = emptyMap())
    }

    fun getJson(path: String, params: Map<String, String>): ApiResult {
        val fullUrl = StringBuilder(BASE_URL + path)
        if (params.isNotEmpty()) {
            fullUrl.append("?")
            for ((key, value) in params) {
                fullUrl.append(java.net.URLEncoder.encode(key, "UTF-8"))
                fullUrl.append("=")
                fullUrl.append(java.net.URLEncoder.encode(value, "UTF-8"))
                fullUrl.append("&")
            }
            // Remove last &
            fullUrl.setLength(fullUrl.length - 1)
        }
        return getJsonInternal(fullUrl.toString(), DEFAULT_TIMEOUT_MS)
    }

    fun postJson(path: String, body: JSONObject, timeoutMs: Int): ApiResult {
        return postJsonInternal(path, body, timeoutMs, retryOnEof = true, headers = emptyMap())
    }

    //  optional headers overload
    fun postJson(path: String, body: JSONObject, timeoutMs: Int, headers: Map<String, String>): ApiResult {
        return postJsonInternal(path, body, timeoutMs, retryOnEof = true, headers = headers)
    }

    //  Bearer helper (already safe)
    fun postJsonAuth(path: String, body: JSONObject, token: String, timeoutMs: Int = DEFAULT_TIMEOUT_MS): ApiResult {
        val h = if (token.isBlank()) emptyMap() else mapOf("Authorization" to "Bearer $token")
        return postJsonInternal(path, body, timeoutMs, retryOnEof = true, headers = h)
    }

    //  REQUIRED by any AuthApi
    fun postJsonWithAuth(path: String, body: JSONObject, token: String, timeoutMs: Int = DEFAULT_TIMEOUT_MS): ApiResult {
        return if (token.isBlank()) {
            postJson(path, body, timeoutMs)
        } else {
            postJsonAuth(path, body, token, timeoutMs)
        }
    }

    fun postForm(path: String, params: Map<String, String>, timeoutMs: Int = DEFAULT_TIMEOUT_MS): ApiResult {
        val fullUrl = BASE_URL + path
        System.setProperty("http.keepAlive", "false")
        
        var conn: HttpURLConnection? = null

        fun readAll(stream: InputStream?): String {
            if (stream == null) return ""
            return stream.bufferedReader().use(BufferedReader::readText)
        }

        try {
            // Build Form Data Body
            val postData = StringBuilder()
            for ((key, value) in params) {
                if (postData.isNotEmpty()) postData.append('&')
                postData.append(java.net.URLEncoder.encode(key, "UTF-8"))
                postData.append('=')
                postData.append(java.net.URLEncoder.encode(value, "UTF-8"))
            }
            val bytes = postData.toString().toByteArray(Charsets.UTF_8)

            val url = URL(fullUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                instanceFollowRedirects = false
                useCaches = false
                doInput = true
                doOutput = true
                connectTimeout = timeoutMs
                readTimeout = timeoutMs

                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                setRequestProperty("Content-Length", bytes.size.toString())
                setRequestProperty("Accept", "*/*")
                setRequestProperty("Connection", "close")
            }

            conn.outputStream.use { os ->
                os.write(bytes)
                os.flush()
            }

            val code = conn.responseCode
            val text = if (code in 200..299) readAll(conn.inputStream) else readAll(conn.errorStream)
            val json = runCatching { JSONObject(text) }.getOrNull()

            if (json == null) {
                if (text.contains("Success", ignoreCase = true)) {
                     return ApiResult(true, code, null, null, fullUrl)
                }
                
                android.util.Log.e("ApiClient", "JSON Parse Error on $fullUrl. Code: $code. Response: $text")
                val snippet = if (text.length > 200) text.take(200) + "..." else text
                return ApiResult(false, code, null, "Server Error ($code): Invalid JSON. Response: $snippet", fullUrl)
            }

            val ok = (code in 200..299) && (json.optBoolean("ok", false) == true || json.optString("status") == "success" || json.optBoolean("success", false) == true)

             return ApiResult(
                ok = ok,
                httpCode = code,
                json = json,
                errorMessage =
                    json.optString("error").takeIf { it.isNotBlank() }
                        ?: json.optString("message").takeIf { !ok && it.isNotBlank() }
                        ?: "Unknown Error. JSON: $json",
                url = fullUrl
            )

        } catch (e: Exception) {
            return ApiResult(false, 0, null, "${e.javaClass.simpleName}: ${e.message}", fullUrl)
        } finally {
            conn?.disconnect()
        }
    }

    private fun postJsonInternal(
        path: String,
        body: JSONObject,
        timeoutMs: Int,
        retryOnEof: Boolean,
        headers: Map<String, String>
    ): ApiResult {
        val fullUrl = BASE_URL + path

        // fixes XAMPP intermittent EOF
        System.setProperty("http.keepAlive", "false")

        var conn: HttpURLConnection? = null

        fun readAll(stream: InputStream?): String {
            if (stream == null) return ""
            return stream.bufferedReader().use(BufferedReader::readText)
        }

        try {
            val url = URL(fullUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                instanceFollowRedirects = false
                useCaches = false
                doInput = true
                doOutput = true

                connectTimeout = timeoutMs
                readTimeout = timeoutMs

                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Accept-Encoding", "identity")
                setRequestProperty("Connection", "close")

                for ((k, v) in headers) setRequestProperty(k, v)
            }

            val bytes = body.toString().toByteArray(Charsets.UTF_8)
            conn.setFixedLengthStreamingMode(bytes.size)

            conn.outputStream.use { os ->
                os.write(bytes)
                os.flush()
            }

            val code = conn.responseCode
            val text = if (code in 200..299) readAll(conn.inputStream) else readAll(conn.errorStream)
            val json = runCatching { JSONObject(text) }.getOrNull()

            if (json == null) {
                // FALLBACK: If server returns plain text "Success" instead of JSON
                if (text.contains("Success", ignoreCase = true)) {
                    return ApiResult(
                        ok = true,
                        httpCode = code,
                        json = null,
                        errorMessage = null,
                        url = fullUrl
                    )
                }

                // Log the raw text for debugging
                android.util.Log.e("ApiClient", "JSON Parse Error on $fullUrl. Code: $code. Response: $text")
                val snippet = if (text.length > 200) text.take(200) + "..." else text
                return ApiResult(false, code, null, "Server Error ($code): Invalid JSON. Response: $snippet", fullUrl)
            }

            val ok = (code in 200..299) && (json.optBoolean("ok", false) == true || json.optString("status") == "success" || json.optBoolean("success", false) == true)

            return ApiResult(
                ok = ok,
                httpCode = code,
                json = json,
                errorMessage =
                    json.optString("error").takeIf { it.isNotBlank() }
                        ?: json.optString("message").takeIf { !ok && it.isNotBlank() }
                        ?: "Unknown Error. JSON: $json",
                url = fullUrl
            )
        } catch (e: ProtocolException) {
            if (retryOnEof) {
                return postJsonInternal(path, body, timeoutMs, retryOnEof = false, headers = headers)
            }
            return ApiResult(false, 0, null, "ProtocolException: ${e.message}", fullUrl)
        } catch (e: Exception) {
            return ApiResult(false, 0, null, "${e.javaClass.simpleName}: ${e.message}", fullUrl)
        } finally {
            conn?.disconnect()
        }
    }

    private fun getJsonInternal(
        fullUrl: String,
        timeoutMs: Int
    ): ApiResult {
        // fixes XAMPP intermittent EOF
        System.setProperty("http.keepAlive", "false")

        var conn: HttpURLConnection? = null

        fun readAll(stream: InputStream?): String {
            if (stream == null) return ""
            return stream.bufferedReader().use(BufferedReader::readText)
        }

        try {
            val url = URL(fullUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                useCaches = false
                doInput = true
                doOutput = false // GET has no body

                connectTimeout = timeoutMs
                readTimeout = timeoutMs

                setRequestProperty("Accept", "application/json")
                setRequestProperty("Connection", "close")
            }

            val code = conn.responseCode
            val text = if (code in 200..299) readAll(conn.inputStream) else readAll(conn.errorStream)
            
            // For GET, the response might be a JSONArray or JSONObject. 
            // Our ApiResult expects a JSONObject 'json' field.
            // If it's a JSONArray, we'll wrap it in a JSONObject: {"items": [...]}
            val json = try {
                 if (text.trim().startsWith("[")) {
                     val array = org.json.JSONArray(text)
                     JSONObject().put("items", array)
                 } else {
                     JSONObject(text)
                 }
            } catch (e: Exception) { null }

            if (json == null) {
                // FALLBACK: If server returns plain text "Success" instead of JSON
                if (text.contains("Success", ignoreCase = true)) {
                    return ApiResult(true, code, null, null, fullUrl)
                }

                android.util.Log.e("ApiClient", "JSON Parse Error on $fullUrl. Code: $code. Response: $text")
                val snippet = if (text.length > 200) text.take(200) + "..." else text
                return ApiResult(false, code, null, "Server Error ($code): Invalid JSON. Response: $snippet", fullUrl)
            }

            // For search_food.php, it returns a list directly or {"error":...}
            // If we wrapped it in "items", then it's success (assuming list is not empty or empty list is valid)
            val ok = (code in 200..299) && (json.has("items") || json.optBoolean("ok", true)) 

            return ApiResult(
                ok = ok,
                httpCode = code,
                json = json,
                errorMessage =
                    json.optString("error").takeIf { it.isNotBlank() }
                        ?: json.optString("message").takeIf { !ok && it.isNotBlank() }
                        ?: "Unknown Error. JSON: $json",
                url = fullUrl
            )
        } catch (e: Exception) {
            return ApiResult(false, 0, null, "${e.javaClass.simpleName}: ${e.message}", fullUrl)
        } finally {
            conn?.disconnect()
        }
    }
}
