package com.example.Helpers

import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

class OTP_Helper {

    fun generateSecureCode(): String {
        val secureRandom = SecureRandom()
        // Generates 6 random numbers from 0-9 and joins them into a single string
        return (1..6).map { secureRandom.nextInt(10) }.joinToString("")
    }

    // Create a cache where the Key is a String (e.g., phone number or user ID)
    // and the Value is a String (e.g., the 6-digit code).
    private val codeCache: Cache<String, String> = Caffeine.newBuilder()
        .expireAfterWrite(5, TimeUnit.MINUTES) // Automatically deletes after 5 mins
        .maximumSize(10_000) // Prevents out-of-memory errors if under heavy load
        .build()

    fun saveCode(phoneNumber: String, code: String) {
        // Store the code in the cache
        codeCache.put(phoneNumber, code)
        println("Code saved! It will expire in 5 minutes.")
    }

    fun verifyCode(phoneNumber: String, inputCode: String): Boolean {
        // Retrieve the code. Returns null if it doesn't exist or has expired.
        val storedCode = codeCache.getIfPresent(phoneNumber)

        return if (storedCode == inputCode) {
            // Optional: invalidate the code after successful use so it can't be used again
            codeCache.invalidate(phoneNumber)
            true
        } else {
            false
        }
    }
}

