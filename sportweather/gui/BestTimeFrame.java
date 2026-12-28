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
import sportweather.util.VectorIcons;

/**
 * Function 6: Best Play Time & Safety Alert Planner.
 * Single-row workspace layout with KPI focus strip, Graphics2D hourly suitability
 * bar chart (peak highlighted in cobalt), polymorphic safety alert list, table,
 * and UTF-8 .txt plan export.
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
	private JLabel peakScoreValueLabel;
	private JLabel peakScoreMetaLabel;
	private JTextArea hydrationLabel;
	private JLabel sourcePill;

	private HourlyScoreChartPanel chartPanel;
	private DefaultTableModel tableModel;
	private JPanel alertsListPanel;

	private WeatherData currentWeather;
	private List<HourlyScore> currentScores;
	private List<WeatherAlert> currentAlerts;

	public BestTimeFrame() {
		weatherService = new WeatherService();
		bestTimeService = new BestTimeService();

		setTitle("SportWeather - Play Time & Safety Alerts");
		UITheme.applyAppIcon(this);
		setSize(1200, 860);
		setMinimumSize(new Dimension(980, 680));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.CANVAS);

		// Compact single-row top bar with search + sample + export
		JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		topActions.setOpaque(false);
		cityField = UITheme.createTextField(16);
		cityField.setText("Bangi, Selangor");
		cityField.setPreferredSize(new Dimension(185, 36));
		analyzeButton = UITheme.primaryButton("Analyze", VectorIcons.Type.SEARCH);
		sampleButton = UITheme.secondaryButton("Sample Data", VectorIcons.Type.REFRESH);
		exportButton = UITheme.secondaryButton("Export", VectorIcons.Type.DOWNLOAD);
		exportButton.setEnabled(false);
		JButton backButton = UITheme.ghostButton("Back", VectorIcons.Type.ARROW_LEFT);

		topActions.add(cityField);
		topActions.add(analyzeButton);
		topActions.add(sampleButton);
		topActions.add(exportButton);
		topActions.add(backButton);

		root.add(UITheme.createTopBar("Play Time & Safety Alerts", VectorIcons.Type.PLANNER, topActions), BorderLayout.NORTH);

		// Main scrollable workspace
		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(UITheme.CANVAS);
		content.setBorder(BorderFactory.createEmptyBorder(20, 22, 22, 22));

		// KPI Summary Strip (3 cards)
		JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
		kpiRow.setOpaque(false);
		kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));

		bestSlotValueLabel = new JLabel("--:--");
		bestSlotValueLabel.setFont(UITheme.font(Font.BOLD, 26));
		bestSlotValueLabel.setForeground(UITheme.INK);
		bestSlotMetaLabel = new JLabel("Run Analyze or Sample Data");
		bestSlotMetaLabel.setFont(UITheme.font(Font.PLAIN, 12));
		bestSlotMetaLabel.setForeground(UITheme.INK_MUTED);
		kpiRow.add(createKpiCard("BEST PLAY WINDOW", bestSlotValueLabel, bestSlotMetaLabel));

		peakScoreValueLabel = new JLabel("-- / 100");
		peakScoreValueLabel.setFont(UITheme.font(Font.BOLD, 26));
		peakScoreValueLabel.setForeground(UITheme.ACCENT);
		peakScoreMetaLabel = new JLabel("Outdoor suitability score");
		peakScoreMetaLabel.setFont(UITheme.font(Font.PLAIN, 12));
		peakScoreMetaLabel.setForeground(UITheme.INK_MUTED);
		kpiRow.add(createKpiCard("PEAK SCORE", peakScoreValueLabel, peakScoreMetaLabel));

		JPanel hydroCard = UITheme.createCard(new Insets(16, 18, 16, 18));
		hydroCard.setLayout(new BoxLayout(hydroCard, BoxLayout.Y_AXIS));
		JLabel hydroCap = UITheme.createMetaLabel("HYDRATION GUIDELINE");
		hydroCap.setAlignmentX(Component.LEFT_ALIGNMENT);
		hydrationLabel = UITheme.createWrappingLabel(
				"Carry a water bottle and check rain/UV status before outdoor sessions.",
				UITheme.font(Font.PLAIN, 12),
				UITheme.INK_SECONDARY
		);
		hydrationLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		hydroCard.add(hydroCap);
		hydroCard.add(Box.createVerticalStrut(8));
		hydroCard.add(hydrationLabel);
		kpiRow.add(hydroCard);

		content.add(kpiRow);
		content.add(Box.createVerticalStrut(14));

		// Middle row: Hourly Chart (wider) + Alerts (right)
		sourcePill = UITheme.createPill("No data", UITheme.SURFACE_HOVER, UITheme.INK_MUTED);
		chartPanel = new HourlyScoreChartPanel();
		chartPanel.setPreferredSize(new Dimension(560, 220));
		JPanel chartCard = UITheme.createSectionCard("Hourly Suitability (0\u2013100)", sourcePill, chartPanel);

		alertsListPanel = new AlertsStackPanel();
		alertsListPanel.setLayout(new BoxLayout(alertsListPanel, BoxLayout.Y_AXIS));
		alertsListPanel.setBackground(UITheme.SURFACE);
		alertsListPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
		JScrollPane alertScroll = new JScrollPane(
				alertsListPanel,
				ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
		);
		UITheme.styleScrollPane(alertScroll);
		alertScroll.setPreferredSize(new Dimension(410, 240));
		JPanel alertsCard = UITheme.createSectionCard("Safety Alerts", alertScroll);

		JPanel middleRow = new JPanel(new BorderLayout(14, 0));
		middleRow.setOpaque(false);
		middleRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 330));
		alertsCard.setPreferredSize(new Dimension(476, 330));
		middleRow.add(chartCard, BorderLayout.CENTER);
		middleRow.add(alertsCard, BorderLayout.EAST);

		content.add(middleRow);
		content.add(Box.createVerticalStrut(14));

		// Hourly Breakdown Table
		String[] columns = {"Time", "Condition", "Temp (°C)", "Rain %", "Wind (kph)", "Score", "Rating", "Recommended"};
		tableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};
		JTable table = new JTable(tableModel);
		UITheme.styleTable(table);
		table.setRowHeight(32);
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		table.getColumnModel().getColumn(0).setPreferredWidth(68);
		table.getColumnModel().getColumn(1).setPreferredWidth(180);
		table.getColumnModel().getColumn(2).setPreferredWidth(92);
		table.getColumnModel().getColumn(3).setPreferredWidth(80);
		table.getColumnModel().getColumn(4).setPreferredWidth(100);
		table.getColumnModel().getColumn(5).setPreferredWidth(82);
		table.getColumnModel().getColumn(6).setPreferredWidth(95);
		table.getColumnModel().getColumn(7).setPreferredWidth(120);

		JScrollPane tableScroll = new JScrollPane(table);
		UITheme.styleScrollPane(tableScroll);
		tableScroll.setPreferredSize(new Dimension(1080, 232));
		JPanel tableCard = UITheme.createSectionCard("Hourly Breakdown", tableScroll);
		tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));
		content.add(tableCard);

		JScrollPane centerScroll = new JScrollPane(content);
		UITheme.styleCanvasScrollPane(centerScroll);
		root.add(centerScroll, BorderLayout.CENTER);
		add(root);

		// Actions
		analyzeButton.addActionListener(e -> analyzeLiveWeather());
		cityField.addActionListener(e -> analyzeLiveWeather());
		sampleButton.addActionListener(e -> loadSampleData());
		exportButton.addActionListener(e -> exportPlanToFile());
		backButton.addActionListener(e -> dispose());

		showEmptyAlertsMessage("Run an analysis to evaluate heat, rain, UV, and wind hazards.");
	}

	private JPanel createKpiCard(String caption, JLabel value, JLabel meta) {
		JPanel card = UITheme.createCard(new Insets(16, 18, 16, 18));
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		JLabel cap = UITheme.createMetaLabel(caption);
		cap.setAlignmentX(Component.LEFT_ALIGNMENT);
		value.setAlignmentX(Component.LEFT_ALIGNMENT);
		meta.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(cap);
		card.add(Box.createVerticalStrut(6));
		card.add(value);
		card.add(Box.createVerticalStrut(3));
		card.add(meta);
		return card;
	}

	private void analyzeLiveWeather() {
		String city = cityField.getText().trim();
		if (city.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Please enter a city name.", "Missing Input", JOptionPane.WARNING_MESSAGE);
			return;
		}

		analyzeButton.setEnabled(false);
		analyzeButton.setText("Loading...");
		sourcePill.setText("Fetching...");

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
				analyzeButton.setText("Analyze");
				try {
					AnalysisResult r = get();
					sourcePill.setText("Live API");
					renderResults(r.weather, r.scores, r.alerts);
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
				} catch (ExecutionException ex) {
					Throwable cause = ex.getCause();
					String msg = cause != null ? cause.getMessage() : ex.getMessage();
					sourcePill.setText("API Error");
					JOptionPane.showMessageDialog(
							BestTimeFrame.this,
							"Could not fetch live weather data:\n" + msg
									+ "\n\nTip: Click \"Sample Data\" to preview this module offline.",
							"Weather API Error",
							JOptionPane.ERROR_MESSAGE
					);
				}
			}
		};
		worker.execute();
	}

	/**
	 * Loads deterministic sample data for offline preview and testing.
	 */
	public void loadSampleData() {
		WeatherData weather = bestTimeService.createSampleWeather();
		List<HourlyForecast> hours = bestTimeService.createSampleHourlyForecast();
		List<HourlyScore> scores = bestTimeService.scoreHourlyForecast(hours);
		List<WeatherAlert> alerts = bestTimeService.evaluateSafetyAlerts(weather, hours);
		sourcePill.setText("Sample Data");
		renderResults(weather, scores, alerts);
	}

	private void renderResults(WeatherData weather, List<HourlyScore> scores, List<WeatherAlert> alerts) {
		currentWeather = weather;
		currentScores = scores;
		currentAlerts = alerts;
		exportButton.setEnabled(true);

		HourlyScore best = bestTimeService.findBestOutdoorSlot(scores);
		if (best != null) {
			bestSlotValueLabel.setText(best.getDisplayTime());
			bestSlotMetaLabel.setText(String.format(
					Locale.US,
					"%s  \u00b7  %.1f °C  \u00b7  %s",
					weather.getLocation(), best.getForecast().getTemperature(), best.getRecommendedMode()
			));
			peakScoreValueLabel.setText(best.getOutdoorScore() + " / 100");
			peakScoreValueLabel.setForeground(best.getOutdoorScore() >= 65 ? UITheme.ACCENT : scoreColor(best.getOutdoorScore()));
			peakScoreMetaLabel.setText(best.getRating() + "  \u00b7  Rain " + best.getForecast().getChanceOfRain() + "%");
		} else {
			bestSlotValueLabel.setText("--:--");
			bestSlotMetaLabel.setText(weather.getLocation());
			peakScoreValueLabel.setText("-- / 100");
			peakScoreMetaLabel.setText("No hourly forecast");
		}

		hydrationLabel.setText(bestTimeService.getHydrationAdvice(weather));
		chartPanel.setScores(scores, best != null ? best.getDisplayTime() : null);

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

		alertsListPanel.removeAll();
		if (alerts == null || alerts.isEmpty()) {
			showEmptyAlertsMessage("All clear. No major heat, rain, UV, or wind hazards detected.");
		} else {
			for (WeatherAlert alert : alerts) {
				alertsListPanel.add(createAlertRow(alert));
				alertsListPanel.add(Box.createVerticalStrut(6));
			}
		}
		alertsListPanel.revalidate();
		alertsListPanel.repaint();
	}

	private void showEmptyAlertsMessage(String text) {
		alertsListPanel.removeAll();
		JPanel row = UITheme.createSurface(10, UITheme.GOOD_SOFT, null, new Insets(12, 12, 12, 12));
		row.setLayout(new BorderLayout(10, 0));
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
		row.add(new JLabel(VectorIcons.of(VectorIcons.Type.CHECK_CIRCLE, 16, UITheme.GOOD)), BorderLayout.WEST);
		JLabel lbl = new JLabel("<html>" + text + "</html>");
		lbl.setFont(UITheme.font(Font.PLAIN, 12));
		lbl.setForeground(UITheme.GOOD_DARK);
		row.add(lbl, BorderLayout.CENTER);
		alertsListPanel.add(row);
		alertsListPanel.revalidate();
		alertsListPanel.repaint();
	}

	private JPanel createAlertRow(WeatherAlert alert) {
		Color bg;
		Color fg;
		if ("HIGH".equals(alert.getSeverity())) {
			bg = UITheme.RISK_SOFT;
			fg = UITheme.RISK;
		} else if ("MODERATE".equals(alert.getSeverity())) {
			bg = UITheme.WARN_SOFT;
			fg = UITheme.WARN;
		} else {
			bg = UITheme.GOOD_SOFT;
			fg = UITheme.GOOD;
		}

		VectorIcons.Type iconType = iconForCategory(alert.getCategory());
		JPanel card = UITheme.createSurface(10, bg, null, new Insets(7, 12, 7, 12));
		card.setLayout(new BorderLayout(10, 0));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

		JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
		iconWrap.setOpaque(false);
		iconWrap.add(new JLabel(VectorIcons.of(iconType, 16, fg)));

		JPanel copy = new JPanel();
		copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
		copy.setOpaque(false);
		copy.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));

		JPanel head = new JPanel(new BorderLayout(8, 0));
		head.setOpaque(false);
		head.setAlignmentX(Component.LEFT_ALIGNMENT);
		JLabel titleLbl = new JLabel(alert.getTitle());
		titleLbl.setFont(UITheme.font(Font.BOLD, 12));
		titleLbl.setForeground(UITheme.INK);
		head.add(titleLbl, BorderLayout.CENTER);
		head.add(UITheme.createPill(alert.getSeverity(), UITheme.SURFACE, fg), BorderLayout.EAST);

		JTextArea msg = UITheme.createWrappingLabel(alert.getMessage(), UITheme.font(Font.PLAIN, 11), UITheme.INK_SECONDARY);
		msg.setAlignmentX(Component.LEFT_ALIGNMENT);

		String actText = alert.getRecommendedAction();
		JTextArea action = UITheme.createWrappingLabel(actText, UITheme.font(Font.PLAIN, 11), UITheme.INK_MUTED);
		action.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
		action.setRows(actText.length() > 55 ? 2 : 1);
		action.setAlignmentX(Component.LEFT_ALIGNMENT);

		copy.add(head);
		copy.add(Box.createVerticalStrut(3));
		copy.add(msg);
		copy.add(Box.createVerticalStrut(2));
		copy.add(action);

		card.add(iconWrap, BorderLayout.WEST);
		card.add(copy, BorderLayout.CENTER);
		return card;
	}

	private VectorIcons.Type iconForCategory(String category) {
		if (category == null) {
			return VectorIcons.Type.PLANNER;
		}
		String c = category.toLowerCase(Locale.US);
		if (c.contains("heat")) return VectorIcons.Type.ALERT_HEAT;
		if (c.contains("rain")) return VectorIcons.Type.ALERT_RAIN;
		if (c.contains("uv")) return VectorIcons.Type.ALERT_UV;
		if (c.contains("wind")) return VectorIcons.Type.ALERT_WIND;
		return VectorIcons.Type.PLANNER;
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

		String text = bestTimeService.getActivitySummaryText(currentWeather, currentScores, currentAlerts);
		try (FileWriter writer = new FileWriter(target, StandardCharsets.UTF_8)) {
			writer.write(text);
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
		if (score >= 65) return UITheme.GOOD;
		if (score >= 45) return UITheme.WARN;
		return UITheme.RISK;
	}

	private static class AlertsStackPanel extends JPanel implements Scrollable {
		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
			return Math.max(48, visibleRect.height - 16);
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return false;
		}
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
	 * Minimalist Graphics2D bar chart highlighting the optimal play slot in cobalt.
	 */
	private static class HourlyScoreChartPanel extends JPanel {

		private List<HourlyScore> scores;
		private String bestTime;

		HourlyScoreChartPanel() {
			setBackground(UITheme.SURFACE);
		}

		void setScores(List<HourlyScore> scores, String bestTime) {
			this.scores = scores;
			this.bestTime = bestTime;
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
				g2.setColor(UITheme.INK_MUTED);
				String empty = "Score chart appears after analyzing a forecast.";
				FontMetrics fm = g2.getFontMetrics();
				g2.drawString(empty, (w - fm.stringWidth(empty)) / 2, h / 2);
				g2.dispose();
				return;
			}

			int leftPad = 32;
			int rightPad = 14;
			int topPad = 24;
			int bottomPad = 44;
			int plotW = w - leftPad - rightPad;
			int plotH = h - topPad - bottomPad;

			// Quiet hairline gridlines
			g2.setFont(UITheme.font(Font.PLAIN, 10));
			for (int tick : new int[]{0, 50, 100}) {
				int y = topPad + plotH - (int) ((tick / 100.0) * plotH);
				g2.setColor(new Color(238, 240, 243));
				g2.drawLine(leftPad, y, w - rightPad, y);
				g2.setColor(UITheme.INK_MUTED);
				g2.drawString(String.valueOf(tick), 4, y + 4);
			}

			int n = scores.size();
			int slotW = plotW / Math.max(1, n);
			int barW = Math.min(44, Math.max(22, slotW - 22));

			for (int i = 0; i < n; i++) {
				HourlyScore s = scores.get(i);
				int score = s.getOutdoorScore();
				int barH = (int) ((score / 100.0) * plotH);
				int x = leftPad + i * slotW + (slotW - barW) / 2;
				int y = topPad + plotH - barH;
				boolean isBest = bestTime != null && bestTime.equals(s.getDisplayTime());

				// Subtle background bar track
				g2.setColor(UITheme.SURFACE_SUBTLE);
				g2.fillRoundRect(x, topPad, barW, plotH, 8, 8);

				// Foreground bar (cobalt for peak slot, quiet semantic otherwise)
				Color barColor = isBest
						? UITheme.ACCENT
						: score < 45 ? new Color(239, 68, 68)
						: score < 65 ? new Color(245, 158, 11)
						: new Color(203, 213, 225);
				g2.setColor(barColor);
				g2.fillRoundRect(x, y, barW, Math.max(6, barH), 8, 8);

				// Value label
				g2.setFont(UITheme.font(Font.BOLD, 11));
				g2.setColor(isBest ? UITheme.ACCENT_DARK : UITheme.INK_SECONDARY);
				String val = String.valueOf(score);
				int valW = g2.getFontMetrics().stringWidth(val);
				g2.drawString(val, x + (barW - valW) / 2, Math.max(14, y - 6));

				// Time label
				g2.setFont(UITheme.font(isBest ? Font.BOLD : Font.PLAIN, 11));
				g2.setColor(isBest ? UITheme.INK : UITheme.INK_SECONDARY);
				String tm = s.getDisplayTime();
				int tmW = g2.getFontMetrics().stringWidth(tm);
				g2.drawString(tm, x + (barW - tmW) / 2, topPad + plotH + 17);

				// Rain % subtitle
				g2.setFont(UITheme.font(Font.PLAIN, 10));
				g2.setColor(UITheme.INK_MUTED);
				String rn = s.getForecast().getChanceOfRain() + "% rain";
				int rnW = g2.getFontMetrics().stringWidth(rn);
				g2.drawString(rn, x + (barW - rnW) / 2, topPad + plotH + 31);
			}

			g2.dispose();
		}
	}
}
