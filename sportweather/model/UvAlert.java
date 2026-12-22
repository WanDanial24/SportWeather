package sportweather.model;

/**
 * Safety alert triggered by moderate-to-extreme UV index levels.
 */
public class UvAlert extends WeatherAlert {

	public UvAlert(String title, String severity, String message, String tip) {
		super(title, severity, message, tip);
	}

	@Override
	public String getCategory() {
		return "UV";
	}

	@Override
	public String getRecommendedAction() {
		if ("HIGH".equals(getSeverity())) {
			return "Avoid peak midday sun outdoors; wear SPF 30+ sunscreen, cap, and UV eyewear.";
		}
		return "Apply sunscreen and prefer shaded routes during outdoor sessions.";
	}
}
