package sportweather;

import javax.swing.SwingUtilities;
import sportweather.gui.EquipmentFrame;

public class TestEquipment {

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new EquipmentFrame());
	}
}
