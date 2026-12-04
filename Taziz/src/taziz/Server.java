/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package taziz;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {

    // Thread Pool: allows up to 10 clients to be processed concurrently.
    private static final ExecutorService threadPool =
            Executors.newFixedThreadPool(10);

    public static void main(String[] args) {

        // Create a server socket on port 8189.
        try (ServerSocket server = new ServerSocket(8189)) {

            System.out.println("TAAZIZ Server is running...");

            // Keep accepting new client connections.
            while (true) {

                Socket incoming = server.accept();

                System.out.println("Client connected: "
                        + incoming.getRemoteSocketAddress());

                // Assign each client connection to a worker thread.
                threadPool.execute(() -> handleClient(incoming));
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());

        } finally {
            threadPool.shutdown();
        }
    }

    // Each worker thread handles one client request independently.
    private static void handleClient(Socket incoming) {

        try (Socket socket = incoming;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(
                             socket.getInputStream(),
                             StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(
                             socket.getOutputStream(),
                             StandardCharsets.UTF_8), true)) {

            String request = in.readLine();

            if (request == null) {
                return;
            }

            String[] data = request.split("\\|", -1);

            // Display the request type without logging passwords.
            System.out.println("Request: " + data[0]
                    + " | Thread: " + Thread.currentThread().getName());

            String response = processRequest(data);

            // Send the response to the connected client.
            out.println(response);

        } catch (IOException e) {
            System.err.println("Client communication error: "
                    + e.getMessage());
        }
    }

    // Process the request and return the appropriate response.
    private static String processRequest(String[] data) {

        try {

            // ADD EVENT
            if (data[0].equals("ADD_EVENT") && data.length == 7) {

                String name = data[1];
                String date = data[2];
                String time = data[3];
                String location = data[4];
                int seats = Integer.parseInt(data[5]);
                String adminName = data[6];

                EventFile.addEvent(name, date, time,
                        location, seats, adminName);

                return "SUCCESS";
            }

            // GET ALL EVENTS
            else if (data[0].equals("GET_EVENTS")) {

                List<Event> events = EventFile.getAllEvents();

                StringBuilder response = new StringBuilder();

                for (Event event : events) {
                    response.append(eventToString(event)).append(";");
                }

                return response.toString();
            }

            // GET A SPECIFIC EVENT
            else if (data[0].equals("GET_EVENT")
                    && data.length == 2) {

                long id = Long.parseLong(data[1]);

                Event event = EventFile.getEvent(id);

                if (event != null) {
                    return eventToString(event);
                }

                return "NOT_FOUND";
            }

            // REGISTER FOR AN EVENT
            else if (data[0].equals("REGISTER_EVENT")
                    && data.length == 4) {

                long eventId = Long.parseLong(data[1]);
                String studentId = data[2];
                String password = data[3];

                Account student = AccountFile.authenticate(
                        studentId, password);

                if (student == null || student.isAdmin()) {
                    return "INVALID_ACCOUNT";
                }

                Event event = EventFile.getEvent(eventId);

                if (event == null) {
                    return "NOT_FOUND";
                }

                // Reserve a seat using the synchronized database method.
                if (!EventFile.reserveSeat(eventId)) {
                    return "NO_SEATS";
                }

                try {

                    Event updated = EventFile.getEvent(eventId);

                    if (updated == null) {
                        throw new IOException("Event not found");
                    }

                    // Append the registration confirmation safely.
                    ConfirmationFile.createConfirmation(
                            student, updated);

                    return "SUCCESS";

                } catch (IOException e) {

                    // Restore the reserved seat if confirmation fails.
                    EventFile.restoreSeat(eventId);

                    return "ERROR";
                }
            }

            // LOGIN
            else if (data[0].equals("LOGIN")
                    && data.length == 3) {

                String id = data[1];
                String password = data[2];

                Account account = AccountFile.authenticate(
                        id, password);

                if (account == null) {
                    return "INVALID_ACCOUNT";
                }

                return "SUCCESS|"
                        + account.getId() + "|"
                        + account.getRole() + "|"
                        + account.getName() + "|"
                        + account.getUniversityId();
            }

            // UNKNOWN REQUEST
            else {
                return "Invalid request";
            }

        } catch (IOException | IllegalArgumentException e) {

            System.err.println("Request processing error: "
                    + e.getMessage());

            return "ERROR";
        }
    }

    // Convert an Event object into text for network transmission.
    private static String eventToString(Event event) {

        return event.getId() + "|"
                + event.getName() + "|"
                + event.getDate() + "|"
                + event.getTime() + "|"
                + event.getLocation() + "|"
                + event.getTotalSeats() + "|"
                + event.getAvailableSeats() + "|"
                + event.getAdminName();
    }
}
