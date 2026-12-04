package taziz;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Client {

    public static String sendRequest(String request) throws IOException {

        try (Socket socket = new Socket("localhost", 8189);
             InputStream inStream = socket.getInputStream();
             OutputStream outStream = socket.getOutputStream();
             Scanner in = new Scanner(
                     inStream, StandardCharsets.UTF_8.name());
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(
                             outStream, StandardCharsets.UTF_8), true)) {

            out.println(request);

            if (in.hasNextLine()) {
                return in.nextLine();
            }

            throw new IOException("No response from server");
        }
    }

    private static Event stringToEvent(String response) {

        String[] data = response.split("\\|", -1);

        return new Event(
                Long.parseLong(data[0]),
                data[1],
                data[2],
                data[3],
                data[4],
                Integer.parseInt(data[5]),
                Integer.parseInt(data[6]),
                data[7]
        );
    }

    // Get all events.
    public static List<Event> getAllEvents() throws IOException {

        List<Event> events = new ArrayList<>();

        String response = sendRequest("GET_EVENTS");

        if (response.equals("ERROR")) {
            throw new IOException("Could not read events");
        }

        if (!response.isEmpty()) {

            for (String record : response.split(";")) {

                if (!record.isEmpty()) {
                    events.add(stringToEvent(record));
                }
            }
        }

        return events;
    }

    // Get one event.
    public static Event getEvent(long eventId) throws IOException {

        String response = sendRequest("GET_EVENT|" + eventId);

        if (response.equals("ERROR")) {
            throw new IOException("Could not read event");
        }

        if (response.equals("NOT_FOUND")) {
            return null;
        }

        return stringToEvent(response);
    }

    // Register for an event.
    public static String registerEvent(
            long eventId, Account student) throws IOException {

        String request = "REGISTER_EVENT|"
                + eventId + "|"
                + student.getId() + "|"
                + student.getPassword();

        return sendRequest(request);
    }

    // Login.
    public static Account login(
            String id, String password) throws IOException {

        String response = sendRequest("LOGIN|" + id + "|" + password);

        if (response.equals("INVALID_ACCOUNT")) {
            return null;
        }

        if (response.equals("ERROR")) {
            throw new IOException("Could not read account data");
        }

        String[] data = response.split("\\|", -1);

        if (data.length != 5
                || !data[0].equals("SUCCESS")
                || data[2].length() != 1) {

            throw new IOException("Invalid server response");
        }

        return new Account(
                data[1],
                password,
                data[2].charAt(0),
                data[3],
                data[4]
        );
    }

    // Update an event.
    public static String updateEvent(
            long eventId,
            String name,
            String date,
            String time,
            String location,
            int totalSeats) throws IOException {

        String request = "EDIT_EVENT|"
                + eventId + "|"
                + name + "|"
                + date + "|"
                + time + "|"
                + location + "|"
                + totalSeats;

        return sendRequest(request);
    }
}
