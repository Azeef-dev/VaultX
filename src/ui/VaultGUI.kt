package ui

import model.VaultItem
import security.CryptoEngine
import security.PasswordGenerator
import storage.StorageManager
import java.awt.*
import java.awt.datatransfer.StringSelection
import javax.swing.*
import javax.swing.border.EmptyBorder
import javax.swing.border.LineBorder
import javax.swing.table.DefaultTableModel

// Modern Dark Theme Colors
val BG_DARK = Color(24, 24, 37)
val BG_PANEL = Color(30, 30, 46)
val BG_INPUT = Color(49, 50, 68)
val TEXT_MAIN = Color(205, 214, 244)
val ACCENT_BLUE = Color(137, 180, 250)
val ACCENT_GREEN = Color(166, 227, 161)
val ACCENT_RED = Color(243, 139, 168)

// 1. LOGIN SCREEN WINDOW
class LoginWindow : JFrame("VaultX - Security Login") {
    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(420, 260)
        setLocationRelativeTo(null)
        isResizable = false

        val panel = JPanel(BorderLayout(15, 15))
        panel.background = BG_DARK
        panel.border = EmptyBorder(25, 30, 25, 30)

        val title = JLabel("🔐 VAULT-X LOCKER", SwingConstants.CENTER)
        title.font = Font("Segoe UI", Font.BOLD, 22)
        title.foreground = ACCENT_BLUE
        panel.add(title, BorderLayout.NORTH)

        val centerPanel = JPanel(GridLayout(2, 1, 8, 8))
        centerPanel.background = BG_DARK

        val label = JLabel("Apni Secret Master Key Enter Karein:")
        label.foreground = TEXT_MAIN
        label.font = Font("Segoe UI", Font.PLAIN, 14)

        val passField = JPasswordField()
        passField.background = BG_INPUT
        passField.foreground = Color.WHITE
        passField.caretColor = Color.WHITE
        passField.font = Font("Consolas", Font.BOLD, 16)
        passField.border = BorderFactory.createCompoundBorder(
            LineBorder(ACCENT_BLUE, 1),
            EmptyBorder(5, 10, 5, 10)
        )

        centerPanel.add(label)
        centerPanel.add(passField)
        panel.add(centerPanel, BorderLayout.CENTER)

        val unlockBtn = JButton("UNLOCK VAULT")
        unlockBtn.background = ACCENT_BLUE
        unlockBtn.foreground = BG_DARK
        unlockBtn.font = Font("Segoe UI", Font.BOLD, 14)
        unlockBtn.isFocusPainted = false
        unlockBtn.isBorderPainted = false
        unlockBtn.preferredSize = Dimension(100, 40)
        unlockBtn.cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)

        val loginAction = {
            val key = String(passField.password).trim()
            if (key.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Master Key khali nahi ho sakti!", "Error", JOptionPane.ERROR_MESSAGE)
            } else {
                dispose() // Login window band karein
                VaultDashboard(key).isVisible = true // Main App kholein
            }
        }

        unlockBtn.addActionListener { loginAction() }
        passField.addActionListener { loginAction() } // Enter dabane par bhi khul jaye

        panel.add(unlockBtn, BorderLayout.SOUTH)
        add(panel)
    }
}

// 2. MAIN DASHBOARD WINDOW
class VaultDashboard(private val masterKey: String) : JFrame("VaultX - Secure Password Manager") {
    private val storage = StorageManager()
    private val tableModel = object : DefaultTableModel(arrayOf("Account", "Username / Email", "Password"), 0) {
        override fun isCellEditable(row: Int, column: Int) = false
    }
    private val table = JTable(tableModel)

    private val titleField = createInputField()
    private val userField = createInputField()
    private val passField = createInputField()

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(900, 550)
        setLocationRelativeTo(null)

        val mainPanel = JPanel(BorderLayout(15, 15))
        mainPanel.background = BG_DARK
        mainPanel.border = EmptyBorder(20, 20, 20, 20)

        // Header
        val header = JLabel("🛡️ VAULT-X // AES-256 ENCRYPTED PASSWORD MANAGER")
        header.font = Font("Segoe UI", Font.BOLD, 18)
        header.foreground = ACCENT_BLUE
        mainPanel.add(header, BorderLayout.NORTH)

        // Left Panel (Add Account Form)
        val formPanel = JPanel()
        formPanel.layout = BoxLayout(formPanel, BoxLayout.Y_AXIS)
        formPanel.background = BG_PANEL
        formPanel.border = BorderFactory.createCompoundBorder(
            LineBorder(Color(69, 71, 90), 1),
            EmptyBorder(20, 20, 20, 20)
        )
        formPanel.preferredSize = Dimension(320, 0)

        val formTitle = JLabel("➕ Naya Account Save Karein")
        formTitle.font = Font("Segoe UI", Font.BOLD, 16)
        formTitle.foreground = TEXT_MAIN
        formTitle.alignmentX = Component.LEFT_ALIGNMENT
        formPanel.add(formTitle)
        formPanel.add(Box.createVerticalStrut(20))

        formPanel.add(createLabel("Account Name (e.g. Google, FB):"))
        formPanel.add(Box.createVerticalStrut(5))
        formPanel.add(titleField)
        formPanel.add(Box.createVerticalStrut(15))

        formPanel.add(createLabel("Username / Email:"))
        formPanel.add(Box.createVerticalStrut(5))
        formPanel.add(userField)
        formPanel.add(Box.createVerticalStrut(15))

        formPanel.add(createLabel("Password:"))
        formPanel.add(Box.createVerticalStrut(5))
        formPanel.add(passField)
        formPanel.add(Box.createVerticalStrut(15))

        val genBtn = createButton("⚡ Auto-Generate Strong Password", BG_INPUT, ACCENT_BLUE)
        genBtn.addActionListener {
            passField.text = PasswordGenerator.generate(16)
        }
        formPanel.add(genBtn)
        formPanel.add(Box.createVerticalStrut(15))

        val saveBtn = createButton("🔒 Encrypt & Save to Vault", ACCENT_GREEN, BG_DARK)
        saveBtn.addActionListener { saveAccount() }
        formPanel.add(saveBtn)

        mainPanel.add(formPanel, BorderLayout.WEST)

        // Right Panel (Data Table & Actions)
        val rightPanel = JPanel(BorderLayout(10, 10))
        rightPanel.background = BG_DARK

        // Table Styling
        table.background = BG_PANEL
        table.foreground = TEXT_MAIN
        table.font = Font("Consolas", Font.PLAIN, 14)
        table.rowHeight = 32
        table.gridColor = Color(49, 50, 68)
        table.selectionBackground = ACCENT_BLUE
        table.selectionForeground = BG_DARK
        table.tableHeader.background = BG_INPUT
        table.tableHeader.foreground = ACCENT_BLUE
        table.tableHeader.font = Font("Segoe UI", Font.BOLD, 14)

        val scrollPane = JScrollPane(table)
        scrollPane.viewport.background = BG_PANEL
        scrollPane.border = LineBorder(Color(69, 71, 90), 1)
        rightPanel.add(scrollPane, BorderLayout.CENTER)

        // Bottom Action Buttons
        val actionPanel = JPanel(FlowLayout(FlowLayout.RIGHT, 10, 0))
        actionPanel.background = BG_DARK

        val copyBtn = createButton("📋 Copy Password", ACCENT_BLUE, BG_DARK)
        copyBtn.preferredSize = Dimension(160, 38)
        copyBtn.addActionListener { copySelectedPassword() }

        val deleteBtn = createButton("🗑️ Delete Selected", ACCENT_RED, BG_DARK)
        deleteBtn.preferredSize = Dimension(160, 38)
        deleteBtn.addActionListener { deleteSelectedAccount() }

        actionPanel.add(copyBtn)
        actionPanel.add(deleteBtn)
        rightPanel.add(actionPanel, BorderLayout.SOUTH)

        mainPanel.add(rightPanel, BorderLayout.CENTER)
        add(mainPanel)

        loadVaultData()
    }

    private fun loadVaultData() {
        tableModel.rowCount = 0
        val items = storage.readAll()
        for (item in items) {
            val decPass = CryptoEngine.decrypt(item.password, masterKey)
            tableModel.addRow(arrayOf(item.title, item.username, decPass))
        }
    }

    private fun saveAccount() {
        val title = titleField.text.trim()
        val user = userField.text.trim()
        val pass = passField.text.trim()

        if (title.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Saare fields fill karna zaroori hai!", "Warning", JOptionPane.WARNING_MESSAGE)
            return
        }

        val encrypted = CryptoEngine.encrypt(pass, masterKey)
        storage.saveItem(VaultItem(title, user, encrypted))

        titleField.text = ""
        userField.text = ""
        passField.text = ""

        loadVaultData()
    }

    private fun copySelectedPassword() {
        val row = table.selectedRow
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pehle table mein se kisi account par click karein!", "Info", JOptionPane.INFORMATION_MESSAGE)
            return
        }
        val pass = tableModel.getValueAt(row, 2).toString()
        val selection = StringSelection(pass)
        Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, null)
        JOptionPane.showMessageDialog(this, "Password Clipboard par Copy ho gaya!", "Copied", JOptionPane.INFORMATION_MESSAGE)
    }

    private fun deleteSelectedAccount() {
        val row = table.selectedRow
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Delete karne ke liye kisi row par click karein!", "Info", JOptionPane.INFORMATION_MESSAGE)
            return
        }
        val items = storage.readAll()
        if (row in items.indices) {
            items.removeAt(row)
            storage.rewriteAll(items)
            loadVaultData()
        }
    }

    // Helper UI Builders
    private fun createLabel(text: String): JLabel {
        val lbl = JLabel(text)
        lbl.foreground = TEXT_MAIN
        lbl.font = Font("Segoe UI", Font.PLAIN, 13)
        lbl.alignmentX = Component.LEFT_ALIGNMENT
        return lbl
    }

    private fun createInputField(): JTextField {
        val field = JTextField()
        field.maximumSize = Dimension(Int.MAX_VALUE, 36)
        field.background = BG_INPUT
        field.foreground = Color.WHITE
        field.caretColor = Color.WHITE
        field.font = Font("Consolas", Font.PLAIN, 14)
        field.border = BorderFactory.createCompoundBorder(
            LineBorder(Color(88, 91, 112), 1),
            EmptyBorder(5, 8, 5, 8)
        )
        field.alignmentX = Component.LEFT_ALIGNMENT
        return field
    }

    private fun createButton(text: String, bg: Color, fg: Color): JButton {
        val btn = JButton(text)
        btn.maximumSize = Dimension(Int.MAX_VALUE, 40)
        btn.background = bg
        btn.foreground = fg
        btn.font = Font("Segoe UI", Font.BOLD, 13)
        btn.isFocusPainted = false
        btn.isBorderPainted = false
        btn.cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        btn.alignmentX = Component.LEFT_ALIGNMENT
        return btn
    }
}