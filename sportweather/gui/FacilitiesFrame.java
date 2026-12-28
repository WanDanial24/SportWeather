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
import sportweather.util.VectorIcons;

public class FacilitiesFrame extends JFrame {

	private JTable facilityTable;
	private DefaultTableModel tableModel;

	private JTextField searchField;
	private JComboBox<String> categoryFilterBox;
	private JLabel countLabel;

	// Detail Preview Components (Image + Description)
	private JLabel previewImageLabel;
	private JLabel previewNameLabel;
	private JLabel previewMetaLabel;
	private JLabel previewPriceLabel;
	private JLabel previewStatusPill;
	private JTextArea previewDescriptionArea;

	public FacilitiesFrame() {
		setTitle("SportWeather - Sports Facilities");
		UITheme.applyAppIcon(this);
		setSize(1100, 680);
		setMinimumSize(new Dimension(940, 580));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.CANVAS);

		// Compact single-row top bar with primary Add action
		JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		topActions.setOpaque(false);
		JButton addButton = UITheme.primaryButton("Add Facility", VectorIcons.Type.PLUS);
		JButton refreshButton = UITheme.secondaryButton("Refresh", VectorIcons.Type.REFRESH);
		JButton backButton = UITheme.ghostButton("Back", VectorIcons.Type.ARROW_LEFT);
		topActions.add(refreshButton);
		topActions.add(addButton);
		topActions.add(backButton);

		root.add(UITheme.createTopBar("Sports Facilities", VectorIcons.Type.FACILITIES, topActions), BorderLayout.NORTH);

		// Main workspace: Table Card (center) + Detail Preview Card (east)
		JPanel workspace = new JPanel(new BorderLayout(16, 0));
		workspace.setBackground(UITheme.CANVAS);
		workspace.setBorder(BorderFactory.createEmptyBorder(20, 22, 22, 22));

		// LEFT: Unified Table Card with inline filter toolbar
		JPanel tableCard = UITheme.createCard(new Insets(14, 16, 14, 16));
		tableCard.setLayout(new BorderLayout(0, 12));

		JPanel filterBar = new JPanel(new BorderLayout(10, 0));
		filterBar.setOpaque(false);

		JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		filterLeft.setOpaque(false);
		searchField = UITheme.createTextField(16);
		searchField.setPreferredSize(new Dimension(200, 36));
		categoryFilterBox = new JComboBox<>();
		categoryFilterBox.setPreferredSize(new Dimension(135, 36));
		UITheme.styleComboBox(categoryFilterBox);
		JButton searchButton = UITheme.secondaryButton("Search", VectorIcons.Type.SEARCH);
		JButton clearButton = UITheme.ghostButton("Show All", null);

		filterLeft.add(searchField);
		filterLeft.add(categoryFilterBox);
		filterLeft.add(searchButton);
		filterLeft.add(clearButton);

		countLabel = new JLabel("");
		countLabel.setFont(UITheme.font(Font.PLAIN, 12));
		countLabel.setForeground(UITheme.INK_MUTED);
		JPanel countWrap = new JPanel(new GridBagLayout());
		countWrap.setOpaque(false);
		countWrap.add(countLabel);

		filterBar.add(filterLeft, BorderLayout.WEST);
		filterBar.add(countWrap, BorderLayout.EAST);
		tableCard.add(filterBar, BorderLayout.NORTH);

		String[] columns = {"ID", "Facility Name", "Sport Type", "Location", "Price / Hr", "Availability"};
		tableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		facilityTable = new JTable(tableModel);
		UITheme.styleTable(facilityTable);
		facilityTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		facilityTable.getColumnModel().getColumn(0).setPreferredWidth(38);
		facilityTable.getColumnModel().getColumn(1).setPreferredWidth(195);
		facilityTable.getColumnModel().getColumn(2).setPreferredWidth(92);
		facilityTable.getColumnModel().getColumn(3).setPreferredWidth(165);
		facilityTable.getColumnModel().getColumn(4).setPreferredWidth(92);
		facilityTable.getColumnModel().getColumn(5).setPreferredWidth(100);

		JScrollPane tableScroll = new JScrollPane(facilityTable);
		UITheme.styleScrollPane(tableScroll);
		tableCard.add(tableScroll, BorderLayout.CENTER);

		// RIGHT: Detail Preview Card with rounded photo + contextual Edit/Delete actions
		JPanel detailPanel = UITheme.createCard(new Insets(16, 16, 16, 16));
		detailPanel.setLayout(new BorderLayout(0, 12));
		detailPanel.setPreferredSize(new Dimension(324, 0));

		JPanel detailBody = new JPanel();
		detailBody.setLayout(new BoxLayout(detailBody, BoxLayout.Y_AXIS));
		detailBody.setOpaque(false);

		previewImageLabel = new JLabel();
		previewImageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		previewImageLabel.setPreferredSize(new Dimension(292, 178));
		previewImageLabel.setMaximumSize(new Dimension(292, 178));
		previewImageLabel.setHorizontalAlignment(SwingConstants.CENTER);

		previewNameLabel = new JLabel("Select a facility");
		previewNameLabel.setFont(UITheme.font(Font.BOLD, 17));
		previewNameLabel.setForeground(UITheme.INK);
		previewNameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
		previewNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewMetaLabel = new JLabel(" ");
		previewMetaLabel.setFont(UITheme.font(Font.PLAIN, 12));
		previewMetaLabel.setForeground(UITheme.INK_MUTED);
		previewMetaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel priceRow = new JPanel(new BorderLayout(8, 0));
		priceRow.setOpaque(false);
		priceRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		priceRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
		previewPriceLabel = new JLabel(" ");
		previewPriceLabel.setFont(UITheme.font(Font.BOLD, 16));
		previewPriceLabel.setForeground(UITheme.ACCENT);
		previewStatusPill = UITheme.createPill("Available", UITheme.GOOD_SOFT, UITheme.GOOD_DARK);
		priceRow.add(previewPriceLabel, BorderLayout.WEST);
		priceRow.add(previewStatusPill, BorderLayout.EAST);

		JLabel descHeader = UITheme.createMetaLabel("DESCRIPTION");
		descHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewDescriptionArea = new JTextArea(5, 22);
		previewDescriptionArea.setLineWrap(true);
		previewDescriptionArea.setWrapStyleWord(true);
		previewDescriptionArea.setEditable(false);
		previewDescriptionArea.setOpaque(false);
		previewDescriptionArea.setForeground(UITheme.INK_SECONDARY);
		previewDescriptionArea.setFont(UITheme.font(Font.PLAIN, 13));
		previewDescriptionArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
		JScrollPane descScroll = new JScrollPane(previewDescriptionArea);
		UITheme.styleScrollPane(descScroll);
		descScroll.getViewport().setBackground(UITheme.SURFACE);
		descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

		detailBody.add(previewImageLabel);
		detailBody.add(Box.createVerticalStrut(14));
		detailBody.add(previewNameLabel);
		detailBody.add(Box.createVerticalStrut(3));
		detailBody.add(previewMetaLabel);
		detailBody.add(Box.createVerticalStrut(10));
		detailBody.add(priceRow);
		detailBody.add(Box.createVerticalStrut(14));
		detailBody.add(descHeader);
		detailBody.add(Box.createVerticalStrut(6));
		detailBody.add(descScroll);

		// Contextual actions pinned neatly to bottom of detail panel
		JPanel detailActions = new JPanel(new GridLayout(1, 2, 10, 0));
		detailActions.setOpaque(false);
		detailActions.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.HAIRLINE),
				BorderFactory.createEmptyBorder(12, 0, 0, 0)
		));
		JButton editButton = UITheme.secondaryButton("Edit", VectorIcons.Type.EDIT);
		JButton deleteButton = UITheme.dangerOutlineButton("Delete", VectorIcons.Type.TRASH);
		detailActions.add(editButton);
		detailActions.add(deleteButton);

		detailPanel.add(detailBody, BorderLayout.CENTER);
		detailPanel.add(detailActions, BorderLayout.SOUTH);

		workspace.add(tableCard, BorderLayout.CENTER);
		workspace.add(detailPanel, BorderLayout.EAST);

		root.add(workspace, BorderLayout.CENTER);
		add(root);

		// Listeners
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

		reloadCategories();
		refreshTable(FacilityService.getAllFacilities());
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
			tableModel.addRow(new Object[]{
					facility.getFacilityId(),
					facility.getFacilityName(),
					facility.getSportType(),
					facility.getLocation(),
					String.format("RM %.2f", facility.getRentalPricePerHour()),
					facility.isAvailable() ? "Available" : "Unavailable"
			});
		}

		countLabel.setText(list.size() + (list.size() == 1 ? " facility" : " facilities"));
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
			Icon raw = ImageLoaderUtil.loadScaledImage("", 292, 178, "No Selection");
			previewImageLabel.setIcon(UITheme.roundImageIcon(raw, 292, 178, 10));
			previewNameLabel.setText("Select a facility");
			previewMetaLabel.setText(" ");
			previewPriceLabel.setText(" ");
			previewStatusPill.setVisible(false);
			previewDescriptionArea.setText("Click any row in the table to view details and photo.");
			return;
		}

		Icon raw = ImageLoaderUtil.loadScaledImage(facility.getImagePath(), 292, 178, facility.getFacilityName());
		previewImageLabel.setIcon(UITheme.roundImageIcon(raw, 292, 178, 10));
		previewNameLabel.setText(facility.getFacilityName());
		previewMetaLabel.setText(facility.getSportType() + "  \u00b7  " + facility.getLocation());
		previewPriceLabel.setText(String.format("RM %.2f / hr", facility.getRentalPricePerHour()));
		previewStatusPill.setVisible(true);
		boolean avail = facility.isAvailable();
		previewStatusPill.setText(avail ? "Available" : "Unavailable");
		previewStatusPill.setForeground(avail ? UITheme.GOOD_DARK : UITheme.RISK_DARK);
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

		JTextField nameField = UITheme.createTextField(22);
		nameField.setText(isEdit ? existing.getFacilityName() : "");
		JTextField typeField = UITheme.createTextField(22);
		typeField.setText(isEdit ? existing.getSportType() : "");
		JTextField locationField = UITheme.createTextField(22);
		locationField.setText(isEdit ? existing.getLocation() : "");
		JTextField priceField = UITheme.createTextField(22);
		priceField.setText(isEdit ? String.format("%.2f", existing.getRentalPricePerHour()) : "20.00");
		JCheckBox availableBox = new JCheckBox("Available for Booking", !isEdit || existing.isAvailable());
		availableBox.setBackground(UITheme.SURFACE);
		JTextArea descArea = new JTextArea(isEdit ? existing.getDescription() : "", 3, 22);
		descArea.setLineWrap(true);
		descArea.setWrapStyleWord(true);
		descArea.setFont(UITheme.font(Font.PLAIN, 13));
		JTextField imageField = UITheme.createTextField(16);
		imageField.setText(isEdit ? existing.getImagePath() : "");
		JButton browseBtn = UITheme.secondaryButton("Browse...", null);

		browseBtn.addActionListener(e -> {
			JFileChooser chooser = new JFileChooser();
			chooser.setFileFilter(new FileNameExtensionFilter("Image Files (PNG, JPG)", "png", "jpg", "jpeg"));
			if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
				File f = chooser.getSelectedFile();
				imageField.setText(f.getAbsolutePath());
			}
		});

		JPanel imageRow = new JPanel(new BorderLayout(6, 0));
		imageRow.setOpaque(false);
		imageRow.add(imageField, BorderLayout.CENTER);
		imageRow.add(browseBtn, BorderLayout.EAST);

		JPanel form = new JPanel(new GridBagLayout());
		form.setBackground(UITheme.SURFACE);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(6, 6, 6, 6);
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
					existing.getFacilityId(), name, type, location, price,
					availableBox.isSelected(), description, imagePath
			);
			JOptionPane.showMessageDialog(this, "Facility updated successfully.");
		} else {
			FacilityService.addFacility(
					name, type, location, price,
					availableBox.isSelected(), description, imagePath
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
		JLabel lbl = new JLabel(label);
		lbl.setFont(UITheme.font(Font.BOLD, 12));
		panel.add(lbl, gbc);

		gbc.gridx = 1;
		gbc.weightx = 1.0;
		panel.add(field, gbc);
	}
}
