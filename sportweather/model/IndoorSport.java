package sportweather.model;

public class IndoorSport extends SportsActivity {

	public IndoorSport(String activityName,
			String description,
			int durationMinutes) {

		super(activityName, description, durationMinutes);
	}

	@Override
	public String getActivityType() {

		return "Indoor Sport";
	}

	@Override
	public String getWeatherAdvice() {

		return "Suitable during rainy or hot weather. "
				+ "Perform the activity indoors.";
	}
}
