package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import sportweather.util.UITheme;

public class LoginFrame extends JFrame {

	private JTextField usernameField;
	private JPasswordField passwordField;

	public LoginFrame() {
		setTitle("SportWeather - Login");
		setSize(480, 440);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.BG_LIGHT);

		// Brand Header
		JPanel header = UITheme.createHeaderPanel(
				"SportWeather",
				"Smart Weather, Sports Planning & Facility Management"
		);
		root.add(header, BorderLayout.NORTH);

		// Center Card Wrapper
		JPanel centerWrap = new JPanel(new GridBagLayout());
		centerWrap.setBackground(UITheme.BG_LIGHT);
		centerWrap.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

		JPanel card = UITheme.createCardPanel(new Insets(22, 24, 22, 24));
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setPreferredSize(new Dimension(380, 270));

		JLabel cardTitle = new JLabel("Sign In");
		cardTitle.setFont(UITheme.font(Font.BOLD, 18));
		cardTitle.setForeground(UITheme.NAVY);
		cardTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel cardHint = new JLabel("Enter your username and password to open the dashboard.");
		cardHint.setFont(UITheme.font(Font.PLAIN, 12));
		cardHint.setForeground(UITheme.TEXT_MUTED);
		cardHint.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel usernameLabel = new JLabel("Username");
		usernameLabel.setFont(UITheme.font(Font.BOLD, 12));
		usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		usernameField = new JTextField();
		UITheme.styleField(usernameField);
		usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
		usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel passwordLabel = new JLabel("Password");
		passwordLabel.setFont(UITheme.font(Font.BOLD, 12));
		passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		passwordField = new JPasswordField();
		passwordField.setFont(UITheme.font(Font.PLAIN, 13));
		passwordField.setForeground(UITheme.TEXT_PRIMARY);
		passwordField.setBackground(Color.WHITE);
		passwordField.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE, 1),
				BorderFactory.createEmptyBorder(5, 8, 5, 8)
		));
		passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
		passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

		JCheckBox showPasswordBox = new JCheckBox("Show password");
		showPasswordBox.setFont(UITheme.font(Font.PLAIN, 12));
		showPasswordBox.setBackground(UITheme.CARD_BG);
		showPasswordBox.setForeground(UITheme.TEXT_MUTED);
		showPasswordBox.setAlignmentX(Component.LEFT_ALIGNMENT);
		char defaultEcho = passwordField.getEchoChar();
		showPasswordBox.addActionListener(e ->
				passwordField.setEchoChar(showPasswordBox.isSelected() ? (char) 0 : defaultEcho)
		);

		JButton loginButton = new JButton("Login");
		UITheme.stylePrimaryButton(loginButton);
		loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

		card.add(cardTitle);
		card.add(Box.createVerticalStrut(3));
		card.add(cardHint);
		card.add(Box.createVerticalStrut(16));
		card.add(usernameLabel);
		card.add(Box.createVerticalStrut(5));
		card.add(usernameField);
		card.add(Box.createVerticalStrut(12));
		card.add(passwordLabel);
		card.add(Box.createVerticalStrut(5));
		card.add(passwordField);
		card.add(Box.createVerticalStrut(8));
		card.add(showPasswordBox);
		card.add(Box.createVerticalStrut(16));
		card.add(loginButton);

		centerWrap.add(card);
		root.add(centerWrap, BorderLayout.CENTER);
		add(root);

		loginButton.addActionListener(e -> login());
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

		dispose();
		new DashboardFrame(username).setVisible(true);
	}
}
