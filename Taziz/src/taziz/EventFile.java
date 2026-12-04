package taziz;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventFile {

    // Get the next available event ID.
    public static synchronized long getNextId() throws IOException {

        String sql = "SELECT MAX(id) FROM Events";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getLong(1) + 1;
            }

            return 1;

        } catch (SQLException e) {
            throw new IOException("Could not get next event ID", e);
        }
    }

    // Add a new event.
    public static synchronized void addEvent(
            String name,
            String date,
            String time,
            String location,
            int totalSeats,
            String adminName) throws IOException {

        if (name == null || name.trim().isEmpty()
                || date == null || date.trim().isEmpty()
                || time == null || time.trim().isEmpty()
                || location == null || location.trim().isEmpty()
                || adminName == null || adminName.trim().isEmpty()
                || totalSeats <= 0) {

            throw new IllegalArgumentException("Invalid event data");
        }

        String sql = "INSERT INTO Events "
                + "(id, name, date, time, location, totalSeats, "
                + "availableSeats, adminName) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        long id = getNextId();

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);
            stmt.setString(2, name);
            stmt.setString(3, date);
            stmt.setString(4, time);
            stmt.setString(5, location);
            stmt.setInt(6, totalSeats);
            stmt.setInt(7, totalSeats);
            stmt.setString(8, adminName);

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IOException("Could not add event", e);
        }
    }

    // Get all events.
    public static synchronized List<Event> getAllEvents()
            throws IOException {

        List<Event> events = new ArrayList<>();

        String sql = "SELECT * FROM Events ORDER BY id";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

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

            return events;

        } catch (SQLException e) {
            throw new IOException("Could not read events", e);
        }
    }

    // Get one event by ID.
    public static synchronized Event getEvent(long eventId)
            throws IOException {

        String sql = "SELECT * FROM Events WHERE id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);

            try (ResultSet rs = stmt.executeQuery()) {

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

            return null;

        } catch (SQLException e) {
            throw new IOException("Could not get event", e);
        }
    }

    // Update an existing event.
    public static synchronized boolean updateEvent(
            long eventId,
            String name,
            String date,
            String time,
            String location,
            int newTotalSeats) throws IOException {

        if (name == null || name.trim().isEmpty()
                || date == null || date.trim().isEmpty()
                || time == null || time.trim().isEmpty()
                || location == null || location.trim().isEmpty()
                || newTotalSeats <= 0) {

            throw new IllegalArgumentException("Invalid event data");
        }

        String selectSQL = "SELECT totalSeats, availableSeats "
                + "FROM Events WHERE id = ?";

        String updateSQL = "UPDATE Events SET "
                + "name = ?, date = ?, time = ?, location = ?, "
                + "totalSeats = ?, availableSeats = ? "
                + "WHERE id = ?";

        try (Connection conn = DatabaseConnection.connect()) {

            conn.setAutoCommit(false);

            try {

                int oldTotalSeats;
                int oldAvailableSeats;

                // Get the current seat information.
                try (PreparedStatement selectStmt =
                             conn.prepareStatement(selectSQL)) {

                    selectStmt.setLong(1, eventId);

                    try (ResultSet rs = selectStmt.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }

                        oldTotalSeats = rs.getInt("totalSeats");
                        oldAvailableSeats = rs.getInt("availableSeats");
                    }
                }

                // Calculate the number of already reserved seats.
                int reservedSeats = oldTotalSeats - oldAvailableSeats;

                // Do not allow the new capacity to be less than reservations.
                if (newTotalSeats < reservedSeats) {
                    throw new IllegalArgumentException(
                            "New capacity cannot be less than reserved seats"
                    );
                }

                int newAvailableSeats = newTotalSeats - reservedSeats;

                // Update event details.
                try (PreparedStatement updateStmt =
                             conn.prepareStatement(updateSQL)) {

                    updateStmt.setString(1, name);
                    updateStmt.setString(2, date);
                    updateStmt.setString(3, time);
                    updateStmt.setString(4, location);
                    updateStmt.setInt(5, newTotalSeats);
                    updateStmt.setInt(6, newAvailableSeats);
                    updateStmt.setLong(7, eventId);

                    updateStmt.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException | IllegalArgumentException e) {

                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new IOException("Could not update event", e);
        }
    }

    // Reserve one seat.
    public static synchronized boolean reserveSeat(long eventId)
            throws IOException {

        String sql = "UPDATE Events "
                + "SET availableSeats = availableSeats - 1 "
                + "WHERE id = ? AND availableSeats > 0";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new IOException("Could not reserve seat", e);
        }
    }

    // Restore one seat if registration confirmation fails.
    public static synchronized void restoreSeat(long eventId)
            throws IOException {

        String sql = "UPDATE Events "
                + "SET availableSeats = availableSeats + 1 "
                + "WHERE id = ? AND availableSeats < totalSeats";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, eventId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new IOException("Could not restore seat", e);
        }
    }

    // Compatibility method if another class uses this method name.
    public static synchronized List<Event> getAllEventsFromDatabase()
            throws IOException {

        return getAllEvents();
    }
}
