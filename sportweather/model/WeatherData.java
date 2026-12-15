
package sportweather.model;

public class WeatherData {

	private String location;
	private String localTime;
	private String condition;

	private double temperature;
	private double feelsLike;
	private double windSpeed;
	private double precipitation;
	private double visibility;

	private int humidity;
	private double uvIndex;

	public WeatherData(String location,
			String localTime,
			String condition,
			double temperature,
			double feelsLike,
			double windSpeed,
			double precipitation,
			double visibility,
			int humidity,
			double uvIndex) {

		this.location = location;
		this.localTime = localTime;
		this.condition = condition;
		this.temperature = temperature;
		this.feelsLike = feelsLike;
		this.windSpeed = windSpeed;
		this.precipitation = precipitation;
		this.visibility = visibility;
		this.humidity = humidity;
		this.uvIndex = uvIndex;
	}

	public String getLocation() {
		return location;
	}

	public String getLocalTime() {
		return localTime;
	}

	public String getCondition() {
		return condition;
	}

	public double getTemperature() {
		return temperature;
	}

	public double getFeelsLike() {
		return feelsLike;
	}

	public double getWindSpeed() {
		return windSpeed;
	}

	public double getPrecipitation() {
		return precipitation;
	}

	public double getVisibility() {
		return visibility;
	}

	public int getHumidity() {
		return humidity;
	}

	public double getUvIndex() {
		return uvIndex;
	}

	public void displayWeather() {

		System.out.println("===== CURRENT WEATHER =====");
		System.out.println("Location: " + location);
		System.out.println("Local Time: " + localTime);
		System.out.println("Condition: " + condition);
		System.out.println("Temperature: " + temperature + " C");
		System.out.println("Feels Like: " + feelsLike + " C");
		System.out.println("Wind Speed: " + windSpeed + " kph");
		System.out.println("Precipitation: " + precipitation + " mm");
		System.out.println("Visibility: " + visibility + " km");
		System.out.println("Humidity: " + humidity + "%");
		System.out.println("UV Index: " + uvIndex);

	}
}
