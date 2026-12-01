import ui.LoginWindow
import javax.swing.SwingUtilities

fun main() {
    SwingUtilities.invokeLater {
        LoginWindow().isVisible = true
    }
}