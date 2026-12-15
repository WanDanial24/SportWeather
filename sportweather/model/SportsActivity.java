package sportweather.model;

public abstract class SportsActivity {

	// Encapsulation: private attributes
	private String activityName;
	private String description;
	private int durationMinutes;

	// Constructor
	public SportsActivity(String activityName,
			String description,
			int durationMinutes) {

		this.activityName = activityName;
		this.description = description;
		this.durationMinutes = durationMinutes;
	}

	// Getter
	public String getActivityName() {
		return activityName;
	}

	public String getDescription() {
		return description;
	}

	public int getDurationMinutes() {
		return durationMinutes;
	}

	// Setter
	public void setActivityName(String activityName) {
		this.activityName = activityName;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setDurationMinutes(int durationMinutes) {
		if (durationMinutes > 0) {
			this.durationMinutes = durationMinutes;
		}
	}

	// Abstract methods
	public abstract String getActivityType();

	public abstract String getWeatherAdvice();

	// Common method
	public void displayActivity() {

		System.out.println("Activity: " + activityName);
		System.out.println("Description: " + description);
		System.out.println("Duration: " + durationMinutes + " minutes");
		System.out.println("Type: " + getActivityType());
		System.out.println("Weather Advice: " + getWeatherAdvice());

	}
}
