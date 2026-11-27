import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TrafficDatabaseAnalyzer {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/network_monitor";
        String user = "root";
        String password = "Mysql#03";

        try (Connection con = DriverManager.getConnection(
                url, user, password)) {

            String selectQuery =
                "SELECT id, protocol, packet_size FROM traffic_logs";

            String updateQuery =
                "UPDATE traffic_logs SET risk_score=?, risk_level=?, reason=?, recommendation=? WHERE id=?";

            PreparedStatement selectStmt =
                con.prepareStatement(selectQuery);

            PreparedStatement updateStmt =
                con.prepareStatement(updateQuery);

            ResultSet rs = selectStmt.executeQuery();

            while (rs.next()) {

                int id = rs.getInt("id");
                String protocol = rs.getString("protocol");
                int packetSize = rs.getInt("packet_size");

                TrafficAnalyzer.AnalysisResult result =
                    TrafficAnalyzer.analyzeTraffic(
                        protocol, packetSize);

                updateStmt.setInt(1, result.riskScore);
                updateStmt.setString(2, result.riskLevel);
                updateStmt.setString(3, result.reason);
                updateStmt.setString(4, result.recommendation);
                updateStmt.setInt(5, id);

                updateStmt.executeUpdate();

                System.out.println("Record ID: " + id);
                result.display();
            }

            System.out.println("Database analysis completed!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}