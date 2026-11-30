package storage

import model.VaultItem
import java.io.File

class StorageManager(filePath: String = "vault_data.enc") {
    private val file = File(filePath)

    init {
        if (!file.exists()) {
            file.createNewFile()
        }
    }

    // Saare items read karna
    fun readAll(): MutableList<VaultItem> {
        val items = mutableListOf<VaultItem>()
        file.forEachLine { line ->
            VaultItem.fromRawString(line)?.let { items.add(it) }
        }
        return items
    }

    // Naya item save karna
    fun saveItem(item: VaultItem) {
        file.appendText(item.toRawString() + "\n")
    }

    // Update ya delete ke baad puri file dobara rewrite karna
    fun rewriteAll(items: List<VaultItem>) {
        file.printWriter().use { out ->
            items.forEach { out.println(it.toRawString()) }
        }
    }
}