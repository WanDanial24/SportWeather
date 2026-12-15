package sportweather.model;

public class SportsFacility {

	private int facilityId;
	private String facilityName;
	private String sportType;
	private String location;
	private double rentalPricePerHour;
	private boolean available;
	private String description;
	private String imagePath;

	// Constructor (6 parameters - backward compatible)
	public SportsFacility(
			int facilityId,
			String facilityName,
			String sportType,
			String location,
			double rentalPricePerHour,
			boolean available) {
		this(
				facilityId,
				facilityName,
				sportType,
				location,
				rentalPricePerHour,
				available,
				"Standard " + sportType + " facility located at " + location + ".",
				""
		);
	}

	// Overloaded constructor (8 parameters - with description and image)
	public SportsFacility(
			int facilityId,
			String facilityName,
			String sportType,
			String location,
			double rentalPricePerHour,
			boolean available,
			String description,
			String imagePath) {

		this.facilityId = facilityId;
		this.facilityName = facilityName;
		this.sportType = sportType;
		this.location = location;
		this.rentalPricePerHour = rentalPricePerHour >= 0 ? rentalPricePerHour : 0.0;
		this.available = available;
		this.description = (description != null && !description.trim().isEmpty())
				? description.trim()
				: "No description available.";
		this.imagePath = (imagePath != null) ? imagePath.trim() : "";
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

	public String getDescription() {
		return description;
	}

	public String getImagePath() {
		return imagePath;
	}

	// Setters
	public void setFacilityName(String facilityName) {
		if (facilityName != null && !facilityName.trim().isEmpty()) {
			this.facilityName = facilityName.trim();
		}
	}

	public void setSportType(String sportType) {
		if (sportType != null && !sportType.trim().isEmpty()) {
			this.sportType = sportType.trim();
		}
	}

	public void setLocation(String location) {
		if (location != null && !location.trim().isEmpty()) {
			this.location = location.trim();
		}
	}

	public void setRentalPricePerHour(double rentalPricePerHour) {
		if (rentalPricePerHour >= 0) {
			this.rentalPricePerHour = rentalPricePerHour;
		}
	}

	public void setAvailable(boolean available) {
		this.available = available;
	}

	public void setDescription(String description) {
		this.description = (description != null && !description.trim().isEmpty())
				? description.trim()
				: "No description available.";
	}

	public void setImagePath(String imagePath) {
		this.imagePath = (imagePath != null) ? imagePath.trim() : "";
	}

	// Display facility information
	public void displayFacility() {
		System.out.println("Facility ID: " + facilityId);
		System.out.println("Facility Name: " + facilityName);
		System.out.println("Sport Type: " + sportType);
		System.out.println("Location: " + location);
		System.out.println(String.format("Rental Price: RM %.2f per hour", rentalPricePerHour));
		System.out.println("Availability: " + (available ? "Available" : "Not Available"));
		System.out.println("Description: " + description);
		System.out.println("Image Path: " + imagePath);
		System.out.println("--------------------------------");
	}

	@Override
	public String toString() {
		return facilityName + " (" + sportType + " - RM " + String.format("%.2f", rentalPricePerHour) + "/hr)";
	}
}
