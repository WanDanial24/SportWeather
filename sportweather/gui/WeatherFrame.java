package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import sportweather.model.WeatherData;
import sportweather.model.HourlyForecast;
import sportweather.model.SportsActivity;
import sportweather.service.WeatherService;
import sportweather.service.SportsRecommendationService;
import sportweather.util.UITheme;

public class WeatherFrame extends JFrame {

	private JTextField cityField;
	private JButton searchButton;

	// Current Weather
	private JLabel locationLabel;
	private JLabel timeLabel;
	private JLabel conditionLabel;
	private JLabel temperatureLabel;
	private JLabel feelsLikeLabel;
	private JLabel humidityLabel;
	private JLabel windLabel;
	private JLabel precipitationLabel;
	private JLabel visibilityLabel;
	private JLabel uvLabel;

	// Hourly Forecast
	private JLabel hourlyStatusLabel;
	private JPanel hourlyCardsPanel;

	// Sports Recommendations
	private JLabel recommendationStatusLabel;
	private JPanel recommendationCardsPanel;

	private WeatherService weatherService;
	private SportsRecommendationService recommendationService;

	public WeatherFrame() {
		weatherService = new WeatherService();
		recommendationService = new SportsRecommendationService();

		setTitle("SportWeather - Weather & Forecast");
		setSize(1080, 780);
		setMinimumSize(new Dimension(920, 650));
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.BG_LIGHT);

		// Header Banner
		root.add(UITheme.createHeaderPanel(
				"Weather & Forecast",
				"Current weather metrics, next 6-hour forecast, and instant sports suggestions"
		), BorderLayout.NORTH);

		JPanel body = new JPanel(new BorderLayout(12, 12));
		body.setBackground(UITheme.BG_LIGHT);
		body.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

		// Search Bar Card
		JPanel searchCard = UITheme.createCardPanel(new Insets(10, 14, 10, 14));
		searchCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));
		JLabel cityLbl = new JLabel("Enter City:");
		cityLbl.setFont(UITheme.font(Font.BOLD, 13));
		cityField = new JTextField("Bangi, Selangor", 24);
		UITheme.styleField(cityField);
		searchButton = new JButton("Get Weather");
		UITheme.stylePrimaryButton(searchButton);
		searchCard.add(cityLbl);
		searchCard.add(cityField);
		searchCard.add(searchButton);
		body.add(searchCard, BorderLayout.NORTH);

		// Scrollable Content
		JPanel contentPanel = new JPanel();
		contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
		contentPanel.setBackground(UITheme.BG_LIGHT);

		// Current Weather Stat Grid (5 columns x 2 rows)
		locationLabel = createMetricValue();
		timeLabel = createMetricValue();
		conditionLabel = createMetricValue();
		temperatureLabel = createMetricValue();
		temperatureLabel.setForeground(UITheme.PRIMARY);
		feelsLikeLabel = createMetricValue();
		humidityLabel = createMetricValue();
		windLabel = createMetricValue();
		precipitationLabel = createMetricValue();
		visibilityLabel = createMetricValue();
		uvLabel = createMetricValue();

		JPanel metricsGrid = new JPanel(new GridLayout(2, 5, 10, 10));
		metricsGrid.setBackground(UITheme.CARD_BG);
		metricsGrid.add(createMetricTile("LOCATION", locationLabel));
		metricsGrid.add(createMetricTile("LOCAL TIME", timeLabel));
		metricsGrid.add(createMetricTile("CONDITION", conditionLabel));
		metricsGrid.add(createMetricTile("TEMPERATURE", temperatureLabel));
		metricsGrid.add(createMetricTile("FEELS LIKE", feelsLikeLabel));
		metricsGrid.add(createMetricTile("HUMIDITY", humidityLabel));
		metricsGrid.add(createMetricTile("WIND SPEED", windLabel));
		metricsGrid.add(createMetricTile("PRECIPITATION", precipitationLabel));
		metricsGrid.add(createMetricTile("VISIBILITY", visibilityLabel));
		metricsGrid.add(createMetricTile("UV INDEX", uvLabel));

		JPanel weatherCard = UITheme.createTitledCard("Current Weather Conditions", metricsGrid);
		weatherCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

		// Hourly Forecast Card
		JPanel hourlyInner = new JPanel(new BorderLayout(0, 8));
		hourlyInner.setBackground(UITheme.CARD_BG);
		hourlyStatusLabel = new JLabel("Search a city to view the upcoming 6-hour forecast.", SwingConstants.CENTER);
		hourlyStatusLabel.setFont(UITheme.font(Font.PLAIN, 12));
		hourlyStatusLabel.setForeground(UITheme.TEXT_MUTED);
		hourlyCardsPanel = new JPanel(new GridLayout(1, 6, 10, 10));
		hourlyCardsPanel.setBackground(UITheme.CARD_BG);
		hourlyCardsPanel.setPreferredSize(new Dimension(950, 165));
		hourlyInner.add(hourlyStatusLabel, BorderLayout.NORTH);
		hourlyInner.add(hourlyCardsPanel, BorderLayout.CENTER);
		JPanel hourlyCard = UITheme.createTitledCard("Hourly Weather Forecast - Next 6 Hours", hourlyInner);
		hourlyCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));

		// Recommendations Card
		JPanel recInner = new JPanel(new BorderLayout(0, 8));
		recInner.setBackground(UITheme.CARD_BG);
		recommendationStatusLabel = new JLabel("Search a city to view weather-matched sports.", SwingConstants.CENTER);
		recommendationStatusLabel.setFont(UITheme.font(Font.PLAIN, 12));
		recommendationStatusLabel.setForeground(UITheme.TEXT_MUTED);
		recommendationCardsPanel = new JPanel(new GridLayout(0, 2, 12, 12));
		recommendationCardsPanel.setBackground(UITheme.CARD_BG);
		recInner.add(recommendationStatusLabel, BorderLayout.NORTH);
		recInner.add(recommendationCardsPanel, BorderLayout.CENTER);
		JPanel recCard = UITheme.createTitledCard("Recommended Sports Activities", recInner);
		recCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));

		contentPanel.add(weatherCard);
		contentPanel.add(Box.createVerticalStrut(12));
		contentPanel.add(hourlyCard);
		contentPanel.add(Box.createVerticalStrut(12));
		contentPanel.add(recCard);

		JScrollPane scrollPane = new JScrollPane(contentPanel);
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		scrollPane.getVerticalScrollBar().setUnitIncrement(16);
		body.add(scrollPane, BorderLayout.CENTER);

		// Footer
		JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
		footer.setBackground(UITheme.BG_LIGHT);
		JButton backButton = new JButton("Back to Dashboard");
		UITheme.styleSecondaryButton(backButton);
		footer.add(backButton);
		body.add(footer, BorderLayout.SOUTH);

		root.add(body, BorderLayout.CENTER);
		add(root);

		searchButton.addActionListener(e -> getWeather());
		cityField.addActionListener(e -> getWeather());
		backButton.addActionListener(e -> dispose());
	}

	private JLabel createMetricValue() {
		JLabel lbl = new JLabel("-");
		lbl.setFont(UITheme.font(Font.BOLD, 15));
		lbl.setForeground(UITheme.NAVY);
		return lbl;
	}

	private JPanel createMetricTile(String caption, JLabel valueLabel) {
		JPanel tile = new JPanel();
		tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
		tile.setBackground(UITheme.ROW_ALT);
		tile.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE, 1),
				BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));
		JLabel cap = new JLabel(caption);
		cap.setFont(UITheme.font(Font.BOLD, 10));
		cap.setForeground(UITheme.TEXT_MUTED);
		tile.add(cap);
		tile.add(Box.createVerticalStrut(4));
		tile.add(valueLabel);
		return tile;
	}

	private void getWeather() {
		String city = cityField.getText().trim();
		if (city.isEmpty()) {
			JOptionPane.showMessageDialog(
					this,
					"Please enter a city name.",
					"Input Error",
					JOptionPane.WARNING_MESSAGE
			);
			return;
		}

		searchButton.setEnabled(false);
		searchButton.setText("Loading...");
		hourlyStatusLabel.setText("Retrieving hourly forecast...");
		recommendationStatusLabel.setText("Generating sports recommendations...");
		hourlyCardsPanel.removeAll();
		recommendationCardsPanel.removeAll();
		hourlyCardsPanel.revalidate();
		hourlyCardsPanel.repaint();
		recommendationCardsPanel.revalidate();
		recommendationCardsPanel.repaint();

		SwingWorker<WeatherResult, Void> worker = new SwingWorker<WeatherResult, Void>() {
			@Override
			protected WeatherResult doInBackground() throws Exception {
				WeatherData weather = weatherService.getWeather(city);
				List<HourlyForecast> hourlyForecasts = weatherService.getHourlyForecast(city);
				List<SportsActivity> recommendations = recommendationService.getRecommendations(weather);
				return new WeatherResult(weather, hourlyForecasts, recommendations);
			}

			@Override
			protected void done() {
				try {
					WeatherResult result = get();
					WeatherData weather = result.weather;

					locationLabel.setText(weather.getLocation());
					timeLabel.setText(weather.getLocalTime());
					conditionLabel.setText("<html>" + weather.getCondition() + "</html>");
					temperatureLabel.setText(String.format(Locale.US, "%.1f °C", weather.getTemperature()));
					feelsLikeLabel.setText(String.format(Locale.US, "%.1f °C", weather.getFeelsLike()));
					humidityLabel.setText(weather.getHumidity() + "%");
					windLabel.setText(String.format(Locale.US, "%.1f kph", weather.getWindSpeed()));
					precipitationLabel.setText(String.format(Locale.US, "%.2f mm", weather.getPrecipitation()));
					visibilityLabel.setText(String.format(Locale.US, "%.1f km", weather.getVisibility()));
					uvLabel.setText(String.format(Locale.US, "%.1f", weather.getUvIndex()));

					displayHourlyForecast(result.hourlyForecasts);
					displayRecommendations(result.recommendations);
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
					JOptionPane.showMessageDialog(WeatherFrame.this, "Weather request was interrupted.");
				} catch (ExecutionException ex) {
					Throwable cause = ex.getCause();
					String errorMessage = cause != null ? cause.getMessage() : ex.getMessage();
					JOptionPane.showMessageDialog(
							WeatherFrame.this,
							"Unable to retrieve weather data.\n" + errorMessage,
							"Weather API Error",
							JOptionPane.ERROR_MESSAGE
					);
					hourlyStatusLabel.setText("Unable to retrieve hourly forecast.");
					recommendationStatusLabel.setText("Unable to generate recommendations.");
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
			hourlyStatusLabel.setText("No hourly forecast data available.");
			hourlyCardsPanel.revalidate();
			hourlyCardsPanel.repaint();
			return;
		}

		hourlyStatusLabel.setText("Showing " + forecasts.size() + " upcoming hourly forecasts.");

		for (HourlyForecast forecast : forecasts) {
			JPanel card = new JPanel();
			card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
			card.setBackground(UITheme.ROW_ALT);
			card.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createMatteBorder(3, 1, 1, 1, UITheme.PRIMARY),
					BorderFactory.createEmptyBorder(10, 10, 10, 10)
			));

			String time = forecast.getTime();
			if (time != null && time.length() >= 16) {
				time = time.substring(11, 16);
			}

			JLabel lblTime = new JLabel(time);
			lblTime.setFont(UITheme.font(Font.BOLD, 14));
			lblTime.setForeground(UITheme.NAVY);

			JLabel lblCondition = new JLabel("<html><div style='width:110px;'>" + forecast.getCondition() + "</div></html>");
			lblCondition.setFont(UITheme.font(Font.PLAIN, 11));
			lblCondition.setForeground(UITheme.TEXT_MUTED);

			JLabel lblTemp = new JLabel(String.format(Locale.US, "%.1f °C", forecast.getTemperature()));
			lblTemp.setFont(UITheme.font(Font.BOLD, 19));
			lblTemp.setForeground(UITheme.PRIMARY);

			JLabel lblWind = new JLabel(String.format(Locale.US, "Wind: %.1f kph", forecast.getWindSpeed()));
			lblWind.setFont(UITheme.font(Font.PLAIN, 11));

			JLabel lblHumidity = new JLabel("Humidity: " + forecast.getHumidity() + "%");
			lblHumidity.setFont(UITheme.font(Font.PLAIN, 11));

			JLabel lblRain = new JLabel("Rain: " + forecast.getChanceOfRain() + "%");
			lblRain.setFont(UITheme.font(Font.BOLD, 11));
			lblRain.setForeground(forecast.getChanceOfRain() >= 50 ? UITheme.DANGER : UITheme.SUCCESS_DARK);

			card.add(lblTime);
			card.add(Box.createVerticalStrut(6));
			card.add(lblCondition);
			card.add(Box.createVerticalStrut(8));
			card.add(lblTemp);
			card.add(Box.createVerticalStrut(8));
			card.add(lblWind);
			card.add(Box.createVerticalStrut(4));
			card.add(lblHumidity);
			card.add(Box.createVerticalStrut(4));
			card.add(lblRain);

			hourlyCardsPanel.add(card);
		}

		hourlyCardsPanel.revalidate();
		hourlyCardsPanel.repaint();
	}

	private void displayRecommendations(List<SportsActivity> recommendations) {
		recommendationCardsPanel.removeAll();

		if (recommendations == null || recommendations.isEmpty()) {
			recommendationStatusLabel.setText("No sports recommendations available.");
			recommendationCardsPanel.revalidate();
			recommendationCardsPanel.repaint();
			return;
		}

		recommendationStatusLabel.setText("Recommended activities based on current weather.");

		for (SportsActivity activity : recommendations) {
			boolean isIndoor = activity.getActivityType().toLowerCase(Locale.US).contains("indoor");
			Color accent = isIndoor ? UITheme.PRIMARY : UITheme.SUCCESS;
			Color badgeBg = isIndoor ? UITheme.BADGE_BLUE_BG : UITheme.BADGE_GREEN_BG;
			Color badgeFg = isIndoor ? UITheme.PRIMARY_DARK : UITheme.SUCCESS_DARK;

			JPanel card = new JPanel();
			card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
			card.setBackground(UITheme.ROW_ALT);
			card.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createMatteBorder(0, 4, 1, 1, accent),
					BorderFactory.createEmptyBorder(10, 12, 10, 12)
			));

			JPanel topRow = new JPanel(new BorderLayout(8, 0));
			topRow.setOpaque(false);
			topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel nameLabel = new JLabel(activity.getActivityName());
			nameLabel.setFont(UITheme.font(Font.BOLD, 15));
			nameLabel.setForeground(UITheme.NAVY);
			topRow.add(nameLabel, BorderLayout.CENTER);
			topRow.add(UITheme.createBadge(activity.getActivityType(), badgeBg, badgeFg), BorderLayout.EAST);

			JLabel durationLabel = new JLabel("Duration: " + activity.getDurationMinutes() + " minutes");
			durationLabel.setFont(UITheme.font(Font.BOLD, 11));
			durationLabel.setForeground(UITheme.TEXT_MUTED);
			durationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel descriptionLabel = new JLabel("<html><div style='width:290px;'>" + activity.getDescription() + "</div></html>");
			descriptionLabel.setFont(UITheme.font(Font.PLAIN, 12));
			descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel adviceLabel = new JLabel("<html><div style='width:290px;'><b>Advice:</b> " + activity.getWeatherAdvice() + "</div></html>");
			adviceLabel.setFont(UITheme.font(Font.PLAIN, 11));
			adviceLabel.setForeground(UITheme.TEXT_MUTED);
			adviceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

			card.add(topRow);
			card.add(Box.createVerticalStrut(6));
			card.add(durationLabel);
			card.add(Box.createVerticalStrut(4));
			card.add(descriptionLabel);
			card.add(Box.createVerticalStrut(4));
			card.add(adviceLabel);

			recommendationCardsPanel.add(card);
		}

		recommendationCardsPanel.revalidate();
		recommendationCardsPanel.repaint();
	}

	private static class WeatherResult {
		private WeatherData weather;
		private List<HourlyForecast> hourlyForecasts;
		private List<SportsActivity> recommendations;

		public WeatherResult(
				WeatherData weather,
				List<HourlyForecast> hourlyForecasts,
				List<SportsActivity> recommendations) {
			this.weather = weather;
			this.hourlyForecasts = hourlyForecasts;
			this.recommendations = recommendations;
		}
	}
}
