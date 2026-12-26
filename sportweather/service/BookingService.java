package sportweather.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import sportweather.model.Booking;
import sportweather.model.SportsFacility;
import sportweather.util.FileStore;
import sportweather.util.ServiceException;

/**
 * My Bookings logic (Create / Read / Update / Cancel / Delete).
 * Facilities come from the shared FacilityService (Sports Facilities module).
 * Bookings are saved in data/bookings.txt
 * (id|userId|facilityId|facilityName|date|start|end|totalPrice|status).
 */
public class BookingService {

	private static final String FILE = "bookings.txt";

	// =========================================
	// FILE <-> OBJECT
	// =========================================

	private List<Booking> load() throws ServiceException {

		List<Booking> list = new ArrayList<>();

		for (String line : FileStore.read(FILE, new ArrayList<String>())) {

			String[] p = line.split("\\|");
			if (p.length < 9) {
				continue;
			}

			list.add(new Booking(
					Integer.parseInt(p[0]),
					Integer.parseInt(p[1]),
					Integer.parseInt(p[2]),
					p[3],
					LocalDate.parse(p[4]),
					LocalTime.parse(p[5]),
					LocalTime.parse(p[6]),
					Double.parseDouble(p[7]),
					p[8]));
		}

		return list;
	}

	private void save(List<Booking> list) throws ServiceException {

		List<String> lines = new ArrayList<>();

		for (Booking b : list) {
			lines.add(b.getBookingId() + "|" + b.getUserId() + "|"
					+ b.getFacilityId() + "|"
					+ FileStore.clean(b.getFacilityName()) + "|"
					+ b.getBookingDate() + "|"
					+ b.getStartTime() + "|" + b.getEndTime() + "|"
					+ String.format(java.util.Locale.ROOT, "%.2f",
							b.getTotalPrice())
					+ "|" + b.getStatus());
		}

		FileStore.write(FILE, lines);
	}

	// =========================================
	// FACILITIES (shared with Sports Facilities module)
	// =========================================

	public List<SportsFacility> getAvailableFacilities() {

		List<SportsFacility> list = FacilityService.getAvailableFacilities();

		Collections.sort(list, new Comparator<SportsFacility>() {
			@Override
			public int compare(SportsFacility a, SportsFacility b) {
				return a.getFacilityName()
						.compareToIgnoreCase(b.getFacilityName());
			}
		});

		return list;
	}

	// =========================================
	// CHECK SLOT AVAILABILITY (no double booking)
	// excludeBookingId = 0 when creating a new booking
	// =========================================

	public boolean isSlotAvailable(SportsFacility facility, LocalDate date,
			LocalTime start, LocalTime end, int excludeBookingId)
					throws ServiceException {

		return isSlotAvailable(load(), facility, date, start, end,
				excludeBookingId);
	}

	private boolean isSlotAvailable(List<Booking> all,
			SportsFacility facility, LocalDate date, LocalTime start,
			LocalTime end, int excludeBookingId) {

		// Two time ranges overlap when: newStart < oldEnd AND newEnd > oldStart
		for (Booking b : all) {
			if (b.getFacilityId() == facility.getFacilityId()
					&& b.getFacilityName().equals(facility.getFacilityName())
					&& b.getBookingDate().equals(date)
					&& b.isConfirmed()
					&& b.getBookingId() != excludeBookingId
					&& start.isBefore(b.getEndTime())
					&& end.isAfter(b.getStartTime())) {
				return false;
			}
		}

		return true;
	}

	// =========================================
	// PRICE
	// =========================================

	public double calculatePrice(double pricePerHour,
			LocalTime start, LocalTime end) {

		double hours = Duration.between(start, end).toMinutes() / 60.0;
		return Math.round(hours * pricePerHour * 100.0) / 100.0;
	}

	// =========================================
	// CREATE
	// =========================================

	/** Returns the new booking ID. Throws if invalid or slot is taken. */
	public synchronized int createBooking(int userId, SportsFacility facility,
			LocalDate date, LocalTime start, LocalTime end)
					throws ServiceException {

		validate(date, start, end);

		List<Booking> all = load();

		if (!isSlotAvailable(all, facility, date, start, end, 0)) {
			throw new ServiceException(
					"This slot is already booked. "
					+ "Please choose another time.");
		}

		int maxId = 0;
		for (Booking b : all) {
			maxId = Math.max(maxId, b.getBookingId());
		}
		int newId = maxId + 1;

		all.add(new Booking(newId, userId, facility.getFacilityId(),
				facility.getFacilityName(), date, start, end,
				calculatePrice(facility.getRentalPricePerHour(), start, end),
				"CONFIRMED"));

		save(all);
		return newId;
	}

	// =========================================
	// READ (booking history of one user)
	// =========================================

	public List<Booking> getBookingsByUser(int userId)
			throws ServiceException {

		List<Booking> list = new ArrayList<>();

		for (Booking b : load()) {
			if (b.getUserId() == userId) {
				list.add(b);
			}
		}

		// newest first
		Collections.sort(list, new Comparator<Booking>() {
			@Override
			public int compare(Booking a, Booking b) {
				int c = b.getBookingDate().compareTo(a.getBookingDate());
				return (c != 0) ? c : b.getStartTime().compareTo(a.getStartTime());
			}
		});

		return list;
	}

	// =========================================
	// UPDATE (reschedule / change facility)
	// =========================================

	public synchronized void updateBooking(int bookingId, int userId,
			SportsFacility facility, LocalDate date,
			LocalTime start, LocalTime end) throws ServiceException {

		validate(date, start, end);

		List<Booking> all = load();

		if (!isSlotAvailable(all, facility, date, start, end, bookingId)) {
			throw new ServiceException(
					"This slot is already booked. "
					+ "Please choose another time.");
		}

		for (Booking b : all) {
			if (b.getBookingId() == bookingId && b.getUserId() == userId
					&& b.isConfirmed()) {

				b.setFacilityId(facility.getFacilityId());
				b.setFacilityName(facility.getFacilityName());
				b.setBookingDate(date);
				b.setStartTime(start);
				b.setEndTime(end);
				b.setTotalPrice(calculatePrice(
						facility.getRentalPricePerHour(), start, end));

				save(all);
				return;
			}
		}

		throw new ServiceException("Booking not found or already cancelled.");
	}

	// =========================================
	// CANCEL (status -> CANCELLED, frees the slot)
	// =========================================

	public synchronized void cancelBooking(int bookingId, int userId)
			throws ServiceException {

		List<Booking> all = load();

		for (Booking b : all) {
			if (b.getBookingId() == bookingId && b.getUserId() == userId
					&& b.isConfirmed()) {

				b.setStatus("CANCELLED");
				save(all);
				return;
			}
		}

		throw new ServiceException("Booking not found or already cancelled.");
	}

	// =========================================
	// DELETE (remove record permanently)
	// =========================================

	public synchronized void deleteBooking(int bookingId, int userId)
			throws ServiceException {

		List<Booking> all = load();

		for (int i = 0; i < all.size(); i++) {
			Booking b = all.get(i);
			if (b.getBookingId() == bookingId && b.getUserId() == userId) {
				all.remove(i);
				save(all);
				return;
			}
		}

		throw new ServiceException("Booking not found.");
	}

	// =========================================
	// VALIDATION
	// =========================================

	private void validate(LocalDate date, LocalTime start, LocalTime end)
			throws ServiceException {

		if (date == null || start == null || end == null) {
			throw new ServiceException("Please fill in date and time.");
		}

		if (!end.isAfter(start)) {
			throw new ServiceException(
					"End time must be later than start time.");
		}

		if (date.isBefore(LocalDate.now())) {
			throw new ServiceException("Booking date cannot be in the past.");
		}

		if (date.equals(LocalDate.now()) && start.isBefore(LocalTime.now())) {
			throw new ServiceException("Start time has already passed.");
		}
	}
}
