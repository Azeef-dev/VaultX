import model.VaultItem
import security.CryptoEngine
import security.PasswordGenerator
import storage.StorageManager
import java.util.Scanner

fun main() {
    val scanner = Scanner(System.`in`)
    val storage = StorageManager()

    println("==================================================")
    println("           VAULT-X : SECURE TERMINAL LOCKER       ")
    println("==================================================")
    
    print("Master Key enter karein (Isay yaad rakhein!): ")
    val masterKey = scanner.nextLine().trim()

    if (masterKey.isEmpty()) {
        println("Master key khali nahi ho sakti! Program band ho raha hai.")
        return
    }

    while (true) {
        println("\n------------- MAIN MENU -------------")
        println("1. Sara Data Dekhein (View Vault)")
        println("2. Naya Password Save Karein (Add Entry)")
        println("3. Strong Password Generator")
        println("4. Entry Delete Karein")
        println("5. Exit (Safe Close)")
        print("Option chunein (1-5): ")

        when (scanner.nextLine().trim()) {
            "1" -> {
                val items = storage.readAll()
                if (items.isEmpty()) {
                    println("\n[!] Vault bilkul khali hai.")
                } else {
                    println("\n--- AAPKA SECURE DATA ---")
                    items.forEachIndexed { index, item ->
                        val decryptedPass = CryptoEngine.decrypt(item.password, masterKey)
                        println("${index + 1}. Account: ${item.title}")
                        println("   Username: ${item.username}")
                        println("   Password: $decryptedPass")
                        println("------------------------------------")
                    }
                }
            }

            "2" -> {
                print("\nAccount ka naam (e.g., GitHub, Facebook): ")
                val title = scanner.nextLine().trim()
                print("Username/Email: ")
                val username = scanner.nextLine().trim()

                print("Apna password dalein ya 'GEN' likhein auto-generate ke liye: ")
                val passChoice = scanner.nextLine().trim()
                
                val finalPassword = if (passChoice.equals("GEN", ignoreCase = true)) {
                    val gen = PasswordGenerator.generate(16)
                    println("[*] Generated Password: $gen")
                    gen
                } else {
                    passChoice
                }

                // Password ko encrypt karke save karein
                val encryptedPassword = CryptoEngine.encrypt(finalPassword, masterKey)
                val newItem = VaultItem(title, username, encryptedPassword)
                storage.saveItem(newItem)

                println("[SUCCESS] Account successfully Encrypt hokar save ho gaya!")
            }

            "3" -> {
                print("\nKitni length ka password chahiye? (Default 16): ")
                val lenInput = scanner.nextLine().trim()
                val length = lenInput.toIntOrNull() ?: 16
                println("[*] Generated Strong Password: " + PasswordGenerator.generate(length))
            }

            "4" -> {
                val items = storage.readAll()
                if (items.isEmpty()) {
                    println("\n[!] Delete karne ke liye kuch nahi hai.")
                } else {
                    println("\nDelete karne ke liye number chunein:")
                    items.forEachIndexed { index, item ->
                        println("${index + 1}. ${item.title} (${item.username})")
                    }
                    print("Serial Number dalein: ")
                    val num = scanner.nextLine().trim().toIntOrNull()
                    if (num != null && num in 1..items.size) {
                        items.removeAt(num - 1)
                        storage.rewriteAll(items)
                        println("[SUCCESS] Entry delete ho gayi.")
                    } else {
                        println("[ERROR] Galat number select kiya.")
                    }
                }
            }

            "5" -> {
                println("\nVaultX Lock ho gaya. Khuda Hafiz!")
                break
            }

            else -> println("[!] Galat option. Dobara koshish karein.")
        }
    }
}