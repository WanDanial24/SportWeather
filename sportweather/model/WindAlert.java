package sportweather.model;

/**
 * Safety alert triggered by strong wind speeds that affect outdoor control and safety.
 */
public class WindAlert extends WeatherAlert {

	public WindAlert(String title, String severity, String message, String tip) {
		super(title, severity, message, tip);
	}

	@Override
	public String getCategory() {
		return "Wind";
	}

	@Override
	public String getRecommendedAction() {
		if ("HIGH".equals(getSeverity())) {
			return "Avoid cycling routes with crosswinds and move racket sports indoors.";
		}
		return "Expect noticeable gusts; adjust cycling or running pace accordingly.";
	}
}
