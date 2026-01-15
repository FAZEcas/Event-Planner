import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler {

    // Configurare conexiune
    private static final String URL = "jdbc:mysql://localhost:3306/event_planner";
    private static final String USER = "root";

    private static final String PASS = "root1234";

    // Metoda de conectare
    private Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            System.out.println(" Eroare conexiune: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    //  Login cu ROL din DB
    public User validateLogin(String username, String password) {
        String query = "SELECT id, username, role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int id = rs.getInt("id");
                String role = rs.getString("role");
                return new User(id, username, role);
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // Încarcă evenimente
    public List<Event> loadEvents() {
        List<Event> list = new ArrayList<>();
        String query = "SELECT * FROM events"; 

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String title = rs.getString("title");
                String date = rs.getString("event_date");
                String desc = rs.getString("description");
                int priority = rs.getInt("priority");
                boolean cancelled = rs.getBoolean("cancelled");

                Event e = new Event(title, date, desc, priority);
                if (cancelled) e.cancel();
                list.add(e);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // CERINȚA 7: Salvează eveniment nou
    public void saveEvent(Event event) {
        String query = "INSERT INTO events (title, event_date, description, priority, cancelled) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, event.getTitle());
            stmt.setString(2, event.getDate());
            stmt.setString(3, event.getDescription());
            stmt.setInt(4, event.getPriority());
            stmt.setBoolean(5, event.isCancelled());

            stmt.executeUpdate();
            System.out.println(" Eveniment salvat în baza de date!");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Sterge eveniment
    public void deleteEvent(String title) {
        String query = "DELETE FROM events WHERE title = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, title);
            stmt.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void updateStatus(String title, boolean isCancelled) {
        String query = "UPDATE events SET cancelled = ? WHERE title = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setBoolean(1, isCancelled);
            stmt.setString(2, title);
            stmt.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
}