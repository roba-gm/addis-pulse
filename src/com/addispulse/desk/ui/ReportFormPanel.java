package com.addispulse.desk.ui;

import com.addispulse.desk.exceptions.AddisPulseException;
import com.addispulse.desk.exceptions.InvalidReportException;
import com.addispulse.desk.model.RoadReport;
import com.addispulse.desk.model.SafetyReport;
import com.addispulse.desk.model.ServiceReport;
import com.addispulse.desk.model.UtilityReport;
import com.addispulse.desk.service.ReportRegistry;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Intake form panel allowing operators to create Road, Utility, or Safety reports.
 */
public class ReportFormPanel extends JPanel {

    private static final String TYPE_ROAD = "Road Report";
    private static final String TYPE_UTILITY = "Utility Report";
    private static final String TYPE_SAFETY = "Safety Report";

    private final ReportRegistry registry;
    private final Runnable onReportCreated;

    private final JComboBox<String> categoryCombo;
    private final JTextField idField;
    private final JTextField titleField;
    private final JTextField locationField;

    private final CardLayout specificCardLayout;
    private final JPanel specificCardPanel;
    private final JTextField potholeCountField;
    private final JComboBox<String> utilityKindCombo;
    private final JTextField hazardLevelField;

    public ReportFormPanel(ReportRegistry registry, Runnable onReportCreated) {
        this.registry = registry;
        this.onReportCreated = onReportCreated;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("New Service Report Intake"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        JPanel formGrid = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        categoryCombo = new JComboBox<>(new String[] { TYPE_ROAD, TYPE_UTILITY, TYPE_SAFETY });
        idField = new JTextField(10);
        titleField = new JTextField(16);
        locationField = new JTextField(16);

        potholeCountField = new JTextField("1", 8);
        utilityKindCombo = new JComboBox<>(new String[] { "Water", "Electricity", "Telecom" });
        utilityKindCombo.setEditable(true);
        hazardLevelField = new JTextField("3", 8);

        specificCardLayout = new CardLayout();
        specificCardPanel = new JPanel(specificCardLayout);
        specificCardPanel.add(buildInlineField("Pothole Count:", potholeCountField), TYPE_ROAD);
        specificCardPanel.add(buildInlineField("Utility Kind:", utilityKindCombo), TYPE_UTILITY);
        specificCardPanel.add(buildInlineField("Hazard Level (1–5):", hazardLevelField), TYPE_SAFETY);

        // Row 0: Category, ID, Title
        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 0;
        formGrid.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.2;
        formGrid.add(categoryCombo, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        formGrid.add(new JLabel("Report ID:"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.2;
        formGrid.add(idField, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        formGrid.add(new JLabel("Title:"), gbc);
        gbc.gridx = 5;
        gbc.weightx = 0.6;
        formGrid.add(titleField, gbc);

        // Row 1: Location, Specific Input, Submit Button
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0;
        formGrid.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        formGrid.add(locationField, gbc);

        gbc.gridx = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 0.4;
        formGrid.add(specificCardPanel, gbc);

        JButton submitButton = new JButton("Submit Report");
        submitButton.setBackground(new Color(26, 95, 122));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setFont(submitButton.getFont().deriveFont(Font.BOLD));
        gbc.gridx = 5;
        gbc.gridwidth = 1;
        gbc.weightx = 0.2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        formGrid.add(submitButton, gbc);

        categoryCombo.addActionListener(e -> {
            String selected = (String) categoryCombo.getSelectedItem();
            specificCardLayout.show(specificCardPanel, selected);
        });

        submitButton.addActionListener(e -> handleSubmit());

        add(formGrid, BorderLayout.CENTER);
    }

    private JPanel buildInlineField(String labelText, java.awt.Component input) {
        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.add(new JLabel(labelText), BorderLayout.WEST);
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    private void handleSubmit() {
        String category = (String) categoryCombo.getSelectedItem();
        String id = idField.getText();
        String title = titleField.getText();
        String location = locationField.getText();

        try {
            ServiceReport report;
            if (TYPE_ROAD.equals(category)) {
                int potholes = parseIntegerField("potholeCount", potholeCountField.getText());
                report = new RoadReport(id, title, location, potholes);
            } else if (TYPE_UTILITY.equals(category)) {
                Object selectedKind = utilityKindCombo.getSelectedItem();
                String kind = selectedKind == null ? "" : selectedKind.toString();
                report = new UtilityReport(id, title, location, kind);
            } else {
                int hazard = parseIntegerField("hazardLevel", hazardLevelField.getText());
                report = new SafetyReport(id, title, location, hazard);
            }

            registry.register(report);
            clearInputs();
            if (onReportCreated != null) {
                onReportCreated.run();
            }
            JOptionPane.showMessageDialog(
                    this,
                    "Report " + report.getId() + " registered successfully.",
                    "Report Submitted",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AddisPulseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private int parseIntegerField(String fieldName, String rawValue) throws InvalidReportException {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            throw new InvalidReportException(fieldName, "must be a valid whole number.");
        }
        try {
            return Integer.parseInt(rawValue.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidReportException(fieldName, "must be a valid whole number (received '" + rawValue.trim() + "').");
        }
    }

    private void clearInputs() {
        idField.setText("");
        titleField.setText("");
        locationField.setText("");
        potholeCountField.setText("1");
        utilityKindCombo.setSelectedIndex(0);
        hazardLevelField.setText("3");
    }
}
