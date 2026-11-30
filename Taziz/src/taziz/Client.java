/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package taziz;

import java.io.*;
import java.net.*;
import java.nio.charset.*;
import java.util.*;

public class Client {

    // Send a request to the server and receive its response
    public static String sendRequest(String request)
            throws IOException {

        // Connect to the server and create communication streams
        try (Socket socket = new Socket("localhost", 8189);
             InputStream inStream = socket.getInputStream();
             OutputStream outStream = socket.getOutputStream();
             Scanner in = new Scanner(inStream,
                     StandardCharsets.UTF_8.name());
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(outStream,
                             StandardCharsets.UTF_8), true)) {

            // Send the request to the server
            out.println(request);

            // Receive the server response
            if (in.hasNextLine()) {
                return in.nextLine();
            }

            // Handle missing server response
            throw new IOException("No response from server");
        }
    }

    // Convert received text into an Event object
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

    // Request all available events from the server
    public static List<Event> getAllEvents()
            throws IOException {

        List<Event> events = new ArrayList<>();

        // Send a request to retrieve all events
        String response = sendRequest("GET_EVENTS");

        // Check for server errors
        if (response.equals("ERROR")) {
            throw new IOException("Could not read events");
        }

        // Convert each received record into an Event object
        if (!response.isEmpty()) {

            String[] records = response.split(";");

            for (String record : records) {
                events.add(stringToEvent(record));
            }
        }

        return events;
    }

    // Request a specific event using its ID
    public static Event getEvent(long eventId)
            throws IOException {

        String response = sendRequest("GET_EVENT|" + eventId);

        // Check for server errors
        if (response.equals("ERROR")) {
            throw new IOException("Could not read event");
        }

        // Return null if the event does not exist
        if (response.equals("NOT_FOUND")) {
            return null;
        }

        // Convert the received text into an Event object
        return stringToEvent(response);
    }

    // Send an event registration request to the server
    public static String registerEvent(long eventId, Account student)
            throws IOException {

        // Prepare the registration request
        String request = "REGISTER_EVENT|"
                + eventId + "|"
                + student.getId() + "|"
                + student.getPassword();

        // Send the request and return the registration result
        return sendRequest(request);
    }

    // Authenticate a user through the server
    public static Account login(String id, String password)
            throws IOException {

        // Prepare and send the login request
        String request = "LOGIN|" + id + "|" + password;

        String response = sendRequest(request);

        // Return null if the login information is incorrect
        if (response.equals("INVALID_ACCOUNT")) {
            return null;
        }

        // Check for server errors
        if (response.equals("ERROR")) {
            throw new IOException("Could not read account data");
        }

        // Split the received account information
        String[] data = response.split("\\|", -1);

        // Validate the server response
        if (data.length != 5
                || !data[0].equals("SUCCESS")
                || data[2].length() != 1) {

            throw new IOException("Invalid server response");
        }

        // Create an Account object from the received information
        return new Account(
                data[1],
                password,
                data[2].charAt(0),
                data[3],
                data[4]
        );
    }
}
