package sportweather;

import javax.swing.SwingUtilities;
import sportweather.gui.LoginFrame;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            LoginFrame login = new LoginFrame();

            login.setVisible(true);

        });

    }
}
