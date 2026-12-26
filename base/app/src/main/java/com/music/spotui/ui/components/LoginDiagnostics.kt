package com.music.spotui.ui.components

/**
 * Classifies a Spotify login page error the way SpotMusic does, so the screen
 * can say what went wrong instead of a generic failure.
 */
object LoginDiagnostics {
    fun category(text: String): String {
        val t = text.lowercase().replace(Regex("\\s+"), " ").take(4096)
        return when {
            t.contains("isn't linked") || t.contains("is not linked") ||
                t.contains("couldn't find") || t.contains("no account") -> "account_not_found"
            t.contains("too many") || t.contains("try again later") || t.contains("rate limit") -> "rate_limited"
            t.contains("incorrect") && (t.contains("password") || t.contains("username")) -> "credentials_rejected"
            t.contains("expired") && (t.contains("code") || t.contains("link")) -> "verification_rejected"
            t.contains("something went wrong") || t.contains("unable to log") -> "provider_error"
            t.contains("check your email") || t.contains("enter the code") -> "verification_instructions"
            else -> "none"
        }
    }

    fun message(category: String): String = when (category) {
        "account_not_found" -> "No Spotify account for that email."
        "rate_limited" -> "Too many tries. Wait a minute and try again."
        "credentials_rejected" -> "Wrong email or password."
        "verification_rejected" -> "That code has expired or is wrong."
        "provider_error" -> "Spotify could not sign you in. Try again."
        "verification_instructions" -> "Check your email for the code."
        else -> ""
    }
}
