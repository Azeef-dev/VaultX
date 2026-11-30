package security

import java.security.SecureRandom

object PasswordGenerator {
    private const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
    private const val DIGITS = "0123456789"
    private const val SPECIAL_CHARS = "!@#$%^&*()-_=+<>?"
    
    private const val ALL_CHARS = UPPERCASE + LOWERCASE + DIGITS + SPECIAL_CHARS
    private val random = SecureRandom()

    fun generate(length: Int = 16): String {
        val password = StringBuilder(length)
        
        // Ensure har category se kam az kam ek character lazmi ho
        password.append(UPPERCASE[random.nextInt(UPPERCASE.length)])
        password.append(LOWERCASE[random.nextInt(LOWERCASE.length)])
        password.append(DIGITS[random.nextInt(DIGITS.length)])
        password.append(SPECIAL_CHARS[random.nextInt(SPECIAL_CHARS.length)])

        // Baaqi characters fill karein
        for (i in 4 until length) {
            password.append(ALL_CHARS[random.nextInt(ALL_CHARS.length)])
        }

        // Characters ko aapas mein shuffle (mix) kar dein
        return password.toString().toList().shuffled().joinToString("")
    }
}