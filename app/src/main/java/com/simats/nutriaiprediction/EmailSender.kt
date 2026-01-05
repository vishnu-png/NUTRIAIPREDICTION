package com.simats.nutriaiprediction

import android.os.AsyncTask
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object EmailSender {

    // REPLACE WITH YOUR GMAIL CREDENTIALS
    // NOTE: If using a regular password fails, you MUST use an App Password (https://myaccount.google.com/apppasswords)
    private const val SENDER_EMAIL = "kundavenkataramanaihramanaih@gmail.com"
    private const val SENDER_PASSWORD = "fkvroxalzwxkwtsr"
    
    // Set this to true to bypass email sending and show OTP in a Toast
    private const val MOCK_MODE = false

    interface EmailCallback {
        fun onSuccess()
        fun onFailure(errorMessage: String)
    }

    fun sendOtp(context: android.content.Context, recipientEmail: String, otp: String, callback: EmailCallback) {
        if (MOCK_MODE) {
             android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                 android.widget.Toast.makeText(context, "DEBUG: OTP is $otp", android.widget.Toast.LENGTH_LONG).show()
                 callback.onSuccess()
             }, 1000)
             return
        }
        SendEmailTask(recipientEmail, otp, callback).execute()
    }

    private class SendEmailTask(
        private val recipientEmail: String,
        private val otp: String,
        private val callback: EmailCallback
    ) : AsyncTask<Void, Void, String?>() {

        override fun doInBackground(vararg params: Void?): String? {
            return try {
                val props = Properties()
                props["mail.smtp.auth"] = "true"
                props["mail.smtp.starttls.enable"] = "true"
                props["mail.smtp.host"] = "smtp.gmail.com"
                props["mail.smtp.port"] = "587"

                val session = Session.getInstance(props, object : Authenticator() {
                    override fun getPasswordAuthentication(): PasswordAuthentication {
                        return PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD)
                    }
                })

                val message = MimeMessage(session)
                message.setFrom(InternetAddress(SENDER_EMAIL, "NutriAI App"))
                message.addRecipient(Message.RecipientType.TO, InternetAddress(recipientEmail))
                message.subject = "Your NutriAI Verification Code"
                
                // HTML Content matching the user's requested style
                val htmlContent = """
                    <div style="font-family: sans-serif; max-width: 500px; margin: auto; border: 1px solid #ddd; border-radius: 8px; overflow: hidden; background-color: #fff;">
                        <div style="background-color: #00A67E; padding: 20px; color: white;">
                            <h2 style="margin: 0;">NutriAI</h2>
                            <p style="margin: 5px 0 0 0; opacity: 0.9;">Verify your email</p>
                        </div>
                        <div style="padding: 20px;">
                            <h3 style="margin-top: 0; color: #333;">Hi User,</h3>
                            <p style="color: #555; line-height: 1.5;">Use the one-time password (OTP) below to continue. For your security, please don't share this code with anyone.</p>
                            
                            <div style="background-color: #1F2937; color: white; padding: 20px; text-align: center; font-size: 32px; font-weight: bold; border-radius: 8px; letter-spacing: 5px; margin: 30px 0;">
                                $otp
                            </div>
                            
                            <p style="color: #999; font-size: 14px; text-align: center;">Expires in 10 minutes</p>
                            <hr style="border: none; border-top: 1px solid #eee; margin: 20px 0;">
                            <p style="color: #aaa; font-size: 12px; text-align: center;">Sent by NutriAI Prediction App</p>
                        </div>
                    </div>
                """.trimIndent()

                message.setContent(htmlContent, "text/html; charset=utf-8")

                Transport.send(message)
                null // Success
            } catch (e: Exception) {
                e.printStackTrace()
                e.message ?: "Unknown error occurred"
            }
        }

        override fun onPostExecute(errorMessage: String?) {
            if (errorMessage == null) {
                callback.onSuccess()
            } else {
                callback.onFailure(errorMessage)
            }
        }
    }
}
