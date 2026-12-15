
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

public class WeatherFrame extends JFrame {

	// =========================================
	// COMPONENTS
	// =========================================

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

	// Services
	private WeatherService weatherService;
	private SportsRecommendationService recommendationService;


	// =========================================
	// CONSTRUCTOR
	// =========================================

	public WeatherFrame() {

		weatherService = new WeatherService();
		recommendationService = new SportsRecommendationService();

		setTitle("SportWeather - Weather");
		setSize(1050, 850);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);

		// Main Panel
		JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

		mainPanel.setBorder(
				BorderFactory.createEmptyBorder(15, 15, 15, 15)
				);


		// =====================================
		// HEADER
		// =====================================

		JLabel titleLabel = new JLabel(
				"SPORTWEATHER - WEATHER FORECAST",
				SwingConstants.CENTER
				);

		titleLabel.setFont(
				new Font("Arial", Font.BOLD, 24)
				);

		JPanel headerPanel = new JPanel(new BorderLayout());

		headerPanel.add(titleLabel, BorderLayout.CENTER);


		// =====================================
		// SEARCH PANEL
		// =====================================

		JPanel searchPanel = new JPanel(new FlowLayout());

		cityField = new JTextField("Bangi, Selangor", 25);

		searchButton = new JButton("Get Weather");

		searchPanel.add(new JLabel("Enter City:"));
		searchPanel.add(cityField);
		searchPanel.add(searchButton);

		headerPanel.add(searchPanel, BorderLayout.SOUTH);

		mainPanel.add(headerPanel, BorderLayout.NORTH);


		// =====================================
		// CURRENT WEATHER PANEL
		// =====================================

		JPanel weatherPanel = new JPanel(
				new GridLayout(10, 2, 10, 10)
				);

		weatherPanel.setBorder(
				BorderFactory.createCompoundBorder(
						BorderFactory.createTitledBorder(
								"CURRENT WEATHER"
								),
						BorderFactory.createEmptyBorder(
								10, 15, 10, 15
								)
						)
				);

		locationLabel = new JLabel("-");
		timeLabel = new JLabel("-");
		conditionLabel = new JLabel("-");
		temperatureLabel = new JLabel("-");
		feelsLikeLabel = new JLabel("-");
		humidityLabel = new JLabel("-");
		windLabel = new JLabel("-");
		precipitationLabel = new JLabel("-");
		visibilityLabel = new JLabel("-");
		uvLabel = new JLabel("-");

		weatherPanel.add(new JLabel("Location:"));
		weatherPanel.add(locationLabel);

		weatherPanel.add(new JLabel("Local Time:"));
		weatherPanel.add(timeLabel);

		weatherPanel.add(new JLabel("Condition:"));
		weatherPanel.add(conditionLabel);

		weatherPanel.add(new JLabel("Temperature:"));
		weatherPanel.add(temperatureLabel);

		weatherPanel.add(new JLabel("Feels Like:"));
		weatherPanel.add(feelsLikeLabel);

		weatherPanel.add(new JLabel("Humidity:"));
		weatherPanel.add(humidityLabel);

		weatherPanel.add(new JLabel("Wind Speed:"));
		weatherPanel.add(windLabel);

		weatherPanel.add(new JLabel("Precipitation:"));
		weatherPanel.add(precipitationLabel);

		weatherPanel.add(new JLabel("Visibility:"));
		weatherPanel.add(visibilityLabel);

		weatherPanel.add(new JLabel("UV Index:"));
		weatherPanel.add(uvLabel);


		// =====================================
		// HOURLY FORECAST PANEL
		// =====================================

		JPanel hourlyPanel = new JPanel(
				new BorderLayout(10, 10)
				);

		hourlyPanel.setBorder(
				BorderFactory.createCompoundBorder(
						BorderFactory.createTitledBorder(
								"HOURLY WEATHER FORECAST - NEXT 6 HOURS"
								),
						BorderFactory.createEmptyBorder(
								10, 10, 10, 10
								)
						)
				);

		hourlyStatusLabel = new JLabel(
				"Search a city to view hourly forecast."
				);

		hourlyStatusLabel.setHorizontalAlignment(
				SwingConstants.CENTER
				);

		hourlyCardsPanel = new JPanel(
				new GridLayout(1, 6, 10, 10)
				);

		hourlyCardsPanel.setPreferredSize(
				new Dimension(950, 165)
				);

		hourlyPanel.add(
				hourlyStatusLabel,
				BorderLayout.NORTH
				);

		hourlyPanel.add(
				hourlyCardsPanel,
				BorderLayout.CENTER
				);


		// =====================================
		// SPORTS RECOMMENDATION PANEL
		// =====================================

		JPanel recommendationPanel = new JPanel(
				new BorderLayout(10, 10)
				);

		recommendationPanel.setBorder(
				BorderFactory.createCompoundBorder(
						BorderFactory.createTitledBorder(
								"SPORTS RECOMMENDATIONS"
								),
						BorderFactory.createEmptyBorder(
								10, 10, 10, 10
								)
						)
				);

		recommendationStatusLabel = new JLabel(
				"Search a city to view sports recommendations."
				);

		recommendationStatusLabel.setHorizontalAlignment(
				SwingConstants.CENTER
				);

		recommendationCardsPanel = new JPanel(
				new GridLayout(0, 2, 10, 10)
				);

		recommendationPanel.add(
				recommendationStatusLabel,
				BorderLayout.NORTH
				);

		recommendationPanel.add(
				recommendationCardsPanel,
				BorderLayout.CENTER
				);


		// =====================================
		// CONTENT PANEL
		// =====================================

		JPanel contentPanel = new JPanel();

		contentPanel.setLayout(
				new BoxLayout(
						contentPanel,
						BoxLayout.Y_AXIS
						)
				);

		weatherPanel.setMaximumSize(
				new Dimension(Integer.MAX_VALUE, 300)
				);

		hourlyPanel.setPreferredSize(
				new Dimension(980, 220)
				);

		hourlyPanel.setMaximumSize(
				new Dimension(Integer.MAX_VALUE, 250)
				);

		recommendationPanel.setPreferredSize(
				new Dimension(980, 280)
				);

		recommendationPanel.setMaximumSize(
				new Dimension(Integer.MAX_VALUE, 350)
				);

		contentPanel.add(weatherPanel);

		contentPanel.add(
				Box.createVerticalStrut(15)
				);

		contentPanel.add(hourlyPanel);

		contentPanel.add(
				Box.createVerticalStrut(15)
				);

		contentPanel.add(recommendationPanel);


		// =====================================
		// SCROLL PANE
		// =====================================

		JScrollPane scrollPane = new JScrollPane(contentPanel);

		scrollPane.setVerticalScrollBarPolicy(
				JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
				);

		mainPanel.add(
				scrollPane,
				BorderLayout.CENTER
				);


		// =====================================
		// BUTTON ACTION
		// =====================================

		searchButton.addActionListener(
				e -> getWeather()
				);

		cityField.addActionListener(
				e -> getWeather()
				);

		add(mainPanel);
	}


	// =========================================
	// GET WEATHER AND RECOMMENDATIONS
	// =========================================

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

		hourlyStatusLabel.setText(
				"Retrieving hourly forecast..."
				);

		recommendationStatusLabel.setText(
				"Generating sports recommendations..."
				);

		hourlyCardsPanel.removeAll();
		recommendationCardsPanel.removeAll();

		hourlyCardsPanel.revalidate();
		hourlyCardsPanel.repaint();

		recommendationCardsPanel.revalidate();
		recommendationCardsPanel.repaint();


		// =====================================
		// BACKGROUND API REQUEST
		// =====================================

		SwingWorker<WeatherResult, Void> worker =
				new SwingWorker<WeatherResult, Void>() {

			@Override
			protected WeatherResult doInBackground()
					throws Exception {

				// Get current weather
				WeatherData weather =
						weatherService.getWeather(city);

				// Get hourly forecast
				List<HourlyForecast> hourlyForecasts =
						weatherService.getHourlyForecast(city);

				// Generate sports recommendations
				List<SportsActivity> recommendations =
						recommendationService.getRecommendations(weather);

				return new WeatherResult(
						weather,
						hourlyForecasts,
						recommendations
						);
			}


			@Override
			protected void done() {

				try {

					WeatherResult result = get();

					// =================================
					// DISPLAY CURRENT WEATHER
					// =================================

					WeatherData weather = result.weather;

					locationLabel.setText(
							weather.getLocation()
							);

					timeLabel.setText(
							weather.getLocalTime()
							);

					conditionLabel.setText(
							weather.getCondition()
							);

					temperatureLabel.setText(
							String.format(
									Locale.US,
									"%.1f °C",
									weather.getTemperature()
									)
							);

					feelsLikeLabel.setText(
							String.format(
									Locale.US,
									"%.1f °C",
									weather.getFeelsLike()
									)
							);

					humidityLabel.setText(
							weather.getHumidity() + "%"
							);

					windLabel.setText(
							String.format(
									Locale.US,
									"%.1f kph",
									weather.getWindSpeed()
									)
							);

					precipitationLabel.setText(
							String.format(
									Locale.US,
									"%.2f mm",
									weather.getPrecipitation()
									)
							);

					visibilityLabel.setText(
							String.format(
									Locale.US,
									"%.1f km",
									weather.getVisibility()
									)
							);

					uvLabel.setText(
							String.format(
									Locale.US,
									"%.1f",
									weather.getUvIndex()
									)
							);


					// =================================
					// DISPLAY HOURLY FORECAST
					// =================================

					displayHourlyForecast(
							result.hourlyForecasts
							);


					// =================================
					// DISPLAY SPORTS RECOMMENDATIONS
					// =================================

					displayRecommendations(
							result.recommendations
							);


				} catch (InterruptedException ex) {

					Thread.currentThread().interrupt();

					JOptionPane.showMessageDialog(
							WeatherFrame.this,
							"Weather request was interrupted."
							);

				} catch (ExecutionException ex) {

					Throwable cause = ex.getCause();

					String errorMessage =
							cause != null
							? cause.getMessage()
									: ex.getMessage();

					JOptionPane.showMessageDialog(
							WeatherFrame.this,
							"Unable to retrieve weather data.\n"
									+ errorMessage,
									"Weather API Error",
									JOptionPane.ERROR_MESSAGE
							);

					hourlyStatusLabel.setText(
							"Unable to retrieve hourly forecast."
							);

					recommendationStatusLabel.setText(
							"Unable to generate recommendations."
							);

				} finally {

					searchButton.setEnabled(true);
					searchButton.setText("Get Weather");
				}
			}
		};

		worker.execute();
	}


	// =========================================
	// DISPLAY HOURLY FORECAST
	// =========================================

	private void displayHourlyForecast(
			List<HourlyForecast> forecasts) {

		hourlyCardsPanel.removeAll();

		if (forecasts == null || forecasts.isEmpty()) {

			hourlyStatusLabel.setText(
					"No hourly forecast data available."
					);

			hourlyCardsPanel.revalidate();
			hourlyCardsPanel.repaint();

			return;
		}

		hourlyStatusLabel.setText(
				"Showing " + forecasts.size()
				+ " upcoming hourly forecasts."
				);

		for (HourlyForecast forecast : forecasts) {

			JPanel card = new JPanel();

			card.setLayout(
					new BoxLayout(
							card,
							BoxLayout.Y_AXIS
							)
					);

			card.setBorder(
					BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(
									Color.LIGHT_GRAY
									),
							BorderFactory.createEmptyBorder(
									8, 8, 8, 8
									)
							)
					);

			card.setBackground(
					new Color(240, 248, 255)
					);

			// Format time
			String time = forecast.getTime();

			if (time != null && time.length() >= 16) {
				time = time.substring(11, 16);
			}

			JLabel timeLabel = new JLabel(time);

			timeLabel.setFont(
					new Font("Arial", Font.BOLD, 15)
					);

			JLabel conditionLabel = new JLabel(
					"<html><div style='width:115px;'>"
							+ forecast.getCondition()
							+ "</div></html>"
					);

			JLabel temperatureLabel = new JLabel(
					String.format(
							Locale.US,
							"%.1f °C",
							forecast.getTemperature()
							)
					);

			JLabel windLabel = new JLabel(
					String.format(
							Locale.US,
							"Wind: %.1f kph",
							forecast.getWindSpeed()
							)
					);

			JLabel humidityLabel = new JLabel(
					"Humidity: "
							+ forecast.getHumidity() + "%"
					);

			JLabel rainLabel = new JLabel(
					"Rain: "
							+ forecast.getChanceOfRain() + "%"
					);

			temperatureLabel.setFont(
					new Font("Arial", Font.BOLD, 18)
					);

			temperatureLabel.setForeground(
					new Color(0, 102, 204)
					);

			card.add(timeLabel);
			card.add(Box.createVerticalStrut(8));
			card.add(conditionLabel);
			card.add(Box.createVerticalStrut(8));
			card.add(temperatureLabel);
			card.add(Box.createVerticalStrut(8));
			card.add(windLabel);
			card.add(Box.createVerticalStrut(5));
			card.add(humidityLabel);
			card.add(Box.createVerticalStrut(5));
			card.add(rainLabel);

			hourlyCardsPanel.add(card);
		}

		hourlyCardsPanel.revalidate();
		hourlyCardsPanel.repaint();
	}


	// =========================================
	// DISPLAY SPORTS RECOMMENDATIONS
	// =========================================

	private void displayRecommendations(
			List<SportsActivity> recommendations) {

		recommendationCardsPanel.removeAll();

		if (recommendations == null || recommendations.isEmpty()) {

			recommendationStatusLabel.setText(
					"No sports recommendations available."
					);

			recommendationCardsPanel.revalidate();
			recommendationCardsPanel.repaint();

			return;
		}

		recommendationStatusLabel.setText(
				"Recommended activities based on current weather."
				);

		for (SportsActivity activity : recommendations) {

			JPanel card = new JPanel();

			card.setLayout(
					new BoxLayout(
							card,
							BoxLayout.Y_AXIS
							)
					);

			card.setBorder(
					BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(
									Color.LIGHT_GRAY
									),
							BorderFactory.createEmptyBorder(
									10, 10, 10, 10
									)
							)
					);

			JLabel nameLabel = new JLabel(
					activity.getActivityName()
					);

			nameLabel.setFont(
					new Font("Arial", Font.BOLD, 16)
					);

			JLabel typeLabel = new JLabel(
					"Type: " + activity.getActivityType()
					);

			JLabel descriptionLabel = new JLabel(
					"<html><div style='width:250px;'>"
							+ activity.getDescription()
							+ "</div></html>"
					);

			JLabel durationLabel = new JLabel(
					"Duration: "
							+ activity.getDurationMinutes()
							+ " minutes"
					);

			JLabel adviceLabel = new JLabel(
					"<html><div style='width:250px;'>"
							+ "Advice: "
							+ activity.getWeatherAdvice()
							+ "</div></html>"
					);

			card.add(nameLabel);
			card.add(Box.createVerticalStrut(8));
			card.add(typeLabel);
			card.add(Box.createVerticalStrut(5));
			card.add(descriptionLabel);
			card.add(Box.createVerticalStrut(5));
			card.add(durationLabel);
			card.add(Box.createVerticalStrut(5));
			card.add(adviceLabel);

			recommendationCardsPanel.add(card);
		}

		recommendationCardsPanel.revalidate();
		recommendationCardsPanel.repaint();
	}


	// =========================================
	// WEATHER RESULT CLASS
	// =========================================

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
