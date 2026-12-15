package sportweather;

import sportweather.model.WeatherData;
import sportweather.service.WeatherService;

public class WeatherTest {

    public static void main(String[] args) {

        try {

            WeatherService weatherService =
                new WeatherService();

            System.out.println("Getting weather data...");
            System.out.println();

            WeatherData weather =
                weatherService.getWeather("Bangi, Selangor");

            weather.displayWeather();

        } catch (Exception e) {

            System.out.println("Unable to get weather data.");

            e.printStackTrace();

        }
    }
}
