package model

data class VaultItem(
    val title: String,       // Account Name (e.g., Facebook, Google)
    val username: String,    // Email ya Username
    val password: String     // Encrypted Password
) {
    // File mein save karne ke liye format (CSV format)
    fun toRawString(): String {
        return "$title|$username|$password"
    }

    companion object {
        // File se read karne ke liye logic
        fun fromRawString(line: String): VaultItem? {
            val parts = line.split("|")
            return if (parts.size == 3) {
                VaultItem(parts[0], parts[1], parts[2])
            } else {
                null
            }
        }
    }
}