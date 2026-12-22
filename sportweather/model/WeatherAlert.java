package sportweather.model;

/**
 * Abstract base class representing a weather-related safety alert for sports activities.
 * Demonstrates abstraction, encapsulation, and polymorphism via concrete alert subclasses.
 */
public abstract class WeatherAlert {

	private String title;
	private String severity;
	private String message;
	private String tip;

	public WeatherAlert(String title, String severity, String message, String tip) {
		this.title = title;
		this.severity = normalizeSeverity(severity);
		this.message = message;
		this.tip = tip;
	}

	private String normalizeSeverity(String value) {
		if (value == null) {
			return "LOW";
		}
		String upper = value.trim().toUpperCase();
		if ("HIGH".equals(upper) || "MODERATE".equals(upper) || "LOW".equals(upper)) {
			return upper;
		}
		return "LOW";
	}

	public String getTitle() {
		return title;
	}

	public String getSeverity() {
		return severity;
	}

	public String getMessage() {
		return message;
	}

	public String getTip() {
		return tip;
	}

	public void setTitle(String title) {
		if (title != null && !title.trim().isEmpty()) {
			this.title = title.trim();
		}
	}

	public void setSeverity(String severity) {
		this.severity = normalizeSeverity(severity);
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public void setTip(String tip) {
		this.tip = tip;
	}

	public abstract String getCategory();

	public abstract String getRecommendedAction();

	public void displayAlert() {
		System.out.println("[" + getSeverity() + "] " + getCategory() + " - " + title);
		System.out.println("  Details: " + message);
		System.out.println("  Tip: " + tip);
		System.out.println("  Action: " + getRecommendedAction());
	}

	@Override
	public String toString() {
		return "[" + severity + "] " + getCategory() + ": " + title;
	}
}
