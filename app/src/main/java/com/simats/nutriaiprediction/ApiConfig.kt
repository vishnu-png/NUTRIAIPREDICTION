package com.simats.nutriaiprediction

object ApiConfig {
    // --- SERVER CONFIGURATION ---
    // Set this to TRUE when you upload to your real server
    private const val IS_PRODUCTION = false

    // 1. Production URL (Your Domain)
    private const val PROD_URL = "https://your-domain.com/nutriai_backend/"

    // 2. Local Testing URL (Your Computer IP)
    private const val LOCAL_URL = "http://180.235.121.253:8087/nutriai_backend/"
    
    // Auto-Selects based on the flag above
    val BASE_URL = if (IS_PRODUCTION) PROD_URL else LOCAL_URL
}
