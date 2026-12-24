package app;

import app.ui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Sistem teması yüklenemezse varsayılan Swing teması kullanılır.
            }
            new MainFrame().setVisible(true);
        });
    }
}
package app;import app.ui.MainFrame;import javax.swing.SwingUtilities;public class Main{public static void main(String[]args){SwingUtilities.invokeLater(()->new MainFrame().setVisible(true));}}
