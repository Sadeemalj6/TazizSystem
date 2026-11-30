
package taziz;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public final class EventFile {

    private EventFile() {
    }

    // Generate the next event ID
    private static long getNextId() throws SQLException {

        String sql = "SELECT MAX(id) FROM Events";

        try (Connection conn = DatabaseConnection.connect();
             Statement stat = conn.createStatement();
             ResultSet rs = stat.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getLong(1) + 1;
            }
        }

        return 1;
    }

    // Add a new event
    public static synchronized Event addEvent(String name, String date,
            String time, String location, int seats, String adminName)
            throws IOException {

        if (seats <= 0) {
            throw new IllegalArgumentException(
                    "Seats must be greater than zero.");
        }

        try {
            long id = getNextId();

            Event event = new Event(id, name, date, time,
                    location, seats, seats, adminName);

            saveToDatabase(event);

            return event;

        } catch (SQLException ex) {
            throw new IOException(ex.getMessage(), ex);
        }
    }

    // Get all events
    public static synchronized List<Event> getAllEvents()
            throws IOException {

        try {
            return getAllEventsFromDatabase();

        } catch (SQLException ex) {
            throw new IOException(ex.getMessage(), ex);
        }
    }

    // Get a specific event by ID
    public static synchronized Event getEvent(long eventId)
            throws IOException {

        String sql = "SELECT * FROM Events WHERE id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stat = conn.prepareStatement(sql)) {

            stat.setLong(1, eventId);

            try (ResultSet rs = stat.executeQuery()) {

                if (rs.next()) {
                    return new Event(
                            rs.getLong("id"),
                            rs.getString("name"),
                            rs.getString("date"),
                            rs.getString("time"),
                            rs.getString("location"),
                            rs.getInt("totalSeats"),
                            rs.getInt("availableSeats"),
                            rs.getString("adminName")
                    );
                }
            }

        } catch (SQLException ex) {
            throw new IOException(ex.getMessage(), ex);
        }

        return null;
    }

    // Reserve one available seat
    public static synchronized boolean reserveSeat(long eventId)
            throws IOException {

        String sql = "UPDATE Events SET availableSeats = availableSeats - 1 "
                + "WHERE id = ? AND availableSeats > 0";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stat = conn.prepareStatement(sql)) {

            stat.setLong(1, eventId);

            int rows = stat.executeUpdate();

            return rows > 0;

        } catch (SQLException ex) {
            throw new IOException(ex.getMessage(), ex);
        }
    }

    // Restore one seat when needed
    public static synchronized void restoreSeat(long eventId)
            throws IOException {

        String sql = "UPDATE Events SET availableSeats = availableSeats + 1 "
                + "WHERE id = ? AND availableSeats < totalSeats";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stat = conn.prepareStatement(sql)) {

            stat.setLong(1, eventId);

            stat.executeUpdate();

        } catch (SQLException ex) {
            throw new IOException(ex.getMessage(), ex);
        }
    }

    // Save an event to the database
    private static void saveToDatabase(Event event)
            throws SQLException {

        String sql = "INSERT INTO Events "
                + "(id, name, date, time, location, totalSeats, "
                + "availableSeats, adminName) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stat = conn.prepareStatement(sql)) {

            stat.setLong(1, event.getId());
            stat.setString(2, event.getName());
            stat.setString(3, event.getDate());
            stat.setString(4, event.getTime());
            stat.setString(5, event.getLocation());
            stat.setInt(6, event.getTotalSeats());
            stat.setInt(7, event.getAvailableSeats());
            stat.setString(8, event.getAdminName());

            stat.executeUpdate();
        }
    }

    // Read all events from the database
    public static List<Event> getAllEventsFromDatabase()
            throws SQLException {

        List<Event> events = new ArrayList<>();

        try (Connection conn = DatabaseConnection.connect();
             Statement stat = conn.createStatement();
             ResultSet rs = stat.executeQuery("SELECT * FROM Events")) {

            while (rs.next()) {

                Event event = new Event(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("date"),
                        rs.getString("time"),
                        rs.getString("location"),
                        rs.getInt("totalSeats"),
                        rs.getInt("availableSeats"),
                        rs.getString("adminName")
                );

                events.add(event);
            }
        }

        return events;
    }
}
