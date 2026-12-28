package sportweather.util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Precision athletic / meteorological Swing design system.
 * Follows clean neutral layering (surfaces over borders), restrained single-accent
 * cobalt palette, consistent vector icons, and anti-aliased custom controls.
 */
public class UITheme {

	// Neutral Surfaces (Achromatic First)
	public static final Color CANVAS = new Color(244, 245, 247);         // #F4F5F7
	public static final Color SURFACE = Color.WHITE;                     // #FFFFFF
	public static final Color SURFACE_SUBTLE = new Color(247, 248, 250); // #F7F8FA
	public static final Color SURFACE_HOVER = new Color(239, 241, 245);  // #EFF1F5
	public static final Color SIDEBAR_BG = new Color(11, 18, 32);        // #0B1220
	public static final Color SIDEBAR_HOVER = new Color(22, 33, 52);     // #162134
	public static final Color SIDEBAR_ACTIVE = new Color(30, 44, 68);    // #1E2C44

	// Hairlines & Borders (used sparingly)
	public static final Color HAIRLINE = new Color(228, 231, 236);       // #E4E7EC
	public static final Color BORDER_INPUT = new Color(208, 213, 221);   // #D0D5DD

	// Ink Hierarchy
	public static final Color INK = new Color(17, 24, 39);               // #111827
	public static final Color INK_SECONDARY = new Color(75, 85, 99);     // #4B5563
	public static final Color INK_MUTED = new Color(107, 114, 128);      // #6B7280
	public static final Color INK_ON_DARK = new Color(243, 244, 246);    // #F3F4F6
	public static final Color INK_ON_DARK_MUTED = new Color(156, 163, 175);

	// Single Signature Brand Accent (Cobalt Signal)
	public static final Color ACCENT = new Color(15, 98, 254);           // #0F62FE
	public static final Color ACCENT_DARK = new Color(3, 83, 233);       // #0353E9
	public static final Color ACCENT_SOFT = new Color(235, 242, 255);    // #EBF2FF

	// Semantic Status Colors (strictly for real meaning/state)
	public static final Color GOOD = new Color(5, 150, 105);             // #059669
	public static final Color GOOD_DARK = new Color(4, 120, 87);
	public static final Color GOOD_SOFT = new Color(236, 253, 245);
	public static final Color WARN = new Color(217, 119, 6);             // #D97706
	public static final Color WARN_SOFT = new Color(255, 251, 235);
	public static final Color RISK = new Color(220, 38, 38);             // #DC2626
	public static final Color RISK_DARK = new Color(185, 28, 28);
	public static final Color RISK_SOFT = new Color(254, 242, 242);

	// Legacy compatibility aliases (kept minimal)
	public static final Color BG_LIGHT = CANVAS;
	public static final Color CARD_BG = SURFACE;
	public static final Color TEXT_PRIMARY = INK;
	public static final Color TEXT_MUTED = INK_MUTED;
	public static final Color BORDER_SUBTLE = HAIRLINE;
	public static final Color ROW_ALT = SURFACE_SUBTLE;
	public static final Color ROW_SELECT = ACCENT_SOFT;
	public static final Color NAVY = SIDEBAR_BG;
	public static final Color PRIMARY = ACCENT;
	public static final Color SUCCESS = GOOD;
	public static final Color SUCCESS_DARK = GOOD_DARK;
	public static final Color WARNING = WARN;
	public static final Color DANGER = RISK;

	// Radii
	public static final int RADIUS_CARD = 12;
	public static final int RADIUS_CONTROL = 8;

	private static final String FONT_FAMILY = resolveFontFamily();

	private static String resolveFontFamily() {
		String[] preferred = {"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Arial"};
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
		System.setProperty("awt.useSystemAAFontSettings", "lcd");
		System.setProperty("swing.aatext", "true");
		try {
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
		} catch (Exception ignored) {
		}

		UIManager.put("Panel.background", CANVAS);
		UIManager.put("OptionPane.background", SURFACE);
		UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
		UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12));
		UIManager.put("OptionPane.messageForeground", INK);
		UIManager.put("Label.font", font(Font.PLAIN, 13));
		UIManager.put("Label.foreground", INK);
		UIManager.put("Button.font", font(Font.BOLD, 12));
		UIManager.put("TextField.font", font(Font.PLAIN, 13));
		UIManager.put("PasswordField.font", font(Font.PLAIN, 13));
		UIManager.put("ComboBox.font", font(Font.PLAIN, 13));
		UIManager.put("ComboBox.selectionBackground", ACCENT_SOFT);
		UIManager.put("ComboBox.selectionForeground", INK);
		UIManager.put("TextArea.font", font(Font.PLAIN, 13));
		UIManager.put("ScrollPane.background", SURFACE);
		UIManager.put("Viewport.background", SURFACE);
		UIManager.put("SplitPane.background", CANVAS);
		UIManager.put("SplitPaneDivider.border", BorderFactory.createEmptyBorder());
	}

	/**
	 * Single-row workspace top bar (tool-first layout: compact title + optional right actions).
	 */
	public static JPanel createTopBar(String title, VectorIcons.Type iconType, JComponent rightSlot) {
		JPanel bar = new JPanel(new BorderLayout(16, 0));
		bar.setBackground(SURFACE);
		bar.setPreferredSize(new Dimension(0, 58));
		bar.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, HAIRLINE),
				BorderFactory.createEmptyBorder(0, 22, 0, 22)
		));

		JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		left.setOpaque(false);
		left.setBorder(BorderFactory.createEmptyBorder(14, 0, 14, 0));

		if (iconType != null) {
			JLabel iconLbl = new JLabel(VectorIcons.of(iconType, 18, ACCENT));
			left.add(iconLbl);
		}
		JLabel titleLbl = new JLabel(title);
		titleLbl.setFont(font(Font.BOLD, 17));
		titleLbl.setForeground(INK);
		titleLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
		left.add(titleLbl);

		bar.add(left, BorderLayout.WEST);
		if (rightSlot != null) {
			JPanel rightWrap = new JPanel(new GridBagLayout());
			rightWrap.setOpaque(false);
			rightWrap.add(rightSlot);
			bar.add(rightWrap, BorderLayout.EAST);
		}
		return bar;
	}

	/**
	 * Rounded surface container with optional 1px hairline border (Surfaces over Borders).
	 */
	public static JPanel createSurface(int radius, Color bg, Color borderColor, Insets padding) {
		JPanel panel = new JPanel() {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				int w = getWidth();
				int h = getHeight();
				RoundRectangle2D rr = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius);
				g2.setColor(bg);
				g2.fill(rr);
				if (borderColor != null) {
					g2.setColor(borderColor);
					g2.setStroke(new BasicStroke(1f));
					g2.draw(rr);
				}
				g2.dispose();
			}
		};
		panel.setOpaque(false);
		if (padding != null) {
			panel.setBorder(BorderFactory.createEmptyBorder(padding.top, padding.left, padding.bottom, padding.right));
		}
		return panel;
	}

	public static JPanel createCard(Insets padding) {
		return createSurface(RADIUS_CARD, SURFACE, HAIRLINE, padding);
	}

	public static JPanel createCard() {
		return createCard(new Insets(16, 18, 16, 18));
	}

	public static JPanel createSubtleTile(Insets padding) {
		return createSurface(10, SURFACE_SUBTLE, null, padding);
	}

	public static JPanel createSectionCard(String heading, Component content) {
		return createSectionCard(heading, null, content);
	}

	public static JPanel createSectionCard(String heading, JComponent rightMeta, Component content) {
		JPanel card = createCard(new Insets(14, 16, 16, 16));
		card.setLayout(new BorderLayout(0, 10));

		JPanel header = new JPanel(new BorderLayout(8, 0));
		header.setOpaque(false);
		JLabel lbl = new JLabel(heading);
		lbl.setFont(font(Font.BOLD, 13));
		lbl.setForeground(INK);
		header.add(lbl, BorderLayout.WEST);
		if (rightMeta != null) {
			header.add(rightMeta, BorderLayout.EAST);
		}
		card.add(header, BorderLayout.NORTH);
		card.add(content, BorderLayout.CENTER);
		return card;
	}

	/**
	 * Anti-aliased pill / status tag.
	 */
	public static JLabel createPill(String text, Color bg, Color fg) {
		JLabel pill = new JLabel(text) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(bg);
				g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
				g2.dispose();
				super.paintComponent(g);
			}
		};
		pill.setFont(font(Font.BOLD, 11));
		pill.setForeground(fg);
		pill.setOpaque(false);
		pill.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
		return pill;
	}

	/**
	 * Wrapping, non-editable, transparent text block that adapts to real container width
	 * without Swing HTML JLabel clipping bugs across DPI scales.
	 */
	public static JTextArea createWrappingLabel(String text, Font f, Color color) {
		JTextArea area = new JTextArea(text);
		area.setFont(f);
		area.setForeground(color);
		area.setEditable(false);
		area.setFocusable(false);
		area.setOpaque(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 2));
		area.setHighlighter(null);
		return area;
	}

	/**
	 * Clean rounded checkbox using cobalt fill when selected (replaces default Metal square).
	 */
	public static JCheckBox createCheckBox(String text) {
		JCheckBox cb = new JCheckBox(text);
		cb.setFont(font(Font.PLAIN, 12));
		cb.setForeground(INK_SECONDARY);
		cb.setBackground(SURFACE);
		cb.setOpaque(false);
		cb.setFocusPainted(false);
		cb.setIconTextGap(8);
		cb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		cb.setIcon(new CheckBoxIcon(false));
		cb.setSelectedIcon(new CheckBoxIcon(true));
		return cb;
	}

	private static class CheckBoxIcon implements Icon {
		private final boolean checked;

		CheckBoxIcon(boolean checked) {
			this.checked = checked;
		}

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			RoundRectangle2D box = new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, 15f, 15f, 5f, 5f);
			if (checked) {
				g2.setColor(ACCENT);
				g2.fill(box);
				g2.setColor(Color.WHITE);
				g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.drawLine(x + 4, y + 8, x + 7, y + 11);
				g2.drawLine(x + 7, y + 11, x + 12, y + 5);
			} else {
				g2.setColor(SURFACE);
				g2.fill(box);
				g2.setColor(BORDER_INPUT);
				g2.setStroke(new BasicStroke(1.2f));
				g2.draw(box);
			}
			g2.dispose();
		}

		@Override
		public int getIconWidth() {
			return 16;
		}

		@Override
		public int getIconHeight() {
			return 16;
		}
	}

	/**
	 * Button constructors with consistent hover, press, and focus feedback.
	 */
	public static JButton primaryButton(String text) {
		return primaryButton(text, null);
	}

	public static JButton primaryButton(String text, VectorIcons.Type icon) {
		return buildRoundedButton(text, icon, ACCENT, ACCENT_DARK, Color.WHITE, null);
	}

	public static JButton darkButton(String text, VectorIcons.Type icon) {
		return buildRoundedButton(text, icon, INK, new Color(31, 41, 55), Color.WHITE, null);
	}

	public static JButton secondaryButton(String text) {
		return secondaryButton(text, null);
	}

	public static JButton secondaryButton(String text, VectorIcons.Type icon) {
		return buildRoundedButton(text, icon, SURFACE, SURFACE_HOVER, INK, BORDER_INPUT);
	}

	public static JButton ghostButton(String text, VectorIcons.Type icon) {
		return buildRoundedButton(text, icon, new Color(0, 0, 0, 0), SURFACE_HOVER, INK_SECONDARY, null);
	}

	public static JButton dangerOutlineButton(String text, VectorIcons.Type icon) {
		return buildRoundedButton(text, icon, SURFACE, RISK_SOFT, RISK, new Color(252, 165, 165));
	}

	public static JButton successButton(String text, VectorIcons.Type icon) {
		return buildRoundedButton(text, icon, GOOD, GOOD_DARK, Color.WHITE, null);
	}

	private static JButton buildRoundedButton(
			String text,
			VectorIcons.Type iconType,
			Color baseBg,
			Color hoverBg,
			Color fg,
			Color borderColor) {

		JButton btn = new JButton(text) {
			private boolean hovered = false;
			private boolean pressed = false;

			{
				addMouseListener(new MouseAdapter() {
					@Override
					public void mouseEntered(MouseEvent e) {
						hovered = true;
						repaint();
					}

					@Override
					public void mouseExited(MouseEvent e) {
						hovered = false;
						pressed = false;
						repaint();
					}

					@Override
					public void mousePressed(MouseEvent e) {
						pressed = true;
						repaint();
					}

					@Override
					public void mouseReleased(MouseEvent e) {
						pressed = false;
						repaint();
					}
				});
			}

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				int w = getWidth();
				int h = getHeight();
				Color fill = !isEnabled()
						? new Color(229, 231, 235)
						: pressed ? hoverBg.darker() : hovered ? hoverBg : baseBg;
				if (fill.getAlpha() > 0) {
					g2.setColor(fill);
					g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, RADIUS_CONTROL, RADIUS_CONTROL));
				}
				if (borderColor != null && isEnabled()) {
					g2.setColor(hovered ? borderColor.darker() : borderColor);
					g2.setStroke(new BasicStroke(1f));
					g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, RADIUS_CONTROL, RADIUS_CONTROL));
				}
				g2.dispose();
				super.paintComponent(g);
			}
		};

		if (iconType != null) {
			btn.setIcon(VectorIcons.of(iconType, 14, fg));
			btn.setIconTextGap(7);
		}
		btn.setFont(font(Font.BOLD, 12));
		btn.setForeground(fg);
		btn.setOpaque(false);
		btn.setContentAreaFilled(false);
		btn.setBorderPainted(false);
		btn.setFocusPainted(false);
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
		return btn;
	}

	/**
	 * Rounded text input with clean focus ring.
	 */
	public static JTextField createTextField(int columns) {
		JTextField field = new JTextField(columns) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(SURFACE);
				g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, RADIUS_CONTROL, RADIUS_CONTROL));
				g2.dispose();
				super.paintComponent(g);
			}

			@Override
			protected void paintBorder(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				boolean focused = isFocusOwner();
				g2.setColor(focused ? ACCENT : BORDER_INPUT);
				g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
				g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, getWidth() - 1.5f, getHeight() - 1.5f, RADIUS_CONTROL, RADIUS_CONTROL));
				g2.dispose();
			}
		};
		installInputDefaults(field);
		return field;
	}

	public static JPasswordField createPasswordField(int columns) {
		JPasswordField field = new JPasswordField(columns) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setColor(SURFACE);
				g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, RADIUS_CONTROL, RADIUS_CONTROL));
				g2.dispose();
				super.paintComponent(g);
			}

			@Override
			protected void paintBorder(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				boolean focused = isFocusOwner();
				g2.setColor(focused ? ACCENT : BORDER_INPUT);
				g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
				g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, getWidth() - 1.5f, getHeight() - 1.5f, RADIUS_CONTROL, RADIUS_CONTROL));
				g2.dispose();
			}
		};
		installInputDefaults(field);
		return field;
	}

	private static void installInputDefaults(JTextField field) {
		field.setOpaque(false);
		field.setFont(font(Font.PLAIN, 13));
		field.setForeground(INK);
		field.setCaretColor(ACCENT);
		field.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
		field.addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				field.repaint();
			}

			@Override
			public void focusLost(FocusEvent e) {
				field.repaint();
			}
		});
	}

	public static void styleComboBox(JComboBox<?> box) {
		box.setFont(font(Font.PLAIN, 13));
		box.setForeground(INK);
		box.setBackground(SURFACE);
		box.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDER_INPUT, 1),
				BorderFactory.createEmptyBorder(3, 6, 3, 4)
		));
		box.setUI(new BasicComboBoxUI() {
			@Override
			protected JButton createArrowButton() {
				JButton arrow = new JButton(VectorIcons.of(VectorIcons.Type.CHEVRON_DOWN, 14, INK_MUTED, 1.9f));
				arrow.setBackground(SURFACE);
				arrow.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 8));
				arrow.setFocusPainted(false);
				arrow.setContentAreaFilled(false);
				arrow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				return arrow;
			}
		});
	}

	/**
	 * Minimalist scroll pane with thin rounded thumb and invisible track buttons.
	 */
	public static void styleScrollPane(JScrollPane scrollPane) {
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		scrollPane.getViewport().setBackground(SURFACE);
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
		scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
		scrollPane.getVerticalScrollBar().setUI(new MinimalScrollBarUI());
		scrollPane.getHorizontalScrollBar().setUI(new MinimalScrollBarUI());
	}

	public static void styleCanvasScrollPane(JScrollPane scrollPane) {
		styleScrollPane(scrollPane);
		scrollPane.getViewport().setBackground(CANVAS);
	}

	private static class MinimalScrollBarUI extends BasicScrollBarUI {
		@Override
		protected void configureScrollBarColors() {
			this.thumbColor = new Color(203, 210, 217);
			this.trackColor = CANVAS;
		}

		@Override
		protected JButton createDecreaseButton(int orientation) {
			return zeroButton();
		}

		@Override
		protected JButton createIncreaseButton(int orientation) {
			return zeroButton();
		}

		private JButton zeroButton() {
			JButton b = new JButton();
			b.setPreferredSize(new Dimension(0, 0));
			b.setMinimumSize(new Dimension(0, 0));
			b.setMaximumSize(new Dimension(0, 0));
			return b;
		}

		@Override
		protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
			// Transparent track for minimal look
		}

		@Override
		protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
			if (r.isEmpty() || !scrollbar.isEnabled()) {
				return;
			}
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(isDragging ? INK_MUTED : thumbColor);
			g2.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 6, 6);
			g2.dispose();
		}
	}

	/**
	 * Clean high-density table styling: light header, generous row height, hairline row rules only.
	 */
	public static void styleTable(JTable table) {
		table.setFont(font(Font.PLAIN, 13));
		table.setForeground(INK);
		table.setBackground(SURFACE);
		table.setRowHeight(38);
		table.setShowVerticalLines(false);
		table.setShowHorizontalLines(true);
		table.setGridColor(new Color(240, 242, 245));
		table.setIntercellSpacing(new Dimension(0, 1));
		table.setSelectionBackground(ACCENT_SOFT);
		table.setSelectionForeground(INK);
		table.setFillsViewportHeight(true);

		JTableHeader header = table.getTableHeader();
		header.setFont(font(Font.BOLD, 11));
		header.setBackground(SURFACE_SUBTLE);
		header.setForeground(INK_MUTED);
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
		header.setReorderingAllowed(false);
		header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, HAIRLINE));
		header.setDefaultRenderer(new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(
					JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
				JLabel lbl = new JLabel(value != null ? value.toString().toUpperCase() : "");
				lbl.setFont(font(Font.BOLD, 11));
				lbl.setForeground(INK_MUTED);
				lbl.setBackground(SURFACE_SUBTLE);
				lbl.setOpaque(true);
				lbl.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createMatteBorder(0, 0, 1, 0, HAIRLINE),
						BorderFactory.createEmptyBorder(0, 12, 0, 12)
				));
				return lbl;
			}
		});

		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(
					JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
				JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
				lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
				if (isSelected) {
					lbl.setBackground(ACCENT_SOFT);
					lbl.setForeground(INK);
				} else {
					lbl.setBackground(SURFACE);
					String txt = value != null ? value.toString() : "";
					if ("Available".equals(txt)) {
						lbl.setForeground(GOOD_DARK);
						lbl.setFont(font(Font.BOLD, 12));
					} else if ("Unavailable".equals(txt)) {
						lbl.setForeground(RISK_DARK);
						lbl.setFont(font(Font.BOLD, 12));
					} else {
						lbl.setForeground(col == 0 ? INK_MUTED : INK);
						lbl.setFont(font(Font.PLAIN, 13));
					}
				}
				return lbl;
			}
		});
	}

	/**
	 * Clips an ImageIcon into clean rounded corners for detail preview photos.
	 */
	public static ImageIcon roundImageIcon(Icon source, int width, int height, int radius) {
		BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = out.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

		RoundRectangle2D clip = new RoundRectangle2D.Float(0, 0, width, height, radius, radius);
		g2.setClip(clip);
		if (source != null) {
			source.paintIcon(null, g2, 0, 0);
		} else {
			g2.setColor(SURFACE_SUBTLE);
			g2.fillRect(0, 0, width, height);
		}
		g2.setClip(null);
		g2.setColor(HAIRLINE);
		g2.setStroke(new BasicStroke(1f));
		g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, width - 1f, height - 1f, radius, radius));
		g2.dispose();
		return new ImageIcon(out);
	}

	public static JLabel createMetaLabel(String text) {
		JLabel lbl = new JLabel(text.toUpperCase());
		lbl.setFont(font(Font.BOLD, 11));
		lbl.setForeground(INK_MUTED);
		return lbl;
	}

	public static JPanel createModuleLauncherCard(
			VectorIcons.Type iconType,
			String title,
			String subtitle,
			String statusText,
			boolean muted,
			Runnable onClick) {

		Color borderNormal = HAIRLINE;
		Color borderHover = muted ? BORDER_INPUT : ACCENT;

		JPanel card = new JPanel(new BorderLayout(0, 12)) {
			boolean hovered = false;

			{
				addMouseListener(new MouseAdapter() {
					@Override
					public void mouseEntered(MouseEvent e) {
						hovered = true;
						repaint();
					}

					@Override
					public void mouseExited(MouseEvent e) {
						hovered = false;
						repaint();
					}

					@Override
					public void mouseClicked(MouseEvent e) {
						if (onClick != null) {
							onClick.run();
						}
					}
				});
			}

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				int w = getWidth();
				int h = getHeight();
				g2.setColor(hovered ? new Color(252, 253, 255) : SURFACE);
				RoundRectangle2D rr = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, RADIUS_CARD, RADIUS_CARD);
				g2.fill(rr);
				g2.setColor(hovered ? borderHover : borderNormal);
				g2.setStroke(new BasicStroke(hovered ? 1.4f : 1f));
				g2.draw(rr);
				g2.dispose();
			}
		};
		card.setOpaque(false);
		card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		card.setBorder(BorderFactory.createEmptyBorder(18, 18, 16, 18));

		// Icon + subtle status pill row
		JPanel topRow = new JPanel(new BorderLayout());
		topRow.setOpaque(false);

		JPanel iconChip = createSurface(10, muted ? SURFACE_SUBTLE : ACCENT_SOFT, null, new Insets(9, 9, 9, 9));
		iconChip.setLayout(new GridBagLayout());
		iconChip.add(new JLabel(VectorIcons.of(iconType, 18, muted ? INK_MUTED : ACCENT)));

		JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		iconWrap.setOpaque(false);
		iconWrap.add(iconChip);

		topRow.add(iconWrap, BorderLayout.WEST);
		if (statusText != null && !statusText.isEmpty()) {
			JLabel tag = createPill(
					statusText,
					muted ? SURFACE_HOVER : SURFACE_SUBTLE,
					muted ? INK_MUTED : INK_SECONDARY
			);
			JPanel tagWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
			tagWrap.setOpaque(false);
			tagWrap.add(tag);
			topRow.add(tagWrap, BorderLayout.EAST);
		}

		// Title & concise one-line description
		JPanel copy = new JPanel();
		copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
		copy.setOpaque(false);

		JLabel titleLbl = new JLabel(title);
		titleLbl.setFont(font(Font.BOLD, 15));
		titleLbl.setForeground(muted ? INK_SECONDARY : INK);
		titleLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
		titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		JTextArea descLbl = createWrappingLabel(subtitle, font(Font.PLAIN, 12), INK_MUTED);
		descLbl.setRows(2);
		descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		copy.add(titleLbl);
		copy.add(Box.createVerticalStrut(4));
		copy.add(descLbl);

		// Clean action cue
		JLabel actionLbl = new JLabel(muted ? "Preview status  \u2192" : "Open  \u2192");
		actionLbl.setFont(font(Font.BOLD, 12));
		actionLbl.setForeground(muted ? INK_MUTED : ACCENT);

		card.add(topRow, BorderLayout.NORTH);
		card.add(copy, BorderLayout.CENTER);
		card.add(actionLbl, BorderLayout.SOUTH);

		// Propagate hover/click across child components
		MouseAdapter forward = new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				card.dispatchEvent(SwingUtilities.convertMouseEvent(e.getComponent(), e, card));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				Point p = SwingUtilities.convertPoint(e.getComponent(), e.getPoint(), card);
				if (!card.contains(p)) {
					card.dispatchEvent(SwingUtilities.convertMouseEvent(e.getComponent(), e, card));
				}
			}

			@Override
			public void mouseClicked(MouseEvent e) {
				if (onClick != null) {
					onClick.run();
				}
			}
		};
		installForwardListener(card, forward);
		return card;
	}

	private static void installForwardListener(Container container, MouseAdapter adapter) {
		for (Component c : container.getComponents()) {
			c.addMouseListener(adapter);
			if (c instanceof Container) {
				installForwardListener((Container) c, adapter);
			}
		}
	}

	private static java.util.List<Image> cachedAppIcons;

	/**
	 * Replaces the default Java Duke window/taskbar icon with the SportWeather mark.
	 */
	public static void applyAppIcon(Window window) {
		if (window == null) {
			return;
		}
		if (cachedAppIcons == null) {
			cachedAppIcons = java.util.Arrays.asList(
					renderAppIcon(16),
					renderAppIcon(32),
					renderAppIcon(64),
					renderAppIcon(128)
			);
		}
		window.setIconImages(cachedAppIcons);
	}

	/**
	 * Renders a crisp rounded-square SportWeather icon at the given pixel size.
	 */
	public static BufferedImage renderAppIcon(int size) {
		BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = img.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

		float arc = size * 0.24f;
		GradientPaint gp = new GradientPaint(0, 0, new Color(37, 117, 252), size, size, ACCENT_DARK);
		g2.setPaint(gp);
		g2.fill(new RoundRectangle2D.Float(0, 0, size, size, arc, arc));

		int iconSize = Math.round(size * 0.64f);
		int offset = (size - iconSize) / 2;
		float stroke = size <= 20 ? 2.2f : 1.9f;
		Icon mark = VectorIcons.of(VectorIcons.Type.BRAND_MARK, iconSize, Color.WHITE, stroke);
		mark.paintIcon(null, g2, offset, offset);

		g2.dispose();
		return img;
	}
}
