import controller.EncoderController;
import network.ServerAddress;
import view.EncoderWindow;

import javax.swing.JOptionPane;
import java.awt.EventQueue;
import java.io.IOException;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        Path config = Path.of(".client.cfg").toAbsolutePath().normalize();
        ServerAddress server;
        try {
            server = ServerAddress.read(config);
        } catch (IOException | IllegalArgumentException e) {
            String detail = e instanceof IOException ? "Impossible de lire le fichier." : e.getMessage();
            EventQueue.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    detail + "\nAdresse et port attendus dans " + config, "Configuration", JOptionPane.ERROR_MESSAGE));
            return;
        }
        EventQueue.invokeLater(() -> {
            EncoderWindow window = new EncoderWindow();
            new EncoderController(window, server);
            window.setVisible(true);
        });
    }
}
