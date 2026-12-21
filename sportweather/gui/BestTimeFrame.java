package sportweather.gui;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import sportweather.model.HourlyForecast;
import sportweather.model.HourlyScore;
import sportweather.model.WeatherAlert;
import sportweather.model.WeatherData;
import sportweather.service.BestTimeService;
import sportweather.service.WeatherService;
import sportweather.util.UITheme;

/**
 * Function 6: Best Play Time & Safety Alert Planner.
 * Analyzes upcoming hourly forecast slots to highlight the best time to exercise,
 * displays a Swing Graphics2D suitability chart, lists polymorphic safety alerts,
 * and allows exporting the plan as a text report.
 */
public class BestTimeFrame extends JFrame {

	private final WeatherService weatherService;
	private final BestTimeService bestTimeService;

	private JTextField cityField;
	private JButton analyzeButton;
	private JButton sampleButton;
	private JButton exportButton;

	private JLabel bestSlotValueLabel;
	private JLabel bestSlotMetaLabel;
	private JLabel hydrationLabel;
	private JLabel sourceNoteLabel;

	private HourlyScoreChartPanel chartPanel;
	private DefaultTableModel tableModel;
	private JPanel alertsListPanel;

	private WeatherData currentWeather;
	private List<HourlyScore> currentScores;
	private List<WeatherAlert> currentAlerts;

	public BestTimeFrame() {
		weatherService = new WeatherService();
		bestTimeService = new BestTimeService();

		setTitle("SportWeather - Best Play Time & Safety Alerts");
		setSize(1080, 760);
		setMinimumSize(new Dimension(920, 640));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.BG_LIGHT);

		// Header Banner
		JPanel header = UITheme.createHeaderPanel(
				"Best Play Time & Safety Alerts",
				"Hourly outdoor suitability score, optimal play window, and weather hazard warnings"
		);
		root.add(header, BorderLayout.NORTH);

		// Main body
		JPanel body = new JPanel(new BorderLayout(12, 12));
		body.setBackground(UITheme.BG_LIGHT);
		body.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

		// Search toolbar card
		JPanel searchCard = UITheme.createCardPanel(new Insets(10, 14, 10, 14));
		searchCard.setLayout(new BorderLayout(10, 0));

		JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		searchLeft.setOpaque(false);
		JLabel cityLbl = new JLabel("City / Location:");
		cityLbl.setFont(UITheme.font(Font.BOLD, 13));
		cityField = new JTextField("Bangi, Selangor", 20);
		UITheme.styleField(cityField);

		analyzeButton = new JButton("Analyze Forecast");
		UITheme.stylePrimaryButton(analyzeButton);

		sampleButton = new JButton("Load Sample Data");
		UITheme.styleSecondaryButton(sampleButton);

		searchLeft.add(cityLbl);
		searchLeft.add(cityField);
		searchLeft.add(analyzeButton);
		searchLeft.add(sampleButton);

		sourceNoteLabel = new JLabel("Tip: Use Sample Data if API key is not set.");
		sourceNoteLabel.setFont(UITheme.font(Font.ITALIC, 12));
		sourceNoteLabel.setForeground(UITheme.TEXT_MUTED);

		searchCard.add(searchLeft, BorderLayout.WEST);
		searchCard.add(sourceNoteLabel, BorderLayout.EAST);
		body.add(searchCard, BorderLayout.NORTH);

		// Scrollable center content
		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(UITheme.BG_LIGHT);

		// Summary Banner Card
		JPanel summaryCard = UITheme.createCardPanel(new Insets(14, 18, 14, 18));
		summaryCard.setLayout(new GridLayout(1, 2, 20, 0));
		summaryCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));

		JPanel bestCol = new JPanel();
		bestCol.setLayout(new BoxLayout(bestCol, BoxLayout.Y_AXIS));
		bestCol.setOpaque(false);
		JLabel bestTitle = new JLabel("RECOMMENDED PLAY WINDOW");
		bestTitle.setFont(UITheme.font(Font.BOLD, 11));
		bestTitle.setForeground(UITheme.TEXT_MUTED);
		bestSlotValueLabel = new JLabel("No forecast analyzed yet");
		bestSlotValueLabel.setFont(UITheme.font(Font.BOLD, 20));
		bestSlotValueLabel.setForeground(UITheme.NAVY);
		bestSlotMetaLabel = new JLabel("Enter a city or load sample data to calculate hourly scores.");
		bestSlotMetaLabel.setFont(UITheme.font(Font.PLAIN, 12));
		bestSlotMetaLabel.setForeground(UITheme.TEXT_MUTED);
		bestCol.add(bestTitle);
		bestCol.add(Box.createVerticalStrut(4));
		bestCol.add(bestSlotValueLabel);
		bestCol.add(Box.createVerticalStrut(3));
		bestCol.add(bestSlotMetaLabel);

		JPanel tipCol = new JPanel();
		tipCol.setLayout(new BoxLayout(tipCol, BoxLayout.Y_AXIS));
		tipCol.setOpaque(false);
		tipCol.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, UITheme.BORDER_SUBTLE));
		JPanel tipInner = new JPanel();
		tipInner.setLayout(new BoxLayout(tipInner, BoxLayout.Y_AXIS));
		tipInner.setOpaque(false);
		tipInner.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));
		JLabel tipTitle = new JLabel("HYDRATION & PREPARATION TIP");
		tipTitle.setFont(UITheme.font(Font.BOLD, 11));
		tipTitle.setForeground(UITheme.TEXT_MUTED);
		hydrationLabel = new JLabel("<html>Carry a water bottle and check rain/UV status before outdoor sessions.</html>");
		hydrationLabel.setFont(UITheme.font(Font.PLAIN, 13));
		hydrationLabel.setForeground(UITheme.TEXT_PRIMARY);
		tipInner.add(tipTitle);
		tipInner.add(Box.createVerticalStrut(6));
		tipInner.add(hydrationLabel);
		tipCol.add(tipInner);

		summaryCard.add(bestCol);
		summaryCard.add(tipCol);

		content.add(summaryCard);
		content.add(Box.createVerticalStrut(12));

		// Chart + Alerts Split Row
		chartPanel = new HourlyScoreChartPanel();
		chartPanel.setPreferredSize(new Dimension(560, 230));
		JPanel chartCard = UITheme.createTitledCard("Next 6 Hours Outdoor Suitability Score (0-100)", chartPanel);

		alertsListPanel = new JPanel();
		alertsListPanel.setLayout(new BoxLayout(alertsListPanel, BoxLayout.Y_AXIS));
		alertsListPanel.setBackground(UITheme.CARD_BG);
		JScrollPane alertScroll = new JScrollPane(alertsListPanel);
		alertScroll.setBorder(BorderFactory.createEmptyBorder());
		alertScroll.setPreferredSize(new Dimension(360, 230));
		JPanel alertsCard = UITheme.createTitledCard("Active Weather Safety Alerts", alertScroll);

		JPanel middleRow = new JPanel(new GridLayout(1, 2, 12, 0));
		middleRow.setOpaque(false);
		middleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));
		middleRow.add(chartCard);
		middleRow.add(alertsCard);
		content.add(middleRow);
		content.add(Box.createVerticalStrut(12));

		// Hourly Table Card
		String[] columns = {"Time", "Condition", "Temp (°C)", "Rain %", "Wind (kph)", "Score", "Rating", "Recommended"};
		tableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};
		JTable table = new JTable(tableModel);
		UITheme.styleTable(table);
		table.getColumnModel().getColumn(0).setPreferredWidth(65);
		table.getColumnModel().getColumn(1).setPreferredWidth(155);
		table.getColumnModel().getColumn(2).setPreferredWidth(80);
		table.getColumnModel().getColumn(3).setPreferredWidth(70);
		table.getColumnModel().getColumn(4).setPreferredWidth(85);
		table.getColumnModel().getColumn(5).setPreferredWidth(65);
		table.getColumnModel().getColumn(6).setPreferredWidth(85);
		table.getColumnModel().getColumn(7).setPreferredWidth(130);

		JScrollPane tableScroll = new JScrollPane(table);
		tableScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));
		tableScroll.setPreferredSize(new Dimension(960, 200));
		JPanel tableCard = UITheme.createTitledCard("Detailed Hourly Breakdown", tableScroll);
		tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
		content.add(tableCard);

		JScrollPane centerScroll = new JScrollPane(content);
		centerScroll.setBorder(BorderFactory.createEmptyBorder());
		centerScroll.getVerticalScrollBar().setUnitIncrement(16);
		body.add(centerScroll, BorderLayout.CENTER);

		// Footer buttons
		JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
		footer.setBackground(UITheme.BG_LIGHT);
		exportButton = new JButton("Export Plan (.txt)");
		UITheme.styleSuccessButton(exportButton);
		exportButton.setEnabled(false);

		JButton backButton = new JButton("Back to Dashboard");
		UITheme.styleSecondaryButton(backButton);

		footer.add(exportButton);
		footer.add(backButton);
		body.add(footer, BorderLayout.SOUTH);

		root.add(body, BorderLayout.CENTER);
		add(root);

		// Actions
		analyzeButton.addActionListener(e -> analyzeLiveWeather());
		cityField.addActionListener(e -> analyzeLiveWeather());
		sampleButton.addActionListener(e -> loadSampleData());
		exportButton.addActionListener(e -> exportPlanToFile());
		backButton.addActionListener(e -> dispose());

		showEmptyAlertsMessage("Run an analysis to check heat, rain, UV, and wind alerts.");
	}

	private void analyzeLiveWeather() {
		String city = cityField.getText().trim();
		if (city.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please enter a city name.", "Missing Input", JOptionPane.WARNING_MESSAGE);
			return;
		}

		analyzeButton.setEnabled(false);
		analyzeButton.setText("Analyzing...");
		sourceNoteLabel.setText("Fetching live forecast...");

		SwingWorker<AnalysisResult, Void> worker = new SwingWorker<AnalysisResult, Void>() {
			@Override
			protected AnalysisResult doInBackground() throws Exception {
				WeatherData weather = weatherService.getWeather(city);
				List<HourlyForecast> hours = weatherService.getHourlyForecast(city);
				List<HourlyScore> scores = bestTimeService.scoreHourlyForecast(hours);
				List<WeatherAlert> alerts = bestTimeService.evaluateSafetyAlerts(weather, hours);
				return new AnalysisResult(weather, scores, alerts);
			}

			@Override
			protected void done() {
				analyzeButton.setEnabled(true);
				analyzeButton.setText("Analyze Forecast");
				try {
					AnalysisResult result = get();
					sourceNoteLabel.setText("Live WeatherAPI data loaded.");
					renderResults(result.weather, result.scores, result.alerts);
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
					sourceNoteLabel.setText("Request interrupted.");
				} catch (ExecutionException ex) {
					Throwable cause = ex.getCause();
					String msg = cause != null ? cause.getMessage() : ex.getMessage();
					sourceNoteLabel.setText("Live fetch failed — try Sample Data.");
					JOptionPane.showMessageDialog(
							BestTimeFrame.this,
							"Could not fetch live weather data:\n" + msg
									+ "\n\nTip: Click \"Load Sample Data\" to preview this module offline.",
							"Weather API Error",
							JOptionPane.ERROR_MESSAGE
					);
				}
			}
		};
		worker.execute();
	}

	private void loadSampleData() {
		WeatherData weather = bestTimeService.createSampleWeather();
		List<HourlyForecast> hours = bestTimeService.createSampleHourlyForecast();
		List<HourlyScore> scores = bestTimeService.scoreHourlyForecast(hours);
		List<WeatherAlert> alerts = bestTimeService.evaluateSafetyAlerts(weather, hours);
		sourceNoteLabel.setText("Showing offline sample data (Bangi).");
		renderResults(weather, scores, alerts);
	}

	private void renderResults(WeatherData weather, List<HourlyScore> scores, List<WeatherAlert> alerts) {
		currentWeather = weather;
		currentScores = scores;
		currentAlerts = alerts;
		exportButton.setEnabled(true);

		HourlyScore best = bestTimeService.findBestOutdoorSlot(scores);
		if (best != null) {
			bestSlotValueLabel.setText(best.getDisplayTime() + "  (" + best.getOutdoorScore() + "/100 - " + best.getRating() + ")");
			bestSlotValueLabel.setForeground(scoreColor(best.getOutdoorScore()));
			bestSlotMetaLabel.setText(String.format(
					Locale.US,
					"%s | %.1f °C | Rain %d%% | %s",
					weather.getLocation(),
					best.getForecast().getTemperature(),
					best.getForecast().getChanceOfRain(),
					best.getRecommendedMode()
			));
		} else {
			bestSlotValueLabel.setText("No hourly slots available");
			bestSlotValueLabel.setForeground(UITheme.TEXT_MUTED);
			bestSlotMetaLabel.setText(weather.getLocation());
		}

		hydrationLabel.setText("<html>" + bestTimeService.getHydrationAdvice(weather) + "</html>");

		chartPanel.setScores(scores);

		// Populate table
		tableModel.setRowCount(0);
		if (scores != null) {
			for (HourlyScore s : scores) {
				HourlyForecast h = s.getForecast();
				tableModel.addRow(new Object[]{
						s.getDisplayTime(),
						h.getCondition(),
						String.format(Locale.US, "%.1f", h.getTemperature()),
						h.getChanceOfRain() + "%",
						String.format(Locale.US, "%.1f", h.getWindSpeed()),
						s.getOutdoorScore() + "/100",
						s.getRating(),
						s.getRecommendedMode()
				});
			}
		}

		// Populate polymorphic safety alert cards
		alertsListPanel.removeAll();
		if (alerts == null || alerts.isEmpty()) {
			showEmptyAlertsMessage("All clear! No major heat, rain, UV, or wind hazards detected.");
		} else {
			for (WeatherAlert alert : alerts) {
				alertsListPanel.add(createAlertCard(alert));
				alertsListPanel.add(Box.createVerticalStrut(8));
			}
		}
		alertsListPanel.revalidate();
		alertsListPanel.repaint();
	}

	private void showEmptyAlertsMessage(String text) {
		alertsListPanel.removeAll();
		JPanel card = UITheme.createCardPanel(new Insets(12, 12, 12, 12));
		card.setLayout(new BorderLayout());
		card.setBackground(UITheme.BADGE_GREEN_BG);
		card.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(UITheme.SUCCESS),
				BorderFactory.createEmptyBorder(10, 12, 10, 12)
		));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
		JLabel msg = new JLabel("<html>" + text + "</html>");
		msg.setFont(UITheme.font(Font.PLAIN, 12));
		msg.setForeground(UITheme.SUCCESS_DARK);
		card.add(msg, BorderLayout.CENTER);
		alertsListPanel.add(card);
		alertsListPanel.revalidate();
		alertsListPanel.repaint();
	}

	private JPanel createAlertCard(WeatherAlert alert) {
		Color accent;
		Color bg;
		if ("HIGH".equals(alert.getSeverity())) {
			accent = UITheme.DANGER;
			bg = UITheme.BADGE_RED_BG;
		} else if ("MODERATE".equals(alert.getSeverity())) {
			accent = UITheme.WARNING;
			bg = UITheme.BADGE_AMBER_BG;
		} else {
			accent = UITheme.SUCCESS;
			bg = UITheme.BADGE_GREEN_BG;
		}

		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(bg);
		card.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
				BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

		JPanel topRow = new JPanel(new BorderLayout(8, 0));
		topRow.setOpaque(false);
		topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel titleLbl = new JLabel(alert.getCategory() + ": " + alert.getTitle());
		titleLbl.setFont(UITheme.font(Font.BOLD, 13));
		titleLbl.setForeground(UITheme.TEXT_PRIMARY);

		JLabel sevBadge = UITheme.createBadge(alert.getSeverity(), accent, Color.WHITE);
		topRow.add(titleLbl, BorderLayout.CENTER);
		topRow.add(sevBadge, BorderLayout.EAST);

		JLabel msgLbl = new JLabel("<html><div style='width:310px;'>" + alert.getMessage() + "</div></html>");
		msgLbl.setFont(UITheme.font(Font.PLAIN, 12));
		msgLbl.setForeground(UITheme.TEXT_PRIMARY);
		msgLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel actionLbl = new JLabel("<html><div style='width:310px;'><b>Action:</b> " + alert.getRecommendedAction() + "</div></html>");
		actionLbl.setFont(UITheme.font(Font.PLAIN, 11));
		actionLbl.setForeground(UITheme.TEXT_MUTED);
		actionLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

		card.add(topRow);
		card.add(Box.createVerticalStrut(4));
		card.add(msgLbl);
		card.add(Box.createVerticalStrut(3));
		card.add(actionLbl);
		return card;
	}

	private void exportPlanToFile() {
		if (currentWeather == null) {
			return;
		}
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Save Play Time & Safety Plan");
		chooser.setFileFilter(new FileNameExtensionFilter("Text File (*.txt)", "txt"));
		chooser.setSelectedFile(new File("sportweather_plan.txt"));

		if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
			return;
		}
		File target = chooser.getSelectedFile();
		if (!target.getName().toLowerCase(Locale.US).endsWith(".txt")) {
			target = new File(target.getAbsolutePath() + ".txt");
		}

		String content = bestTimeService.getActivitySummaryText(currentWeather, currentScores, currentAlerts);
		try (FileWriter writer = new FileWriter(target, StandardCharsets.UTF_8)) {
			writer.write(content);
			JOptionPane.showMessageDialog(
					this,
					"Plan saved successfully to:\n" + target.getAbsolutePath(),
					"Export Complete",
					JOptionPane.INFORMATION_MESSAGE
			);
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(
					this,
					"Failed to save file: " + ex.getMessage(),
					"Save Error",
					JOptionPane.ERROR_MESSAGE
			);
		}
	}

	private static Color scoreColor(int score) {
		if (score >= 65) {
			return UITheme.SUCCESS;
		}
		if (score >= 45) {
			return UITheme.WARNING;
		}
		return UITheme.DANGER;
	}

	private static class AnalysisResult {
		final WeatherData weather;
		final List<HourlyScore> scores;
		final List<WeatherAlert> alerts;

		AnalysisResult(WeatherData weather, List<HourlyScore> scores, List<WeatherAlert> alerts) {
			this.weather = weather;
			this.scores = scores;
			this.alerts = alerts;
		}
	}

	/**
	 * Lightweight custom Graphics2D bar chart showing hourly outdoor suitability scores.
	 */
	private static class HourlyScoreChartPanel extends JPanel {

		private List<HourlyScore> scores;

		HourlyScoreChartPanel() {
			setBackground(UITheme.CARD_BG);
		}

		void setScores(List<HourlyScore> scores) {
			this.scores = scores;
			repaint();
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

			int w = getWidth();
			int h = getHeight();

			if (scores == null || scores.isEmpty()) {
				g2.setFont(UITheme.font(Font.PLAIN, 13));
				g2.setColor(UITheme.TEXT_MUTED);
				String empty = "Score chart will appear after analyzing a forecast.";
				FontMetrics fm = g2.getFontMetrics();
				g2.drawString(empty, (w - fm.stringWidth(empty)) / 2, h / 2);
				g2.dispose();
				return;
			}

			int leftPad = 36;
			int rightPad = 16;
			int topPad = 24;
			int bottomPad = 46;
			int plotW = w - leftPad - rightPad;
			int plotH = h - topPad - bottomPad;

			// Reference horizontal lines (0, 50, 100)
			g2.setFont(UITheme.font(Font.PLAIN, 10));
			for (int tick : new int[]{0, 50, 100}) {
				int y = topPad + plotH - (int) ((tick / 100.0) * plotH);
				g2.setColor(new Color(230, 236, 243));
				g2.drawLine(leftPad, y, w - rightPad, y);
				g2.setColor(UITheme.TEXT_MUTED);
				g2.drawString(String.valueOf(tick), 8, y + 4);
			}

			int n = scores.size();
			int slotW = plotW / Math.max(1, n);
			int barW = Math.min(48, Math.max(22, slotW - 20));

			for (int i = 0; i < n; i++) {
				HourlyScore s = scores.get(i);
				int score = s.getOutdoorScore();
				int barH = (int) ((score / 100.0) * plotH);
				int x = leftPad + i * slotW + (slotW - barW) / 2;
				int y = topPad + plotH - barH;

				g2.setColor(scoreColor(score));
				g2.fillRoundRect(x, y, barW, Math.max(4, barH), 8, 8);

				// Score value above bar
				g2.setFont(UITheme.font(Font.BOLD, 11));
				g2.setColor(UITheme.TEXT_PRIMARY);
				String valText = String.valueOf(score);
				int valW = g2.getFontMetrics().stringWidth(valText);
				g2.drawString(valText, x + (barW - valW) / 2, y - 5);

				// Time & rain % below axis
				g2.setFont(UITheme.font(Font.BOLD, 11));
				g2.setColor(UITheme.NAVY);
				String timeText = s.getDisplayTime();
				int timeW = g2.getFontMetrics().stringWidth(timeText);
				g2.drawString(timeText, x + (barW - timeW) / 2, topPad + plotH + 17);

				g2.setFont(UITheme.font(Font.PLAIN, 10));
				g2.setColor(UITheme.TEXT_MUTED);
				String rainText = s.getForecast().getChanceOfRain() + "% rain";
				int rainW = g2.getFontMetrics().stringWidth(rainText);
				g2.drawString(rainText, x + (barW - rainW) / 2, topPad + plotH + 32);
			}

			g2.dispose();
		}
	}
}
