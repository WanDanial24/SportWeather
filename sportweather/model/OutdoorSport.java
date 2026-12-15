package sportweather.model;

public class OutdoorSport extends SportsActivity {

	public OutdoorSport(String activityName,
			String description,
			int durationMinutes) {

		super(activityName, description, durationMinutes);
	}

	@Override
	public String getActivityType() {

		return "Outdoor Sport";
	}

	@Override
	public String getWeatherAdvice() {

		return "Check rain, wind, UV and temperature "
				+ "before performing outdoor activities.";
	}
}
