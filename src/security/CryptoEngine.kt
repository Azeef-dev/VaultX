package security

import java.security.MessageDigest
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object CryptoEngine {
    private const val ALGORITHM = "AES"

    // Master password ko 256-bit AES key mein convert karna
    private fun generateKey(masterKey: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = masterKey.toByteArray(Charsets.UTF_8)
        val key = digest.digest(bytes)
        return SecretKeySpec(key, ALGORITHM)
    }

    // Text ko encrypt (code) karna
    fun encrypt(data: String, masterKey: String): String {
        val secretKey = generateKey(masterKey)
        val cipher = Cipher.getInstance(ALGORITHM)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val encryptedBytes = cipher.doFinal(data.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(encryptedBytes)
    }

    // Encrypted text ko decrypt (wapis normal) karna
    fun decrypt(encryptedData: String, masterKey: String): String {
        return try {
            val secretKey = generateKey(masterKey)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, secretKey)
            val decodedBytes = Base64.getDecoder().decode(encryptedData)
            String(cipher.doFinal(decodedBytes), Charsets.UTF_8)
        } catch (e: Exception) {
            "DECRYPTION_FAILED" // Agar master password galat hua
        }
    }
}