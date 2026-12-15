
package sportweather.model;

public class HourlyForecast {

	// Attributes
	private String time;
	private String condition;
	private double temperature;
	private double windSpeed;
	private int humidity;
	private int chanceOfRain;

	// Constructor
	public HourlyForecast(
			String time,
			String condition,
			double temperature,
			double windSpeed,
			int humidity,
			int chanceOfRain) {

		this.time = time;
		this.condition = condition;
		this.temperature = temperature;
		this.windSpeed = windSpeed;
		this.humidity = humidity;
		this.chanceOfRain = chanceOfRain;
	}

	// Getters
	public String getTime() {
		return time;
	}

	public String getCondition() {
		return condition;
	}

	public double getTemperature() {
		return temperature;
	}

	public double getWindSpeed() {
		return windSpeed;
	}

	public int getHumidity() {
		return humidity;
	}

	public int getChanceOfRain() {
		return chanceOfRain;
	}

}
