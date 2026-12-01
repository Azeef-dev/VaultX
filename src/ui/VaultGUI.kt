package ui

import model.VaultItem
import security.CryptoEngine
import security.PasswordGenerator
import storage.StorageManager
import java.awt.*
import java.awt.datatransfer.StringSelection
import java.awt.event.FocusAdapter
import java.awt.event.FocusEvent
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.geom.*
import java.io.File
import java.net.URI
import javax.swing.*
import javax.swing.border.EmptyBorder
import javax.swing.table.DefaultTableCellRenderer
import javax.swing.table.DefaultTableModel

// ================= VIP COLOR PALETTE (SaaS Dark Slate & Indigo) =================
object Theme {
    val BG_ROOT = Color(15, 17, 26)         // Deepest Background
    val BG_CARD = Color(23, 25, 38)         // Card / Panel Background
    val BG_INPUT = Color(32, 36, 54)        // Input Field Background
    val BG_HOVER = Color(42, 47, 70)        // Table / Button Hover
    val BORDER = Color(46, 52, 78)          // Subtle Borders

    val PRIMARY = Color(99, 102, 241)       // VIP Indigo Accent
    val PRIMARY_HOVER = Color(129, 140, 248)
    val SUCCESS = Color(16, 185, 129)       // Emerald Green
    val SUCCESS_HOVER = Color(52, 211, 153)
    val DANGER = Color(239, 68, 68)         // Crimson Red
    val DANGER_HOVER = Color(248, 113, 113)
    val WARNING = Color(245, 158, 11)       // Amber

    val TEXT_WHITE = Color(248, 250, 252)
    val TEXT_MUTED = Color(148, 163, 184)
}

// ================= POPPINS FONT AUTO-LOADER =================
object FontManager {
    private var poppinsRegular: Font? = null
    private var poppinsBold: Font? = null

    init {
        try {
            val fontDir = File("assets/fonts")
            if (!fontDir.exists()) fontDir.mkdirs()

            val regFile = File(fontDir, "Poppins-Regular.ttf")
            val boldFile = File(fontDir, "Poppins-SemiBold.ttf")

            if (!regFile.exists()) {
                URI("https://github.com/google/fonts/raw/main/ofl/poppins/Poppins-Regular.ttf").toURL()
                    .openStream().use { input -> regFile.outputStream().use { input.copyTo(it) } }
            }
            if (!boldFile.exists()) {
                URI("https://github.com/google/fonts/raw/main/ofl/poppins/Poppins-SemiBold.ttf").toURL()
                    .openStream().use { input -> boldFile.outputStream().use { input.copyTo(it) } }
            }

            val ge = GraphicsEnvironment.getLocalGraphicsEnvironment()
            poppinsRegular = Font.createFont(Font.TRUETYPE_FONT, regFile).also { ge.registerFont(it) }
            poppinsBold = Font.createFont(Font.TRUETYPE_FONT, boldFile).also { ge.registerFont(it) }
        } catch (e: Exception) {
            // Fallback if offline
            poppinsRegular = Font("SansSerif", Font.PLAIN, 14)
            poppinsBold = Font("SansSerif", Font.BOLD, 14)
        }
    }

    fun regular(size: Float): Font = poppinsRegular?.deriveFont(Font.PLAIN, size) ?: Font("SansSerif", Font.PLAIN, size.toInt())
    fun bold(size: Float): Font = poppinsBold?.deriveFont(Font.BOLD, size) ?: Font("SansSerif", Font.BOLD, size.toInt())
    fun mono(size: Int): Font = Font("Consolas", Font.PLAIN, size)
}

// ================= PURE VECTOR ICON ENGINE (NO EMOJIS) =================
enum class IconType { SHIELD, LOCK, KEY, BOLT, PLUS, COPY, TRASH, EYE, SEARCH }

class VectorIcon(private val type: IconType, private val size: Int = 18, private val color: Color = Color.WHITE) : Icon {
    override fun getIconWidth(): Int = size
    override fun getIconHeight(): Int = size

    override fun paintIcon(c: Component?, g: Graphics, x: Int, y: Int) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)
        g2.translate(x, y)
        g2.color = color
        val s = size.toDouble()
        g2.stroke = BasicStroke((s * 0.11).toFloat(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)

        when (type) {
            IconType.SHIELD -> {
                val p = Path2D.Double()
                p.moveTo(s * 0.5, s * 0.1)
                p.lineTo(s * 0.85, s * 0.25)
                p.curveTo(s * 0.85, s * 0.6, s * 0.75, s * 0.8, s * 0.5, s * 0.92)
                p.curveTo(s * 0.25, s * 0.8, s * 0.15, s * 0.6, s * 0.15, s * 0.25)
                p.closePath()
                g2.draw(p)
                // Inner check
                val chk = Path2D.Double()
                chk.moveTo(s * 0.36, s * 0.52)
                chk.lineTo(s * 0.46, s * 0.62)
                chk.lineTo(s * 0.66, s * 0.40)
                g2.draw(chk)
            }
            IconType.LOCK -> {
                g2.draw(RoundRectangle2D.Double(s * 0.2, s * 0.45, s * 0.6, s * 0.45, 6.0, 6.0))
                g2.draw(Arc2D.Double(s * 0.32, s * 0.15, s * 0.36, s * 0.5, 0.0, 180.0, Arc2D.OPEN))
                g2.fill(Ellipse2D.Double(s * 0.44, s * 0.62, s * 0.12, s * 0.12))
            }
            IconType.KEY -> {
                g2.draw(Ellipse2D.Double(s * 0.15, s * 0.3, s * 0.35, s * 0.35))
                g2.draw(Line2D.Double(s * 0.5, s * 0.47, s * 0.85, s * 0.47))
                g2.draw(Line2D.Double(s * 0.7, s * 0.47, s * 0.7, s * 0.65))
                g2.draw(Line2D.Double(s * 0.85, s * 0.47, s * 0.85, s * 0.65))
            }
            IconType.BOLT -> {
                val p = Path2D.Double()
                p.moveTo(s * 0.55, s * 0.1)
                p.lineTo(s * 0.22, s * 0.54)
                p.lineTo(s * 0.50, s * 0.54)
                p.lineTo(s * 0.45, s * 0.9)
                p.lineTo(s * 0.78, s * 0.46)
                p.lineTo(s * 0.50, s * 0.46)
                p.closePath()
                g2.fill(p)
            }
            IconType.PLUS -> {
                g2.draw(Ellipse2D.Double(s * 0.12, s * 0.12, s * 0.76, s * 0.76))
                g2.draw(Line2D.Double(s * 0.5, s * 0.3, s * 0.5, s * 0.7))
                g2.draw(Line2D.Double(s * 0.3, s * 0.5, s * 0.7, s * 0.5))
            }
            IconType.COPY -> {
                g2.draw(RoundRectangle2D.Double(s * 0.32, s * 0.32, s * 0.52, s * 0.55, 5.0, 5.0))
                val p = Path2D.Double()
                p.moveTo(s * 0.25, s * 0.68)
                p.lineTo(s * 0.18, s * 0.68)
                p.lineTo(s * 0.18, s * 0.15)
                p.lineTo(s * 0.68, s * 0.15)
                p.lineTo(s * 0.68, s * 0.25)
                g2.draw(p)
            }
            IconType.TRASH -> {
                g2.draw(Line2D.Double(s * 0.18, s * 0.26, s * 0.82, s * 0.26))
                g2.draw(RoundRectangle2D.Double(s * 0.38, s * 0.14, s * 0.24, s * 0.12, 3.0, 3.0))
                g2.draw(RoundRectangle2D.Double(s * 0.26, s * 0.26, s * 0.48, s * 0.62, 6.0, 6.0))
                g2.draw(Line2D.Double(s * 0.42, s * 0.42, s * 0.42, s * 0.72))
                g2.draw(Line2D.Double(s * 0.58, s * 0.42, s * 0.58, s * 0.72))
            }
            IconType.EYE -> {
                val p = Path2D.Double()
                p.moveTo(s * 0.1, s * 0.5)
                p.quadTo(s * 0.5, s * 0.15, s * 0.9, s * 0.5)
                p.quadTo(s * 0.5, s * 0.85, s * 0.1, s * 0.5)
                g2.draw(p)
                g2.draw(Ellipse2D.Double(s * 0.38, s * 0.38, s * 0.24, s * 0.24))
            }
            IconType.SEARCH -> {
                g2.draw(Ellipse2D.Double(s * 0.15, s * 0.15, s * 0.52, s * 0.52))
                g2.draw(Line2D.Double(s * 0.58, s * 0.58, s * 0.85, s * 0.85))
            }
        }
        g2.dispose()
    }
}

// ================= CUSTOM ROUNDED UI COMPONENTS =================
class RoundedPanel(private val radius: Int = 18, private val bgColor: Color = Theme.BG_CARD, private val borderColor: Color? = Theme.BORDER) : JPanel() {
    init { isOpaque = false }
    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.color = bgColor
        g2.fillRoundRect(0, 0, width - 1, height - 1, radius, radius)
        if (borderColor != null) {
            g2.color = borderColor
            g2.drawRoundRect(0, 0, width - 1, height - 1, radius, radius)
        }
        g2.dispose()
        super.paintComponent(g)
    }
}

class ModernButton(
    text: String,
    iconType: IconType?,
    private val baseColor: Color,
    private val hoverColor: Color,
    textColor: Color = Color.WHITE
) : JButton(text) {
    private var currentColor = baseColor

    init {
        font = FontManager.bold(13f)
        foreground = textColor
        if (iconType != null) {
            icon = VectorIcon(iconType, 16, textColor)
            iconTextGap = 10
        }
        isContentAreaFilled = false
        isFocusPainted = false
        isBorderPainted = false
        cursor = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        border = EmptyBorder(10, 18, 10, 18)

        addMouseListener(object : MouseAdapter() {
            override fun mouseEntered(e: MouseEvent?) { currentColor = hoverColor; repaint() }
            override fun mouseExited(e: MouseEvent?) { currentColor = baseColor; repaint() }
        })
    }

    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.color = currentColor
        g2.fillRoundRect(0, 0, width, height, 12, 12)
        g2.dispose()
        super.paintComponent(g)
    }
}

class ModernTextField(placeholderText: String = "") : JTextField() {
    private var isFocused = false
    init {
        isOpaque = false
        background = Theme.BG_INPUT
        foreground = Theme.TEXT_WHITE
        caretColor = Theme.PRIMARY
        font = FontManager.regular(13.5f)
        border = EmptyBorder(10, 14, 10, 14)
        toolTipText = placeholderText

        addFocusListener(object : FocusAdapter() {
            override fun focusGained(e: FocusEvent?) { isFocused = true; repaint() }
            override fun focusLost(e: FocusEvent?) { isFocused = false; repaint() }
        })
    }

    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.color = background
        g2.fillRoundRect(0, 0, width - 1, height - 1, 12, 12)
        g2.color = if (isFocused) Theme.PRIMARY else Theme.BORDER
        g2.stroke = BasicStroke(if (isFocused) 1.6f else 1f)
        g2.drawRoundRect(0, 0, width - 1, height - 1, 12, 12)
        g2.dispose()
        super.paintComponent(g)
    }
}

class ModernPasswordField : JPasswordField() {
    private var isFocused = false
    init {
        isOpaque = false
        background = Theme.BG_INPUT
        foreground = Theme.TEXT_WHITE
        caretColor = Theme.PRIMARY
        font = FontManager.mono(15)
        border = EmptyBorder(10, 14, 10, 14)

        addFocusListener(object : FocusAdapter() {
            override fun focusGained(e: FocusEvent?) { isFocused = true; repaint() }
            override fun focusLost(e: FocusEvent?) { isFocused = false; repaint() }
        })
    }

    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.color = background
        g2.fillRoundRect(0, 0, width - 1, height - 1, 12, 12)
        g2.color = if (isFocused) Theme.PRIMARY else Theme.BORDER
        g2.stroke = BasicStroke(if (isFocused) 1.6f else 1f)
        g2.drawRoundRect(0, 0, width - 1, height - 1, 12, 12)
        g2.dispose()
        super.paintComponent(g)
    }
}

// ================= 1. VIP LOGIN WINDOW =================
class LoginWindow : JFrame("VaultX - Security Authentication") {
    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(450, 360)
        setLocationRelativeTo(null)
        isResizable = false
        contentPane.background = Theme.BG_ROOT
        layout = GridBagLayout()

        val card = RoundedPanel(22, Theme.BG_CARD, Theme.BORDER)
        card.layout = BoxLayout(card, BoxLayout.Y_AXIS)
        card.border = EmptyBorder(32, 36, 32, 36)
        card.preferredSize = Dimension(390, 290)

        val iconLabel = JLabel(VectorIcon(IconType.SHIELD, 44, Theme.PRIMARY))
        iconLabel.alignmentX = Component.CENTER_ALIGNMENT

        val title = JLabel("VAULT-X PRO")
        title.font = FontManager.bold(22f)
        title.foreground = Theme.TEXT_WHITE
        title.alignmentX = Component.CENTER_ALIGNMENT

        val subtitle = JLabel("Enter your Master Key to decrypt vault")
        subtitle.font = FontManager.regular(12.5f)
        subtitle.foreground = Theme.TEXT_MUTED
        subtitle.alignmentX = Component.CENTER_ALIGNMENT

        val passField = ModernPasswordField()
        passField.maximumSize = Dimension(Int.MAX_VALUE, 44)
        passField.alignmentX = Component.CENTER_ALIGNMENT

        val unlockBtn = ModernButton("Unlock Encrypted Vault", IconType.LOCK, Theme.PRIMARY, Theme.PRIMARY_HOVER)
        unlockBtn.maximumSize = Dimension(Int.MAX_VALUE, 44)
        unlockBtn.alignmentX = Component.CENTER_ALIGNMENT

        val loginAction = {
            val key = String(passField.password).trim()
            if (key.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Master Key cannot be empty!", "Access Denied", JOptionPane.ERROR_MESSAGE)
            } else {
                dispose()
                VaultDashboard(key).isVisible = true
            }
        }

        unlockBtn.addActionListener { loginAction() }
        passField.addActionListener { loginAction() }

        card.add(iconLabel)
        card.add(Box.createVerticalStrut(10))
        card.add(title)
        card.add(Box.createVerticalStrut(4))
        card.add(subtitle)
        card.add(Box.createVerticalStrut(24))
        card.add(passField)
        card.add(Box.createVerticalStrut(18))
        card.add(unlockBtn)

        add(card)
    }
}

// ================= 2. VIP DASHBOARD WINDOW =================
class VaultDashboard(private val masterKey: String) : JFrame("VaultX Pro — AES-256 Password Manager") {
    private val storage = StorageManager()
    private var showPasswords = false
    private var allDecryptedItems = mutableListOf<VaultItem>()

    private val tableModel = object : DefaultTableModel(arrayOf("SERVICE / ACCOUNT", "USERNAME / EMAIL", "PASSWORD"), 0) {
        override fun isCellEditable(row: Int, column: Int) = false
    }
    private val table = JTable(tableModel)

    private val titleField = ModernTextField("e.g. Google, GitHub, Netflix")
    private val userField = ModernTextField("e.g. azeef@gmail.com")
    private val passField = ModernTextField("Enter or generate key")
    private val searchField = ModernTextField("Search accounts...")
    private val strengthBar = JProgressBar(0, 100)
    private val statusLabel = JLabel("Ready • AES-256 Military Encryption Active")
    private val countBadge = JLabel("0 Saved")

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(1040, 640)
        setLocationRelativeTo(null)

        val root = JPanel(BorderLayout(20, 20))
        root.background = Theme.BG_ROOT
        root.border = EmptyBorder(22, 26, 18, 26)

        // ---------------- TOP NAVIGATION BAR ----------------
        val topBar = RoundedPanel(16, Theme.BG_CARD, Theme.BORDER)
        topBar.layout = BorderLayout(15, 0)
        topBar.border = EmptyBorder(14, 20, 14, 20)

        val brandPanel = JPanel(FlowLayout(FlowLayout.LEFT, 12, 0))
        brandPanel.isOpaque = false
        val brandIcon = JLabel(VectorIcon(IconType.SHIELD, 28, Theme.PRIMARY))
        val brandTitle = JLabel("VAULT-X")
        brandTitle.font = FontManager.bold(19f)
        brandTitle.foreground = Theme.TEXT_WHITE

        val badge = JLabel(" AES-256 PRO ")
        badge.font = FontManager.bold(10.5f)
        badge.foreground = Theme.SUCCESS
        badge.border = BorderFactory.createLineBorder(Theme.SUCCESS, 1, true)

        brandPanel.add(brandIcon)
        brandPanel.add(brandTitle)
        brandPanel.add(badge)

        // Search & Lock Bar
        val rightNav = JPanel(FlowLayout(FlowLayout.RIGHT, 12, 0))
        rightNav.isOpaque = false

        val searchIcon = JLabel(VectorIcon(IconType.SEARCH, 16, Theme.TEXT_MUTED))
        searchField.preferredSize = Dimension(230, 36)
        searchField.addKeyListener(object : KeyAdapter() {
            override fun keyReleased(e: KeyEvent?) { filterTable(searchField.text.trim()) }
        })

        countBadge.font = FontManager.bold(12f)
        countBadge.foreground = Theme.TEXT_MUTED

        val lockBtn = ModernButton("Lock", IconType.LOCK, Theme.BG_INPUT, Theme.BG_HOVER, Theme.TEXT_WHITE)
        lockBtn.addActionListener {
            dispose()
            LoginWindow().isVisible = true
        }

        rightNav.add(searchIcon)
        rightNav.add(searchField)
        rightNav.add(Box.createHorizontalStrut(6))
        rightNav.add(countBadge)
        rightNav.add(Box.createHorizontalStrut(6))
        rightNav.add(lockBtn)

        topBar.add(brandPanel, BorderLayout.WEST)
        topBar.add(rightNav, BorderLayout.EAST)
        root.add(topBar, BorderLayout.NORTH)

        // ---------------- LEFT PANEL (ADD CREDENTIAL CARD) ----------------
        val formCard = RoundedPanel(18, Theme.BG_CARD, Theme.BORDER)
        formCard.layout = BoxLayout(formCard, BoxLayout.Y_AXIS)
        formCard.border = EmptyBorder(24, 24, 24, 24)
        formCard.preferredSize = Dimension(340, 0)

        val formHeader = JLabel("New Credential", VectorIcon(IconType.PLUS, 20, Theme.PRIMARY), SwingConstants.LEFT)
        formHeader.font = FontManager.bold(16f)
        formHeader.foreground = Theme.TEXT_WHITE
        formHeader.iconTextGap = 10
        formHeader.alignmentX = Component.LEFT_ALIGNMENT

        formCard.add(formHeader)
        formCard.add(Box.createVerticalStrut(22))

        formCard.add(createFieldLabel("SERVICE / ACCOUNT NAME"))
        formCard.add(Box.createVerticalStrut(6))
        titleField.maximumSize = Dimension(Int.MAX_VALUE, 42)
        titleField.alignmentX = Component.LEFT_ALIGNMENT
        formCard.add(titleField)
        formCard.add(Box.createVerticalStrut(16))

        formCard.add(createFieldLabel("USERNAME OR EMAIL"))
        formCard.add(Box.createVerticalStrut(6))
        userField.maximumSize = Dimension(Int.MAX_VALUE, 42)
        userField.alignmentX = Component.LEFT_ALIGNMENT
        formCard.add(userField)
        formCard.add(Box.createVerticalStrut(16))

        formCard.add(createFieldLabel("SECRET PASSWORD"))
        formCard.add(Box.createVerticalStrut(6))
        passField.maximumSize = Dimension(Int.MAX_VALUE, 42)
        passField.alignmentX = Component.LEFT_ALIGNMENT
        passField.font = FontManager.mono(14)
        passField.addKeyListener(object : KeyAdapter() {
            override fun keyReleased(e: KeyEvent?) { updateStrength(passField.text) }
        })
        formCard.add(passField)
        formCard.add(Box.createVerticalStrut(10))

        // Strength Bar
        strengthBar.maximumSize = Dimension(Int.MAX_VALUE, 6)
        strengthBar.preferredSize = Dimension(100, 6)
        strengthBar.background = Theme.BG_INPUT
        strengthBar.foreground = Theme.SUCCESS
        strengthBar.isBorderPainted = false
        strengthBar.alignmentX = Component.LEFT_ALIGNMENT
        formCard.add(strengthBar)
        formCard.add(Box.createVerticalStrut(18))

        val genBtn = ModernButton("Generate Strong Key", IconType.BOLT, Theme.BG_INPUT, Theme.BG_HOVER, Theme.PRIMARY_HOVER)
        genBtn.maximumSize = Dimension(Int.MAX_VALUE, 42)
        genBtn.alignmentX = Component.LEFT_ALIGNMENT
        genBtn.addActionListener {
            val generated = PasswordGenerator.generate(16)
            passField.text = generated
            updateStrength(generated)
            setStatus("Generated 16-character cryptographic password", Theme.PRIMARY_HOVER)
        }
        formCard.add(genBtn)
        formCard.add(Box.createVerticalStrut(12))

        val saveBtn = ModernButton("Encrypt & Save", IconType.LOCK, Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE)
        saveBtn.maximumSize = Dimension(Int.MAX_VALUE, 44)
        saveBtn.alignmentX = Component.LEFT_ALIGNMENT
        saveBtn.addActionListener { saveAccount() }
        formCard.add(saveBtn)

        root.add(formCard, BorderLayout.WEST)

        // ---------------- RIGHT PANEL (VAULT TABLE CARD) ----------------
        val tableCard = RoundedPanel(18, Theme.BG_CARD, Theme.BORDER)
        tableCard.layout = BorderLayout(0, 14)
        tableCard.border = EmptyBorder(20, 22, 20, 22)

                // Table Header Bar
        val tableTopBar = JPanel()
        tableTopBar.layout = BoxLayout(tableTopBar, BoxLayout.X_AXIS)
        tableTopBar.isOpaque = false

        val tableTitle = JLabel("Stored Credentials", VectorIcon(IconType.KEY, 18, Theme.PRIMARY), SwingConstants.LEFT)
        tableTitle.font = FontManager.bold(15.5f)
        tableTitle.foreground = Theme.TEXT_WHITE
        tableTitle.iconTextGap = 8

        val actionButtons = JPanel(FlowLayout(FlowLayout.RIGHT, 8, 0))
        actionButtons.isOpaque = false

        val toggleEyeBtn = ModernButton("Show", IconType.EYE, Theme.BG_INPUT, Theme.BG_HOVER, Theme.TEXT_WHITE)
        toggleEyeBtn.border = EmptyBorder(8, 14, 8, 14)
        toggleEyeBtn.addActionListener {
            showPasswords = !showPasswords
            toggleEyeBtn.text = if (showPasswords) "Hide" else "Show"
            filterTable(searchField.text.trim())
            setStatus(if (showPasswords) "Passwords visible on screen" else "Passwords masked for privacy", Theme.TEXT_MUTED)
        }

        val copyBtn = ModernButton("Copy", IconType.COPY, Theme.SUCCESS, Theme.SUCCESS_HOVER, Theme.BG_ROOT)
        copyBtn.border = EmptyBorder(8, 14, 8, 14)
        copyBtn.addActionListener { copySelectedPassword() }

        val deleteBtn = ModernButton("Delete", IconType.TRASH, Theme.DANGER, Theme.DANGER_HOVER, Color.WHITE)
        deleteBtn.border = EmptyBorder(8, 14, 8, 14)
        deleteBtn.addActionListener { deleteSelectedAccount() }

        actionButtons.add(toggleEyeBtn)
        actionButtons.add(copyBtn)
        actionButtons.add(deleteBtn)

        tableTopBar.add(tableTitle)
        tableTopBar.add(Box.createHorizontalGlue()) // Beech mein proper space rakhega
        tableTopBar.add(actionButtons)
        tableCard.add(tableTopBar, BorderLayout.NORTH)

        // Custom Styled JTable
        styleModernTable()
        val scrollPane = JScrollPane(table)
        scrollPane.viewport.background = Theme.BG_CARD
        scrollPane.border = BorderFactory.createLineBorder(Theme.BORDER, 1)
        tableCard.add(scrollPane, BorderLayout.CENTER)

        // Bottom Status Bar inside Table Card
        val statusPanel = JPanel(BorderLayout())
        statusPanel.isOpaque = false
        statusLabel.font = FontManager.regular(12f)
        statusLabel.foreground = Theme.TEXT_MUTED
        statusPanel.add(statusLabel, BorderLayout.WEST)
        tableCard.add(statusPanel, BorderLayout.SOUTH)

        root.add(tableCard, BorderLayout.CENTER)
        add(root)

        loadVaultData()
    }

    private fun styleModernTable() {
        table.background = Theme.BG_CARD
        table.foreground = Theme.TEXT_WHITE
        table.font = FontManager.regular(13.5f)
        table.rowHeight = 42
        table.showVerticalLines = false
        table.gridColor = Theme.BORDER
        table.selectionBackground = Color(99, 102, 241, 45)
        table.selectionForeground = Color.WHITE
        table.intercellSpacing = Dimension(0, 1)

        // Header Styling
        val header = table.tableHeader
        header.preferredSize = Dimension(0, 40)
        header.reorderingAllowed = false
        header.defaultRenderer = object : DefaultTableCellRenderer() {
            override fun getTableCellRendererComponent(
                t: JTable?, value: Any?, isSelected: Boolean, hasFocus: Boolean, row: Int, col: Int
            ): Component {
                val lbl = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col) as JLabel
                lbl.background = Theme.BG_INPUT
                lbl.foreground = Theme.TEXT_MUTED
                lbl.font = FontManager.bold(11.5f)
                lbl.border = EmptyBorder(0, 14, 0, 14)
                return lbl
            }
        }

        // Cell Padding & Monospace Password Column
        val cellRenderer = object : DefaultTableCellRenderer() {
            override fun getTableCellRendererComponent(
                t: JTable?, value: Any?, isSelected: Boolean, hasFocus: Boolean, row: Int, col: Int
            ): Component {
                val lbl = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col) as JLabel
                lbl.background = if (isSelected) Theme.BG_HOVER else Theme.BG_CARD
                lbl.foreground = when (col) {
                    0 -> Theme.TEXT_WHITE
                    1 -> Theme.TEXT_MUTED
                    else -> if (showPasswords) Theme.SUCCESS else Theme.PRIMARY_HOVER
                }
                lbl.font = if (col == 2) FontManager.mono(14) else FontManager.regular(13.5f)
                lbl.border = EmptyBorder(0, 14, 0, 14)
                return lbl
            }
        }

        for (i in 0 until table.columnCount) {
            table.columnModel.getColumn(i).cellRenderer = cellRenderer
        }
    }

    private fun createFieldLabel(text: String): JLabel {
        val lbl = JLabel(text)
        lbl.font = FontManager.bold(11f)
        lbl.foreground = Theme.TEXT_MUTED
        lbl.alignmentX = Component.LEFT_ALIGNMENT
        return lbl
    }

    private fun updateStrength(pass: String) {
        var score = 0
        if (pass.length >= 8) score += 25
        if (pass.length >= 12) score += 25
        if (pass.any { it.isUpperCase() } && pass.any { it.isLowerCase() }) score += 25
        if (pass.any { !it.isLetterOrDigit() } || pass.any { it.isDigit() }) score += 25

        strengthBar.value = score
        strengthBar.foreground = when {
            score < 50 -> Theme.DANGER
            score < 75 -> Theme.WARNING
            else -> Theme.SUCCESS
        }
    }

    private fun loadVaultData() {
        allDecryptedItems.clear()
        val rawItems = storage.readAll()
        for (item in rawItems) {
            val decPass = CryptoEngine.decrypt(item.password, masterKey)
            allDecryptedItems.add(VaultItem(item.title, item.username, decPass))
        }
        countBadge.text = "${allDecryptedItems.size} Saved"
        filterTable(searchField.text.trim())
    }

    private fun filterTable(query: String) {
        tableModel.rowCount = 0
        val filtered = if (query.isEmpty()) allDecryptedItems else {
            allDecryptedItems.filter {
                it.title.contains(query, ignoreCase = true) || it.username.contains(query, ignoreCase = true)
            }
        }
        for (item in filtered) {
            val displayPass = if (showPasswords) item.password else "••••••••••••"
            tableModel.addRow(arrayOf(item.title, item.username, displayPass))
        }
    }

    private fun saveAccount() {
        val title = titleField.text.trim()
        val user = userField.text.trim()
        val pass = passField.text.trim()

        if (title.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            setStatus("Please fill in Account, Username, and Password fields!", Theme.DANGER)
            return
        }

        val encrypted = CryptoEngine.encrypt(pass, masterKey)
        storage.saveItem(VaultItem(title, user, encrypted))

        titleField.text = ""
        userField.text = ""
        passField.text = ""
        strengthBar.value = 0

        loadVaultData()
        setStatus("Saved & encrypted '$title' successfully!", Theme.SUCCESS)
    }

    private fun copySelectedPassword() {
        val row = table.selectedRow
        if (row == -1) {
            setStatus("Select an account from the table first to copy its password", Theme.WARNING)
            return
        }
        val accName = tableModel.getValueAt(row, 0).toString()
        val accUser = tableModel.getValueAt(row, 1).toString()
        val item = allDecryptedItems.find { it.title == accName && it.username == accUser }

        if (item != null) {
            val selection = StringSelection(item.password)
            Toolkit.getDefaultToolkit().systemClipboard.setContents(selection, null)
            setStatus("Password for '$accName' copied to clipboard!", Theme.SUCCESS)
        }
    }

    private fun deleteSelectedAccount() {
        val row = table.selectedRow
        if (row == -1) {
            setStatus("Select an account from the table to delete", Theme.WARNING)
            return
        }
        val accName = tableModel.getValueAt(row, 0).toString()
        val accUser = tableModel.getValueAt(row, 1).toString()

        val rawItems = storage.readAll()
        val targetIndex = rawItems.indexOfFirst { it.title == accName && it.username == accUser }

        if (targetIndex != -1) {
            rawItems.removeAt(targetIndex)
            storage.rewriteAll(rawItems)
            loadVaultData()
            setStatus("Deleted '$accName' from vault.", Theme.DANGER)
        }
    }

    private fun setStatus(msg: String, color: Color) {
        statusLabel.text = msg
        statusLabel.foreground = color
    }
}