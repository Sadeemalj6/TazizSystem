/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package taziz;

import java.io.*;
import java.net.*;
import java.nio.charset.*;
import java.util.*;

public class Server {

    public static void main(String[] args) {

        // Create a server socket on port 8189
        try (ServerSocket server = new ServerSocket(8189)) {

            System.out.println("TAAZIZ Server is running...");

            // Keep the server running to receive client requests
            while (true) {

                // Accept a client connection and create streams
                try (Socket incoming = server.accept();
                     InputStream inStream = incoming.getInputStream();
                     OutputStream outStream = incoming.getOutputStream();
                     Scanner in = new Scanner(inStream,
                             StandardCharsets.UTF_8.name());
                     PrintWriter out = new PrintWriter(
                             new OutputStreamWriter(outStream,
                                     StandardCharsets.UTF_8), true)) {

                    System.out.println("Client connected");

                    // Receive the client request
                    if (in.hasNextLine()) {

                        String request = in.nextLine();

                        // Split the request into separate fields
                        String[] data = request.split("\\|", -1);

                        // Display only the request type to avoid logging passwords
                        System.out.println("Request: " + data[0]);

                        // Handle adding a new event
                        if (data[0].equals("ADD_EVENT")
                                && data.length == 7) {

                            try {

                                // Extract event information
                                String name = data[1];
                                String date = data[2];
                                String time = data[3];
                                String location = data[4];
                                int seats = Integer.parseInt(data[5]);
                                String adminName = data[6];

                                // Save the event in the database
                                EventFile.addEvent(name, date, time,
                                        location, seats, adminName);

                                // Send a success response
                                out.println("SUCCESS");

                            } catch (IOException | IllegalArgumentException e) {

                                out.println("ERROR");
                            }

                        // Handle retrieving all events
                        } else if (data[0].equals("GET_EVENTS")) {

                            try {

                                // Retrieve events from the database
                                List<Event> events = EventFile.getAllEvents();

                                String response = "";

                                // Convert each event into text
                                for (Event event : events) {

                                    response += eventToString(event) + ";";
                                }

                                // Send all events to the client
                                out.println(response);

                            } catch (IOException e) {

                                out.println("ERROR");
                            }

                        // Handle retrieving a specific event
                        } else if (data[0].equals("GET_EVENT")
                                && data.length == 2) {

                            try {

                                // Extract the event ID
                                long id = Long.parseLong(data[1]);

                                // Retrieve the event from the database
                                Event event = EventFile.getEvent(id);

                                // Check whether the event exists
                                if (event != null) {

                                    out.println(eventToString(event));

                                } else {

                                    out.println("NOT_FOUND");
                                }

                            } catch (IOException | IllegalArgumentException e) {

                                out.println("ERROR");
                            }

                        // Handle event registration
                        } else if (data[0].equals("REGISTER_EVENT")
                                && data.length == 4) {

                            try {

                                // Extract registration information
                                long eventId = Long.parseLong(data[1]);
                                String studentId = data[2];
                                String password = data[3];

                                // Authenticate the student account
                                Account student = AccountFile.authenticate(
                                        studentId, password);

                                // Check whether the account is valid
                                if (student == null || student.isAdmin()) {

                                    out.println("INVALID_ACCOUNT");

                                } else {

                                    // Retrieve the selected event
                                    Event event = EventFile.getEvent(eventId);

                                    // Check whether the event exists
                                    if (event == null) {

                                        out.println("NOT_FOUND");

                                    // Reserve a seat in the database
                                    } else if (!EventFile.reserveSeat(eventId)) {

                                        // No available seats
                                        out.println("NO_SEATS");

                                    } else {

                                        try {

                                            // Retrieve the updated event
                                            Event updated =
                                                    EventFile.getEvent(eventId);

                                            if (updated == null) {

                                                throw new IOException(
                                                        "Event not found");
                                            }

                                            // IO Streams: create the confirmation file
                                            ConfirmationFile.createConfirmation(
                                                    student, updated);

                                            // Send a successful registration response
                                            out.println("SUCCESS");

                                        } catch (IOException e) {

                                            // Restore the seat if confirmation fails
                                            EventFile.restoreSeat(eventId);

                                            out.println("ERROR");
                                        }
                                    }
                                }

                            } catch (IOException | IllegalArgumentException e) {

                                // Handle registration errors
                                out.println("ERROR");
                            }

                        // Handle login requests
                        } else if (data[0].equals("LOGIN")
                                && data.length == 3) {

                            try {

                                // Extract login information
                                String id = data[1];
                                String password = data[2];

                                // Authenticate the account
                                Account account = AccountFile.authenticate(
                                        id, password);

                                // Check whether the account is valid
                                if (account == null) {

                                    // Send login failure response
                                    out.println("INVALID_ACCOUNT");

                                } else {

                                    // Send authenticated account information
                                    out.println("SUCCESS|"
                                            + account.getId() + "|"
                                            + account.getRole() + "|"
                                            + account.getName() + "|"
                                            + account.getUniversityId());
                                }

                            } catch (IOException | IllegalArgumentException e) {

                                // Handle account reading errors
                                out.println("ERROR");
                            }

                        } else {

                            // Handle unknown requests
                            out.println("Invalid request");
                        }
                    }

                } catch (IOException e) {

                    // Handle client communication errors
                    e.printStackTrace();
                }
            }

        } catch (IOException e) {

            // Handle server socket errors
            e.printStackTrace();
        }
    }

    // Convert an Event object into text for network transmission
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
