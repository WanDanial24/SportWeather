package sportweather.model;

public class SportsEquipment {

	private int equipmentId;
	private String equipmentName;
	private String sportCategory;
	private String equipmentType;
	private String description;
	private String imagePath;

	public SportsEquipment(
			int equipmentId,
			String equipmentName,
			String sportCategory,
			String equipmentType,
			String description,
			String imagePath) {

		this.equipmentId = equipmentId;
		this.equipmentName = equipmentName;
		this.sportCategory = sportCategory;
		this.equipmentType = equipmentType;
		this.description = (description != null && !description.trim().isEmpty())
				? description.trim()
				: "No description available.";
		this.imagePath = (imagePath != null) ? imagePath.trim() : "";
	}

	// Overloaded constructor without imagePath
	public SportsEquipment(
			int equipmentId,
			String equipmentName,
			String sportCategory,
			String equipmentType,
			String description) {
		this(equipmentId, equipmentName, sportCategory, equipmentType, description, "");
	}

	// Getters
	public int getEquipmentId() {
		return equipmentId;
	}

	public String getEquipmentName() {
		return equipmentName;
	}

	public String getSportCategory() {
		return sportCategory;
	}

	public String getEquipmentType() {
		return equipmentType;
	}

	public String getDescription() {
		return description;
	}

	public String getImagePath() {
		return imagePath;
	}

	// Setters
	public void setEquipmentName(String equipmentName) {
		if (equipmentName != null && !equipmentName.trim().isEmpty()) {
			this.equipmentName = equipmentName.trim();
		}
	}

	public void setSportCategory(String sportCategory) {
		if (sportCategory != null && !sportCategory.trim().isEmpty()) {
			this.sportCategory = sportCategory.trim();
		}
	}

	public void setEquipmentType(String equipmentType) {
		if (equipmentType != null && !equipmentType.trim().isEmpty()) {
			this.equipmentType = equipmentType.trim();
		}
	}

	public void setDescription(String description) {
		this.description = (description != null && !description.trim().isEmpty())
				? description.trim()
				: "No description available.";
	}

	public void setImagePath(String imagePath) {
		this.imagePath = (imagePath != null) ? imagePath.trim() : "";
	}

	public void displayEquipment() {
		System.out.println("Equipment ID: " + equipmentId);
		System.out.println("Equipment Name: " + equipmentName);
		System.out.println("Sport Category: " + sportCategory);
		System.out.println("Equipment Type: " + equipmentType);
		System.out.println("Description: " + description);
		System.out.println("Image Path: " + imagePath);
		System.out.println("--------------------------------");
	}

	@Override
	public String toString() {
		return equipmentName + " (" + sportCategory + " - " + equipmentType + ")";
	}
}
