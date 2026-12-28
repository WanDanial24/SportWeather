package sportweather.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import sportweather.model.Booking;
import sportweather.model.SportsFacility;
import sportweather.service.BookingService;
import sportweather.service.UserService;
import sportweather.util.ServiceException;
import sportweather.util.UITheme;
import sportweather.util.VectorIcons;

/**
 * Function 5 - My Bookings (Create / Read / Update / Cancel / Delete).
 * Reserve a facility, check for conflicts and track booking history.
 */
public class BookingFrame extends JFrame {

	private static final DateTimeFormatter DATE_FMT =
			DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter TIME_FMT =
			DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

	private final String username;
	private int userId = -1;

	private final BookingService bookingService = new BookingService();
	private List<SportsFacility> facilities = new ArrayList<>();
	private List<Booking> bookings = new ArrayList<>();
	private Booking selectedBooking = null;

	// Form
	private JComboBox<String> facilityBox;
	private JSpinner dateSpinner;
	private JComboBox<String> startBox;
	private JComboBox<String> endBox;
	private JLabel durationLabel;
	private JLabel priceLabel;
	private JLabel modeLabel;

	// Table
	private JTable table;
	private DefaultTableModel tableModel;
	private JLabel countLabel;

	// Buttons
	private JButton checkButton, confirmButton, updateButton, clearButton;
	private JButton cancelButton, deleteButton;

	private boolean loadingForm = false;

	public BookingFrame(String username) {

		this.username = username;

		setTitle("SportWeather - My Bookings");
		UITheme.applyAppIcon(this);
		setSize(1240, 690);
		setMinimumSize(new Dimension(1100, 620));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.CANVAS);

		// Top bar
		JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		topActions.setOpaque(false);
		JLabel userLbl = new JLabel("Signed in as " + username);
		userLbl.setFont(UITheme.font(Font.PLAIN, 12));
		userLbl.setForeground(UITheme.INK_MUTED);
		JButton refreshButton = UITheme.secondaryButton("Refresh", VectorIcons.Type.REFRESH);
		JButton backButton = UITheme.ghostButton("Back", VectorIcons.Type.ARROW_LEFT);
		topActions.add(userLbl);
		topActions.add(refreshButton);
		topActions.add(backButton);
		root.add(UITheme.createTopBar("My Bookings", VectorIcons.Type.BOOKINGS, topActions),
				BorderLayout.NORTH);

		// Workspace: form (west) + history table (center)
		JPanel workspace = new JPanel(new BorderLayout(16, 0));
		workspace.setBackground(UITheme.CANVAS);
		workspace.setBorder(BorderFactory.createEmptyBorder(20, 22, 22, 22));
		workspace.add(buildFormCard(), BorderLayout.WEST);
		workspace.add(buildTableCard(), BorderLayout.CENTER);
		root.add(workspace, BorderLayout.CENTER);

		add(root);

		refreshButton.addActionListener(e -> {
			reloadFacilities();
			loadBookings();
		});
		backButton.addActionListener(e -> dispose());

		initData();
	}

	// =========================================
	// UI
	// =========================================

	private JPanel buildFormCard() {

		JPanel card = UITheme.createCard(new Insets(18, 18, 18, 18));
		card.setLayout(new BorderLayout());
		card.setPreferredSize(new Dimension(320, 0));

		JPanel form = new JPanel();
		form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
		form.setOpaque(false);

		JLabel meta = UITheme.createMetaLabel("Make / edit booking");
		meta.setAlignmentX(Component.LEFT_ALIGNMENT);
		form.add(meta);
		form.add(Box.createVerticalStrut(4));

		modeLabel = new JLabel("New booking");
		modeLabel.setFont(UITheme.font(Font.BOLD, 13));
		modeLabel.setForeground(UITheme.ACCENT);
		modeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		form.add(modeLabel);
		form.add(Box.createVerticalStrut(14));

		// Facility
		facilityBox = new JComboBox<>();
		UITheme.styleComboBox(facilityBox);
		facilityBox.addActionListener(e -> updatePrice());
		addField(form, "Facility", facilityBox);

		// Date
		dateSpinner = new JSpinner(new SpinnerDateModel(
				new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
		JSpinner.DateEditor editor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
		editor.getTextField().setFont(UITheme.font(Font.PLAIN, 13));
		editor.getTextField().setForeground(UITheme.INK);
		dateSpinner.setEditor(editor);
		dateSpinner.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_INPUT, 1));
		addField(form, "Booking date", dateSpinner);

		// Start / End side by side
		startBox = new JComboBox<>(buildTimeSlots());
		endBox = new JComboBox<>(buildTimeSlots());
		UITheme.styleComboBox(startBox);
		UITheme.styleComboBox(endBox);
		startBox.setSelectedIndex(4);   // 10:00 AM
		endBox.setSelectedIndex(6);     // 11:00 AM
		startBox.addActionListener(e -> updatePrice());
		endBox.addActionListener(e -> updatePrice());

		JPanel timeRow = new JPanel(new GridLayout(1, 2, 10, 0));
		timeRow.setOpaque(false);
		timeRow.add(wrapField("Start time", startBox));
		timeRow.add(wrapField("End time", endBox));
		timeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		timeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
		form.add(timeRow);
		form.add(Box.createVerticalStrut(12));

		// Summary tile
		JPanel summary = UITheme.createSubtleTile(new Insets(10, 14, 10, 14));
		summary.setLayout(new GridLayout(1, 2, 10, 0));
		summary.setAlignmentX(Component.LEFT_ALIGNMENT);
		summary.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

		durationLabel = new JLabel("-");
		durationLabel.setFont(UITheme.font(Font.BOLD, 16));
		durationLabel.setForeground(UITheme.INK);
		priceLabel = new JLabel("RM 0.00");
		priceLabel.setFont(UITheme.font(Font.BOLD, 16));
		priceLabel.setForeground(UITheme.ACCENT);

		summary.add(summaryCell("DURATION", durationLabel));
		summary.add(summaryCell("TOTAL PRICE", priceLabel));
		form.add(summary);
		form.add(Box.createVerticalStrut(16));

		// Buttons
		confirmButton = UITheme.primaryButton("Confirm Booking", VectorIcons.Type.CHECK_CIRCLE);
		confirmButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		confirmButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		form.add(confirmButton);
		form.add(Box.createVerticalStrut(8));

		checkButton = UITheme.secondaryButton("Check Slot", VectorIcons.Type.SEARCH);
		updateButton = UITheme.secondaryButton("Update", VectorIcons.Type.EDIT);
		JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
		btnRow.setOpaque(false);
		btnRow.add(checkButton);
		btnRow.add(updateButton);
		btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
		form.add(btnRow);
		form.add(Box.createVerticalStrut(8));

		clearButton = UITheme.ghostButton("Clear form", null);
		clearButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		clearButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
		form.add(clearButton);

		checkButton.addActionListener(e -> checkAvailability());
		confirmButton.addActionListener(e -> confirmBooking());
		updateButton.addActionListener(e -> updateBooking());
		clearButton.addActionListener(e -> clearForm());

		card.add(form, BorderLayout.NORTH);
		return card;
	}

	private void addField(JPanel form, String label, JComponent comp) {
		JPanel p = wrapField(label, comp);
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
		form.add(p);
		form.add(Box.createVerticalStrut(12));
	}

	private JPanel wrapField(String label, JComponent comp) {
		JPanel p = new JPanel(new BorderLayout(0, 6));
		p.setOpaque(false);
		JLabel l = new JLabel(label);
		l.setFont(UITheme.font(Font.BOLD, 12));
		l.setForeground(UITheme.INK);
		comp.setPreferredSize(new Dimension(100, 36));
		p.add(l, BorderLayout.NORTH);
		p.add(comp, BorderLayout.CENTER);
		return p;
	}

	private JPanel summaryCell(String caption, JLabel value) {
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setOpaque(false);
		JLabel c = UITheme.createMetaLabel(caption);
		c.setAlignmentX(Component.LEFT_ALIGNMENT);
		value.setAlignmentX(Component.LEFT_ALIGNMENT);
		p.add(c);
		p.add(Box.createVerticalStrut(4));
		p.add(value);
		return p;
	}

	private JPanel buildTableCard() {

		JPanel card = UITheme.createCard(new Insets(14, 16, 14, 16));
		card.setLayout(new BorderLayout(0, 12));

		JPanel head = new JPanel(new BorderLayout());
		head.setOpaque(false);
		head.add(UITheme.createMetaLabel("Booking history"), BorderLayout.WEST);
		countLabel = new JLabel("");
		countLabel.setFont(UITheme.font(Font.PLAIN, 12));
		countLabel.setForeground(UITheme.INK_MUTED);
		head.add(countLabel, BorderLayout.EAST);
		card.add(head, BorderLayout.NORTH);

		String[] cols = { "ID", "Facility", "Date", "Start", "End",
				"Hrs", "Price", "Status" };

		tableModel = new DefaultTableModel(cols, 0) {
			@Override
			public boolean isCellEditable(int r, int c) {
				return false;
			}
		};

		table = new JTable(tableModel);
		UITheme.styleTable(table);
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		int[] widths = { 72, 200, 100, 92, 92, 54, 96, 108 };
		for (int i = 0; i < widths.length; i++) {
			table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
		}

		// Status column: green = confirmed, red = cancelled
		table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable t, Object value,
					boolean sel, boolean focus, int row, int col) {
				JLabel lbl = (JLabel) super.getTableCellRendererComponent(
						t, value, sel, focus, row, col);
				lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
				lbl.setFont(UITheme.font(Font.BOLD, 12));
				lbl.setBackground(sel ? UITheme.ACCENT_SOFT : UITheme.SURFACE);
				boolean ok = "CONFIRMED".equals(String.valueOf(value));
				lbl.setForeground(ok ? UITheme.GOOD_DARK : UITheme.RISK_DARK);
				return lbl;
			}
		});

		table.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				onRowSelected();
			}
		});

		JScrollPane scroll = new JScrollPane(table);
		UITheme.styleScrollPane(scroll);
		card.add(scroll, BorderLayout.CENTER);

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		buttons.setOpaque(false);
		cancelButton = UITheme.dangerOutlineButton("Cancel Booking", null);
		deleteButton = UITheme.dangerOutlineButton("Delete Record", VectorIcons.Type.TRASH);
		buttons.add(cancelButton);
		buttons.add(deleteButton);
		card.add(buttons, BorderLayout.SOUTH);

		cancelButton.addActionListener(e -> cancelBooking());
		deleteButton.addActionListener(e -> deleteBooking());

		return card;
	}

	// 08:00 AM to 10:00 PM, every 30 minutes
	private String[] buildTimeSlots() {

		List<String> slots = new ArrayList<>();
		LocalTime t = LocalTime.of(8, 0);

		while (!t.isAfter(LocalTime.of(22, 0))) {
			slots.add(t.format(TIME_FMT));
			t = t.plusMinutes(30);
		}

		return slots.toArray(new String[0]);
	}

	// =========================================
	// DATA
	// =========================================

	private void initData() {

		try {
			userId = new UserService().getUserId(username);

			if (userId == -1) {
				throw new ServiceException("User '" + username + "' not found.");
			}

			reloadFacilities();
			loadBookings();

		} catch (ServiceException ex) {
			showError(ex.getMessage());
			setFormEnabled(false);
		}
	}

	/** Reads the current available facilities from the Facilities module. */
	private void reloadFacilities() {

		int keepId = -1;
		SportsFacility current = getSelectedFacility();
		if (current != null) {
			keepId = current.getFacilityId();
		}

		facilities = bookingService.getAvailableFacilities();

		loadingForm = true;
		facilityBox.removeAllItems();
		int keepIndex = 0;
		for (int i = 0; i < facilities.size(); i++) {
			SportsFacility f = facilities.get(i);
			facilityBox.addItem(f.getFacilityName());
			if (f.getFacilityId() == keepId) {
				keepIndex = i;
			}
		}
		if (!facilities.isEmpty()) {
			facilityBox.setSelectedIndex(keepIndex);
		}
		loadingForm = false;

		updatePrice();
	}

	private void loadBookings() {

		try {
			bookings = bookingService.getBookingsByUser(userId);
			tableModel.setRowCount(0);

			for (Booking b : bookings) {
				tableModel.addRow(new Object[] {
						b.getBookingCode(),
						b.getFacilityName(),
						b.getBookingDate().format(DATE_FMT),
						b.getStartTime().format(TIME_FMT),
						b.getEndTime().format(TIME_FMT),
						String.format("%.1f", b.getDurationHours()),
						String.format("RM %.2f", b.getTotalPrice()),
						b.getStatus()
				});
			}

			countLabel.setText(bookings.size() + (bookings.size() == 1
					? " booking" : " bookings"));

			selectedBooking = null;
			modeLabel.setText("New booking");
			updateButtons();

		} catch (ServiceException ex) {
			showError(ex.getMessage());
		}
	}

	// =========================================
	// ACTIONS
	// =========================================

	private void checkAvailability() {

		SportsFacility f = getSelectedFacility();
		if (f == null) {
			showWarn("Please select a facility.");
			return;
		}

		try {
			LocalTime start = getStart(), end = getEnd();

			if (!end.isAfter(start)) {
				showWarn("End time must be later than start time.");
				return;
			}

			int exclude = (selectedBooking != null)
					? selectedBooking.getBookingId() : 0;

			if (bookingService.isSlotAvailable(f, getSelectedDate(),
					start, end, exclude)) {
				JOptionPane.showMessageDialog(this,
						"Slot is AVAILABLE. You can confirm the booking.",
						"Available", JOptionPane.INFORMATION_MESSAGE);
			} else {
				showWarn("Slot is NOT available (already booked).");
			}

		} catch (ServiceException ex) {
			showError(ex.getMessage());
		}
	}

	private void confirmBooking() {

		SportsFacility f = getSelectedFacility();
		if (f == null) {
			showWarn("Please select a facility.");
			return;
		}

		try {
			LocalDate date = getSelectedDate();
			LocalTime start = getStart(), end = getEnd();

			int id = bookingService.createBooking(userId, f, date, start, end);

			double price = bookingService.calculatePrice(
					f.getRentalPricePerHour(), start, end);

			JOptionPane.showMessageDialog(this,
					"Booking Confirmed!\n\n"
					+ "Booking ID : " + String.format("BK%04d", id) + "\n"
					+ "Facility   : " + f.getFacilityName() + "\n"
					+ "Date       : " + date.format(DATE_FMT) + "\n"
					+ "Time       : " + start.format(TIME_FMT)
					+ " - " + end.format(TIME_FMT) + "\n"
					+ "Total      : RM " + String.format("%.2f", price) + "\n"
					+ "Status     : CONFIRMED",
					"Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);

			loadBookings();

		} catch (ServiceException ex) {
			showError(ex.getMessage());
		}
	}

	private void updateBooking() {

		if (selectedBooking == null) {
			showWarn("Select a booking from the table first.");
			return;
		}

		if (!selectedBooking.isConfirmed()) {
			showWarn("Cancelled bookings cannot be edited.");
			return;
		}

		SportsFacility f = getSelectedFacility();
		if (f == null) {
			showWarn("Please select a facility.");
			return;
		}

		try {
			bookingService.updateBooking(selectedBooking.getBookingId(),
					userId, f, getSelectedDate(), getStart(), getEnd());

			JOptionPane.showMessageDialog(this,
					"Booking " + selectedBooking.getBookingCode()
					+ " updated successfully.");

			loadBookings();

		} catch (ServiceException ex) {
			showError(ex.getMessage());
		}
	}

	private void cancelBooking() {

		if (selectedBooking == null) {
			showWarn("Select a booking from the table first.");
			return;
		}

		if (!selectedBooking.isConfirmed()) {
			showWarn("This booking is already cancelled.");
			return;
		}

		int ok = JOptionPane.showConfirmDialog(this,
				"Cancel booking " + selectedBooking.getBookingCode() + "?",
				"Cancel Booking", JOptionPane.YES_NO_OPTION);

		if (ok != JOptionPane.YES_OPTION) {
			return;
		}

		try {
			bookingService.cancelBooking(selectedBooking.getBookingId(), userId);
			loadBookings();

		} catch (ServiceException ex) {
			showError(ex.getMessage());
		}
	}

	private void deleteBooking() {

		if (selectedBooking == null) {
			showWarn("Select a booking from the table first.");
			return;
		}

		int ok = JOptionPane.showConfirmDialog(this,
				"Permanently delete record "
				+ selectedBooking.getBookingCode() + "?",
				"Delete Record", JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);

		if (ok != JOptionPane.YES_OPTION) {
			return;
		}

		try {
			bookingService.deleteBooking(selectedBooking.getBookingId(), userId);
			loadBookings();

		} catch (ServiceException ex) {
			showError(ex.getMessage());
		}
	}

	// =========================================
	// TABLE SELECTION -> FILL FORM
	// =========================================

	private void onRowSelected() {

		int row = table.getSelectedRow();

		if (row < 0 || row >= bookings.size()) {
			selectedBooking = null;
			modeLabel.setText("New booking");
			updateButtons();
			return;
		}

		selectedBooking = bookings.get(row);

		loadingForm = true;

		// select facility in combo (if still available)
		boolean facilityFound = false;
		for (int i = 0; i < facilities.size(); i++) {
			if (facilities.get(i).getFacilityId() == selectedBooking.getFacilityId()
					&& facilities.get(i).getFacilityName()
							.equals(selectedBooking.getFacilityName())) {
				facilityBox.setSelectedIndex(i);
				facilityFound = true;
				break;
			}
		}

		// facility no longer available -> don't leave a wrong one selected
		if (!facilityFound) {
			facilityBox.setSelectedIndex(-1);
		}

		dateSpinner.setValue(Date.from(selectedBooking.getBookingDate()
				.atStartOfDay(ZoneId.systemDefault()).toInstant()));
		startBox.setSelectedItem(selectedBooking.getStartTime().format(TIME_FMT));
		endBox.setSelectedItem(selectedBooking.getEndTime().format(TIME_FMT));

		loadingForm = false;
		updatePrice();

		modeLabel.setText("Editing " + selectedBooking.getBookingCode()
				+ " (" + selectedBooking.getStatus() + ")"
				+ (facilityFound ? "" : " - facility unavailable, pick another"));
		updateButtons();
	}

	private void clearForm() {

		table.clearSelection();
		selectedBooking = null;

		loadingForm = true;
		dateSpinner.setValue(new Date());
		startBox.setSelectedIndex(4);
		endBox.setSelectedIndex(6);
		if (facilityBox.getItemCount() > 0) {
			facilityBox.setSelectedIndex(0);
		}
		loadingForm = false;

		updatePrice();
		modeLabel.setText("New booking");
		updateButtons();
	}

	private void updateButtons() {

		boolean has = selectedBooking != null;
		boolean confirmed = has && selectedBooking.isConfirmed();

		updateButton.setEnabled(confirmed);
		cancelButton.setEnabled(confirmed);
		deleteButton.setEnabled(has);
	}

	private void setFormEnabled(boolean on) {
		confirmButton.setEnabled(on);
		updateButton.setEnabled(on);
		cancelButton.setEnabled(on);
		deleteButton.setEnabled(on);
		checkButton.setEnabled(on);
	}

	// =========================================
	// HELPERS
	// =========================================

	private SportsFacility getSelectedFacility() {
		int i = (facilityBox == null) ? -1 : facilityBox.getSelectedIndex();
		return (i >= 0 && i < facilities.size()) ? facilities.get(i) : null;
	}

	private LocalDate getSelectedDate() {
		Date d = (Date) dateSpinner.getValue();
		return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
	}

	private LocalTime getStart() {
		return LocalTime.parse((String) startBox.getSelectedItem(), TIME_FMT);
	}

	private LocalTime getEnd() {
		return LocalTime.parse((String) endBox.getSelectedItem(), TIME_FMT);
	}

	private void updatePrice() {

		if (loadingForm || durationLabel == null) {
			return;
		}

		SportsFacility f = getSelectedFacility();

		if (f == null || startBox.getSelectedItem() == null
				|| endBox.getSelectedItem() == null) {
			durationLabel.setText("-");
			priceLabel.setText("RM 0.00");
			return;
		}

		LocalTime start = getStart(), end = getEnd();

		if (!end.isAfter(start)) {
			durationLabel.setText("-");
			priceLabel.setText("RM 0.00");
			return;
		}

		double hours = java.time.Duration.between(start, end).toMinutes() / 60.0;
		durationLabel.setText(String.format("%.1f hr", hours));
		priceLabel.setText(String.format("RM %.2f",
				bookingService.calculatePrice(f.getRentalPricePerHour(), start, end)));
	}

	private void showWarn(String msg) {
		JOptionPane.showMessageDialog(this, msg, "Notice",
				JOptionPane.WARNING_MESSAGE);
	}

	private void showError(String msg) {
		JOptionPane.showMessageDialog(this, msg, "Error",
				JOptionPane.ERROR_MESSAGE);
	}
}
