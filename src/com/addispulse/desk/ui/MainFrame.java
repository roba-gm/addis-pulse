package com.addispulse.desk.ui;

import com.addispulse.desk.exceptions.AddisPulseException;
import com.addispulse.desk.model.ReportStatus;
import com.addispulse.desk.model.ServiceReport;
import com.addispulse.desk.service.DispatchEngine;
import com.addispulse.desk.service.ReportRegistry;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Optional;

/**
 * Main Swing desktop window for the AddisPulse civic dispatch and report console.
 */
public class MainFrame extends JFrame {

    private static final String[] TABLE_COLUMNS = {
            "ID", "Category", "Title", "Location", "Status", "Severity", "Est. Hours", "Assigned Worker"
    };

    private final ReportRegistry registry;
    private final DispatchEngine dispatchEngine;

    private final JComboBox<String> statusFilterCombo;
    private final JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable reportTable;
    private final JTextArea detailArea;
    private final JLabel countLabel;

    public MainFrame(ReportRegistry registry, DispatchEngine dispatchEngine) {
        super("AddisPulse — Civic Dispatch & Report Console");
        this.registry = registry;
        this.dispatchEngine = dispatchEngine;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(920, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top: Header + Intake Form
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.add(buildHeaderBar(), BorderLayout.NORTH);
        topPanel.add(new ReportFormPanel(registry, this::refreshTable), BorderLayout.CENTER);
        root.add(topPanel, BorderLayout.NORTH);

        // Center: Filter toolbar + polymorphic JTable
        statusFilterCombo = new JComboBox<>(new String[] {
                "ALL",
                ReportStatus.OPEN.name(),
                ReportStatus.DISPATCHED.name(),
                ReportStatus.RESOLVED.name(),
                ReportStatus.CLOSED.name()
        });
        searchField = new JTextField(18);
        countLabel = new JLabel("0 reports", SwingConstants.RIGHT);

        JPanel filterBar = new JPanel(new BorderLayout(8, 0));
        JPanel leftFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        leftFilters.add(new JLabel("Status Filter:"));
        leftFilters.add(statusFilterCombo);
        leftFilters.add(new JLabel("Search:"));
        leftFilters.add(searchField);
        filterBar.add(leftFilters, BorderLayout.WEST);
        filterBar.add(countLabel, BorderLayout.EAST);

        tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        reportTable = new JTable(tableModel);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportTable.setRowHeight(24);
        reportTable.getTableHeader().setReorderingAllowed(false);

        JPanel centerPanel = new JPanel(new BorderLayout(6, 6));
        centerPanel.setBorder(BorderFactory.createTitledBorder("Service Reports"));
        centerPanel.add(filterBar, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        // Right: Detail card + Lifecycle action buttons
        detailArea = new JTextArea();
        detailArea.setEditable(false);
        detailArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailArea.setMargin(new java.awt.Insets(8, 8, 8, 8));
        detailArea.setText("Select a report from the table to inspect details and dispatch actions.");

        JButton dispatchButton = new JButton("Assign / Dispatch");
        JButton resolveButton = new JButton("Resolve");
        JButton closeButton = new JButton("Close");

        JPanel actionsPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        actionsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        actionsPanel.add(dispatchButton);
        actionsPanel.add(resolveButton);
        actionsPanel.add(closeButton);

        JPanel rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Report Details & Dispatch"),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        rightPanel.add(new JScrollPane(detailArea), BorderLayout.CENTER);
        rightPanel.add(actionsPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, centerPanel, rightPanel);
        splitPane.setResizeWeight(0.66);
        root.add(splitPane, BorderLayout.CENTER);

        setContentPane(root);

        // Listeners
        statusFilterCombo.addActionListener(e -> refreshTable());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTable();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTable();
            }
        });
        reportTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateDetailCard();
            }
        });

        dispatchButton.addActionListener(e -> handleDispatch());
        resolveButton.addActionListener(e -> handleResolve());
        closeButton.addActionListener(e -> handleClose());

        refreshTable();
    }

    private JPanel buildHeaderBar() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 62, 82));
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel title = new JLabel("AddisPulse — Civic Service Dispatch Console");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));

        JLabel subtitle = new JLabel("Addis Ababa Service Intake, Tracking & Field Resolution");
        subtitle.setForeground(new Color(210, 232, 240));
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        return header;
    }

    private void refreshTable() {
        String selectedId = getSelectedReportId();
        String filterValue = (String) statusFilterCombo.getSelectedItem();
        ReportStatus statusFilter = null;
        if (filterValue != null && !"ALL".equals(filterValue)) {
            statusFilter = ReportStatus.valueOf(filterValue);
        }
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();

        List<ServiceReport> reports = registry.filterByStatus(statusFilter);
        tableModel.setRowCount(0);
        int restoreRow = -1;

        for (ServiceReport report : reports) {
            if (!matchesSearch(report, query)) {
                continue;
            }
            tableModel.addRow(report.toSummaryRow());
            if (selectedId != null && report.getId().equalsIgnoreCase(selectedId)) {
                restoreRow = tableModel.getRowCount() - 1;
            }
        }

        int shown = tableModel.getRowCount();
        countLabel.setText(shown + (shown == 1 ? " report" : " reports"));

        if (restoreRow >= 0) {
            reportTable.setRowSelectionInterval(restoreRow, restoreRow);
        } else if (shown > 0) {
            reportTable.setRowSelectionInterval(0, 0);
        }
        updateDetailCard();
    }

    private boolean matchesSearch(ServiceReport report, String query) {
        if (query.isEmpty()) {
            return true;
        }
        return report.getId().toLowerCase().contains(query)
                || report.getTitle().toLowerCase().contains(query)
                || report.getLocation().toLowerCase().contains(query)
                || report.getCategory().toLowerCase().contains(query)
                || report.getAssignedWorker().toLowerCase().contains(query);
    }

    private String getSelectedReportId() {
        int row = reportTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        Object value = tableModel.getValueAt(row, 0);
        return value == null ? null : value.toString();
    }

    private void updateDetailCard() {
        String selectedId = getSelectedReportId();
        if (selectedId == null) {
            detailArea.setText("Select a report from the table to inspect details and dispatch actions.");
            return;
        }
        Optional<ServiceReport> match = registry.findById(selectedId);
        if (match.isPresent()) {
            detailArea.setText(match.get().formatDetailCard());
            detailArea.setCaretPosition(0);
        } else {
            detailArea.setText("Report not found.");
        }
    }

    private void handleDispatch() {
        String reportId = requireSelectedId();
        if (reportId == null) {
            return;
        }
        String workerName = JOptionPane.showInputDialog(
                this,
                "Enter field worker name to assign to " + reportId + ":",
                "Assign & Dispatch Worker",
                JOptionPane.QUESTION_MESSAGE);
        if (workerName == null) {
            return;
        }
        try {
            dispatchEngine.dispatch(reportId, workerName);
            refreshTable();
            JOptionPane.showMessageDialog(
                    this,
                    "Report " + reportId + " dispatched to " + workerName.trim() + ".",
                    "Dispatch Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AddisPulseException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleResolve() {
        String reportId = requireSelectedId();
        if (reportId == null) {
            return;
        }
        try {
            dispatchEngine.resolve(reportId);
            refreshTable();
            JOptionPane.showMessageDialog(
                    this,
                    "Report " + reportId + " marked as RESOLVED.",
                    "Report Resolved",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AddisPulseException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleClose() {
        String reportId = requireSelectedId();
        if (reportId == null) {
            return;
        }
        try {
            dispatchEngine.close(reportId);
            refreshTable();
            JOptionPane.showMessageDialog(
                    this,
                    "Report " + reportId + " marked as CLOSED.",
                    "Report Closed",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (AddisPulseException ex) {
            showError(ex.getMessage());
        }
    }

    private String requireSelectedId() {
        String reportId = getSelectedReportId();
        if (reportId == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a report from the table first.",
                    "No Report Selected",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return reportId;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Action Not Permitted",
                JOptionPane.ERROR_MESSAGE);
    }
}
