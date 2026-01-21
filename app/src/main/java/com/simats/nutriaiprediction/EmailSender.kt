package com.simats.nutriaiprediction

import android.os.Handler
import android.os.Looper
import org.json.JSONObject

object EmailSender {

    interface EmailCallback {
        fun onSuccess()
        fun onFailure(errorMessage: String)
    }

    fun sendOtp(context: android.content.Context, recipientEmail: String, otp: String, callback: EmailCallback) {
        // Run in background thread because network operations cannot be on Main Thread
        Thread {
            try {
                // Prepare JSON Body
                val body = JSONObject()
                body.put("email", recipientEmail)
                body.put("otp", otp)

                // Call the new Backend API
                val result = ApiClient.postJson("send_otp_email.php", body)

                // Handle Result on Main Thread
                Handler(Looper.getMainLooper()).post {
                    if (result.ok) {
                        callback.onSuccess()
                    } else {
                        callback.onFailure(result.errorMessage ?: "Failed to send email")
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Handler(Looper.getMainLooper()).post {
                    callback.onFailure("Network Error: ${e.message}")
                }
            }
        }.start()
    }
}
