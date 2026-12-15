package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

import sportweather.model.WeatherData;
import sportweather.model.SportsActivity;
import sportweather.service.WeatherService;
import sportweather.service.SportsRecommendationService;

public class RecommendationFrame extends JFrame {

	private JTextField cityField;
	private JButton searchButton;
	private JPanel recommendationPanel;
	private JLabel weatherLabel;

	private WeatherService weatherService;
	private SportsRecommendationService recommendationService;

	public RecommendationFrame() {

		setTitle("SportWeather - Sports Recommendation");
		setSize(900, 700);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);

		weatherService = new WeatherService();
		recommendationService = new SportsRecommendationService();

		// Main panel
		JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
		mainPanel.setBorder(
				BorderFactory.createEmptyBorder(15, 15, 15, 15)
				);

		// Header
		JLabel titleLabel = new JLabel(
				"Sports Recommendation",
				SwingConstants.CENTER
				);

		titleLabel.setFont(new Font("Arial", Font.BOLD, 26));

		mainPanel.add(titleLabel, BorderLayout.NORTH);

		// Search panel
		JPanel searchPanel = new JPanel(new FlowLayout());

		cityField = new JTextField("Bangi, Selangor", 20);
		searchButton = new JButton("Get Recommendations");

		searchPanel.add(new JLabel("Enter City:"));
		searchPanel.add(cityField);
		searchPanel.add(searchButton);

		// Content panel
		JPanel contentPanel = new JPanel(new BorderLayout(10, 10));

		weatherLabel = new JLabel(
				"Enter a city to get sports recommendations.",
				SwingConstants.CENTER
				);

		weatherLabel.setFont(new Font("Arial", Font.PLAIN, 16));

		contentPanel.add(searchPanel, BorderLayout.NORTH);
		contentPanel.add(weatherLabel, BorderLayout.CENTER);

		// Recommendation panel
		recommendationPanel = new JPanel();
		recommendationPanel.setLayout(
				new BoxLayout(recommendationPanel, BoxLayout.Y_AXIS)
				);

		JScrollPane scrollPane = new JScrollPane(recommendationPanel);

		contentPanel.add(scrollPane, BorderLayout.SOUTH);

		mainPanel.add(contentPanel, BorderLayout.CENTER);

		add(mainPanel);

		// Button action
		searchButton.addActionListener(e -> getRecommendations());
	}

	private void getRecommendations() {

		String city = cityField.getText().trim();

		if (city.isEmpty()) {
			JOptionPane.showMessageDialog(
					this,
					"Please enter a city name.",
					"Missing City",
					JOptionPane.WARNING_MESSAGE
					);
			return;
		}

		searchButton.setEnabled(false);
		searchButton.setText("Loading...");

		weatherLabel.setText("Fetching weather information...");
		recommendationPanel.removeAll();
		recommendationPanel.revalidate();
		recommendationPanel.repaint();

		SwingWorker<RecommendationResult, Void> worker =
				new SwingWorker<RecommendationResult, Void>() {

			@Override
			protected RecommendationResult doInBackground()
					throws Exception {

				WeatherData weather =
						weatherService.getWeather(city);

				List<SportsActivity> recommendations =
						recommendationService.getRecommendations(weather);

				return new RecommendationResult(
						weather,
						recommendations
						);
			}

			@Override
			protected void done() {

				searchButton.setEnabled(true);
				searchButton.setText("Get Recommendations");

				try {

					RecommendationResult result = get();

					weatherLabel.setText(
							"<html><center><b>City:</b> "
									+ result.weather.getLocation()
									+ " &nbsp; | &nbsp; <b>Temperature:</b> "
									+ result.weather.getTemperature()
									+ " °C &nbsp; | &nbsp; <b>Condition:</b> "
									+ result.weather.getCondition()
									+ "</center></html>"
							);

					displayRecommendations(result.recommendations);

				} catch (InterruptedException ex) {

					Thread.currentThread().interrupt();

					JOptionPane.showMessageDialog(
							RecommendationFrame.this,
							"Request was interrupted."
							);

				} catch (ExecutionException ex) {

					JOptionPane.showMessageDialog(
							RecommendationFrame.this,
							"Unable to get recommendations: "
									+ ex.getCause().getMessage(),
									"Error",
									JOptionPane.ERROR_MESSAGE
							);
				}
			}
		};

		worker.execute();
	}

	private void displayRecommendations(
			List<SportsActivity> recommendations) {

		recommendationPanel.removeAll();

		for (SportsActivity activity : recommendations) {

			JPanel card = new JPanel(new GridLayout(0, 1, 5, 5));

			card.setBorder(
					BorderFactory.createCompoundBorder(
							BorderFactory.createLineBorder(Color.GRAY),
							BorderFactory.createEmptyBorder(12, 12, 12, 12)
							)
					);

			JLabel nameLabel = new JLabel(
					activity.getActivityName()
					);

			nameLabel.setFont(
					new Font("Arial", Font.BOLD, 18)
					);

			JLabel typeLabel = new JLabel(
					"Type: " + activity.getActivityType()
					);

			JLabel durationLabel = new JLabel(
					"Duration: "
							+ activity.getDurationMinutes()
							+ " minutes"
					);

			JLabel descriptionLabel = new JLabel(
					"Description: " + activity.getDescription()
					);

			JLabel adviceLabel = new JLabel(
					"<html>Weather Advice: "
							+ activity.getWeatherAdvice()
							+ "</html>"
					);

			card.add(nameLabel);
			card.add(typeLabel);
			card.add(durationLabel);
			card.add(descriptionLabel);
			card.add(adviceLabel);

			card.setMaximumSize(
					new Dimension(Integer.MAX_VALUE, 150)
					);

			recommendationPanel.add(card);
			recommendationPanel.add(Box.createVerticalStrut(10));
		}

		recommendationPanel.revalidate();
		recommendationPanel.repaint();
	}

	// Store weather and recommendation results
	private static class RecommendationResult {

		WeatherData weather;
		List<SportsActivity> recommendations;

		RecommendationResult(
				WeatherData weather,
				List<SportsActivity> recommendations) {

			this.weather = weather;
			this.recommendations = recommendations;
		}
	}
	
	
}
