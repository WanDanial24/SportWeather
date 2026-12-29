package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import sportweather.model.HourlyForecast;
import sportweather.model.SportsActivity;
import sportweather.model.WeatherData;
import sportweather.service.SportsRecommendationService;
import sportweather.service.WeatherService;
import sportweather.util.UITheme;
import sportweather.util.VectorIcons;

public class WeatherFrame extends JFrame {

	private JTextField cityField;
	private JButton searchButton;

	// Hero weather labels
	private JLabel temperatureLabel;
	private JLabel conditionLabel;
	private JLabel locationLabel;
	private JLabel timeLabel;

	// Secondary metric labels
	private JLabel feelsLikeLabel;
	private JLabel humidityLabel;
	private JLabel windLabel;
	private JLabel precipitationLabel;
	private JLabel visibilityLabel;
	private JLabel uvLabel;

	// Forecast & Recommendations
	private JLabel hourlyStatusLabel;
	private JPanel hourlyCardsPanel;
	private JLabel recommendationStatusLabel;
	private JPanel recommendationCardsPanel;

	private final WeatherService weatherService;
	private final SportsRecommendationService recommendationService;

	public WeatherFrame() {
		weatherService = new WeatherService();
		recommendationService = new SportsRecommendationService();

		setTitle("SportWeather - Weather & Forecast");
		UITheme.applyAppIcon(this);
		setSize(1120, 750);
		setMinimumSize(new Dimension(940, 620));
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.CANVAS);

		// Compact single-row top bar with integrated search
		JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		topActions.setOpaque(false);
		cityField = UITheme.createTextField(18);
		cityField.setText("Bangi, Selangor");
		cityField.setPreferredSize(new Dimension(210, 36));
		searchButton = UITheme.primaryButton("Get Weather", VectorIcons.Type.SEARCH);
		JButton backButton = UITheme.ghostButton("Back", VectorIcons.Type.ARROW_LEFT);
		topActions.add(cityField);
		topActions.add(searchButton);
		topActions.add(backButton);

		root.add(UITheme.createTopBar("Weather & Forecast", VectorIcons.Type.WEATHER, topActions), BorderLayout.NORTH);

		// Workspace content
		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(UITheme.CANVAS);
		content.setBorder(BorderFactory.createEmptyBorder(20, 22, 22, 22));

		// Hero Current Weather Card (clear primary focal point: temperature + location)
		JPanel heroCard = UITheme.createCard(new Insets(20, 24, 20, 24));
		heroCard.setLayout(new BorderLayout(28, 0));
		heroCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));

		JPanel heroLeft = new JPanel();
		heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));
		heroLeft.setOpaque(false);

		locationLabel = new JLabel("Search a city");
		locationLabel.setFont(UITheme.font(Font.BOLD, 16));
		locationLabel.setForeground(UITheme.INK);
		locationLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
		locationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		timeLabel = new JLabel("Enter a city above to load current weather");
		timeLabel.setFont(UITheme.font(Font.PLAIN, 12));
		timeLabel.setForeground(UITheme.INK_MUTED);
		timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel tempRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
		tempRow.setOpaque(false);
		tempRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		tempRow.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

		temperatureLabel = new JLabel("-- °C");
		temperatureLabel.setFont(UITheme.font(Font.BOLD, 40));
		temperatureLabel.setForeground(UITheme.INK);

		conditionLabel = new JLabel("No readings yet");
		conditionLabel.setFont(UITheme.font(Font.PLAIN, 14));
		conditionLabel.setForeground(UITheme.INK_SECONDARY);

		tempRow.add(temperatureLabel);
		tempRow.add(conditionLabel);

		heroLeft.add(locationLabel);
		heroLeft.add(Box.createVerticalStrut(2));
		heroLeft.add(timeLabel);
		heroLeft.add(tempRow);

		// Secondary 3x2 subtle stat tiles (no heavy borders)
		feelsLikeLabel = createStatValue();
		humidityLabel = createStatValue();
		windLabel = createStatValue();
		precipitationLabel = createStatValue();
		visibilityLabel = createStatValue();
		uvLabel = createStatValue();

		JPanel metricsGrid = new JPanel(new GridLayout(2, 3, 10, 10));
		metricsGrid.setOpaque(false);
		metricsGrid.setPreferredSize(new Dimension(470, 118));
		metricsGrid.add(createStatTile("FEELS LIKE", feelsLikeLabel));
		metricsGrid.add(createStatTile("HUMIDITY", humidityLabel));
		metricsGrid.add(createStatTile("WIND", windLabel));
		metricsGrid.add(createStatTile("RAIN", precipitationLabel));
		metricsGrid.add(createStatTile("VISIBILITY", visibilityLabel));
		metricsGrid.add(createStatTile("UV INDEX", uvLabel));

		heroCard.add(heroLeft, BorderLayout.CENTER);
		heroCard.add(metricsGrid, BorderLayout.EAST);
		content.add(heroCard);
		content.add(Box.createVerticalStrut(14));

		// Hourly Forecast Section
		hourlyStatusLabel = new JLabel("Waiting for search");
		hourlyStatusLabel.setFont(UITheme.font(Font.PLAIN, 12));
		hourlyStatusLabel.setForeground(UITheme.INK_MUTED);
		hourlyStatusLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

		hourlyCardsPanel = new JPanel(new GridLayout(1, 6, 10, 0));
		hourlyCardsPanel.setOpaque(false);
		hourlyCardsPanel.setPreferredSize(new Dimension(960, 146));
		showHourlyPlaceholder();

		JPanel hourlyCard = UITheme.createSectionCard("Next 6 Hours  ", hourlyStatusLabel, hourlyCardsPanel);
		hourlyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
		content.add(hourlyCard);
		content.add(Box.createVerticalStrut(14));

		// Matched Sports Recommendations Section
		recommendationStatusLabel = new JLabel("Auto-matched to current weather");
		recommendationStatusLabel.setFont(UITheme.font(Font.PLAIN, 12));
		recommendationStatusLabel.setForeground(UITheme.INK_MUTED);
		recommendationStatusLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

		recommendationCardsPanel = new JPanel(new GridLayout(0, 2, 12, 12));
		recommendationCardsPanel.setOpaque(false);

		JPanel recCard = UITheme.createSectionCard("Matched Activities", recommendationStatusLabel, recommendationCardsPanel);
		recCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
		content.add(recCard);

		JScrollPane scroll = new JScrollPane(content);
		UITheme.styleCanvasScrollPane(scroll);
		root.add(scroll, BorderLayout.CENTER);
		add(root);

		searchButton.addActionListener(e -> getWeather());
		cityField.addActionListener(e -> getWeather());
		backButton.addActionListener(e -> dispose());
	}

	private JLabel createStatValue() {
		JLabel lbl = new JLabel("-");
		lbl.setFont(UITheme.font(Font.BOLD, 16));
		lbl.setForeground(UITheme.INK);
		return lbl;
	}

	private JPanel createStatTile(String label, JLabel value) {
		JPanel tile = UITheme.createSubtleTile(new Insets(9, 12, 9, 12));
		tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
		JLabel cap = UITheme.createMetaLabel(label);
		cap.setFont(UITheme.font(Font.BOLD, 10));
		cap.setAlignmentX(Component.LEFT_ALIGNMENT);
		value.setAlignmentX(Component.LEFT_ALIGNMENT);
		tile.add(cap);
		tile.add(Box.createVerticalStrut(3));
		tile.add(value);
		return tile;
	}

	private void showHourlyPlaceholder() {
		hourlyCardsPanel.removeAll();
		for (int i = 0; i < 6; i++) {
			JPanel ghost = UITheme.createSubtleTile(new Insets(12, 12, 12, 12));
			ghost.setLayout(new BoxLayout(ghost, BoxLayout.Y_AXIS));
			JLabel t = new JLabel("--:--");
			t.setFont(UITheme.font(Font.BOLD, 13));
			t.setForeground(UITheme.INK_MUTED);
			JLabel v = new JLabel("-- °C");
			v.setFont(UITheme.font(Font.BOLD, 18));
			v.setForeground(new Color(180, 186, 196));
			ghost.add(t);
			ghost.add(Box.createVerticalStrut(18));
			ghost.add(v);
			hourlyCardsPanel.add(ghost);
		}
	}

	private void getWeather() {
		String city = cityField.getText().trim();
		if (city.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please enter a city name.", "Input Error", JOptionPane.WARNING_MESSAGE);
			return;
		}

		searchButton.setEnabled(false);
		searchButton.setText("Loading...");
		hourlyStatusLabel.setText("Retrieving forecast...");
		recommendationStatusLabel.setText("Updating...");

		SwingWorker<WeatherResult, Void> worker = new SwingWorker<WeatherResult, Void>() {
			@Override
			protected WeatherResult doInBackground() throws Exception {
				WeatherData weather = weatherService.getWeather(city);
				List<HourlyForecast> hourly = weatherService.getHourlyForecast(city);
				List<SportsActivity> recs = recommendationService.getRecommendations(weather);
				return new WeatherResult(weather, hourly, recs);
			}

			@Override
			protected void done() {
				try {
					WeatherResult result = get();
					WeatherData w = result.weather;

					locationLabel.setText(w.getLocation());
					timeLabel.setText("Local time  \u00b7  " + w.getLocalTime());
					temperatureLabel.setText(String.format(Locale.US, "%.1f °C", w.getTemperature()));
					conditionLabel.setText(w.getCondition());
					feelsLikeLabel.setText(String.format(Locale.US, "%.1f °C", w.getFeelsLike()));
					humidityLabel.setText(w.getHumidity() + "%");
					windLabel.setText(String.format(Locale.US, "%.1f kph", w.getWindSpeed()));
					precipitationLabel.setText(String.format(Locale.US, "%.2f mm", w.getPrecipitation()));
					visibilityLabel.setText(String.format(Locale.US, "%.1f km", w.getVisibility()));
					uvLabel.setText(String.format(Locale.US, "%.1f", w.getUvIndex()));
					uvLabel.setForeground(w.getUvIndex() >= 8 ? UITheme.RISK : w.getUvIndex() >= 6 ? UITheme.WARN : UITheme.INK);

					displayHourlyForecast(result.hourlyForecasts);
					displayRecommendations(result.recommendations);
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
				} catch (ExecutionException ex) {
					Throwable cause = ex.getCause();
					String msg = cause != null ? cause.getMessage() : ex.getMessage();
					hourlyStatusLabel.setText("Request failed");
					recommendationStatusLabel.setText("Unavailable");
					JOptionPane.showMessageDialog(
							WeatherFrame.this,
							"Unable to retrieve weather data.\n" + msg,
							"Weather API Error",
							JOptionPane.ERROR_MESSAGE
					);
				} finally {
					searchButton.setEnabled(true);
					searchButton.setText("Get Weather");
				}
			}
		};
		worker.execute();
	}

	private void displayHourlyForecast(List<HourlyForecast> forecasts) {
		hourlyCardsPanel.removeAll();

		if (forecasts == null || forecasts.isEmpty()) {
			hourlyStatusLabel.setText("No forecast data");
			showHourlyPlaceholder();
			hourlyCardsPanel.revalidate();
			hourlyCardsPanel.repaint();
			return;
		}

		hourlyStatusLabel.setText(forecasts.size() + " upcoming slots");
		for (int i = 0; i < forecasts.size(); i++) {
			HourlyForecast f = forecasts.get(i);
			boolean isNow = (i == 0);

			JPanel tile = UITheme.createSurface(
					10,
					isNow ? UITheme.ACCENT_SOFT : UITheme.SURFACE_SUBTLE,
					isNow ? UITheme.ACCENT : null,
					new Insets(12, 12, 12, 12)
			);
			tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));

			String time = f.getTime();
			if (time != null && time.length() >= 16) {
				time = time.substring(11, 16);
			}

			JLabel lblTime = new JLabel(time);
			lblTime.setFont(UITheme.font(Font.BOLD, 13));
			lblTime.setForeground(isNow ? UITheme.ACCENT_DARK : UITheme.INK_SECONDARY);

			JLabel lblTemp = new JLabel(String.format(Locale.US, "%.1f°", f.getTemperature()));
			lblTemp.setFont(UITheme.font(Font.BOLD, 22));
			lblTemp.setForeground(UITheme.INK);

			JLabel lblCond = new JLabel("<html><div style='width:105px;'>" + f.getCondition() + "</div></html>");
			lblCond.setFont(UITheme.font(Font.PLAIN, 11));
			lblCond.setForeground(UITheme.INK_MUTED);

			int rain = f.getChanceOfRain();
			JLabel lblRain = new JLabel("Rain " + rain + "%  \u00b7  " + String.format(Locale.US, "%.0f kph", f.getWindSpeed()));
			lblRain.setFont(UITheme.font(Font.BOLD, 11));
			lblRain.setForeground(rain >= 60 ? UITheme.RISK : rain >= 35 ? UITheme.WARN : UITheme.GOOD_DARK);

			tile.add(lblTime);
			tile.add(Box.createVerticalStrut(6));
			tile.add(lblTemp);
			tile.add(Box.createVerticalStrut(4));
			tile.add(lblCond);
			tile.add(Box.createVerticalGlue());
			tile.add(lblRain);
			hourlyCardsPanel.add(tile);
		}
		hourlyCardsPanel.revalidate();
		hourlyCardsPanel.repaint();
	}

	private void displayRecommendations(List<SportsActivity> recommendations) {
		recommendationCardsPanel.removeAll();

		if (recommendations == null || recommendations.isEmpty()) {
			recommendationStatusLabel.setText("No matches");
			recommendationCardsPanel.revalidate();
			recommendationCardsPanel.repaint();
			return;
		}

		recommendationStatusLabel.setText(recommendations.size() + " suggested");
		for (SportsActivity activity : recommendations) {
			boolean indoor = activity.getActivityType().toLowerCase(Locale.US).contains("indoor");
			JPanel tile = UITheme.createSubtleTile(new Insets(14, 16, 14, 16));
			tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));

			JPanel top = new JPanel(new BorderLayout(8, 0));
			top.setOpaque(false);
			top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
			top.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel name = new JLabel(activity.getActivityName());
			name.setFont(UITheme.font(Font.BOLD, 14));
			name.setForeground(UITheme.INK);
			JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
			pillWrap.setOpaque(false);
			pillWrap.add(UITheme.createPill(
					indoor ? "Indoor" : "Outdoor",
					indoor ? UITheme.ACCENT_SOFT : UITheme.GOOD_SOFT,
					indoor ? UITheme.ACCENT_DARK : UITheme.GOOD_DARK
			));
			top.add(name, BorderLayout.WEST);
			top.add(pillWrap, BorderLayout.EAST);

			JLabel meta = new JLabel(activity.getDurationMinutes() + " min  \u00b7  " + activity.getDescription());
			meta.setFont(UITheme.font(Font.PLAIN, 12));
			meta.setForeground(UITheme.INK_SECONDARY);
			meta.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel advice = new JLabel("<html><div style='width:340px;'>" + activity.getWeatherAdvice() + "</div></html>");
			advice.setFont(UITheme.font(Font.PLAIN, 11));
			advice.setForeground(UITheme.INK_MUTED);
			advice.setAlignmentX(Component.LEFT_ALIGNMENT);

			tile.add(top);
			tile.add(Box.createVerticalStrut(6));
			tile.add(meta);
			tile.add(Box.createVerticalStrut(4));
			tile.add(advice);
			recommendationCardsPanel.add(tile);
		}
		recommendationCardsPanel.revalidate();
		recommendationCardsPanel.repaint();
	}

	private static class WeatherResult {
		private final WeatherData weather;
		private final List<HourlyForecast> hourlyForecasts;
		private final List<SportsActivity> recommendations;

		WeatherResult(WeatherData weather, List<HourlyForecast> hourlyForecasts, List<SportsActivity> recommendations) {
			this.weather = weather;
			this.hourlyForecasts = hourlyForecasts;
			this.recommendations = recommendations;
		}
	}
}
