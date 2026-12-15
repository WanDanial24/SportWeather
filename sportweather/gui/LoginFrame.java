
package sportweather.gui;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

	private JTextField usernameField;
	private JPasswordField passwordField;

	public LoginFrame() {

		// Tetapan asas window
		setTitle("SportWeather - Login");
		setSize(450, 350);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setResizable(false);

		// Panel utama
		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new BorderLayout(10, 10));
		mainPanel.setBorder(
				BorderFactory.createEmptyBorder(25, 30, 25, 30)
				);

		// Tajuk
		JLabel titleLabel = new JLabel(
				"SPORTWEATHER",
				SwingConstants.CENTER
				);

		titleLabel.setFont(new Font("Arial", Font.BOLD, 26));

		JLabel subtitleLabel = new JLabel(
				"Your Smart Sports & Weather System",
				SwingConstants.CENTER
				);

		// Panel input
		JPanel inputPanel = new JPanel(new GridLayout(4, 1, 5, 5));

		JLabel usernameLabel = new JLabel("Username:");
		usernameField = new JTextField();

		JLabel passwordLabel = new JLabel("Password:");
		passwordField = new JPasswordField();

		inputPanel.add(usernameLabel);
		inputPanel.add(usernameField);
		inputPanel.add(passwordLabel);
		inputPanel.add(passwordField);

		// Button login
		JButton loginButton = new JButton("Login");

		loginButton.addActionListener(e -> login());

		// Susun semua komponen
		JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
		topPanel.add(titleLabel);
		topPanel.add(subtitleLabel);

		mainPanel.add(topPanel, BorderLayout.NORTH);
		mainPanel.add(inputPanel, BorderLayout.CENTER);
		mainPanel.add(loginButton, BorderLayout.SOUTH);

		add(mainPanel);

	}

	private void login() {

		String username = usernameField.getText().trim();

		String password = new String(
				passwordField.getPassword()
				);

		if (username.isEmpty() || password.isEmpty()) {

			JOptionPane.showMessageDialog(
					this,
					"Please enter both username and password."
					);

			return;
		}

		JOptionPane.showMessageDialog(
				this,
				"Login successful!"
				);

		dispose();

		new DashboardFrame(username).setVisible(true);
	}
}
