
package sportweather;

import java.util.List;

import sportweather.model.SportsActivity;
import sportweather.model.WeatherData;
import sportweather.service.SportsRecommendationService;
import sportweather.service.WeatherService;

public class SportsRecommendationTest {

	public static void main(String[] args) {

		try {
			WeatherService weatherService = new WeatherService();

			SportsRecommendationService recommendationService =
					new SportsRecommendationService();

			// Get current weather for Bangi
			WeatherData weather =
					weatherService.getWeather("Bangi, Selangor");

			// Generate sports recommendations
			List<SportsActivity> recommendations =
					recommendationService.getRecommendations(weather);

			System.out.println("================================");
			System.out.println(" SPORTWEATHER RECOMMENDATIONS");
			System.out.println("================================");

			System.out.println("Temperature: "
					+ weather.getTemperature() + " °C");

			System.out.println("================================");

			for (SportsActivity activity : recommendations) {

				activity.displayActivity();

				System.out.println("--------------------------------");
			}

		} catch (Exception e) {

			System.out.println("Error: " + e.getMessage());
			e.printStackTrace();
		}
	}
}
