package com.addispulse.desk;

import com.addispulse.desk.exceptions.AddisPulseException;
import com.addispulse.desk.model.RoadReport;
import com.addispulse.desk.model.SafetyReport;
import com.addispulse.desk.model.UtilityReport;
import com.addispulse.desk.service.DispatchEngine;
import com.addispulse.desk.service.ReportRegistry;
import com.addispulse.desk.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the AddisPulse civic service dispatch console.
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel.
        }

        ReportRegistry registry = new ReportRegistry();
        DispatchEngine dispatchEngine = new DispatchEngine(registry);
        seedSampleReports(registry, dispatchEngine);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(registry, dispatchEngine);
            frame.setVisible(true);
        });
    }

    private static void seedSampleReports(ReportRegistry registry, DispatchEngine dispatchEngine) {
        try {
            registry.register(new RoadReport(
                    "AP-1001",
                    "Deep potholes near ring road ramp",
                    "Bole Sub-City, near Edna Mall",
                    6));

            registry.register(new UtilityReport(
                    "AP-1002",
                    "Main water pipe leakage flooding curb",
                    "Kazanchis, Tito Street",
                    "Water"));

            registry.register(new SafetyReport(
                    "AP-1003",
                    "Fallen utility pole blocking pedestrian lane",
                    "Piassa, Churchill Avenue",
                    5));

            registry.register(new UtilityReport(
                    "AP-1004",
                    "Intermittent street transformer outage",
                    "CMC, near Ayat Roundabout",
                    "Electricity"));

            dispatchEngine.dispatch("AP-1002", "Abebe Bikila");
        } catch (AddisPulseException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "Failed to load initial sample reports: " + ex.getMessage(),
                    "Startup Warning",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}
