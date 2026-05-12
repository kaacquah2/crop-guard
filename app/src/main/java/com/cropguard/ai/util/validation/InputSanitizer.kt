package com.cropguard.ai.util.validation

/**
 * Utility responsible for sanitizing user-provided text input.
 */
class InputSanitizer {

    /**
     * Strips HTML and script tags and normalizes whitespace.
     */
    fun sanitizeText(input: String): String {
        val withoutScripts = input.replace(
            Regex("<script\\b[^<]*(?:(?!</script>)<[^<]*)*</script>", RegexOption.IGNORE_CASE),
            ""
        )
        val withoutTags = withoutScripts.replace(Regex("<.*?>"), "")
        return withoutTags.replace("\\s+".toRegex(), " ").trim()
    }

    /**
     * Removes scripts/tags without trimming or collapsing spaces.
     * Use while the user is actively typing to avoid breaking spacebar input.
     */
    fun sanitizeTextForEditing(input: String): String {
        val withoutScripts = input.replace(
            Regex("<script\\b[^<]*(?:(?!</script>)<[^<]*)*</script>", RegexOption.IGNORE_CASE),
            ""
        )
        return withoutScripts.replace(Regex("<.*?>"), "")
    }

    companion object {
        const val COMMUNITY_POST_MAX = 500

        /**
         * Sanitizes and truncates text to a maximum length.
         */
        fun plainText(input: String, maxLength: Int): String {
            val sanitized = input.replace(Regex("<.*?>"), "").trim()
            return if (sanitized.length > maxLength) {
                sanitized.substring(0, maxLength)
            } else {
                sanitized
            }
        }
    }
}

