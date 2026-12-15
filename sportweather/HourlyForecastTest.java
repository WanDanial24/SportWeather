
package sportweather;

import java.util.List;

import sportweather.model.HourlyForecast;
import sportweather.service.WeatherService;

public class HourlyForecastTest {

	public static void main(String[] args) {

		// Create WeatherService object
		WeatherService service = new WeatherService();

		// City to test
		String city = "Kuala Lumpur";

		try {

			System.out.println("================================");
			System.out.println("   SPORTWEATHER HOURLY FORECAST");
			System.out.println("================================");

			System.out.println("City: " + city);
			System.out.println();

			// Get hourly forecast
			List<HourlyForecast> forecasts =
					service.getHourlyForecast(city);

			// Check forecast result
			if (forecasts.isEmpty()) {

				System.out.println(
						"No hourly forecast data available."
						);

				return;
			}

			// Display hourly forecast
			for (HourlyForecast forecast : forecasts) {

				System.out.println("------------------------------");

				System.out.println(
						"Time: " + forecast.getTime()
						);

				System.out.println(
						"Condition: " + forecast.getCondition()
						);

				System.out.println(
						"Temperature: "
								+ forecast.getTemperature() + " °C"
						);

				System.out.println(
						"Wind Speed: "
								+ forecast.getWindSpeed() + " km/h"
						);

				System.out.println(
						"Humidity: "
								+ forecast.getHumidity() + "%"
						);

				System.out.println(
						"Chance of Rain: "
								+ forecast.getChanceOfRain() + "%"
						);
			}

			System.out.println("------------------------------");

			System.out.println();
			System.out.println(
					"Total forecast records: " + forecasts.size()
					);

			System.out.println(
					"Hourly forecast test completed!"
					);

		} catch (Exception e) {

			System.out.println("ERROR OCCURRED!");
			System.out.println(e.getMessage());

			e.printStackTrace();
		}
	}
}
