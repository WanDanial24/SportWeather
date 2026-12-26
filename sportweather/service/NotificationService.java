package sportweather.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import sportweather.model.Booking;
import sportweather.util.ServiceException;

/**
 * Booking reminders for the logged-in user, taken from My Bookings.
 * Only CONFIRMED bookings that have not ended yet are included.
 */
public class NotificationService {

	/** Bookings this many days away (or less) raise an alert. */
	public static final int REMINDER_DAYS = 7;

	/** Upcoming bookings of one user, nearest first. */
	public List<Booking> getUpcoming(String username) throws ServiceException {

		int userId = new UserService().getUserId(username);
		return filterUpcoming(new BookingService().getBookingsByUser(userId),
				LocalDateTime.now());
	}

	public static List<Booking> filterUpcoming(List<Booking> all, LocalDateTime now) {

		List<Booking> list = new ArrayList<>();

		for (Booking b : all) {
			if (b.isConfirmed()
					&& b.getBookingDate().atTime(b.getEndTime()).isAfter(now)) {
				list.add(b);
			}
		}

		list.sort(Comparator.comparing(
				(Booking b) -> b.getBookingDate().atTime(b.getStartTime())));
		return list;
	}

	/** Calendar days from today to the booking date (0 = today). */
	public static long daysLeft(Booking b, LocalDateTime now) {
		return ChronoUnit.DAYS.between(now.toLocalDate(), b.getBookingDate());
	}

	public static boolean needsAlert(Booking b, LocalDateTime now) {
		return daysLeft(b, now) <= REMINDER_DAYS;
	}

	/** Short reminder level shown beside each booking. */
	public static String reminderLabel(Booking b, LocalDateTime now) {

		long days = daysLeft(b, now);

		if (days <= 0) return "Today";
		if (days == 1) return "Tomorrow (1 day left)";
		if (days <= 3) return "Within 3 days (" + days + " days left)";
		if (days <= REMINDER_DAYS) return "Within a week (" + days + " days left)";
		return days + " days left";
	}

	/** Exact time until the booking starts, e.g. "2 days, 5 hours, 10 minutes". */
	public static String countdown(Booking b, LocalDateTime now) {

		LocalDateTime start = b.getBookingDate().atTime(b.getStartTime());

		if (!start.isAfter(now)) {
			return "Happening now";
		}

		// round up so that 30 seconds shows as 1 minute
		long minutes = (Duration.between(now, start).getSeconds() + 59) / 60;
		long days = minutes / (24 * 60);
		long hours = (minutes / 60) % 24;
		long mins = minutes % 60;

		List<String> parts = new ArrayList<>();
		if (days > 0) parts.add(plural(days, "day"));
		if (hours > 0) parts.add(plural(hours, "hour"));
		if (mins > 0) parts.add(plural(mins, "minute"));

		return "Starts in " + String.join(", ", parts);
	}

	private static String plural(long n, String word) {
		return n + " " + word + (n == 1 ? "" : "s");
	}
}
