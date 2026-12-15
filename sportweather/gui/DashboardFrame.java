
package sportweather.gui;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

	public DashboardFrame(String username) {

		setTitle("SportWeather - Dashboard");
		setSize(800, 550);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		// Panel utama
		JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

		// Header
		JLabel welcomeLabel = new JLabel(
				"Welcome to SportWeather, " + username + "!",
				SwingConstants.CENTER
				);

		welcomeLabel.setFont(
				new Font("Arial", Font.BOLD, 22)
				);

		mainPanel.add(welcomeLabel, BorderLayout.NORTH);

		// Kandungan dashboard
		JPanel contentPanel = new JPanel(
				new GridLayout(3, 2, 15, 15)
				);

		contentPanel.setBorder(
				BorderFactory.createEmptyBorder(30, 30, 30, 30)
				);

		JButton weatherButton = new JButton("Weather & Forecast");
		JButton recommendationButton =
				new JButton("Sports Recommendation");

		JButton facilityButton =
				new JButton("Sports Facilities");

		JButton equipmentButton =
				new JButton("Sports Equipment");

		JButton bookingButton =
				new JButton("My Bookings");

		JButton logoutButton = new JButton("Logout");

		contentPanel.add(weatherButton);
		contentPanel.add(recommendationButton);
		contentPanel.add(facilityButton);
		contentPanel.add(equipmentButton);
		contentPanel.add(bookingButton);
		contentPanel.add(logoutButton);

		mainPanel.add(contentPanel, BorderLayout.CENTER);

		// Weather Button
		weatherButton.addActionListener(e -> {
			new WeatherFrame().setVisible(true);
		});
		
		// Sports Recommendation Button
		recommendationButton.addActionListener(e -> {
		    new RecommendationFrame().setVisible(true);
		});
		
		// Sports Facilities Button
        facilityButton.addActionListener(e -> {
            new FacilitiesFrame();
        });

		// Sports Equipment Button
        equipmentButton.addActionListener(e -> {
            new EquipmentFrame();
        });

		// Logout
		logoutButton.addActionListener(e -> {
			dispose();
			new LoginFrame().setVisible(true);
		});

		add(mainPanel);

	}
}
