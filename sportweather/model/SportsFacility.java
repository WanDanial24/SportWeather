package sportweather.model;

public class SportsFacility {

	private int facilityId;
	private String facilityName;
	private String sportType;
	private String location;
	private double rentalPricePerHour;
	private boolean available;

	public SportsFacility(
			int facilityId,
			String facilityName,
			String sportType,
			String location,
			double rentalPricePerHour,
			boolean available) {

		this.facilityId = facilityId;
		this.facilityName = facilityName;
		this.sportType = sportType;
		this.location = location;
		this.rentalPricePerHour = rentalPricePerHour;
		this.available = available;
	}

	// Getters
	public int getFacilityId() {
		return facilityId;
	}

	public String getFacilityName() {
		return facilityName;
	}

	public String getSportType() {
		return sportType;
	}

	public String getLocation() {
		return location;
	}

	public double getRentalPricePerHour() {
		return rentalPricePerHour;
	}

	public boolean isAvailable() {
		return available;
	}

	// Setters
	public void setFacilityName(String facilityName) {
		this.facilityName = facilityName;
	}

	public void setSportType(String sportType) {
		this.sportType = sportType;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public void setRentalPricePerHour(double rentalPricePerHour) {
		if (rentalPricePerHour >= 0) {
			this.rentalPricePerHour = rentalPricePerHour;
		}
	}

	public void setAvailable(boolean available) {
		this.available = available;
	}

	// Display facility information
	public void displayFacility() {

		System.out.println("Facility ID: " + facilityId);
		System.out.println("Facility Name: " + facilityName);
		System.out.println("Sport Type: " + sportType);
		System.out.println("Location: " + location);
		System.out.println(
				"Rental Price: RM " + rentalPricePerHour + " per hour"
				);
		System.out.println(
				"Availability: " + (available ? "Available" : "Not Available")
				);

		System.out.println("--------------------------------");
	}
}
