package sportweather.gui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import sportweather.model.Booking;
import sportweather.service.NotificationService;
import sportweather.util.UITheme;
import sportweather.util.VectorIcons;

/** Shows the nearest booking and all reminders for the logged-in user. */
public class NotificationDialog extends JDialog {

	private static final DateTimeFormatter DATE_FMT =
			DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH);
	private static final DateTimeFormatter TIME_FMT =
			DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

	public NotificationDialog(JFrame owner, String username, List<Booking> upcoming) {

		super(owner, "Notifications", true);

		LocalDateTime now = LocalDateTime.now();

		JPanel list = new JPanel();
		list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
		list.setBackground(UITheme.CANVAS);
		list.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

		if (upcoming.isEmpty()) {
			list.add(text("You have no upcoming bookings.", Font.PLAIN, 13, UITheme.INK_SECONDARY));
		} else {
			list.add(text("Nearest booking", Font.BOLD, 13, UITheme.INK));
			list.add(Box.createVerticalStrut(8));
			list.add(card(upcoming.get(0), now, true));
			list.add(Box.createVerticalStrut(18));
			list.add(text("Reminders (next " + NotificationService.REMINDER_DAYS + " days)",
					Font.BOLD, 13, UITheme.INK));
			list.add(Box.createVerticalStrut(8));

			int shown = 0;
			for (Booking b : upcoming) {
				if (NotificationService.needsAlert(b, now)) {
					list.add(card(b, now, false));
					list.add(Box.createVerticalStrut(8));
					shown++;
				}
			}
			if (shown == 0) {
				list.add(text("No bookings in the next week.", Font.PLAIN, 13, UITheme.INK_SECONDARY));
			}
		}

		// keeps the cards at the top when there are only a few
		JPanel holder = new JPanel(new BorderLayout());
		holder.setBackground(UITheme.CANVAS);
		holder.add(list, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(holder);
		UITheme.styleCanvasScrollPane(scroll);

		JButton openButton = UITheme.secondaryButton("Open My Bookings", VectorIcons.Type.BOOKINGS);
		openButton.addActionListener(e -> {
			dispose();
			new BookingFrame(username).setVisible(true);
		});
		JButton closeButton = UITheme.primaryButton("Close");
		closeButton.addActionListener(e -> dispose());

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
		buttons.setBackground(UITheme.SURFACE);
		buttons.add(openButton);
		buttons.add(closeButton);

		add(scroll, BorderLayout.CENTER);
		add(buttons, BorderLayout.SOUTH);

		setSize(460, 520);
		setLocationRelativeTo(owner);
	}

	private JPanel card(Booking b, LocalDateTime now, boolean nearest) {

		long days = NotificationService.daysLeft(b, now);
		Color color = days <= 1 ? UITheme.RISK_DARK
				: days <= 3 ? UITheme.WARN
				: days <= NotificationService.REMINDER_DAYS ? UITheme.ACCENT
				: UITheme.INK_SECONDARY;

		JPanel card = UITheme.createSurface(12,
				nearest ? UITheme.ACCENT_SOFT : UITheme.SURFACE,
				UITheme.HAIRLINE, new Insets(12, 14, 12, 14));
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);

		card.add(text(NotificationService.reminderLabel(b, now), Font.BOLD, 12, color));
		card.add(Box.createVerticalStrut(4));
		card.add(text(b.getFacilityName(), Font.BOLD, 14, UITheme.INK));
		card.add(text(b.getBookingDate().format(DATE_FMT) + ", "
				+ b.getStartTime().format(TIME_FMT) + " to "
				+ b.getEndTime().format(TIME_FMT), Font.PLAIN, 12, UITheme.INK_SECONDARY));
		if (nearest) {
			card.add(Box.createVerticalStrut(4));
			card.add(text(NotificationService.countdown(b, now), Font.BOLD, 12, UITheme.INK));
		}

		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
		return card;
	}

	private JLabel text(String value, int style, int size, Color color) {
		JLabel label = new JLabel(value);
		label.setFont(UITheme.font(style, size));
		label.setForeground(color);
		label.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 14));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		return label;
	}
}
