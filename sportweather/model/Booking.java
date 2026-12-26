package sportweather.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

public class Booking {

	private int bookingId;
	private int userId;
	private int facilityId;
	private String facilityName;
	private LocalDate bookingDate;
	private LocalTime startTime;
	private LocalTime endTime;
	private double totalPrice;
	private String status;

	public Booking(int bookingId, int userId, int facilityId,
			String facilityName, LocalDate bookingDate,
			LocalTime startTime, LocalTime endTime,
			double totalPrice, String status) {

		this.bookingId = bookingId;
		this.userId = userId;
		this.facilityId = facilityId;
		this.facilityName = facilityName;
		this.bookingDate = bookingDate;
		this.startTime = startTime;
		this.endTime = endTime;
		this.totalPrice = totalPrice;
		this.status = status;
	}

	// Getters
	public int getBookingId() { return bookingId; }
	public int getUserId() { return userId; }
	public int getFacilityId() { return facilityId; }
	public String getFacilityName() { return facilityName; }
	public LocalDate getBookingDate() { return bookingDate; }
	public LocalTime getStartTime() { return startTime; }
	public LocalTime getEndTime() { return endTime; }
	public double getTotalPrice() { return totalPrice; }
	public String getStatus() { return status; }

	// Setters
	public void setFacilityId(int facilityId) { this.facilityId = facilityId; }
	public void setFacilityName(String facilityName) { this.facilityName = facilityName; }
	public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
	public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
	public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
	public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
	public void setStatus(String status) { this.status = status; }

	// Display helpers
	public String getBookingCode() {
		return String.format("BK%04d", bookingId);
	}

	public double getDurationHours() {
		return Duration.between(startTime, endTime).toMinutes() / 60.0;
	}

	public boolean isConfirmed() {
		return "CONFIRMED".equals(status);
	}
}
