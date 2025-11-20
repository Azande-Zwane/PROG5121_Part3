package com.mycompany.poe_part2;

import javax.swing.JOptionPane;
import java.util.*;
import java.io.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class POE_Part2 {

    private static boolean exit = false;
    private static int totalMessages = 0;
    private static int messageCounter = 0;
    private static int maxMessages = 0;
    private static boolean loggedIn = false;

    private static final List<JSONObject> sentMessages = new ArrayList<>();
    private static final JSONArray storedMessagesJSON = new JSONArray();

    public static void main(String[] args) {

        JOptionPane.showMessageDialog(null, "Welcome to CrypTalk.");

        loggedIn = login();
        if (!loggedIn) {
            JOptionPane.showMessageDialog(null, "Exiting application. Login required.");
            return;
        }

        try {
            maxMessages = Integer.parseInt(
                    JOptionPane.showInputDialog("How many messages would you like to send?")
            );
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid number. Exiting program.");
            return;
        }

        while (!exit) {

            String menu =
                    """
                    Choose an option:

                    1. Send Message
                    2. Show Recently Sent Messages
                    3. Display Sender & Recipient of All Messages
                    4. Display Longest Message
                    5. Search Message by ID
                    6. Search Messages by Recipient
                    7. Delete Message by Hash
                    8. Full Message Report
                    9. Quit
                    """;

            int choice = -1;
            try {
                choice = Integer.parseInt(JOptionPane.showInputDialog(menu)) - 1;
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Invalid choice.");
                continue;
            }

            switch (choice) {
                case 0 -> sendMessage();
                case 1 -> showRecentlySentMessages();
                case 2 -> displaySendersAndRecipients();
                case 3 -> displayLongestMessage();
                case 4 -> searchByMessageID();
                case 5 -> searchByRecipient();
                case 6 -> deleteByHash();
                case 7 -> fullMessageReport();
                case 8 -> exit = true;
                default -> JOptionPane.showMessageDialog(null, "Invalid Option.");
            }

            saveMessagesToJSON();
        }
    }

    // ---------------------------------------------------
    // LOGIN
    // ---------------------------------------------------
    static boolean login() {
        String username = JOptionPane.showInputDialog("Enter Username:");
        String password = JOptionPane.showInputDialog("Enter Password:");

        if ("az_".equalsIgnoreCase(username) && "azandeZwane@1".equals(password)) {
            JOptionPane.showMessageDialog(null, "Login successful!");
            return true;
        }
        JOptionPane.showMessageDialog(null, "Login failed.");
        return false;
    }

    // ---------------------------------------------------
    // SEND MESSAGE
    // ---------------------------------------------------
    static void sendMessage() {

        if (totalMessages >= maxMessages) {
            JOptionPane.showMessageDialog(null, "You have reached your message limit.");
            return;
        }

        long messageId = 100000000000L + Math.abs(new Random().nextLong() % 900000000000L);
        messageCounter++;

        String recipient = JOptionPane.showInputDialog("Enter receiver number (+CCXXXXXXXXXX):");
        recipient = validateRecipient(recipient);
        if (recipient == null) return;

        String message = JOptionPane.showInputDialog("Enter your message (max 250 chars):");
        if (message == null || message.length() > 250) {
            JOptionPane.showMessageDialog(null, "Invalid message length.");
            return;
        }

        String hash = createHash(messageId, messageCounter, message);

        JSONObject msg = new JSONObject();
        msg.put("MessageID", messageId);
        msg.put("MessageHash", hash);
        msg.put("Sender", "az_");
        msg.put("Recipient", recipient);
        msg.put("Message", message);

        String[] actions = {"Send", "Disregard", "Store"};
        int action = JOptionPane.showOptionDialog(
                null, "Choose what to do:", "Message Options",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, actions, actions[0]
        );

        if (action == 1) {
            JOptionPane.showMessageDialog(null, "Message disregarded.");
            return;
        }

        if (action == 2) {
            storedMessagesJSON.add(msg);
            JOptionPane.showMessageDialog(null, "Message stored (not sent).");
            return;
        }

        sentMessages.add(msg);
        totalMessages++;

        JOptionPane.showMessageDialog(null,
                """
                Message Sent!
                Message ID: """ + messageId +
                        "\nMessage Hash: " + hash +
                        "\nRecipient: " + recipient +
                        "\nMessage: " + message);
    }

    // ---------------------------------------------------
    // HASH GENERATION
    // ---------------------------------------------------
    static String createHash(long id, int counter, String msg) {
        String[] words = msg.trim().split("\\s+");
        String first = words[0].toUpperCase();
        String last = words.length > 1 ? words[words.length - 1].toUpperCase() : "";
        return String.format("%02d:%d:%s%s", id % 100, counter, first, last);
    }

    // ---------------------------------------------------
    // MENU OPTIONS
    // ---------------------------------------------------
    static void showRecentlySentMessages() {

        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages sent yet.");
            return;
        }

        StringBuilder sb = new StringBuilder("Recently Sent Messages:\n");

        int count = Math.min(5, sentMessages.size());
        for (int i = sentMessages.size() - count; i < sentMessages.size(); i++) {
            JSONObject msg = sentMessages.get(i);
            sb.append("\nID: ").append(msg.get("MessageID"))
                    .append("\nRecipient: ").append(msg.get("Recipient"))
                    .append("\nMessage: ").append(msg.get("Message"))
                    .append("\n--------------------------");
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    static void displaySendersAndRecipients() {

        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages found.");
            return;
        }

        StringBuilder sb = new StringBuilder("Senders & Recipients:\n");

        for (JSONObject msg : sentMessages) {
            sb.append("Sender: ").append(msg.get("Sender"))
                    .append("  →  Recipient: ").append(msg.get("Recipient"))
                    .append("\n");
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    static void displayLongestMessage() {

        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages available.");
            return;
        }

        JSONObject longest = Collections.max(sentMessages,
                Comparator.comparingInt(m -> m.get("Message").toString().length()));

        JOptionPane.showMessageDialog(null,
                "Longest Message:\n" +
                        "Sender: " + longest.get("Sender") +
                        "\nRecipient: " + longest.get("Recipient") +
                        "\nMessage: " + longest.get("Message"));
    }

    static void searchByMessageID() {

        String idInput = JOptionPane.showInputDialog("Enter Message ID:");

        for (JSONObject msg : sentMessages) {
            if (msg.get("MessageID").toString().equals(idInput)) {
                JOptionPane.showMessageDialog(null,
                        "Found Message:\nRecipient: " + msg.get("Recipient") +
                                "\nMessage: " + msg.get("Message"));
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "Message ID not found.");
    }

    static void searchByRecipient() {

        String number = JOptionPane.showInputDialog("Enter recipient number:");

        StringBuilder sb = new StringBuilder("Messages sent to " + number + ":\n");

        boolean found = false;

        for (JSONObject msg : sentMessages) {
            if (msg.get("Recipient").toString().equals(number)) {
                found = true;
                sb.append("ID: ").append(msg.get("MessageID"))
                        .append(" | Message: ").append(msg.get("Message"))
                        .append("\n");
            }
        }

        JOptionPane.showMessageDialog(null, found ? sb.toString() : "No messages found.");
    }

    static void deleteByHash() {

        String input = JOptionPane.showInputDialog("Enter Message Hash:");

        Iterator<JSONObject> iterator = sentMessages.iterator();

        while (iterator.hasNext()) {
            JSONObject msg = iterator.next();
            if (msg.get("MessageHash").equals(input)) {
                iterator.remove();
                totalMessages--;
                JOptionPane.showMessageDialog(null, "Message deleted.");
                return;
            }
        }

        JOptionPane.showMessageDialog(null, "Hash not found.");
    }

    static void fullMessageReport() {

        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages available.");
            return;
        }

        StringBuilder sb = new StringBuilder("Full Message Report:\n");

        for (JSONObject msg : sentMessages) {
            sb.append("\nID: ").append(msg.get("MessageID"))
                    .append("\nHash: ").append(msg.get("MessageHash"))
                    .append("\nSender: ").append(msg.get("Sender"))
                    .append("\nRecipient: ").append(msg.get("Recipient"))
                    .append("\nMessage: ").append(msg.get("Message"))
                    .append("\n--------------------------");
        }

        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // ---------------------------------------------------
    // RECIPIENT VALIDATION
    // ---------------------------------------------------
    private static String validateRecipient(String num) {

        if (num == null) return null;

        if (!num.matches("\\+\\d{9,12}")) {
            JOptionPane.showMessageDialog(null,
                    "Invalid format. Must include international code.\nExample: +27831234567");
            return null;
        }

        JOptionPane.showMessageDialog(null, "Recipient number captured.");
        return num;
    }

    // ---------------------------------------------------
    // SAVE JSON
    // ---------------------------------------------------
    static void saveMessagesToJSON() {
        try (FileWriter file = new FileWriter("storedMessages.json")) {
            file.write(storedMessagesJSON.toJSONString());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving JSON.");
        }
    }
}
