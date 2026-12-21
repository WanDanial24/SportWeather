package sportweather.gui;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

import sportweather.model.SportsFacility;
import sportweather.service.FacilityService;
import sportweather.util.ImageLoaderUtil;
import sportweather.util.UITheme;

public class FacilitiesFrame extends JFrame {

	private JTable facilityTable;
	private DefaultTableModel tableModel;

	private JTextField searchField;
	private JComboBox<String> categoryFilterBox;

	// Detail Preview Components (Image + Description)
	private JLabel previewImageLabel;
	private JLabel previewNameLabel;
	private JLabel previewMetaLabel;
	private JLabel previewPriceLabel;
	private JLabel previewStatusLabel;
	private JTextArea previewDescriptionArea;

	public FacilitiesFrame() {

		setTitle("SportWeather - Sports Facilities");
		setSize(1080, 660);
		setMinimumSize(new Dimension(920, 560));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		// Root Container with Header Banner
		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.BG_LIGHT);
		root.add(UITheme.createHeaderPanel(
				"Sports Facilities Management",
				"Browse courts and venues, filter by sport type, and manage rental listings"
		), BorderLayout.NORTH);

		// Main Panel
		JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
		mainPanel.setBackground(UITheme.BG_LIGHT);
		mainPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

		// =====================================
		// SEARCH TOOLBAR CARD
		// =====================================
		JPanel searchPanel = UITheme.createCardPanel(new Insets(10, 14, 10, 14));
		searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

		JLabel searchLbl = new JLabel("Search:");
		searchLbl.setFont(UITheme.font(Font.BOLD, 13));
		searchPanel.add(searchLbl);
		searchField = new JTextField(20);
		UITheme.styleField(searchField);
		searchPanel.add(searchField);

		JLabel catLbl = new JLabel("Category:");
		catLbl.setFont(UITheme.font(Font.BOLD, 13));
		searchPanel.add(catLbl);
		categoryFilterBox = new JComboBox<>();
		UITheme.styleComboBox(categoryFilterBox);
		searchPanel.add(categoryFilterBox);

		JButton searchButton = new JButton("Search");
		UITheme.stylePrimaryButton(searchButton);
		JButton clearButton = new JButton("Show All");
		UITheme.styleSecondaryButton(clearButton);
		searchPanel.add(searchButton);
		searchPanel.add(clearButton);

		mainPanel.add(searchPanel, BorderLayout.NORTH);

		// =====================================
		// TABLE (LEFT) + DETAIL PREVIEW (RIGHT)
		// =====================================
		String[] columns = {
				"ID",
				"Facility Name",
				"Sport Type",
				"Location",
				"Price / Hour",
				"Availability"
		};

		tableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		facilityTable = new JTable(tableModel);
		UITheme.styleTable(facilityTable);
		facilityTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		facilityTable.getColumnModel().getColumn(0).setPreferredWidth(40);
		facilityTable.getColumnModel().getColumn(1).setPreferredWidth(170);
		facilityTable.getColumnModel().getColumn(2).setPreferredWidth(95);
		facilityTable.getColumnModel().getColumn(3).setPreferredWidth(145);
		facilityTable.getColumnModel().getColumn(4).setPreferredWidth(95);
		facilityTable.getColumnModel().getColumn(5).setPreferredWidth(95);

		JScrollPane tableScrollPane = new JScrollPane(facilityTable);
		tableScrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));

		// Detail Preview Card Panel
		JPanel detailPanel = UITheme.createCardPanel(new Insets(14, 14, 14, 14));
		detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
		detailPanel.setPreferredSize(new Dimension(320, 440));

		JLabel detailsTitle = new JLabel("Facility Details");
		detailsTitle.setFont(UITheme.font(Font.BOLD, 14));
		detailsTitle.setForeground(UITheme.NAVY);
		detailsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewImageLabel = new JLabel();
		previewImageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		previewImageLabel.setPreferredSize(new Dimension(280, 175));
		previewImageLabel.setMaximumSize(new Dimension(280, 175));
		previewImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
		previewImageLabel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));

		previewNameLabel = new JLabel("Select a facility");
		previewNameLabel.setFont(UITheme.font(Font.BOLD, 17));
		previewNameLabel.setForeground(UITheme.NAVY);
		previewNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewMetaLabel = new JLabel(" ");
		previewMetaLabel.setFont(UITheme.font(Font.PLAIN, 13));
		previewMetaLabel.setForeground(UITheme.TEXT_MUTED);
		previewMetaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewPriceLabel = new JLabel(" ");
		previewPriceLabel.setFont(UITheme.font(Font.BOLD, 14));
		previewPriceLabel.setForeground(UITheme.PRIMARY);
		previewPriceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewStatusLabel = new JLabel(" ");
		previewStatusLabel.setFont(UITheme.font(Font.BOLD, 13));
		previewStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel descHeader = new JLabel("Description:");
		descHeader.setFont(UITheme.font(Font.BOLD, 13));
		descHeader.setForeground(UITheme.TEXT_PRIMARY);
		descHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewDescriptionArea = new JTextArea(5, 22);
		previewDescriptionArea.setLineWrap(true);
		previewDescriptionArea.setWrapStyleWord(true);
		previewDescriptionArea.setEditable(false);
		previewDescriptionArea.setBackground(UITheme.CARD_BG);
		previewDescriptionArea.setForeground(UITheme.TEXT_MUTED);
		previewDescriptionArea.setFont(UITheme.font(Font.PLAIN, 13));
		JScrollPane descScroll = new JScrollPane(previewDescriptionArea);
		descScroll.setBorder(BorderFactory.createEmptyBorder());
		descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

		detailPanel.add(detailsTitle);
		detailPanel.add(Box.createVerticalStrut(8));
		detailPanel.add(previewImageLabel);
		detailPanel.add(Box.createVerticalStrut(12));
		detailPanel.add(previewNameLabel);
		detailPanel.add(Box.createVerticalStrut(6));
		detailPanel.add(previewMetaLabel);
		detailPanel.add(Box.createVerticalStrut(6));
		detailPanel.add(previewPriceLabel);
		detailPanel.add(Box.createVerticalStrut(4));
		detailPanel.add(previewStatusLabel);
		detailPanel.add(Box.createVerticalStrut(10));
		detailPanel.add(descHeader);
		detailPanel.add(Box.createVerticalStrut(4));
		detailPanel.add(descScroll);

		JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, detailPanel);
		splitPane.setResizeWeight(0.68);
		splitPane.setBorder(BorderFactory.createEmptyBorder());
		mainPanel.add(splitPane, BorderLayout.CENTER);

		// =====================================
		// CRUD BUTTONS (BOTTOM)
		// =====================================
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
		buttonPanel.setBackground(UITheme.BG_LIGHT);

		JButton addButton = new JButton("Add Facility");
		UITheme.styleSuccessButton(addButton);
		JButton editButton = new JButton("Edit Facility");
		UITheme.stylePrimaryButton(editButton);
		JButton deleteButton = new JButton("Delete Facility");
		UITheme.styleDangerButton(deleteButton);
		JButton refreshButton = new JButton("Refresh");
		UITheme.styleSecondaryButton(refreshButton);
		JButton backButton = new JButton("Back to Dashboard");
		UITheme.styleSecondaryButton(backButton);

		buttonPanel.add(addButton);
		buttonPanel.add(editButton);
		buttonPanel.add(deleteButton);
		buttonPanel.add(refreshButton);
		buttonPanel.add(backButton);

		mainPanel.add(buttonPanel, BorderLayout.SOUTH);

		// =====================================
		// EVENT LISTENERS
		// =====================================
		searchButton.addActionListener(e -> performSearch());
		searchField.addActionListener(e -> performSearch());
		categoryFilterBox.addActionListener(e -> {
			if (categoryFilterBox.getSelectedItem() != null) {
				performSearch();
			}
		});
		clearButton.addActionListener(e -> {
			searchField.setText("");
			categoryFilterBox.setSelectedItem("All");
			refreshTable(FacilityService.getAllFacilities());
		});

		facilityTable.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				updateDetailPreview();
			}
		});

		addButton.addActionListener(e -> addFacility());
		editButton.addActionListener(e -> editSelectedFacility());
		deleteButton.addActionListener(e -> deleteSelectedFacility());
		refreshButton.addActionListener(e -> {
			reloadCategories();
			performSearch();
		});
		backButton.addActionListener(e -> dispose());

		// Load initial data
		reloadCategories();
		refreshTable(FacilityService.getAllFacilities());

		root.add(mainPanel, BorderLayout.CENTER);
		add(root);
		setVisible(true);
	}

	private void reloadCategories() {
		String currentSelection = (String) categoryFilterBox.getSelectedItem();
		categoryFilterBox.removeAllItems();
		for (String cat : FacilityService.getSportCategories()) {
			categoryFilterBox.addItem(cat);
		}
		if (currentSelection != null) {
			categoryFilterBox.setSelectedItem(currentSelection);
		}
	}

	private void performSearch() {
		String keyword = searchField.getText();
		String selectedCategory = (String) categoryFilterBox.getSelectedItem();
		List<SportsFacility> filtered = FacilityService.searchFacilities(keyword, selectedCategory);
		refreshTable(filtered);
	}

	private void refreshTable(List<SportsFacility> list) {
		tableModel.setRowCount(0);

		for (SportsFacility facility : list) {
			Object[] row = {
					facility.getFacilityId(),
					facility.getFacilityName(),
					facility.getSportType(),
					facility.getLocation(),
					String.format("RM %.2f", facility.getRentalPricePerHour()),
					facility.isAvailable() ? "Available" : "Not Available"
			};
			tableModel.addRow(row);
		}

		if (tableModel.getRowCount() > 0) {
			facilityTable.setRowSelectionInterval(0, 0);
		}
		updateDetailPreview();
	}

	private SportsFacility getSelectedFacility() {
		int selectedRow = facilityTable.getSelectedRow();
		if (selectedRow < 0) {
			return null;
		}
		int facilityId = (int) tableModel.getValueAt(selectedRow, 0);
		return FacilityService.getFacilityById(facilityId);
	}

	private void updateDetailPreview() {
		SportsFacility facility = getSelectedFacility();
		if (facility == null) {
			previewImageLabel.setIcon(ImageLoaderUtil.loadScaledImage("", 280, 175, "No Selection"));
			previewNameLabel.setText("Select a facility");
			previewMetaLabel.setText(" ");
			previewPriceLabel.setText(" ");
			previewStatusLabel.setText(" ");
			previewDescriptionArea.setText("Click any row in the table to view facility details and photo.");
			return;
		}

		previewImageLabel.setIcon(ImageLoaderUtil.loadScaledImage(
				facility.getImagePath(), 280, 175, facility.getFacilityName()
		));
		previewNameLabel.setText(facility.getFacilityName());
		previewMetaLabel.setText(facility.getSportType() + "  |  " + facility.getLocation());
		previewPriceLabel.setText(String.format("Rental Price: RM %.2f / hour", facility.getRentalPricePerHour()));
		previewStatusLabel.setText(facility.isAvailable() ? "Status: Available" : "Status: Not Available");
		previewStatusLabel.setForeground(facility.isAvailable() ? new Color(0, 140, 60) : new Color(190, 40, 40));
		previewDescriptionArea.setText(facility.getDescription());
		previewDescriptionArea.setCaretPosition(0);
	}

	private void addFacility() {
		showFacilityFormDialog(null);
	}

	private void editSelectedFacility() {
		SportsFacility selected = getSelectedFacility();
		if (selected == null) {
			JOptionPane.showMessageDialog(
					this,
					"Please select a facility from the table to edit.",
					"No Facility Selected",
					JOptionPane.WARNING_MESSAGE
			);
			return;
		}
		showFacilityFormDialog(selected);
	}

	private void deleteSelectedFacility() {
		SportsFacility selected = getSelectedFacility();
		if (selected == null) {
			JOptionPane.showMessageDialog(
					this,
					"Please select a facility from the table to delete.",
					"No Facility Selected",
					JOptionPane.WARNING_MESSAGE
			);
			return;
		}

		int confirm = JOptionPane.showConfirmDialog(
				this,
				"Are you sure you want to delete \"" + selected.getFacilityName() + "\"?",
				"Confirm Delete",
				JOptionPane.YES_NO_OPTION
		);

		if (confirm == JOptionPane.YES_OPTION) {
			FacilityService.deleteFacility(selected.getFacilityId());
			reloadCategories();
			performSearch();
			JOptionPane.showMessageDialog(this, "Facility deleted successfully.");
		}
	}

	private void showFacilityFormDialog(SportsFacility existing) {
		boolean isEdit = (existing != null);

		JTextField nameField = new JTextField(isEdit ? existing.getFacilityName() : "", 22);
		JTextField typeField = new JTextField(isEdit ? existing.getSportType() : "", 22);
		JTextField locationField = new JTextField(isEdit ? existing.getLocation() : "", 22);
		JTextField priceField = new JTextField(
				isEdit ? String.format("%.2f", existing.getRentalPricePerHour()) : "20.00", 22
		);
		JCheckBox availableBox = new JCheckBox("Available for Booking", !isEdit || existing.isAvailable());
		JTextArea descArea = new JTextArea(isEdit ? existing.getDescription() : "", 3, 22);
		descArea.setLineWrap(true);
		descArea.setWrapStyleWord(true);
		JTextField imageField = new JTextField(isEdit ? existing.getImagePath() : "", 16);
		JButton browseBtn = new JButton("Browse...");

		browseBtn.addActionListener(e -> {
			JFileChooser chooser = new JFileChooser();
			chooser.setFileFilter(new FileNameExtensionFilter("Image Files (PNG, JPG)", "png", "jpg", "jpeg"));
			if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
				File f = chooser.getSelectedFile();
				imageField.setText(f.getAbsolutePath());
			}
		});

		JPanel imageRow = new JPanel(new BorderLayout(5, 0));
		imageRow.add(imageField, BorderLayout.CENTER);
		imageRow.add(browseBtn, BorderLayout.EAST);

		JPanel form = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;

		int row = 0;
		addFormRow(form, gbc, row++, "Facility Name:*", nameField);
		addFormRow(form, gbc, row++, "Sport Type:*", typeField);
		addFormRow(form, gbc, row++, "Location:*", locationField);
		addFormRow(form, gbc, row++, "Price / Hour (RM):*", priceField);
		addFormRow(form, gbc, row++, "Availability:", availableBox);
		addFormRow(form, gbc, row++, "Description:", new JScrollPane(descArea));
		addFormRow(form, gbc, row++, "Image Path:", imageRow);

		int result = JOptionPane.showConfirmDialog(
				this,
				form,
				isEdit ? "Edit Facility" : "Add New Facility",
				JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE
		);

		if (result != JOptionPane.OK_OPTION) {
			return;
		}

		String name = nameField.getText().trim();
		String type = typeField.getText().trim();
		String location = locationField.getText().trim();
		String priceText = priceField.getText().trim();
		String description = descArea.getText().trim();
		String imagePath = imageField.getText().trim();

		if (name.isEmpty() || type.isEmpty() || location.isEmpty()) {
			JOptionPane.showMessageDialog(
					this,
					"Facility Name, Sport Type, and Location are required.",
					"Validation Error",
					JOptionPane.ERROR_MESSAGE
			);
			return;
		}

		double price;
		try {
			price = Double.parseDouble(priceText);
			if (price < 0) {
				throw new NumberFormatException("Negative price");
			}
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(
					this,
					"Please enter a valid non-negative number for Price / Hour.",
					"Invalid Price",
					JOptionPane.ERROR_MESSAGE
			);
			return;
		}

		if (isEdit) {
			FacilityService.updateFacility(
					existing.getFacilityId(),
					name,
					type,
					location,
					price,
					availableBox.isSelected(),
					description,
					imagePath
			);
			JOptionPane.showMessageDialog(this, "Facility updated successfully.");
		} else {
			FacilityService.addFacility(
					name,
					type,
					location,
					price,
					availableBox.isSelected(),
					description,
					imagePath
			);
			JOptionPane.showMessageDialog(this, "New facility added successfully.");
		}

		reloadCategories();
		performSearch();
	}

	private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.weightx = 0.0;
		panel.add(new JLabel(label), gbc);

		gbc.gridx = 1;
		gbc.weightx = 1.0;
		panel.add(field, gbc);
	}
}
