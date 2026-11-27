
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import java.awt.*;
import java.sql.*;

public class Dashboard extends JFrame {

    JLabel totalLabel, highLabel, mediumLabel, lowLabel;
    RiskChartPanel riskChart;
    JPanel statsPanel;
    JLabel protocolLabel;
    JLabel alertLabel;

    int tcpCount = 0;
int udpCount = 0;
int icmpCount = 0;

    JTable table;
    DefaultTableModel model;
    JTextField searchField;
    JComboBox<String> riskFilter;
    JComboBox<String> statusBox;
    TableRowSorter<DefaultTableModel> sorter;

    String url = "jdbc:mysql://localhost:3306/network_monitor";
    String user = "root";
    String password = "Mysql#03";

    public Dashboard() {

        setTitle("FlowShield - Network Security Monitor");
        setSize(1300, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel(
            "FlowShield - Network Traffic Risk Monitor",
            SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(heading, BorderLayout.NORTH);

        totalLabel = new JLabel("Total: 0");
        highLabel = new JLabel("High Risk: 0");
        mediumLabel = new JLabel("Medium Risk: 0");
        lowLabel = new JLabel("Low Risk: 0");
        protocolLabel = new JLabel("TCP: 0 | UDP: 0 | ICMP: 0");

        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        highLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mediumLabel.setFont(new Font("Arial", Font.BOLD, 16));
        lowLabel.setFont(new Font("Arial", Font.BOLD, 16));

        statsPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        statsPanel.add(totalLabel);
        statsPanel.add(highLabel);
        statsPanel.add(mediumLabel);
        statsPanel.add(lowLabel);
        statsPanel.add(protocolLabel);
        alertLabel = new JLabel("Security Status: Monitoring Traffic");
alertLabel.setFont(new Font("Arial", Font.BOLD, 16));
alertLabel.setForeground(Color.BLUE);
statsPanel.add(alertLabel);

        searchField = new JTextField(20);
        riskFilter = new JComboBox<>(
            new String[]{"All", "High", "Medium", "Low"});

        JButton resetButton = new JButton("Reset");

        JPanel filterPanel = new JPanel();
        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(new JLabel("Risk:"));
        filterPanel.add(riskFilter);
        filterPanel.add(resetButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
topPanel.add(statsPanel, BorderLayout.NORTH);

riskChart = new RiskChartPanel();
topPanel.add(riskChart, BorderLayout.CENTER);

topPanel.add(filterPanel, BorderLayout.SOUTH);

        model = new DefaultTableModel(
            new String[]{
                "ID", "Source IP", "Destination IP",
                "Protocol", "Packet Size", "Risk Score",
                "Risk Level", "Reason", "Recommendation",
                "Incident Status"
            }, 0);

        table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {

    @Override
    public java.awt.Component getTableCellRendererComponent(
        JTable table, Object value, boolean isSelected,
        boolean hasFocus, int row, int column) {

        java.awt.Component component = super.getTableCellRendererComponent(
            table, value, isSelected, hasFocus, row, column
        );

        int modelRow = table.convertRowIndexToModel(row);
        Object riskValue = model.getValueAt(modelRow, 6);

        if (!isSelected) {
            if ("High".equalsIgnoreCase(String.valueOf(riskValue))) {
                component.setBackground(new java.awt.Color(255, 220, 220));
            } else if ("Medium".equalsIgnoreCase(String.valueOf(riskValue))) {
                component.setBackground(new java.awt.Color(255, 235, 200));
            } else {
                component.setBackground(new java.awt.Color(220, 255, 220));
            }
        } else {
            component.setBackground(table.getSelectionBackground());
        }

        component.setForeground(isSelected
            ? table.getSelectionForeground()
            : table.getForeground());

        return component;
    }
});

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Incident management panel
        statusBox = new JComboBox<>(
            new String[]{"New", "Investigating", "Resolved"});

        JButton updateStatusButton =
            new JButton("Update Incident Status");

        JPanel incidentPanel = new JPanel();

        incidentPanel.add(new JLabel("Selected Incident Status:"));
        incidentPanel.add(statusBox);
        incidentPanel.add(updateStatusButton);

        JButton refreshButton = new JButton("Refresh Traffic");
        JButton exportButton = new JButton("Export CSV");
        JButton addTrafficButton = new JButton("Add Traffic");
        JButton suspiciousIPButton = new JButton("Suspicious IPs");
        JButton detailsButton = new JButton("Incident Details");

        addTrafficButton.addActionListener(e -> addTraffic());
        exportButton.addActionListener(e -> exportCSV());
        suspiciousIPButton.addActionListener(e -> showSuspiciousIPs());
        detailsButton.addActionListener(e -> showIncidentDetails());

        JPanel bottomPanel = new JPanel(new BorderLayout());
bottomPanel.add(incidentPanel, BorderLayout.NORTH);

JPanel buttonPanel = new JPanel();
buttonPanel.add(refreshButton);
buttonPanel.add(exportButton);
buttonPanel.add(addTrafficButton);
buttonPanel.add(suspiciousIPButton);
buttonPanel.add(detailsButton);

bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Search functionality
        searchField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {

                public void insertUpdate(
                    javax.swing.event.DocumentEvent e) {
                    filterTable();
                }

                public void removeUpdate(
                    javax.swing.event.DocumentEvent e) {
                    filterTable();
                }

                public void changedUpdate(
                    javax.swing.event.DocumentEvent e) {
                    filterTable();
                }
            });

        riskFilter.addActionListener(e -> filterTable());

        resetButton.addActionListener(e -> {
            searchField.setText("");
            riskFilter.setSelectedItem("All");
            filterTable();
        });

        // When a table row is selected, show its status
        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() != -1) {

                int viewRow = table.getSelectedRow();
                int modelRow = table.convertRowIndexToModel(viewRow);

                String currentStatus =
                    model.getValueAt(modelRow, 9).toString();

                statusBox.setSelectedItem(currentStatus);
            }
        });

        // Update incident status in database
        updateStatusButton.addActionListener(e -> updateIncidentStatus());

        refreshButton.addActionListener(e -> loadData());

        loadData();
    }

    private void filterTable() {

        String searchText = searchField.getText().trim();
        String selectedRisk = (String) riskFilter.getSelectedItem();

        RowFilter<DefaultTableModel, Object> filter =
            new RowFilter<DefaultTableModel, Object>() {

                public boolean include(
                    Entry<? extends DefaultTableModel,
                    ? extends Object> entry) {

                    boolean matchesSearch = true;
                    boolean matchesRisk = true;

                    if (!searchText.isEmpty()) {

                        matchesSearch = false;

                        for (int i = 1; i <= 4; i++) {

                            String value = entry.getStringValue(i);

                            if (value.toLowerCase().contains(
                                searchText.toLowerCase())) {
                                matchesSearch = true;
                                break;
                            }
                        }
                    }

                    if (!"All".equals(selectedRisk)) {
                        matchesRisk = selectedRisk.equalsIgnoreCase(
                            entry.getStringValue(6));
                    }

                    return matchesSearch && matchesRisk;
                }
            };

        sorter.setRowFilter(filter);
    }

    private void loadData() {

        model.setRowCount(0);

        tcpCount = 0;
udpCount = 0;
icmpCount = 0;

        int total = 0;
        int high = 0;
        int medium = 0;
        int low = 0;

        try (Connection con =
            DriverManager.getConnection(url, user, password)) {

            String query = "SELECT * FROM traffic_logs ORDER BY id";

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {

                String level = rs.getString("risk_level");
                int score = rs.getInt("risk_score");
                String protocol = rs.getString("protocol");

if ("TCP".equalsIgnoreCase(protocol)) {
    tcpCount++;
} else if ("UDP".equalsIgnoreCase(protocol)) {
    udpCount++;
} else if ("ICMP".equalsIgnoreCase(protocol)) {
    icmpCount++;
}

                total++;

                if ("High".equalsIgnoreCase(level)) {
                    high++;
                } else if ("Medium".equalsIgnoreCase(level)) {
                    medium++;
                } else if ("Low".equalsIgnoreCase(level)) {
                    low++;
                }

                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("source_ip"),
                    rs.getString("destination_ip"),
                    rs.getString("protocol"),
                    rs.getInt("packet_size"),
                    score,
                    level,
                    rs.getString("reason"),
                    rs.getString("recommendation"),
                    rs.getString("incident_status")
                });
            }

            totalLabel.setText("Total: " + total);
            highLabel.setText("High Risk: " + high);
            mediumLabel.setText("Medium Risk: " + medium);
            lowLabel.setText("Low Risk: " + low);

            if (high > 0) {
    alertLabel.setText("ALERT: " + high + " High-Risk Records Detected!");
    alertLabel.setForeground(Color.RED);
} else {
    alertLabel.setText("Security Status: No High-Risk Records");
    alertLabel.setForeground(Color.GREEN);
}

            riskChart.updateCounts(high, medium, low);
            protocolLabel.setText("TCP: " + tcpCount + " | UDP: " + udpCount + " | ICMP: " + icmpCount);

            filterTable();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Database Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateIncidentStatus() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a traffic record first.");

            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = Integer.parseInt(model.getValueAt(modelRow, 0).toString());

        String newStatus = (String) statusBox.getSelectedItem();

        try (Connection con =
            DriverManager.getConnection(url, user, password)) {

            String query =
                "UPDATE traffic_logs SET incident_status=? WHERE id=?";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setString(1, newStatus);
            ps.setInt(2, id);

            ps.executeUpdate();

            model.setValueAt(newStatus, modelRow, 9);

            JOptionPane.showMessageDialog(
                this,
                "Incident status updated successfully!");

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Update Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            Dashboard dashboard = new Dashboard();
            dashboard.setVisible(true);
        });
    }

    public void exportCSV() {

    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Save Traffic Report");

    fileChooser.setSelectedFile(new File("FlowShield_Report.csv"));

    int result = fileChooser.showSaveDialog(this);

    if (result == JFileChooser.APPROVE_OPTION) {

        File file = fileChooser.getSelectedFile();

        try (FileWriter writer = new FileWriter(file)) {

            // Write column headers
            for (int col = 0; col < model.getColumnCount(); col++) {
                writer.write(model.getColumnName(col));

                if (col < model.getColumnCount() - 1) {
                    writer.write(",");
                }
            }

            writer.write("\n");

            // Write table data
            // Write table data
for (int row = 0; row < model.getRowCount(); row++) {

    for (int col = 0; col < model.getColumnCount(); col++) {

        Object value = model.getValueAt(row, col);

        String text = (value == null) ? "" : value.toString();

        text = text.replace("\"", "\"\"");

        writer.write("\"" + text + "\"");

        if (col < model.getColumnCount() - 1) {
            writer.write(",");
        }
    }

    writer.write("\n");
}

            JOptionPane.showMessageDialog(
                this,
                "CSV report exported successfully!",
                "Export Successful",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Error exporting CSV: " + ex.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
public void addTraffic() {

    JTextField sourceField = new JTextField();
    JTextField destinationField = new JTextField();
    JComboBox<String> protocolBox = new JComboBox<>(new String[]{"TCP", "UDP", "ICMP"});
    JTextField packetSizeField = new JTextField();

    JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));

    inputPanel.add(new JLabel("Source IP:"));
    inputPanel.add(sourceField);

    inputPanel.add(new JLabel("Destination IP:"));
    inputPanel.add(destinationField);

    inputPanel.add(new JLabel("Protocol:"));
    inputPanel.add(protocolBox);

    inputPanel.add(new JLabel("Packet Size:"));
    inputPanel.add(packetSizeField);

    int result = JOptionPane.showConfirmDialog(
        this,
        inputPanel,
        "Add New Traffic Record",
        JOptionPane.OK_CANCEL_OPTION,
        JOptionPane.PLAIN_MESSAGE
    );

    if (result == JOptionPane.OK_OPTION) {

        String sourceIP = sourceField.getText().trim();
        String destinationIP = destinationField.getText().trim();
        String protocol = protocolBox.getSelectedItem().toString();
        int packetSize;

        if (sourceIP.isEmpty() || destinationIP.isEmpty() || packetSizeField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }
        if (!isValidIPv4(sourceIP) || !isValidIPv4(destinationIP)) {
    JOptionPane.showMessageDialog(this, "Please enter valid IPv4 addresses.");
    return;
}
if (!isValidIP(sourceIP) || !isValidIP(destinationIP)) {

    JOptionPane.showMessageDialog(
        this,
        "Please enter valid IPv4 addresses (0-255)!",
        "Invalid IP",
        JOptionPane.ERROR_MESSAGE
    );
    return;
}

        try {
            packetSize = Integer.parseInt(packetSizeField.getText().trim());

            if (packetSize <= 0) {
                JOptionPane.showMessageDialog(this, "Packet size must be greater than zero.");
                return;
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Packet size must be a valid number.");
            return;
        }

        try {

            String sql = "INSERT INTO traffic_logs (source_ip, destination_ip, protocol, packet_size, status) VALUES (?, ?, ?, ?, ?)";

            Connection conn = DriverManager.getConnection(url, user, password);

            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setString(1, sourceIP);
            stmt.setString(2, destinationIP);
            stmt.setString(3, protocol);
            stmt.setInt(4, packetSize);
            stmt.setString(5, "New");

            stmt.executeUpdate();

            stmt.close();
            conn.close();

            TrafficDatabaseAnalyzer.main(new String[0]);

            loadData();

            JOptionPane.showMessageDialog(this, "Traffic record added successfully!");

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                this,
                "Error adding traffic: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
public boolean isValidIPv4(String ip) {

    if (ip == null || ip.isEmpty()) {
        return false;
    }

    String[] parts = ip.split("\\.", -1);

    if (parts.length != 4) {
        return false;
    }

    for (String part : parts) {

        if (part.isEmpty()) {
            return false;
        }

        try {
            int number = Integer.parseInt(part);

            if (number < 0 || number > 255) {
                return false;
            }

        } catch (NumberFormatException e) {
            return false;
        }
    }

    return true;
}
private boolean isValidIP(String ip) {
    String[] parts = ip.split("\\.");

    if (parts.length != 4) {
        return false;
    }

    for (String part : parts) {
        try {
            int number = Integer.parseInt(part);

            if (number < 0 || number > 255) {
                return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
    }

    return true;
}
private class RiskChartPanel extends JPanel {

    int high = 0;
    int medium = 0;
    int low = 0;

    public RiskChartPanel() {
        setPreferredSize(new Dimension(500, 220));
        setBackground(Color.WHITE);
    }

    public void updateCounts(int high, int medium, int low) {
        this.high = high;
        this.medium = medium;
        this.low = low;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int maxValue = Math.max(high, Math.max(medium, low));
        int maxBarHeight = 130;

        if (maxValue == 0) {
            maxValue = 1;
        }

        int barWidth = 70;
        int gap = 50;
        int startX = 70;
        int baseY = 170;

        int highHeight = (high * maxBarHeight) / maxValue;
        int mediumHeight = (medium * maxBarHeight) / maxValue;
        int lowHeight = (low * maxBarHeight) / maxValue;

        g2.setColor(Color.RED);
        g2.fillRect(startX, baseY - highHeight, barWidth, highHeight);

        g2.setColor(Color.ORANGE);
        g2.fillRect(startX + barWidth + gap,
                     baseY - mediumHeight, barWidth, mediumHeight);

        g2.setColor(new Color(46, 139, 87));
        g2.fillRect(startX + 2 * (barWidth + gap),
                     baseY - lowHeight, barWidth, lowHeight);

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 14));

        g2.drawString("High (" + high + ")", startX, 195);
        g2.drawString("Medium (" + medium + ")", startX + barWidth + gap - 10, 195);
        g2.drawString("Low (" + low + ")", startX + 2 * (barWidth + gap), 195);
    }
}
private void showSuspiciousIPs() {

    JFrame investigationFrame = new JFrame("Suspicious IP Investigation");
    investigationFrame.setSize(600, 400);
    investigationFrame.setLocationRelativeTo(this);

    DefaultTableModel investigationModel = new DefaultTableModel(
        new String[]{"Source IP", "High Risk Records"}, 0
    );

    JTable investigationTable = new JTable(investigationModel);

    try {

        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/network_monitor",
            "root",
            "Mysql#03"
        );

        String query = "SELECT source_ip, COUNT(*) AS high_count " +
                       "FROM traffic_logs " +
                       "WHERE risk_level = 'High' " +
                       "GROUP BY source_ip " +
                       "HAVING COUNT(*) >= 2 " +
                       "ORDER BY high_count DESC";

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(query);

        while (rs.next()) {

            investigationModel.addRow(new Object[]{
                rs.getString("source_ip"),
                rs.getInt("high_count")
            });
        }

        rs.close();
        stmt.close();
        conn.close();

    } catch (SQLException ex) {

        JOptionPane.showMessageDialog(
            this,
            "Error investigating IPs: " + ex.getMessage()
        );
    }

    investigationFrame.add(new JScrollPane(investigationTable));
    investigationFrame.setVisible(true);
}
private void showIncidentDetails() {

    int selectedRow = table.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(
            this,
            "Please select a traffic record from the table first!",
            "No Record Selected",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    int row = table.convertRowIndexToModel(selectedRow);

    String details =
        "INCIDENT DETAILS\n\n" +
        "ID: " + model.getValueAt(row, 0) + "\n" +
        "Source IP: " + model.getValueAt(row, 1) + "\n" +
        "Destination IP: " + model.getValueAt(row, 2) + "\n" +
        "Protocol: " + model.getValueAt(row, 3) + "\n" +
        "Packet Size: " + model.getValueAt(row, 4) + "\n" +
        "Risk Score: " + model.getValueAt(row, 5) + "\n" +
        "Risk Level: " + model.getValueAt(row, 6) + "\n\n" +
        "Reason:\n" + model.getValueAt(row, 7) + "\n\n" +
        "Recommendation:\n" + model.getValueAt(row, 8) + "\n\n" +
        "Incident Status: " + model.getValueAt(row, 9);

    JOptionPane.showMessageDialog(
        this,
        details,
        "Incident Investigation",
        JOptionPane.INFORMATION_MESSAGE
    );
}
}



    

