package sportweather.service;

import java.util.ArrayList;
import java.util.List;

import sportweather.model.SportsActivity;
import sportweather.model.IndoorSport;
import sportweather.model.OutdoorSport;
import sportweather.model.WeatherData;

public class SportsRecommendationService {

	public List<SportsActivity> getRecommendations(WeatherData weather) {

		List<SportsActivity> recommendations = new ArrayList<>();

		double temperature = weather.getTemperature();
		double windSpeed = weather.getWindSpeed();
		double uv = weather.getUvIndex();
		double rain = weather.getPrecipitation();

		// Indoor activities
		if (rain > 0 || temperature > 32 || uv >= 8) {

			recommendations.add(
					new IndoorSport(
							"Indoor Badminton",
							"Play badminton in an indoor court.",
							60
							)
					);

			recommendations.add(
					new IndoorSport(
							"Gym Workout",
							"Exercise using indoor gym equipment.",
							45
							)
					);

		} else {

			// Outdoor activities
			recommendations.add(
					new OutdoorSport(
							"Jogging",
							"Light jogging in a suitable outdoor area.",
							30
							)
					);

			recommendations.add(
					new OutdoorSport(
							"Cycling",
							"Outdoor cycling in a safe route.",
							45
							)
					);
		}

		// Add an extra indoor recommendation when wind is strong
		if (windSpeed > 30) {

			recommendations.add(
					new IndoorSport(
							"Indoor Fitness",
							"Do a fitness session indoors.",
							30
							)
					);
		}

		return recommendations;
	}
}
