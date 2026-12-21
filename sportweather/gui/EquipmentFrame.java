package sportweather.gui;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

import sportweather.model.SportsEquipment;
import sportweather.service.EquipmentService;
import sportweather.util.ImageLoaderUtil;
import sportweather.util.UITheme;

public class EquipmentFrame extends JFrame {

	private JTable equipmentTable;
	private DefaultTableModel tableModel;

	private JTextField searchField;
	private JComboBox<String> categoryFilterBox;
	private JComboBox<String> typeFilterBox;

	// Detail Preview Components (Image + Description)
	private JLabel previewImageLabel;
	private JLabel previewNameLabel;
	private JLabel previewCategoryLabel;
	private JLabel previewTypeLabel;
	private JTextArea previewDescriptionArea;

	public EquipmentFrame() {

		setTitle("SportWeather - Sports Equipment");
		setSize(1080, 660);
		setMinimumSize(new Dimension(920, 560));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		// Root Container with Header Banner
		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.BG_LIGHT);
		root.add(UITheme.createHeaderPanel(
				"Sports Equipment Guide & Management",
				"Browse recommended gear by sport category, view details, and manage equipment items"
		), BorderLayout.NORTH);

		// Main Panel
		JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
		mainPanel.setBackground(UITheme.BG_LIGHT);
		mainPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));

		// =====================================
		// SEARCH / FILTER TOOLBAR CARD
		// =====================================
		JPanel searchPanel = UITheme.createCardPanel(new Insets(10, 14, 10, 14));
		searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 0));

		JLabel searchLbl = new JLabel("Search:");
		searchLbl.setFont(UITheme.font(Font.BOLD, 13));
		searchPanel.add(searchLbl);
		searchField = new JTextField(16);
		UITheme.styleField(searchField);
		searchPanel.add(searchField);

		JLabel catLbl = new JLabel("Sport Category:");
		catLbl.setFont(UITheme.font(Font.BOLD, 13));
		searchPanel.add(catLbl);
		categoryFilterBox = new JComboBox<>();
		UITheme.styleComboBox(categoryFilterBox);
		searchPanel.add(categoryFilterBox);

		JLabel typeLbl = new JLabel("Equipment Type:");
		typeLbl.setFont(UITheme.font(Font.BOLD, 13));
		searchPanel.add(typeLbl);
		typeFilterBox = new JComboBox<>();
		UITheme.styleComboBox(typeFilterBox);
		searchPanel.add(typeFilterBox);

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
				"Equipment Name",
				"Sport Category",
				"Equipment Type",
				"Description"
		};

		tableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		equipmentTable = new JTable(tableModel);
		UITheme.styleTable(equipmentTable);
		equipmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		equipmentTable.getColumnModel().getColumn(0).setPreferredWidth(40);
		equipmentTable.getColumnModel().getColumn(1).setPreferredWidth(150);
		equipmentTable.getColumnModel().getColumn(2).setPreferredWidth(100);
		equipmentTable.getColumnModel().getColumn(3).setPreferredWidth(110);
		equipmentTable.getColumnModel().getColumn(4).setPreferredWidth(250);

		JScrollPane tableScrollPane = new JScrollPane(equipmentTable);
		tableScrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));

		// Detail Preview Card Panel
		JPanel detailPanel = UITheme.createCardPanel(new Insets(14, 14, 14, 14));
		detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));
		detailPanel.setPreferredSize(new Dimension(320, 440));

		JLabel detailsTitle = new JLabel("Equipment Details");
		detailsTitle.setFont(UITheme.font(Font.BOLD, 14));
		detailsTitle.setForeground(UITheme.NAVY);
		detailsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewImageLabel = new JLabel();
		previewImageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
		previewImageLabel.setPreferredSize(new Dimension(280, 175));
		previewImageLabel.setMaximumSize(new Dimension(280, 175));
		previewImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
		previewImageLabel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_SUBTLE));

		previewNameLabel = new JLabel("Select an equipment");
		previewNameLabel.setFont(UITheme.font(Font.BOLD, 17));
		previewNameLabel.setForeground(UITheme.NAVY);
		previewNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewCategoryLabel = new JLabel(" ");
		previewCategoryLabel.setFont(UITheme.font(Font.BOLD, 13));
		previewCategoryLabel.setForeground(UITheme.PRIMARY);
		previewCategoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewTypeLabel = new JLabel(" ");
		previewTypeLabel.setFont(UITheme.font(Font.PLAIN, 13));
		previewTypeLabel.setForeground(UITheme.TEXT_MUTED);
		previewTypeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel descHeader = new JLabel("Description:");
		descHeader.setFont(UITheme.font(Font.BOLD, 13));
		descHeader.setForeground(UITheme.TEXT_PRIMARY);
		descHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewDescriptionArea = new JTextArea(6, 22);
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
		detailPanel.add(previewCategoryLabel);
		detailPanel.add(Box.createVerticalStrut(4));
		detailPanel.add(previewTypeLabel);
		detailPanel.add(Box.createVerticalStrut(12));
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

		JButton addButton = new JButton("Add Equipment");
		UITheme.styleSuccessButton(addButton);
		JButton editButton = new JButton("Edit Equipment");
		UITheme.stylePrimaryButton(editButton);
		JButton deleteButton = new JButton("Delete Equipment");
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
		typeFilterBox.addActionListener(e -> {
			if (typeFilterBox.getSelectedItem() != null) {
				performSearch();
			}
		});
		clearButton.addActionListener(e -> {
			searchField.setText("");
			categoryFilterBox.setSelectedItem("All");
			typeFilterBox.setSelectedItem("All");
			refreshTable(EquipmentService.getAllEquipment());
		});

		equipmentTable.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				updateDetailPreview();
			}
		});

		addButton.addActionListener(e -> addEquipment());
		editButton.addActionListener(e -> editSelectedEquipment());
		deleteButton.addActionListener(e -> deleteSelectedEquipment());
		refreshButton.addActionListener(e -> {
			reloadFilters();
			performSearch();
		});
		backButton.addActionListener(e -> dispose());

		// Load initial data
		reloadFilters();
		refreshTable(EquipmentService.getAllEquipment());

		root.add(mainPanel, BorderLayout.CENTER);
		add(root);
		setVisible(true);
	}

	private void reloadFilters() {
		String currentCat = (String) categoryFilterBox.getSelectedItem();
		String currentType = (String) typeFilterBox.getSelectedItem();

		categoryFilterBox.removeAllItems();
		for (String cat : EquipmentService.getSportCategories()) {
			categoryFilterBox.addItem(cat);
		}
		if (currentCat != null) {
			categoryFilterBox.setSelectedItem(currentCat);
		}

		typeFilterBox.removeAllItems();
		for (String type : EquipmentService.getEquipmentTypes()) {
			typeFilterBox.addItem(type);
		}
		if (currentType != null) {
			typeFilterBox.setSelectedItem(currentType);
		}
	}

	private void performSearch() {
		String keyword = searchField.getText();
		String selectedCategory = (String) categoryFilterBox.getSelectedItem();
		String selectedType = (String) typeFilterBox.getSelectedItem();
		List<SportsEquipment> filtered = EquipmentService.searchEquipment(keyword, selectedCategory, selectedType);
		refreshTable(filtered);
	}

	private void refreshTable(List<SportsEquipment> list) {
		tableModel.setRowCount(0);

		for (SportsEquipment item : list) {
			Object[] row = {
					item.getEquipmentId(),
					item.getEquipmentName(),
					item.getSportCategory(),
					item.getEquipmentType(),
					item.getDescription()
			};
			tableModel.addRow(row);
		}

		if (tableModel.getRowCount() > 0) {
			equipmentTable.setRowSelectionInterval(0, 0);
		}
		updateDetailPreview();
	}

	private SportsEquipment getSelectedEquipment() {
		int selectedRow = equipmentTable.getSelectedRow();
		if (selectedRow < 0) {
			return null;
		}
		int equipmentId = (int) tableModel.getValueAt(selectedRow, 0);
		return EquipmentService.getEquipmentById(equipmentId);
	}

	private void updateDetailPreview() {
		SportsEquipment item = getSelectedEquipment();
		if (item == null) {
			previewImageLabel.setIcon(ImageLoaderUtil.loadScaledImage("", 280, 175, "No Selection"));
			previewNameLabel.setText("Select an equipment");
			previewCategoryLabel.setText(" ");
			previewTypeLabel.setText(" ");
			previewDescriptionArea.setText("Click any row in the table to view equipment details and photo.");
			return;
		}

		previewImageLabel.setIcon(ImageLoaderUtil.loadScaledImage(
				item.getImagePath(), 280, 175, item.getEquipmentName()
		));
		previewNameLabel.setText(item.getEquipmentName());
		previewCategoryLabel.setText("Sport Category: " + item.getSportCategory());
		previewTypeLabel.setText("Equipment Type: " + item.getEquipmentType());
		previewDescriptionArea.setText(item.getDescription());
		previewDescriptionArea.setCaretPosition(0);
	}

	private void addEquipment() {
		showEquipmentFormDialog(null);
	}

	private void editSelectedEquipment() {
		SportsEquipment selected = getSelectedEquipment();
		if (selected == null) {
			JOptionPane.showMessageDialog(
					this,
					"Please select an equipment item from the table to edit.",
					"No Equipment Selected",
					JOptionPane.WARNING_MESSAGE
			);
			return;
		}
		showEquipmentFormDialog(selected);
	}

	private void deleteSelectedEquipment() {
		SportsEquipment selected = getSelectedEquipment();
		if (selected == null) {
			JOptionPane.showMessageDialog(
					this,
					"Please select an equipment item from the table to delete.",
					"No Equipment Selected",
					JOptionPane.WARNING_MESSAGE
			);
			return;
		}

		int confirm = JOptionPane.showConfirmDialog(
				this,
				"Are you sure you want to delete \"" + selected.getEquipmentName() + "\"?",
				"Confirm Delete",
				JOptionPane.YES_NO_OPTION
		);

		if (confirm == JOptionPane.YES_OPTION) {
			EquipmentService.deleteEquipment(selected.getEquipmentId());
			reloadFilters();
			performSearch();
			JOptionPane.showMessageDialog(this, "Equipment deleted successfully.");
		}
	}

	private void showEquipmentFormDialog(SportsEquipment existing) {
		boolean isEdit = (existing != null);

		JTextField nameField = new JTextField(isEdit ? existing.getEquipmentName() : "", 22);
		JTextField categoryField = new JTextField(isEdit ? existing.getSportCategory() : "", 22);
		JTextField typeField = new JTextField(isEdit ? existing.getEquipmentType() : "Sports Gear", 22);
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
		addFormRow(form, gbc, row++, "Equipment Name:*", nameField);
		addFormRow(form, gbc, row++, "Sport Category:*", categoryField);
		addFormRow(form, gbc, row++, "Equipment Type:*", typeField);
		addFormRow(form, gbc, row++, "Description:*", new JScrollPane(descArea));
		addFormRow(form, gbc, row++, "Image Path:", imageRow);

		int result = JOptionPane.showConfirmDialog(
				this,
				form,
				isEdit ? "Edit Equipment" : "Add New Equipment",
				JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE
		);

		if (result != JOptionPane.OK_OPTION) {
			return;
		}

		String name = nameField.getText().trim();
		String category = categoryField.getText().trim();
		String type = typeField.getText().trim();
		String description = descArea.getText().trim();
		String imagePath = imageField.getText().trim();

		if (name.isEmpty() || category.isEmpty() || type.isEmpty() || description.isEmpty()) {
			JOptionPane.showMessageDialog(
					this,
					"Equipment Name, Sport Category, Equipment Type, and Description are required.",
					"Validation Error",
					JOptionPane.ERROR_MESSAGE
			);
			return;
		}

		if (isEdit) {
			EquipmentService.updateEquipment(
					existing.getEquipmentId(),
					name,
					category,
					type,
					description,
					imagePath
			);
			JOptionPane.showMessageDialog(this, "Equipment updated successfully.");
		} else {
			EquipmentService.addEquipment(
					name,
					category,
					type,
					description,
					imagePath
			);
			JOptionPane.showMessageDialog(this, "New equipment added successfully.");
		}

		reloadFilters();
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
