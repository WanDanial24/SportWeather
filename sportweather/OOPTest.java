package sportweather;

import sportweather.model.SportsActivity;
import sportweather.model.IndoorSport;
import sportweather.model.OutdoorSport;

public class OOPTest {

    public static void main(String[] args) {

        // Create IndoorSport object
        SportsActivity activity1 = new IndoorSport(
            "Yoga",
            "Relaxing indoor exercise",
            45
        );

        // Create OutdoorSport object
        SportsActivity activity2 = new OutdoorSport(
            "Running",
            "Outdoor running exercise",
            30
        );

        // Polymorphism using parent class reference
        SportsActivity[] activities = {
            activity1,
            activity2
        };

        // Display all activities
        for (SportsActivity activity : activities) {

            System.out.println("========================");

            activity.displayActivity();

        }
    }
}
