/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package improvep3;

/**
 *
 * @author RC_Student_Lab
 */
public class Message {
    private final String messageId;    // 10-digit ID as string
    private final int numSentCount;    // running count when created
    private final String recipient;     // phone number
    private final String text;          // message body
    private final String messageHash;   // generated

    public Message(String messageId, int numSentCount, String recipient, String text, String messageHash) {
        this.messageId = messageId;
        this.numSentCount = numSentCount;
        this.recipient = recipient;
        this.text = text;
        this.messageHash = messageHash;
    }

    public String getMessageId() { return messageId; }
    public int getNumSentCount() { return numSentCount; }
    public String getRecipient() { return recipient; }
    public String getText() { return text; }
    public String getMessageHash() { return messageHash; }

    @Override
    public String toString() {
        return "MessageID: " + messageId + "\n" +
               "Message Hash: " + messageHash + "\n" +
               "Recipient: " + recipient + "\n" +
               "Message: " + text;
    }
}