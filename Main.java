import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                TodoManager manager = new TodoManager();
                new TodoGUI(manager).setVisible(true);
            } catch (Exception exception) {
                JOptionPane.showMessageDialog(
                        null,
                        "The to-do list could not be started:\n" + exception.getMessage(),
                        "Unable to start",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
