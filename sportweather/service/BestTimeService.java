package sportweather.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import sportweather.model.HeatAlert;
import sportweather.model.HourlyForecast;
import sportweather.model.HourlyScore;
import sportweather.model.RainAlert;
import sportweather.model.UvAlert;
import sportweather.model.WeatherAlert;
import sportweather.model.WeatherData;
import sportweather.model.WindAlert;

/**
 * Evaluates upcoming hourly forecasts to recommend the safest and most comfortable
 * time slot for sports, and generates polymorphic weather safety alerts.
 */
public class BestTimeService {

	public List<HourlyScore> scoreHourlyForecast(List<HourlyForecast> forecasts) {
		List<HourlyScore> results = new ArrayList<>();
		if (forecasts == null) {
			return results;
		}

		for (HourlyForecast hour : forecasts) {
			int score = 100;
			List<String> notes = new ArrayList<>();

			int rainChance = hour.getChanceOfRain();
			double temp = hour.getTemperature();
			double wind = hour.getWindSpeed();
			int humidity = hour.getHumidity();
			String condition = hour.getCondition() != null ? hour.getCondition().toLowerCase(Locale.US) : "";

			// Rain & storm penalties
			if (condition.contains("thunder") || condition.contains("storm")) {
				score -= 60;
				notes.add("Thunderstorm risk");
			} else if (rainChance >= 70) {
				score -= 45;
				notes.add("High rain chance (" + rainChance + "%)");
			} else if (rainChance >= 40) {
				score -= 25;
				notes.add("Moderate rain chance (" + rainChance + "%)");
			} else if (rainChance >= 20) {
				score -= 10;
				notes.add("Light rain possible");
			}

			// Temperature penalties (ideal range roughly 20-29 C)
			if (temp >= 35) {
				score -= 35;
				notes.add("Very hot (" + String.format(Locale.US, "%.1f", temp) + " °C)");
			} else if (temp >= 32) {
				score -= 20;
				notes.add("Hot conditions");
			} else if (temp >= 30) {
				score -= 10;
				notes.add("Warm temperature");
			} else if (temp < 15) {
				score -= 15;
				notes.add("Chilly weather");
			}

			// Wind penalties
			if (wind >= 35) {
				score -= 25;
				notes.add("Strong wind (" + String.format(Locale.US, "%.1f", wind) + " kph)");
			} else if (wind >= 22) {
				score -= 10;
				notes.add("Breezy");
			}

			// Humidity penalty
			if (humidity >= 88) {
				score -= 10;
				notes.add("Very humid");
			} else if (humidity >= 80) {
				score -= 5;
			}

			int outdoorScore = Math.max(0, Math.min(100, score));
			int indoorScore = Math.min(100, Math.max(70, 100 - (int) (outdoorScore * 0.15)));

			String rating;
			if (outdoorScore >= 80) {
				rating = "Excellent";
			} else if (outdoorScore >= 65) {
				rating = "Good";
			} else if (outdoorScore >= 45) {
				rating = "Fair";
			} else {
				rating = "Poor";
			}

			String reason = notes.isEmpty() ? "Comfortable conditions for outdoor play." : String.join(", ", notes) + ".";
			results.add(new HourlyScore(hour, outdoorScore, indoorScore, rating, reason));
		}

		return results;
	}

	public HourlyScore findBestOutdoorSlot(List<HourlyScore> scores) {
		if (scores == null || scores.isEmpty()) {
			return null;
		}
		HourlyScore best = scores.get(0);
		for (HourlyScore candidate : scores) {
			if (candidate.getOutdoorScore() > best.getOutdoorScore()) {
				best = candidate;
			}
		}
		return best;
	}

	/**
	 * Evaluates safety alerts based on current weather only.
	 */
	public List<WeatherAlert> evaluateSafetyAlerts(WeatherData weather) {
		List<WeatherAlert> alerts = new ArrayList<>();
		if (weather == null) {
			return alerts;
		}

		double temp = weather.getTemperature();
		double feelsLike = weather.getFeelsLike();
		double rain = weather.getPrecipitation();
		double uv = weather.getUvIndex();
		double wind = weather.getWindSpeed();
		String condition = weather.getCondition() != null ? weather.getCondition().toLowerCase(Locale.US) : "";

		if (temp >= 34 || feelsLike >= 37) {
			alerts.add(new HeatAlert(
					"High Heat Stress Warning",
					"HIGH",
					String.format(Locale.US, "Temperature is %.1f °C (feels like %.1f °C).", temp, feelsLike),
					"Drink 250 ml of water every 15-20 minutes and wear light breathable clothing."
			));
		} else if (temp >= 31 || feelsLike >= 33) {
			alerts.add(new HeatAlert(
					"Warm Weather Caution",
					"MODERATE",
					String.format(Locale.US, "Temperature is %.1f °C (feels like %.1f °C).", temp, feelsLike),
					"Bring extra water and avoid sprinting during peak heat."
			));
		}

		if (condition.contains("thunder") || rain >= 2.0) {
			alerts.add(new RainAlert(
					"Wet / Storm Hazard",
					"HIGH",
					String.format(Locale.US, "Current condition: %s (%.2f mm rain).", weather.getCondition(), rain),
					"Avoid open fields and metal equipment; use an indoor venue instead."
			));
		} else if (rain > 0 || condition.contains("rain") || condition.contains("drizzle") || condition.contains("shower")) {
			alerts.add(new RainAlert(
					"Light Rain Detected",
					"MODERATE",
					String.format(Locale.US, "Current condition: %s (%.2f mm precipitation).", weather.getCondition(), rain),
					"Watch for slick courts and wear shoes with good grip."
			));
		}

		if (uv >= 8) {
			alerts.add(new UvAlert(
					"Very High UV Exposure",
					"HIGH",
					String.format(Locale.US, "UV index is %.1f (very high/extreme).", uv),
					"Reapply SPF 30+ sunscreen and limit direct sun exposure."
			));
		} else if (uv >= 6) {
			alerts.add(new UvAlert(
					"Moderate-High UV Index",
					"MODERATE",
					String.format(Locale.US, "UV index is %.1f.", uv),
					"Wear a cap or sunglasses if exercising outdoors."
			));
		}

		if (wind >= 35) {
			alerts.add(new WindAlert(
					"Strong Wind Alert",
					"HIGH",
					String.format(Locale.US, "Wind speed is %.1f kph.", wind),
					"Secure loose gear and be cautious around trees and open roads."
			));
		} else if (wind >= 22) {
			alerts.add(new WindAlert(
					"Breezy Conditions",
					"MODERATE",
					String.format(Locale.US, "Wind speed is %.1f kph.", wind),
					"Shuttlecocks and light balls may drift significantly outdoors."
			));
		}

		return alerts;
	}

	/**
	 * Overloaded method: evaluates current weather alerts and checks upcoming hourly rain risk.
	 */
	public List<WeatherAlert> evaluateSafetyAlerts(WeatherData weather, List<HourlyForecast> hourlyForecasts) {
		List<WeatherAlert> alerts = evaluateSafetyAlerts(weather);

		boolean hasRainAlert = false;
		for (WeatherAlert alert : alerts) {
			if (alert instanceof RainAlert) {
				hasRainAlert = true;
				break;
			}
		}

		if (!hasRainAlert && hourlyForecasts != null) {
			for (HourlyForecast hour : hourlyForecasts) {
				if (hour.getChanceOfRain() >= 60) {
					String hhmm = (hour.getTime() != null && hour.getTime().length() >= 16)
							? hour.getTime().substring(11, 16)
							: hour.getTime();
					alerts.add(new RainAlert(
							"Upcoming Rain Window",
							"MODERATE",
							"Rain chance rises to " + hour.getChanceOfRain() + "% around " + hhmm + ".",
							"Plan outdoor games earlier or reserve a backup indoor court."
					));
					break;
				}
			}
		}

		return alerts;
	}

	public String getHydrationAdvice(WeatherData weather) {
		if (weather == null) {
			return "Carry a refillable water bottle for every training session.";
		}
		if (weather.getTemperature() >= 32 || weather.getHumidity() >= 80) {
			return "Target 500-750 ml water per hour plus electrolytes; take cooling breaks.";
		}
		if (weather.getTemperature() >= 27) {
			return "Target 400-500 ml water per hour and wear light moisture-wicking gear.";
		}
		return "Target 300-400 ml water per hour; warm up well before starting.";
	}

	public String getActivitySummaryText(
			WeatherData weather,
			List<HourlyScore> scores,
			List<WeatherAlert> alerts) {
		StringBuilder sb = new StringBuilder();
		sb.append("========================================\n");
		sb.append(" SPORTWEATHER - PLAY TIME & SAFETY PLAN\n");
		sb.append("========================================\n");

		if (weather != null) {
			sb.append("Location   : ").append(weather.getLocation()).append("\n");
			sb.append("Local Time : ").append(weather.getLocalTime()).append("\n");
			sb.append(String.format(Locale.US, "Current    : %s, %.1f °C (Feels like %.1f °C)\n",
					weather.getCondition(), weather.getTemperature(), weather.getFeelsLike()));
			sb.append("Hydration  : ").append(getHydrationAdvice(weather)).append("\n");
		}

		HourlyScore best = findBestOutdoorSlot(scores);
		if (best != null) {
			sb.append("\nBest Time Slot:\n");
			sb.append("  ").append(best.toString()).append("\n");
			sb.append("  Note: ").append(best.getReason()).append("\n");
		}

		sb.append("\nHourly Suitability Breakdown:\n");
		if (scores == null || scores.isEmpty()) {
			sb.append("  No hourly data.\n");
		} else {
			for (HourlyScore s : scores) {
				HourlyForecast h = s.getForecast();
				sb.append(String.format(Locale.US,
						"  %s | %3d/100 %-11s | %.1f °C | Rain %3d%% | Wind %4.1f kph | %s\n",
						s.getDisplayTime(),
						s.getOutdoorScore(),
						"(" + s.getRating() + ")",
						h.getTemperature(),
						h.getChanceOfRain(),
						h.getWindSpeed(),
						s.getRecommendedMode()));
			}
		}

		sb.append("\nSafety Alerts:\n");
		if (alerts == null || alerts.isEmpty()) {
			sb.append("  No major weather hazards detected.\n");
		} else {
			for (WeatherAlert alert : alerts) {
				sb.append("  - ").append(alert.toString()).append("\n");
				sb.append("    ").append(alert.getMessage()).append("\n");
				sb.append("    Action: ").append(alert.getRecommendedAction()).append("\n");
			}
		}

		return sb.toString();
	}

	/**
	 * Provides realistic sample weather data for offline testing / demonstration
	 * when WEATHERAPI_KEY is not configured.
	 */
	public WeatherData createSampleWeather() {
		return new WeatherData(
				"Bangi (Sample Data)",
				"2026-12-21 15:00",
				"Partly cloudy",
				32.4,
				36.2,
				18.5,
				0.0,
				10.0,
				74,
				8.0
		);
	}

	public List<HourlyForecast> createSampleHourlyForecast() {
		List<HourlyForecast> list = new ArrayList<>();
		list.add(new HourlyForecast("2026-12-21 16:00", "Partly cloudy", 32.0, 17.0, 72, 20));
		list.add(new HourlyForecast("2026-12-21 17:00", "Patchy rain nearby", 29.8, 22.5, 78, 45));
		list.add(new HourlyForecast("2026-12-21 18:00", "Light rain shower", 27.6, 26.0, 86, 75));
		list.add(new HourlyForecast("2026-12-21 19:00", "Cloudy", 26.5, 14.0, 82, 25));
		list.add(new HourlyForecast("2026-12-21 20:00", "Clear evening", 25.8, 10.5, 76, 10));
		list.add(new HourlyForecast("2026-12-21 21:00", "Clear", 25.1, 9.0, 75, 5));
		return list;
	}
}
