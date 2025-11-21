/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package improvep3;

import java.awt.HeadlessException;
import javax.swing.*;
import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * @author RC_Student_Lab
 */
public class MessageService {
    private final List<Message> sentMessages   = new ArrayList<>();
    private final List<Message> storedMessages = new ArrayList<>();
    private final List<Message> disregardedMessages = new ArrayList<>();

    // For quick lookups by ID and hash
    private final Map<String, Message> byId   = new HashMap<>();
    private final Map<String, Message> byHash = new HashMap<>();

    // “Arrays” requested in Part 3 (we’ll expose getters that return String[])
    // We still keep Lists internally and derive arrays on demand.

    private int totalMessagesSent = 0;
    private final SecureRandom random = new SecureRandom();

    // Simple in-memory user store
    private final List<User> users = new ArrayList<>();

    // Inner class to hold user credentials
    private static class User {
        String username;
        String password; // plain text for simplicity (not for production)
        User(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    // ===== Part 2 helpers (kept) =====

    public boolean checkMessageID(String messageId) {
        return messageId != null && messageId.length() <= 10;
    }

    public String checkRecipientCell(String recipient) {
        if (recipient == null) {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
        String trimmed = recipient.replaceAll("\\s+", "");
        boolean ok = (trimmed.startsWith("+") && trimmed.length() <= 12 && trimmed.length() >= 11)
                  || (trimmed.matches("^0\\d{9}$"));
        if (ok) {
            return "Cell phone number successfully captured.";
        }
        return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
    }

    public String validateMessageLength(String text) {
        if (text == null) text = "";
        int len = text.length();
        if (len <= 250) {
            return "Message ready to send.";
        } else {
            int over = len - 250;
            return "Message exceeds 250 characters by " + over + ", please reduce size.";
        }
    }

    public String createMessageHash(String messageId, int numSentCount, String message) {
        String firstTwoDigits = "00";
        if (messageId != null) {
            String digitsOnly = messageId.replaceAll("\\D", "");
            if (digitsOnly.length() >= 2) {
                firstTwoDigits = digitsOnly.substring(0, 2);
            } else if (digitsOnly.length() == 1) {
                firstTwoDigits = "0" + digitsOnly;
            }
        }
        // Per Part 2: include first and last words, all caps. If message empty, use placeholders.
        String firstWord = "";
        String lastWord  = "";
        if (message != null && !message.isBlank()) {
            String[] words = message.trim().split("\\s+");
            firstWord = words[0];
            lastWord  = words[words.length - 1];
        }
        String hash = firstTwoDigits + ":" + numSentCount + ":" + (firstWord + lastWord).toUpperCase();
        return hash;
    }

    // Records a message into the appropriate bucket
    private void indexMessage(Message msg, boolean isSent, boolean isStored, boolean isDisregarded) {
        if (msg == null) return;
        if (isSent) sentMessages.add(msg);
        if (isStored) storedMessages.add(msg);
        if (isDisregarded) disregardedMessages.add(msg);
        byId.put(msg.getMessageId(), msg);
        byHash.put(msg.getMessageHash(), msg);
    }

    public String sendMessageChoice(int option, Message msg) {
        // 1 Send, 2 Disregard, 3 Store
        switch (option) {
            case 1 -> {
                indexMessage(msg, true, false, false);
                totalMessagesSent++;
                return "Message successfully sent.";
            }
            case 2 -> {
                indexMessage(msg, false, false, true);
                return "Press 0 to delete message.";
            }
            case 3 -> {
                indexMessage(msg, false, true, false);
                return "Message successfully stored.";
            }
            default -> {
                return "Invalid option.";
            }
        }
    }

    public String printMessages() {
        if (sentMessages.isEmpty()) return "No messages sent.";
        StringBuilder sb = new StringBuilder();
        for (Message m : sentMessages) {
            sb.append(m.toString()).append("\n---\n");
        }
        return sb.toString().trim();
    }

    public int returnTotalMessages() {
        return totalMessagesSent;
    }

    public String generateMessageId() {
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) sb.append(random.nextInt(10));
        return sb.toString();
    }

    // ===== Part 3 additions =====

    // Derived arrays for tests/reports
    public String[] getSentMessagesArray() {
        return sentMessages.stream().map(Message::getText).toArray(String[]::new);
    }

    public String[] getDisregardedMessagesArray() {
        return disregardedMessages.stream().map(Message::getText).toArray(String[]::new);
    }

    public String[] getStoredMessagesArray() {
        return storedMessages.stream().map(Message::getText).toArray(String[]::new);
    }

    public String[] getMessageHashesArray() {
        return sentMessages.stream().map(Message::getMessageHash).toArray(String[]::new);
    }

    public String[] getMessageIdsArray() {
        return sentMessages.stream().map(Message::getMessageId).toArray(String[]::new);
    }

    // a) Display the sender and recipient of all sent messages.
    // We don’t track sender usernames per message; to satisfy the spec, we’ll
    // label sender as “You” in this CLI implementation.
    public String displaySendersAndRecipientsForSent() {
        if (sentMessages.isEmpty()) return "No messages sent.";
        StringBuilder sb = new StringBuilder();
        for (Message m : sentMessages) {
            sb.append("Sender: You, Recipient: ").append(m.getRecipient())
              .append(", Message: ").append(m.getText()).append("\n");
        }
        return sb.toString().trim();
    }

    // b) Display the longest sent message.
    public String displayLongestSentMessage() {
        if (sentMessages.isEmpty()) return "No messages sent.";
        Message longest = Collections.max(sentMessages, Comparator.comparingInt(m -> m.getText().length()));
        return longest.getText();
    }

    // c) Search for a message ID and display recipient and message.
    public String searchByMessageId(String messageId) {
        Message m = byId.get(messageId);
        if (m == null) return "Message ID not found.";
        return "Recipient: " + m.getRecipient() + "\nMessage: " + m.getText();
    }

    // d) Search all messages sent to a particular recipient (sent or stored).
    public String searchAllForRecipient(String recipient) {
        List<Message> list = new ArrayList<>();
        for (Message m : sentMessages) if (m.getRecipient().equals(recipient)) list.add(m);
        for (Message m : storedMessages) if (m.getRecipient().equals(recipient)) list.add(m);
        if (list.isEmpty()) return "No messages found for recipient " + recipient + ".";
        return list.stream().map(Message::getText).collect(Collectors.joining("\n"));
    }

    // e) Delete a message using the message hash (from any bucket).
    public String deleteByMessageHash(String hash) {
        Message m = byHash.remove(hash);
        if (m == null) return "Message hash not found.";
        byId.remove(m.getMessageId());
        boolean removed = sentMessages.remove(m) | storedMessages.remove(m) | disregardedMessages.remove(m);
        if (removed && sentMessages.contains(m) == false) {
            // if we removed from sent messages, adjust counter
            // Only decrement if it was originally counted as sent.
            // We can detect by checking if m was in sentMessages before removing; we already removed.
            // Simpler: recompute from list size.
            totalMessagesSent = sentMessages.size();
        }
        return "Message \"" + m.getText() + "\" successfully deleted.";
    }

    // f) Display a report listing full details of all sent messages.
    public String displaySentMessagesReport() {
        if (sentMessages.isEmpty()) return "No messages sent.";
        StringBuilder sb = new StringBuilder();
        sb.append("Sent Messages Report\n");
        sb.append("====================\n");
        for (Message m : sentMessages) {
            sb.append("Message Hash: ").append(m.getMessageHash()).append("\n");
            sb.append("Recipient: ").append(m.getRecipient()).append("\n");
            sb.append("Message: ").append(m.getText()).append("\n");
            sb.append("---\n");
        }
        return sb.toString().trim();
    }

    // JSON persistence (very simple manual JSON for array of messages)
    // We will save only fields we need and read them back into storedMessages.
    public String storeMessageToJson(String filePath) {
        try {
            List<Message> all = new ArrayList<>();
            all.addAll(sentMessages);
            all.addAll(storedMessages);
            String json = messagesToJson(all);
            java.nio.file.Files.writeString(java.nio.file.Path.of(filePath), json);
            return "Messages saved to " + filePath;
        } catch (Exception e) {
            return "Failed to save messages: " + e.getMessage();
        }
    }

    public String loadStoredMessagesFromJson(String filePath) {
        try {
            String json = java.nio.file.Files.readString(java.nio.file.Path.of(filePath));
            List<Message> loaded = jsonToMessages(json);
            // Replace storedMessages with loaded ones
            storedMessages.clear();
            for (Message m : loaded) {
                // Avoid duplicating ones that are already in sentMessages
                if (!byId.containsKey(m.getMessageId())) {
                    storedMessages.add(m);
                    byId.put(m.getMessageId(), m);
                    byHash.put(m.getMessageHash(), m);
                }
            }
            return "Messages loaded from " + filePath;
        } catch (Exception e) {
            return "Failed to load messages: " + e.getMessage();
        }
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String messagesToJson(List<Message> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (Message m : list) {
            if (!first) sb.append(",");
            first = false;
            sb.append("{")
              .append("\"id\":\"").append(escape(m.getMessageId())).append("\",")
              .append("\"count\":").append(m.getNumSentCount()).append(",")
              .append("\"recipient\":\"").append(escape(m.getRecipient())).append("\",")
              .append("\"text\":\"").append(escape(m.getText())).append("\",")
              .append("\"hash\":\"").append(escape(m.getMessageHash())).append("\"")
              .append("}");
        }
        sb.append("]");
        return sb.toString();
    }

    private List<Message> jsonToMessages(String json) {
        // Minimal tolerant parser for the array we wrote above.
        List<Message> list = new ArrayList<>();
        if (json == null || json.isBlank()) return list;
        // Split by objects
        // This is simplistic and assumes no nested objects and no commas inside (we escaped those).
        String trimmed = json.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return list;
        trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        if (trimmed.isEmpty()) return list;
        // Split objects by "},{" boundaries
        String[] objs = trimmed.split("(?<=\\}),(?=\\{)");
        for (String obj : objs) {
            String o = obj.trim();
            if (o.startsWith("{")) o = o.substring(1);
            if (o.endsWith("}")) o = o.substring(0, o.length() - 1);
            Map<String, String> map = new HashMap<>();
            // Split pairs by "," respecting quotes (simple approach)
            List<String> pairs = new ArrayList<>();
            StringBuilder cur = new StringBuilder();
            boolean inQuotes = false;
            for (int i = 0; i < o.length(); i++) {
                char c = o.charAt(i);
                if (c == '"' && (i == 0 || o.charAt(i - 1) != '\\')) inQuotes = !inQuotes;
                if (c == ',' && !inQuotes) {
                    pairs.add(cur.toString());
                    cur.setLength(0);
                } else {
                    cur.append(c);
                }
            }
            pairs.add(cur.toString());
            for (String p : pairs) {
                String[] kv = p.split(":", 2);
                if (kv.length == 2) {
                    String k = kv[0].trim().replaceAll("^\"|\"$", "");
                    String v = kv[1].trim();
                    if (v.startsWith("\"")) v = v.substring(1, v.length() - 1)
                            .replace("\\\"", "\"").replace("\\\\", "\\");
                    map.put(k, v);
                }
            }
            String id = map.getOrDefault("id", "");
            int count = 0;
            try { count = Integer.parseInt(map.getOrDefault("count", "0")); } catch (Exception ignored) {}
            String recipient = map.getOrDefault("recipient", "");
            String text = map.getOrDefault("text", "");
            String hash = map.getOrDefault("hash", "");
            list.add(new Message(id, count, recipient, text, hash));
        }
        return list;
    }

    // ===== Signup/Login helpers (unchanged) =====

    private String signUp() {
        String username = JOptionPane.showInputDialog(null, "Choose a username:");
        if (username == null || username.isBlank()) return "Signup cancelled or invalid username.";
        Optional<User> existing = users.stream().filter(u -> u.username.equalsIgnoreCase(username)).findFirst();
        if (existing.isPresent()) return "Username already exists. Please choose another username.";
        String password = JOptionPane.showInputDialog(null, "Choose a password:");
        if (password == null || password.isBlank()) return "Signup cancelled or invalid password.";
        users.add(new User(username, password));
        return "Signup successful. You can now login with your credentials.";
    }

    private boolean login() {
        String username = JOptionPane.showInputDialog(null, "Username:");
        if (username == null) return false;
        String password = JOptionPane.showInputDialog(null, "Password:");
        if (password == null) return false;
        for (User u : users) {
            if (u.username.equalsIgnoreCase(username) && u.password.equals(password)) {
                return true;
            }
        }
        return false;
    }

    // ===== Interactive runner enhanced for Part 3 =====

    public void runInteractive() {
        JOptionPane.showMessageDialog(null, "Welcome to QuickChat.");

        Object[] initialOptions = new Object[]{"Sign Up", "Login", "Continue as Guest", "Exit"};
        Object initialChoice = JOptionPane.showInputDialog(
                null, "Choose an option:", "Account Options",
                JOptionPane.PLAIN_MESSAGE, null, initialOptions, "Login"
        );
        if (initialChoice == null || initialChoice.toString().equals("Exit")) return;

        String chosen = initialChoice.toString();
        switch (chosen) {
            case "Sign Up" -> {
                String signupResult = signUp();
                JOptionPane.showMessageDialog(null, signupResult);
                boolean logged = login();
                if (!logged) { JOptionPane.showMessageDialog(null, "Login failed. Exiting."); return; }
            }
            case "Login" -> {
                boolean logged = login();
                if (!logged) { JOptionPane.showMessageDialog(null, "Login failed. Exiting."); return; }
            }
            case "Continue as Guest" -> { /* proceed */ }
            default -> { /* proceed */ }
        }

        JOptionPane.showMessageDialog(null, "Access granted. You may now use messaging features.");

        mainLoop();
    }

    private void mainLoop() {
        while (true) {
            Object option = JOptionPane.showInputDialog(
                    null,
                    """
                    Choose an option:
                    1) Send/Store/Disregard Messages
                    2) Show Sent Messages (basic print)
                    3) Display Senders and Recipients (sent)
                    4) Display Longest Sent Message
                    5) Search by Message ID
                    6) Search all messages for a Recipient
                    7) Delete by Message Hash
                    8) Show Sent Messages Report
                    9) Save all messages to JSON
                    10) Load stored messages from JSON
                    0) Quit
                    """,
                    "QuickChat Menu",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    null,
                    "1"
            );
            if (option == null) break;
            String opt = option.toString().trim();
            if (opt.equals("0")) break;

            try {
                switch (Integer.parseInt(opt)) {
                    case 1 -> composeMessagesInteractive();
                    case 2 -> JOptionPane.showMessageDialog(null, printMessages());
                    case 3 -> JOptionPane.showMessageDialog(null, displaySendersAndRecipientsForSent());
                    case 4 -> JOptionPane.showMessageDialog(null, displayLongestSentMessage());
                    case 5 -> {
                        String id = JOptionPane.showInputDialog(null, "Enter Message ID to search:");
                        JOptionPane.showMessageDialog(null, searchByMessageId(id));
                    }
                    case 6 -> {
                        String rec = JOptionPane.showInputDialog(null, "Enter recipient number:");
                        JOptionPane.showMessageDialog(null, searchAllForRecipient(rec));
                    }
                    case 7 -> {
                        String hash = JOptionPane.showInputDialog(null, "Enter message hash to delete:");
                        JOptionPane.showMessageDialog(null, deleteByMessageHash(hash));
                    }
                    case 8 -> JOptionPane.showMessageDialog(null, displaySentMessagesReport());
                    case 9 -> {
                        String path = JOptionPane.showInputDialog(null, "Enter file path to save (e.g., messages.json):", "messages.json");
                        if (path != null) JOptionPane.showMessageDialog(null, storeMessageToJson(path));
                    }
                    case 10 -> {
                        String path = JOptionPane.showInputDialog(null, "Enter file path to load (e.g., messages.json):", "messages.json");
                        if (path != null) JOptionPane.showMessageDialog(null, loadStoredMessagesFromJson(path));
                    }
                    default -> JOptionPane.showMessageDialog(null, "Invalid selection.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Invalid selection.");
            }
        }

        JOptionPane.showMessageDialog(null, "Goodbye. Total messages sent: " + returnTotalMessages());
    }

    private void composeMessagesInteractive() {
        int num = 1;
        try {
            num = Integer.parseInt(JOptionPane.showInputDialog(null, "How many messages would you like to enter?"));
        } catch (HeadlessException | NumberFormatException ignored) {}

        for (int i = 0; i < num; i++) {
            String id = generateMessageId();
            if (!checkMessageID(id)) {
                JOptionPane.showMessageDialog(null, "Generated Message ID invalid.");
                continue;
            }

            String recipient = JOptionPane.showInputDialog(null, "Enter recipient number:");
            JOptionPane.showMessageDialog(null, checkRecipientCell(recipient));

            String text = JOptionPane.showInputDialog(null, "Enter message (max 250 chars):");
            JOptionPane.showMessageDialog(null, validateMessageLength(text));

            int countNow = totalMessagesSent; // before send
            String hash = createMessageHash(id, countNow, text);
            Message msg = new Message(id, countNow, recipient, text, hash);

            Object option = JOptionPane.showInputDialog(
                    null,
                    "Choose option:",
                    "Send Options",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    new Object[]{"Send Message", "Disregard Message", "Store Message"},
                    "Send Message"
            );
            int selected = option == null ? 2 : switch (option.toString()) {
                case "Send Message" -> 1;
                case "Store Message" -> 3;
                default -> 2;
            };
            JOptionPane.showMessageDialog(null, sendMessageChoice(selected, msg));
            if (selected == 1) {
                JOptionPane.showMessageDialog(null, msg.toString());
            }
        }
    }
}