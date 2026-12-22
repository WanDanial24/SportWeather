package sportweather.model;

/**
 * Holds suitability scores calculated for a single upcoming hourly forecast slot.
 */
public class HourlyScore {

	private HourlyForecast forecast;
	private int outdoorScore;
	private int indoorScore;
	private String rating;
	private String reason;

	public HourlyScore(
			HourlyForecast forecast,
			int outdoorScore,
			int indoorScore,
			String rating,
			String reason) {
		this.forecast = forecast;
		this.outdoorScore = clamp(outdoorScore);
		this.indoorScore = clamp(indoorScore);
		this.rating = rating;
		this.reason = reason;
	}

	private int clamp(int score) {
		return Math.max(0, Math.min(100, score));
	}

	public HourlyForecast getForecast() {
		return forecast;
	}

	public int getOutdoorScore() {
		return outdoorScore;
	}

	public int getIndoorScore() {
		return indoorScore;
	}

	public String getRating() {
		return rating;
	}

	public String getReason() {
		return reason;
	}

	public String getDisplayTime() {
		String time = forecast.getTime();
		if (time != null && time.length() >= 16) {
			return time.substring(11, 16);
		}
		return time != null ? time : "-";
	}

	public String getRecommendedMode() {
		if (outdoorScore >= 65) {
			return "Outdoor";
		}
		if (outdoorScore >= 45) {
			return "Outdoor (Caution)";
		}
		return "Indoor";
	}

	@Override
	public String toString() {
		return getDisplayTime() + " | Score: " + outdoorScore + "/100 (" + rating + ") - " + getRecommendedMode();
	}
}
