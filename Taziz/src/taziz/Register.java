
package taziz;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class Register extends JFrame {

    private final long eventId;
    private JLabel seatsLabel;
    private JButton registerButton;

    public Register(Event event) {

        this.eventId = event.getId();

        // Configure the frame
        setTitle("TAAZIZ - Event Details");
        setSize(500, 370);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create the main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // Create the top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(27, 94, 32));
        topPanel.setPreferredSize(new Dimension(500, 60));

        JLabel logoLabel = new JLabel(
                "TAAZIZ", SwingConstants.CENTER);

        logoLabel.setForeground(Color.WHITE);
        logoLabel.setFont(new Font("Arial", Font.BOLD, 24));

        topPanel.add(logoLabel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Create the event details panel
        JPanel detailsPanel = new JPanel();

        detailsPanel.setLayout(
                new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));

        detailsPanel.setBackground(Color.WHITE);

        detailsPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 40, 15, 40));

        JLabel titleLabel = new JLabel("Event Details");

        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        detailsPanel.add(titleLabel);
        detailsPanel.add(Box.createVerticalStrut(15));

        // Display event information
        addCenteredLabel(detailsPanel,
                "Event Name: " + event.getName(), true);

        addCenteredLabel(detailsPanel,
                "Date: " + event.getDate(), false);

        addCenteredLabel(detailsPanel,
                "Time: " + event.getTime(), false);

        addCenteredLabel(detailsPanel,
                "Location: " + event.getLocation(), false);

        // Display the available seats
        seatsLabel = new JLabel(
                "Available Seats: " + event.getAvailableSeats());

        seatsLabel.setFont(new Font("Arial", Font.BOLD, 14));
        seatsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        detailsPanel.add(seatsLabel);
        detailsPanel.add(Box.createVerticalStrut(15));

        // Create the buttons panel
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 0));

        buttonPanel.setBackground(Color.WHITE);

        // Create the registration button
        registerButton = new JButton("Register");

        styleButton(registerButton);

        registerButton.setPreferredSize(
                new Dimension(100, 32));

        registerButton.setEnabled(
                event.getAvailableSeats() > 0);

        // Create the back button
        JButton backButton = new JButton("Back");

        backButton.setPreferredSize(
                new Dimension(100, 32));

        backButton.setFocusPainted(false);

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
        detailsPanel.add(buttonPanel);

        // Handle registration
        registerButton.addActionListener(
                e -> registerForEvent());

        // Return to the available events frame
        backButton.addActionListener(e -> {

            new AvailableEvents().setVisible(true);
            dispose();
        });

        mainPanel.add(detailsPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    // Create a centered label
    private void addCenteredLabel(
            JPanel panel, String text, boolean bold) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial",
                bold ? Font.BOLD : Font.PLAIN, 14));

        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
    }

    // Configure the button appearance
    private void styleButton(JButton button) {

        button.setBackground(new Color(27, 94, 32));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
    }

    // Register the student through the server
    private void registerForEvent() {

        // Retrieve the current student account
        Account student = CurrentUser.getAccount();

        // Check whether the current user is a student
        if (student == null || student.isAdmin()) {

            JOptionPane.showMessageDialog(this,
                    "Please log in with a student account.");

            return;
        }

        try {

            // Networking: send registration request
            String response = Client.registerEvent(
                    eventId, student);

            // Handle successful registration
            if (response.equals("SUCCESS")) {

                JOptionPane.showMessageDialog(this,
                        "Registration Successful!");

                refreshSeats();

            } else if (response.equals("NO_SEATS")) {

                // Handle unavailable seats
                seatsLabel.setText("Available Seats: 0");
                registerButton.setEnabled(false);

                JOptionPane.showMessageDialog(this,
                        "Sorry, no seats are available.");

            } else if (response.equals("NOT_FOUND")) {

                // Handle a missing event
                JOptionPane.showMessageDialog(this,
                        "This event could not be found.");

            } else if (response.equals("INVALID_ACCOUNT")) {

                // Handle an invalid student account
                JOptionPane.showMessageDialog(this,
                        "Invalid student account.");

            } else {

                // Handle server errors
                JOptionPane.showMessageDialog(this,
                        "Could not process registration.");
            }

        } catch (IOException ex) {

            // Handle network communication errors
            JOptionPane.showMessageDialog(this,
                    "Communication error: " + ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Refresh the number of available seats
    private void refreshSeats() throws IOException {

        // Networking: retrieve updated event details
        Event latest = Client.getEvent(eventId);

        if (latest != null) {

            seatsLabel.setText(
                    "Available Seats: "
                    + latest.getAvailableSeats());

            registerButton.setEnabled(
                    latest.getAvailableSeats() > 0);
        }
    }
}
