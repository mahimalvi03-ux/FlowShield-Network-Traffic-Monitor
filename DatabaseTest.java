
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseTest {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/network_monitor";
        String username = "root";
        String password = "Mysql#03";

        try {
            Connection connection = DriverManager.getConnection(
                    url, username, password);

            System.out.println("Connected to MySQL successfully!");
            System.out.println("\n--- NETWORK TRAFFIC RECORDS ---");

            Statement statement = connection.createStatement();

            ResultSet result = statement.executeQuery(
                    "SELECT * FROM traffic_logs");

            while (result.next()) {

                System.out.println("ID: " + result.getInt("id"));
                System.out.println("Source IP: " + result.getString("source_ip"));
                System.out.println("Destination IP: " + result.getString("destination_ip"));
                System.out.println("Protocol: " + result.getString("protocol"));
                System.out.println("Packet Size: " + result.getInt("packet_size"));
                System.out.println("Status: " + result.getString("status"));

                System.out.println("-----------------------------");
            }

            result.close();
            statement.close();
            connection.close();

        } catch (Exception e) {
            System.out.println("Error connecting to database!");
            e.printStackTrace();
        }
    }
}

