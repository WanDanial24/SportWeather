package sportweather.util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Centralized Swing styling utility for SportWeather.
 * Keeps colors, typography, cards, tables, headers, and buttons consistent across all screens.
 */
public class UITheme {

	// Palette
	public static final Color NAVY = new Color(15, 41, 66);
	public static final Color NAVY_LIGHT = new Color(28, 63, 96);
	public static final Color PRIMARY = new Color(27, 118, 209);
	public static final Color PRIMARY_DARK = new Color(21, 93, 168);
	public static final Color SUCCESS = new Color(14, 159, 110);
	public static final Color SUCCESS_DARK = new Color(10, 126, 87);
	public static final Color WARNING = new Color(217, 119, 6);
	public static final Color DANGER = new Color(200, 30, 30);
	public static final Color DANGER_DARK = new Color(165, 22, 22);
	public static final Color PURPLE = new Color(99, 102, 241);
	public static final Color TEAL = new Color(13, 148, 136);

	public static final Color BG_LIGHT = new Color(243, 246, 250);
	public static final Color CARD_BG = Color.WHITE;
	public static final Color BORDER_SUBTLE = new Color(214, 223, 234);
	public static final Color ROW_ALT = new Color(247, 250, 253);
	public static final Color ROW_SELECT = new Color(219, 234, 254);

	public static final Color TEXT_PRIMARY = new Color(16, 42, 67);
	public static final Color TEXT_MUTED = new Color(82, 96, 109);
	public static final Color TEXT_LIGHT = new Color(225, 234, 245);

	// Soft badge backgrounds
	public static final Color BADGE_GREEN_BG = new Color(222, 247, 236);
	public static final Color BADGE_AMBER_BG = new Color(254, 243, 199);
	public static final Color BADGE_RED_BG = new Color(253, 232, 232);
	public static final Color BADGE_BLUE_BG = new Color(225, 239, 254);

	// Typography
	private static final String FONT_FAMILY = resolveFontFamily();

	private static String resolveFontFamily() {
		String[] preferred = {"Segoe UI", "Helvetica Neue", "Arial", "SansSerif"};
		String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
		for (String name : preferred) {
			for (String installed : available) {
				if (installed.equalsIgnoreCase(name)) {
					return installed;
				}
			}
		}
		return "SansSerif";
	}

	public static Font font(int style, int size) {
		return new Font(FONT_FAMILY, style, size);
	}

	public static void applyLookAndFeel() {
		try {
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
		} catch (Exception ignored) {
			// Keep default look and feel if switching fails.
		}

		UIManager.put("Panel.background", BG_LIGHT);
		UIManager.put("OptionPane.background", CARD_BG);
		UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
		UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12));
		UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
		UIManager.put("Label.font", font(Font.PLAIN, 13));
		UIManager.put("Label.foreground", TEXT_PRIMARY);
		UIManager.put("Button.font", font(Font.BOLD, 13));
		UIManager.put("TextField.font", font(Font.PLAIN, 13));
		UIManager.put("PasswordField.font", font(Font.PLAIN, 13));
		UIManager.put("ComboBox.font", font(Font.PLAIN, 13));
		UIManager.put("TextArea.font", font(Font.PLAIN, 13));
		UIManager.put("TitledBorder.font", font(Font.BOLD, 12));
		UIManager.put("TitledBorder.titleColor", NAVY);
	}

	public static JPanel createHeaderPanel(String title, String subtitle) {
		JPanel header = new JPanel(new BorderLayout(12, 4));
		header.setBackground(NAVY);
		header.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

		JPanel textStack = new JPanel();
		textStack.setLayout(new BoxLayout(textStack, BoxLayout.Y_AXIS));
		textStack.setOpaque(false);

		JLabel titleLabel = new JLabel(title);
		titleLabel.setFont(font(Font.BOLD, 22));
		titleLabel.setForeground(Color.WHITE);
		textStack.add(titleLabel);

		if (subtitle != null && !subtitle.trim().isEmpty()) {
			JLabel subLabel = new JLabel(subtitle);
			subLabel.setFont(font(Font.PLAIN, 13));
			subLabel.setForeground(TEXT_LIGHT);
			textStack.add(Box.createVerticalStrut(3));
			textStack.add(subLabel);
		}

		header.add(textStack, BorderLayout.CENTER);
		return header;
	}

	public static JPanel createCardPanel() {
		return createCardPanel(new Insets(14, 16, 14, 16));
	}

	public static JPanel createCardPanel(Insets padding) {
		JPanel card = new JPanel();
		card.setBackground(CARD_BG);
		Border line = BorderFactory.createLineBorder(BORDER_SUBTLE, 1);
		Border pad = BorderFactory.createEmptyBorder(padding.top, padding.left, padding.bottom, padding.right);
		card.setBorder(BorderFactory.createCompoundBorder(line, pad));
		return card;
	}

	public static JPanel createTitledCard(String title, Component content) {
		JPanel wrapper = new JPanel(new BorderLayout(0, 8));
		wrapper.setBackground(CARD_BG);
		wrapper.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
				BorderFactory.createEmptyBorder(12, 14, 14, 14)
		));

		JLabel heading = new JLabel(title);
		heading.setFont(font(Font.BOLD, 14));
		heading.setForeground(NAVY);
		heading.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
				BorderFactory.createEmptyBorder(0, 0, 6, 0)
		));

		wrapper.add(heading, BorderLayout.NORTH);
		wrapper.add(content, BorderLayout.CENTER);
		return wrapper;
	}

	public static void stylePrimaryButton(JButton button) {
		styleButton(button, PRIMARY, PRIMARY_DARK, Color.WHITE, null);
	}

	public static void styleSuccessButton(JButton button) {
		styleButton(button, SUCCESS, SUCCESS_DARK, Color.WHITE, null);
	}

	public static void styleDangerButton(JButton button) {
		styleButton(button, DANGER, DANGER_DARK, Color.WHITE, null);
	}

	public static void styleSecondaryButton(JButton button) {
		styleButton(button, CARD_BG, new Color(235, 241, 248), TEXT_PRIMARY, BORDER_SUBTLE);
	}

	private static void styleButton(JButton button, Color bg, Color hoverBg, Color fg, Color borderColor) {
		button.setFont(font(Font.BOLD, 12));
		button.setForeground(fg);
		button.setBackground(bg);
		button.setOpaque(true);
		button.setContentAreaFilled(true);
		button.setFocusPainted(false);
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		Border outer = borderColor != null
				? BorderFactory.createLineBorder(borderColor, 1)
				: BorderFactory.createLineBorder(bg, 1);
		Border pad = BorderFactory.createEmptyBorder(7, 15, 7, 15);
		button.setBorder(BorderFactory.createCompoundBorder(outer, pad));

		button.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				if (button.isEnabled()) {
					button.setBackground(hoverBg);
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {
				button.setBackground(bg);
			}
		});
	}

	public static void styleField(JTextField field) {
		field.setFont(font(Font.PLAIN, 13));
		field.setForeground(TEXT_PRIMARY);
		field.setBackground(Color.WHITE);
		field.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
				BorderFactory.createEmptyBorder(5, 8, 5, 8)
		));
	}

	public static void styleComboBox(JComboBox<?> box) {
		box.setFont(font(Font.PLAIN, 13));
		box.setBackground(Color.WHITE);
		box.setForeground(TEXT_PRIMARY);
	}

	public static JLabel createBadge(String text, Color bg, Color fg) {
		JLabel badge = new JLabel(text);
		badge.setFont(font(Font.BOLD, 11));
		badge.setForeground(fg);
		badge.setBackground(bg);
		badge.setOpaque(true);
		badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
		return badge;
	}

	public static void styleTable(JTable table) {
		table.setFont(font(Font.PLAIN, 13));
		table.setForeground(TEXT_PRIMARY);
		table.setBackground(Color.WHITE);
		table.setRowHeight(30);
		table.setGridColor(new Color(235, 240, 246));
		table.setShowVerticalLines(false);
		table.setIntercellSpacing(new Dimension(0, 1));
		table.setSelectionBackground(ROW_SELECT);
		table.setSelectionForeground(TEXT_PRIMARY);
		table.setFillsViewportHeight(true);

		JTableHeader header = table.getTableHeader();
		header.setFont(font(Font.BOLD, 12));
		header.setBackground(NAVY_LIGHT);
		header.setForeground(Color.WHITE);
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
		header.setReorderingAllowed(false);

		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(
					JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				Component comp = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
				if (comp instanceof JComponent) {
					((JComponent) comp).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
				}
				if (isSelected) {
					comp.setBackground(ROW_SELECT);
					comp.setForeground(TEXT_PRIMARY);
				} else {
					comp.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
					comp.setForeground(TEXT_PRIMARY);
				}
				return comp;
			}
		});
	}

	public static JPanel createDashboardCard(
			String title,
			String subtitle,
			String badgeText,
			Color accentColor,
			Runnable onClick) {

		JPanel card = new JPanel(new BorderLayout(0, 8));
		card.setBackground(CARD_BG);
		card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		Border normalBorder = BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(4, 1, 1, 1, accentColor),
				BorderFactory.createEmptyBorder(16, 16, 14, 16)
		);
		Border hoverBorder = BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(4, 2, 2, 2, accentColor),
				BorderFactory.createEmptyBorder(16, 15, 13, 15)
		);
		card.setBorder(normalBorder);

		JPanel topRow = new JPanel(new BorderLayout());
		topRow.setOpaque(false);

		JLabel titleLabel = new JLabel(title);
		titleLabel.setFont(font(Font.BOLD, 16));
		titleLabel.setForeground(NAVY);

		JLabel badge = createBadge(badgeText, new Color(
				Math.min(255, accentColor.getRed() + 170),
				Math.min(255, accentColor.getGreen() + 170),
				Math.min(255, accentColor.getBlue() + 170)
		), accentColor.darker());
		topRow.add(titleLabel, BorderLayout.CENTER);
		topRow.add(badge, BorderLayout.EAST);

		JLabel descLabel = new JLabel("<html><div style='width:210px;color:#52606D;'>" + subtitle + "</div></html>");
		descLabel.setFont(font(Font.PLAIN, 12));

		JLabel openHint = new JLabel("Open module \u2192");
		openHint.setFont(font(Font.BOLD, 12));
		openHint.setForeground(accentColor);

		card.add(topRow, BorderLayout.NORTH);
		card.add(descLabel, BorderLayout.CENTER);
		card.add(openHint, BorderLayout.SOUTH);

		MouseAdapter listener = new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				card.setBackground(new Color(248, 251, 255));
				card.setBorder(hoverBorder);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				card.setBackground(CARD_BG);
				card.setBorder(normalBorder);
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				if (onClick != null) {
					onClick.run();
				}
			}
		};

		card.addMouseListener(listener);
		for (Component child : card.getComponents()) {
			child.addMouseListener(listener);
		}
		return card;
	}
}
