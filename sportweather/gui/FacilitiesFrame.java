package sportweather.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import sportweather.model.SportsFacility;

public class FacilitiesFrame extends JFrame {

    private ArrayList<SportsFacility> facilities;

    private JTable facilityTable;
    private DefaultTableModel tableModel;

    public FacilitiesFrame() {

        setTitle("SportWeather - Sports Facilities");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        facilities = new ArrayList<>();

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        // Heading
        JLabel heading = new JLabel("Sports Facilities");
        heading.setFont(new Font("Arial", Font.BOLD, 24));

        mainPanel.add(heading, BorderLayout.NORTH);

        // Table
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
        facilityTable.setRowHeight(30);

        JScrollPane scrollPane = new JScrollPane(facilityTable);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        JButton addButton = new JButton("Add Facility");
        JButton refreshButton = new JButton("Refresh");
        JButton backButton = new JButton("Back");

        buttonPanel.add(addButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        addButton.addActionListener(e -> addFacility());

        refreshButton.addActionListener(e -> refreshTable());

        backButton.addActionListener(e -> dispose());

        // Sample Data
        loadSampleData();

        add(mainPanel);

        setVisible(true);
    }

    private void loadSampleData() {

        facilities.add(new SportsFacility(
                1, "Badminton Court A",
                "Badminton", "Bangi, Selangor",
                20.00, true));

        facilities.add(new SportsFacility(
                2, "Futsal Court B",
                "Futsal", "Kajang, Selangor",
                80.00, true));

        facilities.add(new SportsFacility(
                3, "Tennis Court C",
                "Tennis", "Bangi, Selangor",
                30.00, false));

        refreshTable();
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (SportsFacility facility : facilities) {

            Object[] row = {
                    facility.getFacilityId(),
                    facility.getFacilityName(),
                    facility.getSportType(),
                    facility.getLocation(),
                    String.format("RM %.2f",
                            facility.getRentalPricePerHour()),
                    facility.isAvailable()
                            ? "Available"
                            : "Not Available"
            };

            tableModel.addRow(row);
        }
    }

    private void addFacility() {

        JOptionPane.showMessageDialog(
                this,
                "Add Facility feature will be implemented in the next step."
        );
    }
}
