package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import sportweather.util.UITheme;

public class DashboardFrame extends JFrame {

	public DashboardFrame(String username) {
		setTitle("SportWeather - Dashboard");
		setSize(960, 620);
		setMinimumSize(new Dimension(820, 540));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.BG_LIGHT);

		// Header Banner with user greeting and date
		JPanel header = UITheme.createHeaderPanel(
				"Welcome back, " + username,
				"Choose a module below to check weather, plan safe workouts, or manage sports resources."
		);

		String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
		JLabel dateBadge = UITheme.createBadge(today, UITheme.NAVY_LIGHT, Color.WHITE);
		JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 12));
		rightHeader.setOpaque(false);
		rightHeader.add(dateBadge);
		header.add(rightHeader, BorderLayout.EAST);

		root.add(header, BorderLayout.NORTH);

		// Module Cards Grid (3 columns x 2 rows)
		JPanel grid = new JPanel(new GridLayout(2, 3, 16, 16));
		grid.setBackground(UITheme.BG_LIGHT);
		grid.setBorder(BorderFactory.createEmptyBorder(22, 22, 16, 22));

		grid.add(UITheme.createDashboardCard(
				"Weather & Forecast",
				"View live weather conditions, UV index, wind speed, and the next 6-hour forecast.",
				"LIVE API",
				UITheme.PRIMARY,
				() -> new WeatherFrame().setVisible(true)
		));

		grid.add(UITheme.createDashboardCard(
				"Recommendations",
				"Get indoor or outdoor sport suggestions matched to current weather conditions.",
				"SMART",
				UITheme.TEAL,
				() -> new RecommendationFrame().setVisible(true)
		));

		grid.add(UITheme.createDashboardCard(
				"Sports Facilities",
				"Browse courts and tracks with photos, rental rates, search, and CRUD management.",
				"CATALOG",
				UITheme.SUCCESS,
				() -> new FacilitiesFrame()
		));

		grid.add(UITheme.createDashboardCard(
				"Sports Equipment",
				"Explore required gear by sport category with photos and full item management.",
				"GEAR",
				UITheme.PURPLE,
				() -> new EquipmentFrame()
		));

		grid.add(UITheme.createDashboardCard(
				"Play Time & Alerts",
				"Score upcoming hours (0-100), find the best play window, and view safety warnings.",
				"PLANNER",
				UITheme.WARNING,
				() -> new BestTimeFrame().setVisible(true)
		));

		grid.add(UITheme.createDashboardCard(
				"My Bookings",
				"Reserve available courts, check slot conflicts, and manage booking history.",
				"IN PROGRESS",
				new Color(100, 116, 139),
				() -> JOptionPane.showMessageDialog(
						this,
						"The My Bookings module is currently being developed by the team.\nPlease check back after integration.",
						"My Bookings",
						JOptionPane.INFORMATION_MESSAGE
				)
		));

		root.add(grid, BorderLayout.CENTER);

		// Footer Bar
		JPanel footer = new JPanel(new BorderLayout());
		footer.setBackground(UITheme.CARD_BG);
		footer.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER_SUBTLE),
				BorderFactory.createEmptyBorder(10, 22, 10, 22)
		));

		JLabel statusNote = new JLabel("SportWeather  |  TTTK1233 Object-Oriented Programming  |  Signed in as " + username);
		statusNote.setFont(UITheme.font(Font.PLAIN, 12));
		statusNote.setForeground(UITheme.TEXT_MUTED);

		JButton logoutButton = new JButton("Logout");
		UITheme.styleDangerButton(logoutButton);
		logoutButton.addActionListener(e -> {
			dispose();
			new LoginFrame().setVisible(true);
		});

		footer.add(statusNote, BorderLayout.WEST);
		footer.add(logoutButton, BorderLayout.EAST);

		root.add(footer, BorderLayout.SOUTH);
		add(root);
	}
}
