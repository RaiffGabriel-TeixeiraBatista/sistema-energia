package energia;

import energia.view.LoginView;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorada) {
            // usa o visual padrao
        }
        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
    }
}
