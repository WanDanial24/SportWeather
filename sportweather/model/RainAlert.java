package sportweather.model;

/**
 * Safety alert triggered by active rain or high upcoming chance of rain.
 */
public class RainAlert extends WeatherAlert {

	public RainAlert(String title, String severity, String message, String tip) {
		super(title, severity, message, tip);
	}

	@Override
	public String getCategory() {
		return "Rain";
	}

	@Override
	public String getRecommendedAction() {
		if ("HIGH".equals(getSeverity())) {
			return "Switch to an indoor court or gym to avoid slippery surfaces and lightning risk.";
		}
		return "Check court conditions before starting and keep a dry spare shirt ready.";
	}
}
