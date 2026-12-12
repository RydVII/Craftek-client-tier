import controller.MainController;
import model.gateway.Gateways;
import view.MainFrame;
import view.Theme;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Titik masuk aplikasi client-tier (Swing, pola MVC). */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                Gateways gateways = Gateways.create();
                MainFrame frame = new MainFrame();
                new MainController(frame, gateways).start();
                frame.setVisible(true);
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Konfigurasi", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
