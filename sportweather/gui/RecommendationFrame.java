package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import sportweather.model.WeatherData;
import sportweather.model.SportsActivity;
import sportweather.service.WeatherService;
import sportweather.service.SportsRecommendationService;
import sportweather.util.UITheme;

public class RecommendationFrame extends JFrame {

	private JTextField cityField;
	private JButton searchButton;
	private JPanel recommendationPanel;
	private JLabel weatherLabel;

	private WeatherService weatherService;
	private SportsRecommendationService recommendationService;

	public RecommendationFrame() {
		setTitle("SportWeather - Sports Recommendation");
		setSize(940, 680);
		setMinimumSize(new Dimension(780, 560));
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);

		weatherService = new WeatherService();
		recommendationService = new SportsRecommendationService();

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.BG_LIGHT);

		// Header Banner
		root.add(UITheme.createHeaderPanel(
				"Sports Recommendation",
				"Activity suggestions tailored to live weather, temperature, wind, and UV index"
		), BorderLayout.NORTH);

		JPanel body = new JPanel(new BorderLayout(12, 12));
		body.setBackground(UITheme.BG_LIGHT);
		body.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

		// Search Toolbar Card
		JPanel topStack = new JPanel(new BorderLayout(0, 10));
		topStack.setOpaque(false);

		JPanel searchCard = UITheme.createCardPanel(new Insets(10, 14, 10, 14));
		searchCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

		JLabel enterLbl = new JLabel("Enter City:");
		enterLbl.setFont(UITheme.font(Font.BOLD, 13));
		cityField = new JTextField("Bangi, Selangor", 22);
		UITheme.styleField(cityField);
		searchButton = new JButton("Get Recommendations");
		UITheme.stylePrimaryButton(searchButton);

		searchCard.add(enterLbl);
		searchCard.add(cityField);
		searchCard.add(searchButton);

		// Weather Summary Bar
		JPanel summaryCard = UITheme.createCardPanel(new Insets(10, 14, 10, 14));
		summaryCard.setLayout(new BorderLayout());
		weatherLabel = new JLabel("Enter a city to get sports recommendations.", SwingConstants.CENTER);
		weatherLabel.setFont(UITheme.font(Font.PLAIN, 14));
		weatherLabel.setForeground(UITheme.TEXT_MUTED);
		summaryCard.add(weatherLabel, BorderLayout.CENTER);

		topStack.add(searchCard, BorderLayout.NORTH);
		topStack.add(summaryCard, BorderLayout.SOUTH);
		body.add(topStack, BorderLayout.NORTH);

		// Recommendation List
		recommendationPanel = new JPanel();
		recommendationPanel.setLayout(new BoxLayout(recommendationPanel, BoxLayout.Y_AXIS));
		recommendationPanel.setBackground(UITheme.BG_LIGHT);

		JScrollPane scrollPane = new JScrollPane(recommendationPanel);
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

		searchButton.addActionListener(e -> getRecommendations());
		cityField.addActionListener(e -> getRecommendations());
		backButton.addActionListener(e -> dispose());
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
		weatherLabel.setForeground(UITheme.PRIMARY);
		recommendationPanel.removeAll();
		recommendationPanel.revalidate();
		recommendationPanel.repaint();

		SwingWorker<RecommendationResult, Void> worker = new SwingWorker<RecommendationResult, Void>() {
			@Override
			protected RecommendationResult doInBackground() throws Exception {
				WeatherData weather = weatherService.getWeather(city);
				List<SportsActivity> recommendations = recommendationService.getRecommendations(weather);
				return new RecommendationResult(weather, recommendations);
			}

			@Override
			protected void done() {
				searchButton.setEnabled(true);
				searchButton.setText("Get Recommendations");

				try {
					RecommendationResult result = get();
					weatherLabel.setForeground(UITheme.TEXT_PRIMARY);
					weatherLabel.setText(String.format(
							Locale.US,
							"<html><center><b>City:</b> %s &nbsp; | &nbsp; <b>Temperature:</b> %.1f °C &nbsp; | &nbsp; <b>Condition:</b> %s &nbsp; | &nbsp; <b>UV:</b> %.1f</center></html>",
							result.weather.getLocation(),
							result.weather.getTemperature(),
							result.weather.getCondition(),
							result.weather.getUvIndex()
					));
					displayRecommendations(result.recommendations);
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
					weatherLabel.setText("Request was interrupted.");
					JOptionPane.showMessageDialog(RecommendationFrame.this, "Request was interrupted.");
				} catch (ExecutionException ex) {
					weatherLabel.setText("Unable to load weather data.");
					weatherLabel.setForeground(UITheme.DANGER);
					JOptionPane.showMessageDialog(
							RecommendationFrame.this,
							"Unable to get recommendations: " + ex.getCause().getMessage(),
							"Error",
							JOptionPane.ERROR_MESSAGE
					);
				}
			}
		};
		worker.execute();
	}

	private void displayRecommendations(List<SportsActivity> recommendations) {
		recommendationPanel.removeAll();

		for (SportsActivity activity : recommendations) {
			boolean isIndoor = activity.getActivityType().toLowerCase(Locale.US).contains("indoor");
			Color accent = isIndoor ? UITheme.PRIMARY : UITheme.SUCCESS;
			Color badgeBg = isIndoor ? UITheme.BADGE_BLUE_BG : UITheme.BADGE_GREEN_BG;
			Color badgeFg = isIndoor ? UITheme.PRIMARY_DARK : UITheme.SUCCESS_DARK;

			JPanel card = new JPanel();
			card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
			card.setBackground(UITheme.CARD_BG);
			card.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createMatteBorder(0, 5, 1, 1, accent),
					BorderFactory.createEmptyBorder(14, 16, 14, 16)
			));

			JPanel headerRow = new JPanel(new BorderLayout(10, 0));
			headerRow.setOpaque(false);
			headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel nameLabel = new JLabel(activity.getActivityName());
			nameLabel.setFont(UITheme.font(Font.BOLD, 17));
			nameLabel.setForeground(UITheme.NAVY);

			JLabel typeBadge = UITheme.createBadge(activity.getActivityType(), badgeBg, badgeFg);
			headerRow.add(nameLabel, BorderLayout.CENTER);
			headerRow.add(typeBadge, BorderLayout.EAST);

			JLabel durationLabel = new JLabel("Recommended Duration: " + activity.getDurationMinutes() + " minutes");
			durationLabel.setFont(UITheme.font(Font.BOLD, 12));
			durationLabel.setForeground(UITheme.TEXT_MUTED);
			durationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel descriptionLabel = new JLabel("<html><b>Description:</b> " + activity.getDescription() + "</html>");
			descriptionLabel.setFont(UITheme.font(Font.PLAIN, 13));
			descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel adviceLabel = new JLabel("<html><b>Weather Advice:</b> " + activity.getWeatherAdvice() + "</html>");
			adviceLabel.setFont(UITheme.font(Font.PLAIN, 13));
			adviceLabel.setForeground(UITheme.TEXT_MUTED);
			adviceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

			card.add(headerRow);
			card.add(Box.createVerticalStrut(6));
			card.add(durationLabel);
			card.add(Box.createVerticalStrut(6));
			card.add(descriptionLabel);
			card.add(Box.createVerticalStrut(4));
			card.add(adviceLabel);

			card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));
			recommendationPanel.add(card);
			recommendationPanel.add(Box.createVerticalStrut(10));
		}

		recommendationPanel.revalidate();
		recommendationPanel.repaint();
	}

	private static class RecommendationResult {
		WeatherData weather;
		List<SportsActivity> recommendations;

		RecommendationResult(WeatherData weather, List<SportsActivity> recommendations) {
			this.weather = weather;
			this.recommendations = recommendations;
		}
	}
}
