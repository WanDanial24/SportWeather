package sportweather.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import sportweather.model.SportsFacility;

/**
 * Shared service for managing SportsFacility data (CRUD + Search).
 * Also provides static accessors so My Bookings can read facility data directly.
 */
public class FacilityService {

	private static final ArrayList<SportsFacility> facilities = new ArrayList<>();
	private static int nextId = 1;
	private static boolean initialized = false;

	public FacilityService() {
		initializeDefaultData();
	}

	private static void initializeDefaultData() {
		if (initialized) {
			return;
		}
		initialized = true;

		addDefault(
				"Badminton Court A",
				"Badminton",
				"Bangi, Selangor",
				20.00,
				true,
				"Indoor air-conditioned badminton court with rubberized flooring, bright LED lighting, and spectator seating.",
				"sportweather/images/facilities/badminton_court.png"
		);

		addDefault(
				"Futsal Court B",
				"Futsal",
				"Kajang, Selangor",
				80.00,
				true,
				"Covered artificial turf futsal pitch suitable for 5-a-side matches with floodlights and locker rooms.",
				"sportweather/images/facilities/futsal_court.png"
		);

		addDefault(
				"Tennis Court C",
				"Tennis",
				"Bangi, Selangor",
				30.00,
				false,
				"Outdoor hard-surface tennis court with regulation nets and perimeter fencing. Best for dry weather.",
				"sportweather/images/facilities/tennis_court.png"
		);

		addDefault(
				"UKM Aquatic Swimming Pool",
				"Swimming",
				"UKM Bangi, Selangor",
				15.00,
				true,
				"Olympic-sized 8-lane swimming pool with clean filtered water, lifeguard on duty, and shower facilities.",
				"sportweather/images/facilities/swimming_pool.png"
		);

		addDefault(
				"Indoor Basketball Arena",
				"Basketball",
				"Putrajaya",
				60.00,
				true,
				"Full-size hardwood indoor basketball court with electronic scoreboard and adjustable hoops.",
				"sportweather/images/facilities/basketball_court.png"
		);

		addDefault(
				"Taman Tasik Jogging Track",
				"Jogging",
				"Bangi, Selangor",
				0.00,
				true,
				"Scenic 2.5km rubberized outdoor jogging track surrounded by trees and lakeside views. Free public access.",
				"sportweather/images/facilities/jogging_track.png"
		);

		addDefault(
				"SportWeather Fitness Gym",
				"Gym",
				"Bandar Baru Bangi, Selangor",
				12.00,
				true,
				"Fully equipped indoor gym with treadmills, dumbbells, squat racks, and air conditioning for rainy days.",
				"sportweather/images/facilities/fitness_gym.png"
		);
	}

	private static void addDefault(
			String name,
			String sportType,
			String location,
			double price,
			boolean available,
			String description,
			String imagePath) {
		facilities.add(new SportsFacility(
				nextId++, name, sportType, location, price, available, description, imagePath
		));
	}

	// Read all facilities (shared for Booking integration)
	public static List<SportsFacility> getAllFacilities() {
		initializeDefaultData();
		return new ArrayList<>(facilities);
	}

	// Read only available facilities (useful for BookingFrame dropdown)
	public static List<SportsFacility> getAvailableFacilities() {
		initializeDefaultData();
		List<SportsFacility> result = new ArrayList<>();
		for (SportsFacility facility : facilities) {
			if (facility.isAvailable()) {
				result.add(facility);
			}
		}
		return result;
	}

	// Find facility by ID
	public static SportsFacility getFacilityById(int facilityId) {
		initializeDefaultData();
		for (SportsFacility facility : facilities) {
			if (facility.getFacilityId() == facilityId) {
				return facility;
			}
		}
		return null;
	}

	// Find facility by Name
	public static SportsFacility getFacilityByName(String facilityName) {
		initializeDefaultData();
		if (facilityName == null) {
			return null;
		}
		for (SportsFacility facility : facilities) {
			if (facility.getFacilityName().equalsIgnoreCase(facilityName.trim())) {
				return facility;
			}
		}
		return null;
	}

	// Search facilities by keyword and/or sport category
	public static List<SportsFacility> searchFacilities(String keyword, String sportCategory) {
		initializeDefaultData();
		String query = (keyword == null) ? "" : keyword.trim().toLowerCase();
		String category = (sportCategory == null) ? "All" : sportCategory.trim();

		List<SportsFacility> results = new ArrayList<>();
		for (SportsFacility facility : facilities) {
			boolean matchesCategory = category.equalsIgnoreCase("All")
					|| category.isEmpty()
					|| facility.getSportType().equalsIgnoreCase(category);

			boolean matchesKeyword = query.isEmpty()
					|| facility.getFacilityName().toLowerCase().contains(query)
					|| facility.getSportType().toLowerCase().contains(query)
					|| facility.getLocation().toLowerCase().contains(query)
					|| facility.getDescription().toLowerCase().contains(query);

			if (matchesCategory && matchesKeyword) {
				results.add(facility);
			}
		}
		return results;
	}

	// Get distinct sport types for filter dropdown
	public static List<String> getSportCategories() {
		initializeDefaultData();
		Set<String> categories = new LinkedHashSet<>();
		categories.add("All");
		for (SportsFacility facility : facilities) {
			categories.add(facility.getSportType());
		}
		return new ArrayList<>(categories);
	}

	// Create
	public static SportsFacility addFacility(
			String facilityName,
			String sportType,
			String location,
			double rentalPricePerHour,
			boolean available,
			String description,
			String imagePath) {
		initializeDefaultData();
		SportsFacility facility = new SportsFacility(
				nextId++,
				facilityName,
				sportType,
				location,
				rentalPricePerHour,
				available,
				description,
				imagePath
		);
		facilities.add(facility);
		return facility;
	}

	// Update
	public static boolean updateFacility(
			int facilityId,
			String facilityName,
			String sportType,
			String location,
			double rentalPricePerHour,
			boolean available,
			String description,
			String imagePath) {
		SportsFacility existing = getFacilityById(facilityId);
		if (existing == null) {
			return false;
		}
		existing.setFacilityName(facilityName);
		existing.setSportType(sportType);
		existing.setLocation(location);
		existing.setRentalPricePerHour(rentalPricePerHour);
		existing.setAvailable(available);
		existing.setDescription(description);
		existing.setImagePath(imagePath);
		return true;
	}

	// Delete
	public static boolean deleteFacility(int facilityId) {
		initializeDefaultData();
		for (int i = 0; i < facilities.size(); i++) {
			if (facilities.get(i).getFacilityId() == facilityId) {
				facilities.remove(i);
				return true;
			}
		}
		return false;
	}
}
