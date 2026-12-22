package sportweather.model;

/**
 * Safety alert triggered by high temperature or heat index values.
 */
public class HeatAlert extends WeatherAlert {

	public HeatAlert(String title, String severity, String message, String tip) {
		super(title, severity, message, tip);
	}

	@Override
	public String getCategory() {
		return "Heat";
	}

	@Override
	public String getRecommendedAction() {
		if ("HIGH".equals(getSeverity())) {
			return "Move intense training indoors or postpone until evening.";
		}
		return "Take shaded breaks every 15-20 minutes and lower pace.";
	}
}
