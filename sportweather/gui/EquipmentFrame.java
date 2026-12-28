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
import sportweather.util.VectorIcons;

public class EquipmentFrame extends JFrame {

	private JTable equipmentTable;
	private DefaultTableModel tableModel;

	private JTextField searchField;
	private JComboBox<String> categoryFilterBox;
	private JComboBox<String> typeFilterBox;
	private JLabel countLabel;

	// Detail Preview Components (Image + Description)
	private JLabel previewImageLabel;
	private JLabel previewNameLabel;
	private JLabel previewCategoryPill;
	private JLabel previewTypeLabel;
	private JTextArea previewDescriptionArea;

	public EquipmentFrame() {
		setTitle("SportWeather - Sports Equipment");
		UITheme.applyAppIcon(this);
		setSize(1100, 680);
		setMinimumSize(new Dimension(940, 580));
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(UITheme.CANVAS);

		// Compact single-row top bar
		JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		topActions.setOpaque(false);
		JButton addButton = UITheme.primaryButton("Add Item", VectorIcons.Type.PLUS);
		JButton refreshButton = UITheme.secondaryButton("Refresh", VectorIcons.Type.REFRESH);
		JButton backButton = UITheme.ghostButton("Back", VectorIcons.Type.ARROW_LEFT);
		topActions.add(refreshButton);
		topActions.add(addButton);
		topActions.add(backButton);

		root.add(UITheme.createTopBar("Sports Equipment", VectorIcons.Type.EQUIPMENT, topActions), BorderLayout.NORTH);

		// Workspace: Unified Table Card + Detail Preview Card
		JPanel workspace = new JPanel(new BorderLayout(16, 0));
		workspace.setBackground(UITheme.CANVAS);
		workspace.setBorder(BorderFactory.createEmptyBorder(20, 22, 22, 22));

		JPanel tableCard = UITheme.createCard(new Insets(14, 16, 14, 16));
		tableCard.setLayout(new BorderLayout(0, 12));

		JPanel filterBar = new JPanel(new BorderLayout(10, 0));
		filterBar.setOpaque(false);

		JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		filterLeft.setOpaque(false);
		searchField = UITheme.createTextField(14);
		searchField.setPreferredSize(new Dimension(170, 36));
		categoryFilterBox = new JComboBox<>();
		categoryFilterBox.setPreferredSize(new Dimension(122, 36));
		UITheme.styleComboBox(categoryFilterBox);
		typeFilterBox = new JComboBox<>();
		typeFilterBox.setPreferredSize(new Dimension(125, 36));
		UITheme.styleComboBox(typeFilterBox);
		JButton searchButton = UITheme.secondaryButton("Search", VectorIcons.Type.SEARCH);
		JButton clearButton = UITheme.ghostButton("Reset", null);

		filterLeft.add(searchField);
		filterLeft.add(categoryFilterBox);
		filterLeft.add(typeFilterBox);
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

		String[] columns = {"ID", "Equipment Name", "Category", "Type", "Description"};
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
		equipmentTable.getColumnModel().getColumn(1).setPreferredWidth(145);
		equipmentTable.getColumnModel().getColumn(2).setPreferredWidth(105);
		equipmentTable.getColumnModel().getColumn(3).setPreferredWidth(105);
		equipmentTable.getColumnModel().getColumn(4).setPreferredWidth(235);

		JScrollPane tableScroll = new JScrollPane(equipmentTable);
		UITheme.styleScrollPane(tableScroll);
		tableCard.add(tableScroll, BorderLayout.CENTER);

		// RIGHT: Detail Preview Card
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

		previewNameLabel = new JLabel("Select an item");
		previewNameLabel.setFont(UITheme.font(Font.BOLD, 17));
		previewNameLabel.setForeground(UITheme.INK);
		previewNameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
		previewNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

		JPanel tagsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		tagsRow.setOpaque(false);
		tagsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		tagsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		previewCategoryPill = UITheme.createPill("Sport", UITheme.ACCENT_SOFT, UITheme.ACCENT_DARK);
		previewTypeLabel = new JLabel(" ");
		previewTypeLabel.setFont(UITheme.font(Font.PLAIN, 12));
		previewTypeLabel.setForeground(UITheme.INK_MUTED);
		tagsRow.add(previewCategoryPill);
		tagsRow.add(previewTypeLabel);

		JLabel descHeader = UITheme.createMetaLabel("DESCRIPTION");
		descHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

		previewDescriptionArea = new JTextArea(6, 22);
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
		detailBody.add(Box.createVerticalStrut(8));
		detailBody.add(tagsRow);
		detailBody.add(Box.createVerticalStrut(14));
		detailBody.add(descHeader);
		detailBody.add(Box.createVerticalStrut(6));
		detailBody.add(descScroll);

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

		reloadFilters();
		refreshTable(EquipmentService.getAllEquipment());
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
			tableModel.addRow(new Object[]{
					item.getEquipmentId(),
					item.getEquipmentName(),
					item.getSportCategory(),
					item.getEquipmentType(),
					item.getDescription()
			});
		}

		countLabel.setText(list.size() + (list.size() == 1 ? " item" : " items"));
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
			Icon raw = ImageLoaderUtil.loadScaledImage("", 292, 178, "No Selection");
			previewImageLabel.setIcon(UITheme.roundImageIcon(raw, 292, 178, 10));
			previewNameLabel.setText("Select an item");
			previewCategoryPill.setVisible(false);
			previewTypeLabel.setText(" ");
			previewDescriptionArea.setText("Click any row in the table to view details and photo.");
			return;
		}

		Icon raw = ImageLoaderUtil.loadScaledImage(item.getImagePath(), 292, 178, item.getEquipmentName());
		previewImageLabel.setIcon(UITheme.roundImageIcon(raw, 292, 178, 10));
		previewNameLabel.setText(item.getEquipmentName());
		previewCategoryPill.setVisible(true);
		previewCategoryPill.setText(item.getSportCategory());
		previewTypeLabel.setText(item.getEquipmentType());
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

		JTextField nameField = UITheme.createTextField(22);
		nameField.setText(isEdit ? existing.getEquipmentName() : "");
		JTextField categoryField = UITheme.createTextField(22);
		categoryField.setText(isEdit ? existing.getSportCategory() : "");
		JTextField typeField = UITheme.createTextField(22);
		typeField.setText(isEdit ? existing.getEquipmentType() : "Sports Gear");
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
					existing.getEquipmentId(), name, category, type, description, imagePath
			);
			JOptionPane.showMessageDialog(this, "Equipment updated successfully.");
		} else {
			EquipmentService.addEquipment(name, category, type, description, imagePath);
			JOptionPane.showMessageDialog(this, "New equipment added successfully.");
		}

		reloadFilters();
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
