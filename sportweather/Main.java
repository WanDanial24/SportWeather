package sportweather;

import javax.swing.SwingUtilities;
import sportweather.gui.LoginFrame;
import sportweather.util.UITheme;

public class Main {

	public static void main(String[] args) {
		UITheme.applyLookAndFeel();
		SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
	}
}
