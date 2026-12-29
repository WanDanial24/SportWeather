package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import sportweather.model.SportsActivity;
import sportweather.model.WeatherData;
import sportweather.service.SportsRecommendationService;
import sportweather.service.WeatherService;
import sportweather.util.UITheme;
import sportweather.util.VectorIcons;

public class RecommendationFrame extends JFrame {

	private JTextField cityField;
	private JButton searchButton;
	private JPanel recommendationPanel;
	private JLabel weatherSummaryLabel;
	private JLabel weatherConditionPill;

	private final WeatherService weatherService;
	private final SportsRecommendationService recommendationService;

	public RecommendationFrame() {
		setTitle("SportWeather - Sports Recommendation");
		UITheme.applyAppIcon(this);
		setSize(980, 680);
		setMinimumSize(new Dimension(800, 540));
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);

		weatherService = new WeatherService();
		recommendationService = new SportsRecommendationService();

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.CANVAS);

		// Compact single-row top bar
		JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		topActions.setOpaque(false);
		cityField = UITheme.createTextField(18);
		cityField.setText("Bangi, Selangor");
		cityField.setPreferredSize(new Dimension(210, 36));
		searchButton = UITheme.primaryButton("Get Recommendations", VectorIcons.Type.SEARCH);
		JButton backButton = UITheme.ghostButton("Back", VectorIcons.Type.ARROW_LEFT);
		topActions.add(cityField);
		topActions.add(searchButton);
		topActions.add(backButton);

		root.add(UITheme.createTopBar("Sports Recommendations", VectorIcons.Type.RECOMMEND, topActions), BorderLayout.NORTH);

		JPanel body = new JPanel(new BorderLayout(0, 14));
		body.setBackground(UITheme.CANVAS);
		body.setBorder(BorderFactory.createEmptyBorder(20, 22, 22, 22));

		// Compact weather context strip
		JPanel contextCard = UITheme.createCard(new Insets(14, 18, 14, 18));
		contextCard.setLayout(new BorderLayout(12, 0));
		weatherSummaryLabel = new JLabel("Enter a city to match sports to live weather.");
		weatherSummaryLabel.setFont(UITheme.font(Font.PLAIN, 13));
		weatherSummaryLabel.setForeground(UITheme.INK_SECONDARY);
		weatherConditionPill = UITheme.createPill("Ready", UITheme.SURFACE_HOVER, UITheme.INK_MUTED);
		contextCard.add(weatherSummaryLabel, BorderLayout.CENTER);
		contextCard.add(weatherConditionPill, BorderLayout.EAST);
		body.add(contextCard, BorderLayout.NORTH);

		// Activity Cards List
		recommendationPanel = new JPanel();
		recommendationPanel.setLayout(new BoxLayout(recommendationPanel, BoxLayout.Y_AXIS));
		recommendationPanel.setBackground(UITheme.CANVAS);

		JScrollPane scroll = new JScrollPane(recommendationPanel);
		UITheme.styleCanvasScrollPane(scroll);
		body.add(scroll, BorderLayout.CENTER);

		root.add(body, BorderLayout.CENTER);
		add(root);

		showEmptyState("Enter a city to see matched sports.");

		searchButton.addActionListener(e -> getRecommendations());
		cityField.addActionListener(e -> getRecommendations());
		backButton.addActionListener(e -> dispose());
	}

	private void showEmptyState(String msg) {
		recommendationPanel.removeAll();
		JPanel empty = UITheme.createCard(new Insets(36, 24, 36, 24));
		empty.setLayout(new GridBagLayout());
		empty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
		JLabel lbl = new JLabel(msg);
		lbl.setFont(UITheme.font(Font.PLAIN, 13));
		lbl.setForeground(UITheme.INK_MUTED);
		lbl.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
		empty.add(lbl);
		recommendationPanel.add(empty);
		recommendationPanel.revalidate();
		recommendationPanel.repaint();
	}

	private void getRecommendations() {
		String city = cityField.getText().trim();
		if (city.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please enter a city name.", "Missing City", JOptionPane.WARNING_MESSAGE);
			return;
		}

		searchButton.setEnabled(false);
		searchButton.setText("Loading...");
		weatherSummaryLabel.setText("Fetching live weather for " + city + "...");

		SwingWorker<RecommendationResult, Void> worker = new SwingWorker<RecommendationResult, Void>() {
			@Override
			protected RecommendationResult doInBackground() throws Exception {
				WeatherData weather = weatherService.getWeather(city);
				List<SportsActivity> recs = recommendationService.getRecommendations(weather);
				return new RecommendationResult(weather, recs);
			}

			@Override
			protected void done() {
				searchButton.setEnabled(true);
				searchButton.setText("Get Recommendations");

				try {
					RecommendationResult r = get();
					WeatherData w = r.weather;
					weatherSummaryLabel.setForeground(UITheme.INK);
					weatherSummaryLabel.setText(String.format(
							Locale.US,
							"<html><b>%s</b> &nbsp;\u00b7&nbsp; %.1f °C &nbsp;\u00b7&nbsp; UV %.1f &nbsp;\u00b7&nbsp; Wind %.1f kph</html>",
							w.getLocation(), w.getTemperature(), w.getUvIndex(), w.getWindSpeed()
					));
					weatherConditionPill.setText(w.getCondition());
					displayRecommendations(r.recommendations);
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
				} catch (ExecutionException ex) {
					weatherSummaryLabel.setForeground(UITheme.RISK);
					weatherSummaryLabel.setText("Unable to fetch live weather data.");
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

		if (recommendations == null || recommendations.isEmpty()) {
			showEmptyState("No recommendations returned for this weather.");
			return;
		}

		for (SportsActivity activity : recommendations) {
			boolean indoor = activity.getActivityType().toLowerCase(Locale.US).contains("indoor");

			JPanel card = UITheme.createCard(new Insets(16, 20, 16, 20));
			card.setLayout(new BorderLayout(16, 0));
			card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 118));

			JPanel iconChip = UITheme.createSurface(
					10,
					indoor ? UITheme.ACCENT_SOFT : UITheme.GOOD_SOFT,
					null,
					new Insets(11, 11, 11, 11)
			);
			iconChip.setLayout(new GridBagLayout());
			iconChip.add(new JLabel(VectorIcons.of(
					indoor ? VectorIcons.Type.FACILITIES : VectorIcons.Type.RECOMMEND,
					20,
					indoor ? UITheme.ACCENT : UITheme.GOOD
			)));
			JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 6));
			iconWrap.setOpaque(false);
			iconWrap.add(iconChip);

			JPanel copy = new JPanel();
			copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
			copy.setOpaque(false);

			JLabel name = new JLabel(activity.getActivityName());
			name.setFont(UITheme.font(Font.BOLD, 16));
			name.setForeground(UITheme.INK);
			name.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel desc = new JLabel(activity.getDescription() + "  \u00b7  " + activity.getDurationMinutes() + " min");
			desc.setFont(UITheme.font(Font.PLAIN, 13));
			desc.setForeground(UITheme.INK_SECONDARY);
			desc.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 24));
			desc.setAlignmentX(Component.LEFT_ALIGNMENT);

			JLabel advice = new JLabel("<html>" + activity.getWeatherAdvice() + "</html>");
			advice.setFont(UITheme.font(Font.PLAIN, 12));
			advice.setForeground(UITheme.INK_MUTED);
			advice.setAlignmentX(Component.LEFT_ALIGNMENT);

			copy.add(name);
			copy.add(Box.createVerticalStrut(4));
			copy.add(desc);
			copy.add(Box.createVerticalStrut(4));
			copy.add(advice);

			JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
			right.setOpaque(false);
			right.add(UITheme.createPill(
					indoor ? "Indoor" : "Outdoor",
					indoor ? UITheme.ACCENT_SOFT : UITheme.GOOD_SOFT,
					indoor ? UITheme.ACCENT_DARK : UITheme.GOOD_DARK
			));

			card.add(iconWrap, BorderLayout.WEST);
			card.add(copy, BorderLayout.CENTER);
			card.add(right, BorderLayout.EAST);

			recommendationPanel.add(card);
			recommendationPanel.add(Box.createVerticalStrut(10));
		}

		recommendationPanel.revalidate();
		recommendationPanel.repaint();
	}

	private static class RecommendationResult {
		final WeatherData weather;
		final List<SportsActivity> recommendations;

		RecommendationResult(WeatherData weather, List<SportsActivity> recommendations) {
			this.weather = weather;
			this.recommendations = recommendations;
		}
	}
}
