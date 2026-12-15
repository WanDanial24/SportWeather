
package sportweather.service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import sportweather.model.WeatherData;
import sportweather.model.HourlyForecast;

public class WeatherService {

	private static final String API_KEY =
			System.getenv("WEATHERAPI_KEY");

	private static final String BASE_URL =
			"https://api.weatherapi.com/v1/forecast.json";


	// =========================================
	// GET CURRENT WEATHER
	// =========================================

	public WeatherData getWeather(String city) throws Exception {

		if (API_KEY == null || API_KEY.isBlank()) {
			throw new Exception(
					"WEATHERAPI_KEY environment variable is missing."
					);
		}

		String encodedCity = URLEncoder.encode(
				city,
				StandardCharsets.UTF_8
				);

		String url = BASE_URL
				+ "?key=" + API_KEY
				+ "&q=" + encodedCity
				+ "&days=3"
				+ "&aqi=no"
				+ "&alerts=no";

		// Create HTTP client
		HttpClient client = HttpClient.newHttpClient();

		// Create API request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.GET()
				.build();

		// Send request
		HttpResponse<String> response = client.send(
				request,
				HttpResponse.BodyHandlers.ofString()
				);

		// Check HTTP status
		if (response.statusCode() != 200) {
			throw new Exception(
					"Weather API error. HTTP status: "
							+ response.statusCode()
							+ "\nResponse: "
							+ response.body()
					);
		}

		// Convert JSON response
		JsonObject root = JsonParser.parseString(
				response.body()
				).getAsJsonObject();

		JsonObject location = root.getAsJsonObject("location");
		JsonObject current = root.getAsJsonObject("current");

		JsonObject conditionObject =
				current.getAsJsonObject("condition");

		// Extract weather information
		String locationName =
				location.get("name").getAsString();

		String localTime =
				location.get("localtime").getAsString();

		String condition =
				conditionObject.get("text").getAsString();

		double temperature =
				current.get("temp_c").getAsDouble();

		double feelsLike =
				current.get("feelslike_c").getAsDouble();

		double windSpeed =
				current.get("wind_kph").getAsDouble();

		double precipitation =
				current.get("precip_mm").getAsDouble();

		double visibility =
				current.get("vis_km").getAsDouble();

		int humidity =
				current.get("humidity").getAsInt();

		double uvIndex =
				current.get("uv").getAsDouble();

		// Create WeatherData object
		return new WeatherData(
				locationName,
				localTime,
				condition,
				temperature,
				feelsLike,
				windSpeed,
				precipitation,
				visibility,
				humidity,
				uvIndex
				);
	}


	// =========================================
	// GET HOURLY WEATHER FORECAST
	// =========================================

	public List<HourlyForecast> getHourlyForecast(String city)
			throws Exception {

		if (API_KEY == null || API_KEY.isBlank()) {
			throw new Exception(
					"WEATHERAPI_KEY environment variable is missing."
					);
		}

		String encodedCity = URLEncoder.encode(
				city,
				StandardCharsets.UTF_8
				);

		String url = BASE_URL
				+ "?key=" + API_KEY
				+ "&q=" + encodedCity
				+ "&days=3"
				+ "&aqi=no"
				+ "&alerts=no";

		// Create HTTP client
		HttpClient client = HttpClient.newHttpClient();

		// Create API request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.GET()
				.build();

		// Send request
		HttpResponse<String> response = client.send(
				request,
				HttpResponse.BodyHandlers.ofString()
				);

		// Check HTTP status
		if (response.statusCode() != 200) {
			throw new Exception(
					"Weather API error. HTTP status: "
							+ response.statusCode()
							+ "\nResponse: "
							+ response.body()
					);
		}

		// Convert JSON response
		JsonObject root = JsonParser.parseString(
				response.body()
				).getAsJsonObject();

		// Get location time
		JsonObject location = root.getAsJsonObject("location");

		String currentLocalTime =
				location.get("localtime").getAsString();

		// Get forecast information
		JsonObject forecast = root.getAsJsonObject("forecast");

		JsonArray forecastDays =
				forecast.getAsJsonArray("forecastday");

		// Create ArrayList
		List<HourlyForecast> hourlyList = new ArrayList<>();

		// Loop through forecast days
		for (int i = 0; i < forecastDays.size(); i++) {

			JsonObject day =
					forecastDays.get(i).getAsJsonObject();

			JsonArray hours = day.getAsJsonArray("hour");

			// Loop through hourly data
			for (int j = 0; j < hours.size(); j++) {

				JsonObject hour =
						hours.get(j).getAsJsonObject();

				String time =
						hour.get("time").getAsString();

				// Get upcoming hours only
				if (time.compareTo(currentLocalTime) >= 0
						&& hourlyList.size() < 6) {

					String condition = hour
							.getAsJsonObject("condition")
							.get("text")
							.getAsString();

					double temperature =
							hour.get("temp_c").getAsDouble();

					double windSpeed =
							hour.get("wind_kph").getAsDouble();

					int humidity =
							hour.get("humidity").getAsInt();

					int chanceOfRain =
							hour.get("chance_of_rain").getAsInt();

					// Create HourlyForecast object
					HourlyForecast hourly = new HourlyForecast(
							time,
							condition,
							temperature,
							windSpeed,
							humidity,
							chanceOfRain
							);

					hourlyList.add(hourly);
				}

				// Stop after collecting 6 hours
				if (hourlyList.size() >= 6) {
					break;
				}
			}

			if (hourlyList.size() >= 6) {
				break;
			}
		}

		return hourlyList;
	}

}
