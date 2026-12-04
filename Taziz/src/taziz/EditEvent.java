package taziz;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class EditEvent extends JFrame {

    private JComboBox<Event> eventComboBox;

    private JTextField nameField;
    private JTextField dateField;
    private JTextField timeField;
    private JTextField locationField;
    private JTextField seatsField;

    public EditEvent() {

        setTitle("Edit Event");
        setSize(500, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        mainPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Edit Event");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        // Event selection.
        addLabel(mainPanel, "Select Event:");

        eventComboBox = new JComboBox<>();
        eventComboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        mainPanel.add(eventComboBox);

        mainPanel.add(Box.createVerticalStrut(15));

        // Event name.
        addLabel(mainPanel, "Event Name:");
        nameField = addTextField(mainPanel);

        // Date.
        addLabel(mainPanel, "Date:");
        dateField = addTextField(mainPanel);

        // Time.
        addLabel(mainPanel, "Time:");
        timeField = addTextField(mainPanel);

        // Location.
        addLabel(mainPanel, "Location:");
        locationField = addTextField(mainPanel);

        // Total seats.
        addLabel(mainPanel, "Total Seats:");
        seatsField = addTextField(mainPanel);

        mainPanel.add(Box.createVerticalStrut(20));

        JButton updateButton = new JButton("Update Event");
        updateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateButton.setPreferredSize(new Dimension(180, 40));
        updateButton.setMaximumSize(new Dimension(180, 40));

        mainPanel.add(updateButton);

        add(mainPanel);

        // Load events from server.
        loadEvents();

        // Fill fields when selecting an event.
        eventComboBox.addActionListener(e -> fillEventFields());

        // Update selected event.
        updateButton.addActionListener(e -> updateSelectedEvent());
    }

    private void addLabel(JPanel panel, String text) {

        JLabel label = new JLabel(text);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setFont(new Font("Arial", Font.BOLD, 13));

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
    }

    private JTextField addTextField(JPanel panel) {

        JTextField field = new JTextField();

        field.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 35));

        panel.add(field);
        panel.add(Box.createVerticalStrut(12));

        return field;
    }

    // Load all events into the combo box.
    private void loadEvents() {

        try {

            List<Event> events = Client.getAllEvents();

            eventComboBox.removeAllItems();

            for (Event event : events) {
                eventComboBox.addItem(event);
            }

            if (events.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "There are no events available.",
                        "No Events",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load events: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Display selected event information.
    private void fillEventFields() {

        Event selectedEvent =
                (Event) eventComboBox.getSelectedItem();

        if (selectedEvent == null) {
            return;
        }

        nameField.setText(selectedEvent.getName());
        dateField.setText(selectedEvent.getDate());
        timeField.setText(selectedEvent.getTime());
        locationField.setText(selectedEvent.getLocation());
        seatsField.setText(
                String.valueOf(selectedEvent.getTotalSeats()));
    }

    // Send the updated event information to the server.
    private void updateSelectedEvent() {

        Event selectedEvent =
                (Event) eventComboBox.getSelectedItem();

        if (selectedEvent == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an event.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String name = nameField.getText().trim();
        String date = dateField.getText().trim();
        String time = timeField.getText().trim();
        String location = locationField.getText().trim();
        String seatsText = seatsField.getText().trim();

        if (name.isEmpty()
                || date.isEmpty()
                || time.isEmpty()
                || location.isEmpty()
                || seatsText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            int totalSeats = Integer.parseInt(seatsText);

            if (totalSeats <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Total seats must be greater than zero.",
                        "Invalid Seats",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String response = Client.updateEvent(
                    selectedEvent.getId(),
                    name,
                    date,
                    time,
                    location,
                    totalSeats
            );

            if (response.equals("SUCCESS")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Event updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadEvents();

            } else if (response.equals("NOT_FOUND")) {

                JOptionPane.showMessageDialog(
                        this,
                        "The selected event was not found.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

            } else if (response.equals("INVALID_DATA")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid event information. Make sure the new "
                        + "capacity is not less than the number of "
                        + "reserved seats.",
                        "Invalid Data",
                        JOptionPane.WARNING_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not update the event.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid number for total seats.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Connection error: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
