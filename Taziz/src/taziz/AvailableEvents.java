/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package taziz;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class AvailableEvents extends JFrame {

    // Panel used to display available events
    private final JPanel eventsPanel = new JPanel();

    public AvailableEvents() {

        // Configure the frame
        setTitle("Taaziz - Available Events");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Create the main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // Create the header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(27, 94, 32));
        header.setPreferredSize(new Dimension(500, 55));

        JLabel title = new JLabel("Available Events", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        header.add(title);
        mainPanel.add(header, BorderLayout.NORTH);

        // Configure the events panel
        eventsPanel.setLayout(new BoxLayout(eventsPanel, BoxLayout.Y_AXIS));
        eventsPanel.setBackground(Color.WHITE);
        eventsPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 10, 25));

        // Add scrolling support
        JScrollPane scrollPane = new JScrollPane(eventsPanel);
        scrollPane.setBorder(null);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Create the back button
        JButton backButton = new JButton("Back");
        backButton.setBackground(new Color(27, 94, 32));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setPreferredSize(new Dimension(100, 35));

        // Return to the home page
        backButton.addActionListener(e -> {
            new Home().setVisible(true);
            dispose();
        });

        // Create the bottom panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(backButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Load events when the frame opens
        loadEvents();
    }

    // Retrieve and display available events
    private void loadEvents() {

        eventsPanel.removeAll();

        try {

            // Networking: request all events from the server
            List<Event> events = Client.getAllEvents();

            // Display a message if no events are available
            if (events.isEmpty()) {

                JLabel noEvents = new JLabel("No events available.");
                noEvents.setAlignmentX(Component.CENTER_ALIGNMENT);
                eventsPanel.add(noEvents);

            } else {

                // Create a button for each event
                for (Event event : events) {

                    String buttonText = event.getName() + " | Seats: "
                            + event.getAvailableSeats() + " | "
                            + event.getDate();

                    JButton eventButton = new JButton(buttonText);
                    eventButton.setFont(new Font("Arial", Font.BOLD, 13));
                    eventButton.setAlignmentX(Component.CENTER_ALIGNMENT);
                    eventButton.setMaximumSize(new Dimension(420, 45));

                    // Handle event selection
                    eventButton.addActionListener(e -> {

                        try {

                            // Networking: request the latest event details
                            // from the server using the event ID
                            Event latestEvent = Client.getEvent(event.getId());

                            // Check whether the event still exists
                            if (latestEvent == null) {

                                JOptionPane.showMessageDialog(this,
                                        "This event no longer exists.");

                                loadEvents();

                            } else {

                                // Open the registration frame
                                new Register(latestEvent).setVisible(true);
                                dispose();
                            }

                        } catch (IOException ex) {

                            // Handle communication errors
                            JOptionPane.showMessageDialog(this,
                                    "Could not read event: " + ex.getMessage());
                        }
                    });

                    // Add the event button to the panel
                    eventsPanel.add(eventButton);
                    eventsPanel.add(Box.createVerticalStrut(10));
                }
            }

        } catch (IOException ex) {

            // Handle errors when retrieving events from the server
            JOptionPane.showMessageDialog(this,
                    "Could not read events: " + ex.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE);
        }

        // Refresh the events panel
        eventsPanel.revalidate();
        eventsPanel.repaint();
    }

    public static void main(String[] args) {

        // Display the available events frame
        SwingUtilities.invokeLater(
                () -> new AvailableEvents().setVisible(true));
    }
}
