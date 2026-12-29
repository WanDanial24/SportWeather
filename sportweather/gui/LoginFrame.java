package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import sportweather.service.UserService;
import sportweather.util.ServiceException;
import sportweather.util.UITheme;
import sportweather.util.VectorIcons;

public class LoginFrame extends JFrame {

	private JTextField usernameField;
	private JPasswordField passwordField;
	private final UserService userService = new UserService();

	public LoginFrame() {
		setTitle("SportWeather - Sign In");
		UITheme.applyAppIcon(this);
		setSize(900, 540);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);

		JPanel root = new JPanel(new GridLayout(1, 2, 0, 0));

		// LEFT: Minimalist atmospheric contour panel (dark contrast anchor)
		JPanel leftPanel = new JPanel(new BorderLayout()) {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				int w = getWidth();
				int h = getHeight();

				// Subtle radial atmospheric glow (cobalt tint in top-right)
				GradientPaint gp = new GradientPaint(0, 0, UITheme.SIDEBAR_BG, w, h, new Color(16, 28, 50));
				g2.setPaint(gp);
				g2.fillRect(0, 0, w, h);

				// Crisp weather isobar contour lines (quiet geometric craft)
				g2.setStroke(new BasicStroke(1.1f));
				for (int i = 0; i < 6; i++) {
					int alpha = 18 + i * 5;
					g2.setColor(new Color(96, 165, 250, alpha));
					Path2D wave = new Path2D.Double();
					double baseY = h * 0.56 + i * 26;
					wave.moveTo(-20, baseY);
					wave.curveTo(w * 0.25, baseY - 38 + i * 4, w * 0.65, baseY + 34 - i * 3, w + 20, baseY - 18);
					g2.draw(wave);
				}

				// Soft spotlight arc near top-left
				g2.setColor(new Color(15, 98, 254, 24));
				g2.fillOval(w - 190, -110, 320, 320);

				g2.dispose();
			}
		};
		leftPanel.setBorder(BorderFactory.createEmptyBorder(36, 36, 32, 36));

		// Brand mark top-left
		JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		brandRow.setOpaque(false);
		JPanel logoBox = UITheme.createSurface(10, UITheme.ACCENT, null, new Insets(7, 7, 7, 7));
		logoBox.setLayout(new GridBagLayout());
		logoBox.add(new JLabel(VectorIcons.of(VectorIcons.Type.BRAND_MARK, 18, Color.WHITE, 1.9f)));
		JLabel brandName = new JLabel("SportWeather");
		brandName.setFont(UITheme.font(Font.BOLD, 16));
		brandName.setForeground(Color.WHITE);
		brandRow.add(logoBox);
		brandRow.add(brandName);
		leftPanel.add(brandRow, BorderLayout.NORTH);

		// Concise headline + three crisp facts (no marketing fluff wall)
		JPanel heroCopy = new JPanel();
		heroCopy.setLayout(new BoxLayout(heroCopy, BoxLayout.Y_AXIS));
		heroCopy.setOpaque(false);

		JLabel headline = new JLabel("<html><div style='line-height:1.18;'>Play smarter<br/>around the weather.</div></html>");
		headline.setFont(UITheme.font(Font.BOLD, 30));
		headline.setForeground(Color.WHITE);
		headline.setAlignmentX(Component.LEFT_ALIGNMENT);

		JTextArea sub = UITheme.createWrappingLabel(
				"Live forecasts, play-time scores, safety alerts,\nand court & gear catalogs in one workspace.",
				UITheme.font(Font.PLAIN, 13),
				UITheme.INK_ON_DARK_MUTED
		);
		sub.setRows(2);
		sub.setMaximumSize(new Dimension(360, 56));
		sub.setAlignmentX(Component.LEFT_ALIGNMENT);

		heroCopy.add(Box.createVerticalGlue());
		heroCopy.add(headline);
		heroCopy.add(Box.createVerticalStrut(14));
		heroCopy.add(sub);
		heroCopy.add(Box.createVerticalStrut(24));

		// Subtle single-row capability chips
		JPanel chipRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		chipRow.setOpaque(false);
		chipRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		chipRow.add(UITheme.createPill("6-hr Forecast", new Color(255, 255, 255, 22), UITheme.INK_ON_DARK));
		chipRow.add(UITheme.createPill("Safety Alerts", new Color(255, 255, 255, 22), UITheme.INK_ON_DARK));
		chipRow.add(UITheme.createPill("Facilities", new Color(255, 255, 255, 22), UITheme.INK_ON_DARK));
		heroCopy.add(chipRow);
		heroCopy.add(Box.createVerticalStrut(32));

		leftPanel.add(heroCopy, BorderLayout.CENTER);

		JLabel courseTag = new JLabel("TTTK1233  \u00b7  FTSM UKM");
		courseTag.setFont(UITheme.font(Font.PLAIN, 11));
		courseTag.setForeground(new Color(148, 163, 184));
		leftPanel.add(courseTag, BorderLayout.SOUTH);

		// RIGHT: Pure white clean sign-in form
		JPanel rightPanel = new JPanel(new GridBagLayout());
		rightPanel.setBackground(UITheme.SURFACE);

		JPanel form = new JPanel();
		form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
		form.setOpaque(false);
		form.setPreferredSize(new Dimension(336, 392));

		JLabel signInTitle = new JLabel("Sign in");
		signInTitle.setFont(UITheme.font(Font.BOLD, 24));
		signInTitle.setForeground(UITheme.INK);
		signInTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
		signInTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel signInHint = new JLabel("Sign in with your account to continue.");
		signInHint.setFont(UITheme.font(Font.PLAIN, 13));
		signInHint.setForeground(UITheme.INK_MUTED);
		signInHint.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
		signInHint.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel userLbl = new JLabel("Username");
		userLbl.setFont(UITheme.font(Font.BOLD, 12));
		userLbl.setForeground(UITheme.INK);
		userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		usernameField = UITheme.createTextField(20);
		usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel passLbl = new JLabel("Password");
		passLbl.setFont(UITheme.font(Font.BOLD, 12));
		passLbl.setForeground(UITheme.INK);
		passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		passwordField = UITheme.createPasswordField(20);
		passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

		JCheckBox showPass = UITheme.createCheckBox("Show password");
		showPass.setAlignmentX(Component.LEFT_ALIGNMENT);
		char defaultEcho = passwordField.getEchoChar();
		showPass.addActionListener(e -> passwordField.setEchoChar(showPass.isSelected() ? (char) 0 : defaultEcho));

		JButton loginBtn = UITheme.primaryButton("Continue to Dashboard", null);
		loginBtn.setFont(UITheme.font(Font.BOLD, 13));
		loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
		loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

		form.add(signInTitle);
		form.add(Box.createVerticalStrut(4));
		form.add(signInHint);
		form.add(Box.createVerticalStrut(26));
		form.add(userLbl);
		form.add(Box.createVerticalStrut(6));
		form.add(usernameField);
		form.add(Box.createVerticalStrut(14));
		form.add(passLbl);
		form.add(Box.createVerticalStrut(6));
		form.add(passwordField);
		form.add(Box.createVerticalStrut(10));
		form.add(showPass);
		form.add(Box.createVerticalStrut(20));
		form.add(loginBtn);
		form.add(Box.createVerticalStrut(10));

		JButton registerBtn = UITheme.secondaryButton("Create new account", VectorIcons.Type.USER);
		registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
		form.add(registerBtn);
		form.add(Box.createVerticalStrut(10));

		JLabel demoHint = new JLabel("Demo account: iqbal / iqbal123");
		demoHint.setFont(UITheme.font(Font.PLAIN, 11));
		demoHint.setForeground(UITheme.INK_MUTED);
		demoHint.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
		demoHint.setAlignmentX(Component.LEFT_ALIGNMENT);
		form.add(demoHint);

		rightPanel.add(form);

		root.add(leftPanel);
		root.add(rightPanel);
		add(root);

		loginBtn.addActionListener(e -> login());
		registerBtn.addActionListener(e -> register());
		usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
		passwordField.addActionListener(e -> login());
	}

	private void login() {
		String username = usernameField.getText().trim();
		String password = new String(passwordField.getPassword());

		if (username.isEmpty() || password.isEmpty()) {
			JOptionPane.showMessageDialog(
					this,
					"Please enter both username and password.",
					"Missing Credentials",
					JOptionPane.WARNING_MESSAGE
			);
			return;
		}

		try {
			if (userService.login(username, password) == -1) {
				JOptionPane.showMessageDialog(
						this,
						"Wrong username or password.",
						"Login Failed",
						JOptionPane.ERROR_MESSAGE
				);
				passwordField.setText("");
				passwordField.requestFocusInWindow();
				return;
			}
		} catch (ServiceException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
			return;
		}

		dispose();
		new DashboardFrame(username).setVisible(true);
	}

	private void register() {
		JTextField newUser = UITheme.createTextField(16);
		JPasswordField newPass = UITheme.createPasswordField(16);
		JPasswordField confirmPass = UITheme.createPasswordField(16);

		Object[] form = {
				"Username:", newUser,
				"Password:", newPass,
				"Confirm password:", confirmPass
		};

		int option = JOptionPane.showConfirmDialog(this, form, "Create Account",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

		if (option != JOptionPane.OK_OPTION) {
			return;
		}

		String username = newUser.getText().trim();
		String password = new String(newPass.getPassword());
		String confirm = new String(confirmPass.getPassword());

		if (username.isEmpty() || password.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Username and password are required.",
					"Notice", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (username.contains("|") || username.contains(" ")) {
			JOptionPane.showMessageDialog(this, "Username cannot contain spaces or the | character.",
					"Notice", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (password.length() < 4) {
			JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.",
					"Notice", JOptionPane.WARNING_MESSAGE);
			return;
		}

		if (!password.equals(confirm)) {
			JOptionPane.showMessageDialog(this, "Passwords do not match.",
					"Notice", JOptionPane.WARNING_MESSAGE);
			return;
		}

		try {
			if (userService.register(username, password)) {
				usernameField.setText(username);
				passwordField.setText("");
				passwordField.requestFocusInWindow();
				JOptionPane.showMessageDialog(this, "Account created. You can sign in now.");
			} else {
				JOptionPane.showMessageDialog(this, "That username is already taken.",
						"Notice", JOptionPane.WARNING_MESSAGE);
			}
		} catch (ServiceException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}
}
