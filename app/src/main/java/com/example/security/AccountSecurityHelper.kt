package com.example.security

object AccountSecurityHelper {
    val SECURITY_QUESTIONS = listOf(
        "What was your favorite high school nickname?",
        "Which primary school did you attend?",
        "What is your mother's first name?",
        "Which town or estate did you grow up in?",
        "What was your first campus roommate's name?",
        "What is your favorite Kenyan meal?",
        "Who was your favorite high school teacher?",
        "What is the name of your favorite childhood team?"
    )

    fun normalizeAnswer(answer: String): String {
        return answer.trim().lowercase().replace(Regex("\\s+"), " ")
    }

    fun validateStudentPassword(password: String): String? {
        if (password.length < 8) {
            return "Password must be at least 8 characters."
        }
        return null
    }

    fun validateSecurityAnswer(answer: String): String? {
        val clean = normalizeAnswer(answer)
        if (clean.length < 2) {
            return "Security answer must be at least 2 characters."
        }
        return null
    }

    fun hashSecret(raw: String, saltBase64: String): String {
        return AdminSecurityHelper.hashPassword(raw, saltBase64)
    }

    fun verifySecret(raw: String, expectedHash: String, saltBase64: String): Boolean {
        return AdminSecurityHelper.verifyPassword(raw, expectedHash, saltBase64)
    }

    fun generateSaltBase64(): String = AdminSecurityHelper.generateSaltBase64()

    fun generateTemporaryResetPassword(): String {
        return AdminSecurityHelper.generateOneTimePassword(length = 10)
    }
}
