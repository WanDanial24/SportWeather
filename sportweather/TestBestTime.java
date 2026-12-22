package sportweather;

import java.util.List;

import sportweather.model.HourlyForecast;
import sportweather.model.HourlyScore;
import sportweather.model.WeatherAlert;
import sportweather.model.WeatherData;
import sportweather.service.BestTimeService;

/**
 * Offline test driver for Function 6 (Best Play Time & Safety Alert Planner).
 */
public class TestBestTime {

	public static void main(String[] args) {
		BestTimeService service = new BestTimeService();

		WeatherData sampleWeather = service.createSampleWeather();
		List<HourlyForecast> sampleHours = service.createSampleHourlyForecast();

		List<HourlyScore> scores = service.scoreHourlyForecast(sampleHours);
		List<WeatherAlert> currentAlerts = service.evaluateSafetyAlerts(sampleWeather);
		List<WeatherAlert> fullAlerts = service.evaluateSafetyAlerts(sampleWeather, sampleHours);

		System.out.println("Current-only alerts count : " + currentAlerts.size());
		System.out.println("With-forecast alerts count: " + fullAlerts.size());
		System.out.println();
		System.out.println(service.getActivitySummaryText(sampleWeather, scores, fullAlerts));
	}
}
