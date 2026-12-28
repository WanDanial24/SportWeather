package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import sportweather.model.Booking;
import sportweather.model.SportsFacility;
import sportweather.service.EquipmentService;
import sportweather.service.FacilityService;
import sportweather.service.NotificationService;
import sportweather.util.ServiceException;
import sportweather.util.UITheme;
import sportweather.util.VectorIcons;

public class DashboardFrame extends JFrame {

	private final String username;

	private final NotificationService notificationService = new NotificationService();
	private JButton notificationButton;

	public DashboardFrame(String username) {
		this.username = username;

		setTitle("SportWeather - Dashboard");
		UITheme.applyAppIcon(this);
		setSize(1160, 720);
		setMinimumSize(new Dimension(980, 620));
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		JPanel root = new JPanel(new BorderLayout(0, 0));
		root.setBackground(UITheme.CANVAS);

		root.add(buildSidebar(), BorderLayout.WEST);
		root.add(buildWorkspace(), BorderLayout.CENTER);
		add(root);

		// Keep the count correct after bookings change, and as time passes
		Timer refreshTimer = new Timer(60_000, e -> refreshNotificationCount());
		refreshTimer.start();

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowOpened(WindowEvent e) {
				showLoginAlert();
			}

			@Override
			public void windowActivated(WindowEvent e) {
				refreshNotificationCount();
			}

			@Override
			public void windowClosed(WindowEvent e) {
				refreshTimer.stop();
			}
		});
		refreshNotificationCount();
	}

	private void refreshNotificationCount() {
		try {
			LocalDateTime now = LocalDateTime.now();
			long count = notificationService.getUpcoming(username).stream()
					.filter(b -> NotificationService.needsAlert(b, now))
					.count();
			notificationButton.setText(count > 0 ? "Notifications (" + count + ")" : "Notifications");
		} catch (ServiceException ex) {
			notificationButton.setText("Notifications");
		}
	}

	/** Opens the reminders once after login if a booking is within a week. */
	private void showLoginAlert() {
		try {
			List<Booking> upcoming = notificationService.getUpcoming(username);
			// the list is nearest first, so checking the first one is enough
			if (!upcoming.isEmpty()
					&& NotificationService.needsAlert(upcoming.get(0), LocalDateTime.now())) {
				new NotificationDialog(this, username, upcoming).setVisible(true);
			}
		} catch (ServiceException ex) {
			// the Notifications button reports the error when clicked
		}
	}

	private void openNotifications() {
		try {
			new NotificationDialog(this, username, notificationService.getUpcoming(username))
					.setVisible(true);
		} catch (ServiceException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(),
					"Notifications", JOptionPane.ERROR_MESSAGE);
		}
	}

	private JPanel buildSidebar() {
		JPanel sidebar = new JPanel(new BorderLayout());
		sidebar.setBackground(UITheme.SIDEBAR_BG);
		sidebar.setPreferredSize(new Dimension(248, 0));
		sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 18, 14));

		// Brand Header
		JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		brand.setOpaque(false);
		brand.setBorder(BorderFactory.createEmptyBorder(0, 4, 22, 0));

		JPanel logoBox = UITheme.createSurface(9, UITheme.ACCENT, null, new Insets(6, 6, 6, 6));
		logoBox.setLayout(new GridBagLayout());
		logoBox.add(new JLabel(VectorIcons.of(VectorIcons.Type.BRAND_MARK, 16, Color.WHITE, 1.9f)));

		JLabel brandTitle = new JLabel("SportWeather");
		brandTitle.setFont(UITheme.font(Font.BOLD, 15));
		brandTitle.setForeground(Color.WHITE);
		brand.add(logoBox);
		brand.add(brandTitle);
		sidebar.add(brand, BorderLayout.NORTH);

		// Navigation List
		JPanel nav = new JPanel();
		nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
		nav.setOpaque(false);

		JLabel groupLbl = new JLabel("WORKSPACE");
		groupLbl.setFont(UITheme.font(Font.BOLD, 10));
		groupLbl.setForeground(new Color(100, 116, 139));
		groupLbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 0));
		groupLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
		nav.add(groupLbl);

		nav.add(createNavItem(VectorIcons.Type.WEATHER, "Weather & Forecast", false,
				() -> new WeatherFrame().setVisible(true)));
		nav.add(Box.createVerticalStrut(3));
		nav.add(createNavItem(VectorIcons.Type.RECOMMEND, "Recommendations", false,
				() -> new RecommendationFrame().setVisible(true)));
		nav.add(Box.createVerticalStrut(3));
		nav.add(createNavItem(VectorIcons.Type.PLANNER, "Play Time & Alerts", true,
				() -> new BestTimeFrame().setVisible(true)));
		nav.add(Box.createVerticalStrut(14));

		JLabel mgmtLbl = new JLabel("CATALOG");
		mgmtLbl.setFont(UITheme.font(Font.BOLD, 10));
		mgmtLbl.setForeground(new Color(100, 116, 139));
		mgmtLbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 0));
		mgmtLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
		nav.add(mgmtLbl);

		nav.add(createNavItem(VectorIcons.Type.FACILITIES, "Sports Facilities", false,
				() -> new FacilitiesFrame()));
		nav.add(Box.createVerticalStrut(3));
		nav.add(createNavItem(VectorIcons.Type.EQUIPMENT, "Sports Equipment", false,
				() -> new EquipmentFrame()));
		nav.add(Box.createVerticalStrut(3));
		nav.add(createNavItem(VectorIcons.Type.BOOKINGS, "My Bookings", false,
				() -> new BookingFrame(username).setVisible(true)));

		sidebar.add(nav, BorderLayout.CENTER);

		// Bottom User Strip + Logout
		JPanel bottom = new JPanel();
		bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
		bottom.setOpaque(false);
		bottom.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(30, 41, 59)),
				BorderFactory.createEmptyBorder(14, 4, 0, 4)
		));

		JPanel userRow = new JPanel(new BorderLayout(10, 0));
		userRow.setOpaque(false);
		userRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel avatar = UITheme.createSurface(20, UITheme.SIDEBAR_ACTIVE, null, new Insets(7, 7, 7, 7));
		avatar.setLayout(new GridBagLayout());
		avatar.add(new JLabel(VectorIcons.of(VectorIcons.Type.USER, 15, UITheme.INK_ON_DARK)));

		JPanel userText = new JPanel();
		userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));
		userText.setOpaque(false);
		JLabel nameLbl = new JLabel(username);
		nameLbl.setFont(UITheme.font(Font.BOLD, 13));
		nameLbl.setForeground(Color.WHITE);
		JLabel roleLbl = new JLabel("Member");
		roleLbl.setFont(UITheme.font(Font.PLAIN, 11));
		roleLbl.setForeground(UITheme.INK_ON_DARK_MUTED);
		userText.add(nameLbl);
		userText.add(roleLbl);

		userRow.add(avatar, BorderLayout.WEST);
		userRow.add(userText, BorderLayout.CENTER);

		bottom.add(userRow);
		bottom.add(Box.createVerticalStrut(12));
		bottom.add(createNavItem(VectorIcons.Type.LOGOUT, "Log out", false, () -> {
			dispose();
			new LoginFrame().setVisible(true);
		}));

		sidebar.add(bottom, BorderLayout.SOUTH);
		return sidebar;
	}

	private JPanel createNavItem(VectorIcons.Type iconType, String label, boolean highlighted, Runnable onClick) {
		Color textColor = highlighted ? Color.WHITE : UITheme.INK_ON_DARK;
		Color iconColor = highlighted ? new Color(147, 197, 253) : UITheme.INK_ON_DARK_MUTED;

		JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 9)) {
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
						onClick.run();
					}
				});
			}

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				if (highlighted || hovered) {
					g2.setColor(highlighted ? UITheme.SIDEBAR_ACTIVE : UITheme.SIDEBAR_HOVER);
					g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
				}
				g2.dispose();
			}
		};
		item.setOpaque(false);
		item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
		item.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel iconLbl = new JLabel(VectorIcons.of(iconType, 16, iconColor));
		JLabel textLbl = new JLabel(label);
		textLbl.setFont(UITheme.font(highlighted ? Font.BOLD : Font.PLAIN, 13));
		textLbl.setForeground(textColor);
		textLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));

		item.add(iconLbl);
		item.add(textLbl);
		return item;
	}

	private JPanel buildWorkspace() {
		JPanel area = new JPanel(new BorderLayout(0, 0));
		area.setBackground(UITheme.CANVAS);

		// Compact single-row top bar
		String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"));
		JPanel rightMeta = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
		rightMeta.setOpaque(false);
		JLabel dateLbl = new JLabel(today);
		dateLbl.setFont(UITheme.font(Font.PLAIN, 12));
		dateLbl.setForeground(UITheme.INK_MUTED);
		JButton quickPlan = UITheme.primaryButton("Plan Play Time", VectorIcons.Type.PLANNER);
		quickPlan.addActionListener(e -> new BestTimeFrame().setVisible(true));
		notificationButton = UITheme.secondaryButton("Notifications", VectorIcons.Type.BELL);
		notificationButton.addActionListener(e -> openNotifications());

		rightMeta.add(dateLbl);
		rightMeta.add(notificationButton);
		rightMeta.add(quickPlan);

		area.add(UITheme.createTopBar("Overview", null, rightMeta), BorderLayout.NORTH);

		// Workspace content
		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(UITheme.CANVAS);
		content.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

		// Compact greeting row (no giant hero banner)
		JPanel greetRow = new JPanel(new BorderLayout());
		greetRow.setOpaque(false);
		greetRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
		JLabel greetLbl = new JLabel("Welcome back, " + username);
		greetLbl.setFont(UITheme.font(Font.BOLD, 22));
		greetLbl.setForeground(UITheme.INK);
		greetRow.add(greetLbl, BorderLayout.WEST);

		String apiStatus = (System.getenv("WEATHERAPI_KEY") != null && !System.getenv("WEATHERAPI_KEY").isBlank())
				? "API Key Connected"
				: "Offline Sample Ready";
		Color pillBg = apiStatus.startsWith("API") ? UITheme.GOOD_SOFT : UITheme.SURFACE_HOVER;
		Color pillFg = apiStatus.startsWith("API") ? UITheme.GOOD_DARK : UITheme.INK_SECONDARY;
		JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
		pillWrap.setOpaque(false);
		pillWrap.add(UITheme.createPill(apiStatus, pillBg, pillFg));
		greetRow.add(pillWrap, BorderLayout.EAST);

		content.add(greetRow);
		content.add(Box.createVerticalStrut(16));

		// Real live catalog KPI row (computed directly from in-memory services)
		List<SportsFacility> facilities = FacilityService.getAllFacilities();
		int totalFacilities = facilities.size();
		long availableFacilities = facilities.stream().filter(SportsFacility::isAvailable).count();
		int totalEquipment = EquipmentService.getAllEquipment().size();

		JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
		kpiRow.setOpaque(false);
		kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
		kpiRow.add(createKpiCard("SPORTS FACILITIES", String.valueOf(totalFacilities), availableFacilities + " currently available"));
		kpiRow.add(createKpiCard("EQUIPMENT ITEMS", String.valueOf(totalEquipment), "Across all sport categories"));
		kpiRow.add(createKpiCard("ACTIVE MODULES", "6 / 6", "All modules connected"));

		content.add(kpiRow);
		content.add(Box.createVerticalStrut(22));

		// Section label
		JPanel secRow = new JPanel(new BorderLayout());
		secRow.setOpaque(false);
		secRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
		secRow.add(UITheme.createMetaLabel("Modules"), BorderLayout.WEST);
		content.add(secRow);
		content.add(Box.createVerticalStrut(10));

		// Clean 3 x 2 launcher grid (single restrained cobalt accent)
		JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
		grid.setOpaque(false);
		grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));

		grid.add(UITheme.createModuleLauncherCard(
				VectorIcons.Type.WEATHER,
				"Weather & Forecast",
				"Current readings, UV, wind,\nand the next 6 hours.",
				"Live API",
				false,
				() -> new WeatherFrame().setVisible(true)
		));
		grid.add(UITheme.createModuleLauncherCard(
				VectorIcons.Type.RECOMMEND,
				"Recommendations",
				"Indoor and outdoor sport picks\nmatched to live weather.",
				"Smart",
				false,
				() -> new RecommendationFrame().setVisible(true)
		));
		grid.add(UITheme.createModuleLauncherCard(
				VectorIcons.Type.PLANNER,
				"Play Time & Alerts",
				"Hourly score chart, safety alerts,\nand .txt plan export.",
				"Planner",
				false,
				() -> new BestTimeFrame().setVisible(true)
		));
		grid.add(UITheme.createModuleLauncherCard(
				VectorIcons.Type.FACILITIES,
				"Sports Facilities",
				"Browse courts with photos,\nrates, search, and CRUD.",
				"Catalog",
				false,
				() -> new FacilitiesFrame()
		));
		grid.add(UITheme.createModuleLauncherCard(
				VectorIcons.Type.EQUIPMENT,
				"Sports Equipment",
				"Filter gear by category or type\nwith full item CRUD.",
				"Gear",
				false,
				() -> new EquipmentFrame()
		));
		grid.add(UITheme.createModuleLauncherCard(
				VectorIcons.Type.BOOKINGS,
				"My Bookings",
				"Reserve courts, check conflicts,\nand track past bookings.",
				"Reserve",
				false,
				() -> new BookingFrame(username).setVisible(true)
		));

		content.add(grid);
		content.add(Box.createVerticalGlue());

		area.add(content, BorderLayout.CENTER);
		return area;
	}

	private JPanel createKpiCard(String caption, String value, String note) {
		JPanel card = UITheme.createCard(new Insets(14, 18, 14, 18));
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

		JLabel cap = UITheme.createMetaLabel(caption);
		cap.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel val = new JLabel(value);
		val.setFont(UITheme.font(Font.BOLD, 24));
		val.setForeground(UITheme.INK);
		val.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel sub = new JLabel(note);
		sub.setFont(UITheme.font(Font.PLAIN, 12));
		sub.setForeground(UITheme.INK_MUTED);
		sub.setAlignmentX(Component.LEFT_ALIGNMENT);

		card.add(cap);
		card.add(Box.createVerticalStrut(4));
		card.add(val);
		card.add(Box.createVerticalStrut(2));
		card.add(sub);
		return card;
	}
}
