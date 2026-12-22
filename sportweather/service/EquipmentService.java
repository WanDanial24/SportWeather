package sportweather.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import sportweather.model.SportsEquipment;

/**
 * Shared service for managing SportsEquipment data (CRUD + Search & Filtering).
 */
public class EquipmentService {

	private static final ArrayList<SportsEquipment> equipmentList = new ArrayList<>();
	private static int nextId = 1;
	private static boolean initialized = false;

	public EquipmentService() {
		initializeDefaultData();
	}

	private static void initializeDefaultData() {
		if (initialized) {
			return;
		}
		initialized = true;

		// Badminton (matching SportWeather documentation examples)
		addDefault(
				"Badminton Racket",
				"Badminton",
				"Sports Gear",
				"Lightweight carbon-fiber racket designed for hitting shuttlecocks with precision and speed.",
				"sportweather/images/equipment/badminton_racket.png"
		);

		addDefault(
				"Shuttlecock",
				"Badminton",
				"Sports Gear",
				"Durable feather and nylon shuttlecocks for indoor badminton games and training.",
				"sportweather/images/equipment/shuttlecock.png"
		);

		addDefault(
				"Sports Shoes",
				"Badminton",
				"Footwear",
				"Non-marking indoor court shoes providing grip and ankle support for fast court movement.",
				"sportweather/images/equipment/sports_shoes.png"
		);

		addDefault(
				"Sportswear",
				"Badminton",
				"Apparel",
				"Breathable quick-dry jersey and shorts suitable for comfortable sports clothing.",
				"sportweather/images/equipment/sportswear.png"
		);

		// Futsal
		addDefault(
				"Futsal Ball (Size 4)",
				"Futsal",
				"Sports Gear",
				"Low-bounce size 4 futsal ball engineered for indoor and covered turf control.",
				"sportweather/images/equipment/futsal_ball.png"
		);

		addDefault(
				"Shin Guards",
				"Futsal",
				"Protective Gear",
				"Lightweight impact-resistant shin guards to protect lower legs during matches.",
				"sportweather/images/equipment/shin_guards.png"
		);

		// Tennis
		addDefault(
				"Tennis Racket & Balls",
				"Tennis",
				"Sports Gear",
				"Standard graphite tennis racket paired with pressurized hard-court tennis balls.",
				"sportweather/images/equipment/tennis_racket.png"
		);

		// Swimming
		addDefault(
				"Swimming Goggles",
				"Swimming",
				"Accessories",
				"Anti-fog UV-protected swimming goggles for clear underwater visibility.",
				"sportweather/images/equipment/swimming_goggles.png"
		);

		// Jogging
		addDefault(
				"Running Shoes",
				"Jogging",
				"Footwear",
				"Cushioned running shoes built for shock absorption on outdoor tracks and roads.",
				"sportweather/images/equipment/running_shoes.png"
		);

		// Basketball
		addDefault(
				"Basketball (Size 7)",
				"Basketball",
				"Sports Gear",
				"Official size 7 composite leather basketball suitable for indoor hardwood courts.",
				"sportweather/images/equipment/basketball.png"
		);

		// Cycling
		addDefault(
				"Cycling Helmet",
				"Cycling",
				"Protective Gear",
				"Ventilated safety helmet with adjustable straps for safe outdoor road cycling.",
				"sportweather/images/equipment/cycling_helmet.png"
		);
	}

	private static void addDefault(
			String name,
			String sportCategory,
			String equipmentType,
			String description,
			String imagePath) {
		equipmentList.add(new SportsEquipment(
				nextId++, name, sportCategory, equipmentType, description, imagePath
		));
	}

	public static List<SportsEquipment> getAllEquipment() {
		initializeDefaultData();
		return new ArrayList<>(equipmentList);
	}

	public static SportsEquipment getEquipmentById(int equipmentId) {
		initializeDefaultData();
		for (SportsEquipment item : equipmentList) {
			if (item.getEquipmentId() == equipmentId) {
				return item;
			}
		}
		return null;
	}

	public static List<SportsEquipment> searchEquipment(
			String keyword,
			String sportCategory,
			String equipmentType) {
		initializeDefaultData();
		String query = (keyword == null) ? "" : keyword.trim().toLowerCase();
		String category = (sportCategory == null) ? "All" : sportCategory.trim();
		String type = (equipmentType == null) ? "All" : equipmentType.trim();

		List<SportsEquipment> results = new ArrayList<>();
		for (SportsEquipment item : equipmentList) {
			boolean matchesCategory = category.equalsIgnoreCase("All")
					|| category.isEmpty()
					|| item.getSportCategory().equalsIgnoreCase(category);

			boolean matchesType = type.equalsIgnoreCase("All")
					|| type.isEmpty()
					|| item.getEquipmentType().equalsIgnoreCase(type);

			boolean matchesKeyword = query.isEmpty()
					|| item.getEquipmentName().toLowerCase().contains(query)
					|| item.getSportCategory().toLowerCase().contains(query)
					|| item.getEquipmentType().toLowerCase().contains(query)
					|| item.getDescription().toLowerCase().contains(query);

			if (matchesCategory && matchesType && matchesKeyword) {
				results.add(item);
			}
		}
		return results;
	}

	public static List<String> getSportCategories() {
		initializeDefaultData();
		Set<String> categories = new LinkedHashSet<>();
		categories.add("All");
		for (SportsEquipment item : equipmentList) {
			categories.add(item.getSportCategory());
		}
		return new ArrayList<>(categories);
	}

	public static List<String> getEquipmentTypes() {
		initializeDefaultData();
		Set<String> types = new LinkedHashSet<>();
		types.add("All");
		for (SportsEquipment item : equipmentList) {
			types.add(item.getEquipmentType());
		}
		return new ArrayList<>(types);
	}

	public static SportsEquipment addEquipment(
			String equipmentName,
			String sportCategory,
			String equipmentType,
			String description,
			String imagePath) {
		initializeDefaultData();
		SportsEquipment item = new SportsEquipment(
				nextId++, equipmentName, sportCategory, equipmentType, description, imagePath
		);
		equipmentList.add(item);
		return item;
	}

	public static boolean updateEquipment(
			int equipmentId,
			String equipmentName,
			String sportCategory,
			String equipmentType,
			String description,
			String imagePath) {
		SportsEquipment existing = getEquipmentById(equipmentId);
		if (existing == null) {
			return false;
		}
		existing.setEquipmentName(equipmentName);
		existing.setSportCategory(sportCategory);
		existing.setEquipmentType(equipmentType);
		existing.setDescription(description);
		existing.setImagePath(imagePath);
		return true;
	}

	public static boolean deleteEquipment(int equipmentId) {
		initializeDefaultData();
		for (int i = 0; i < equipmentList.size(); i++) {
			if (equipmentList.get(i).getEquipmentId() == equipmentId) {
				equipmentList.remove(i);
				return true;
			}
		}
		return false;
	}
}
