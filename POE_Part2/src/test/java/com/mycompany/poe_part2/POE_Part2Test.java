package com.mycompany.poe_part2;

import org.json.simple.JSONObject;
import org.junit.jupiter.api.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class POE_Part2Test {

    private List<JSONObject> testMessages;

    @BeforeEach
    void setUp() {

        testMessages = new ArrayList<>();

        // ----- Message 1 -----
        JSONObject msg1 = new JSONObject();
        msg1.put("MessageID", "1");
        msg1.put("Recipient", "+27838884567");
        msg1.put("Message", "Did you get the cake?");
        msg1.put("MessageHash", "H1");
        testMessages.add(msg1);

        // ----- Message 2 -----
        JSONObject msg2 = new JSONObject();
        msg2.put("MessageID", "2");
        msg2.put("Recipient", "+27838884567");
        msg2.put("Message", "Where are you? You are late! I have asked you to be on time.");
        msg2.put("MessageHash", "H2");
        testMessages.add(msg2);

        // ----- Message 3 -----
        JSONObject msg3 = new JSONObject();
        msg3.put("MessageID", "3");
        msg3.put("Recipient", "+27835556677");
        msg3.put("Message", "Ok, I am leaving without you.");
        msg3.put("MessageHash", "H3");
        testMessages.add(msg3);

        // ----- Message 4 -----
        JSONObject msg4 = new JSONObject();
        msg4.put("MessageID", "4");
        msg4.put("Recipient", "+27838884567");
        msg4.put("Message", "It is dinner time!");
        msg4.put("MessageHash", "H4");
        testMessages.add(msg4);
    }

    // ------------------------------------------------------------
    // 1. Sent Messages array correctly populated
    // ------------------------------------------------------------
    @Test
    void testSentMessagesPopulated() {
        assertEquals(4, testMessages.size());

        assertEquals("Did you get the cake?", testMessages.get(0).get("Message"));
        assertEquals("It is dinner time!", testMessages.get(3).get("Message"));
    }

    // ------------------------------------------------------------
    // 2. Display Longest Message
    // ------------------------------------------------------------
    @Test
    void testDisplayLongestMessage() {

        JSONObject longest = Collections.max(testMessages,
                Comparator.comparingInt(m -> m.get("Message").toString().length()));

        assertEquals(
                "Where are you? You are late! I have asked you to be on time.",
                longest.get("Message")
        );
    }

    // ------------------------------------------------------------
    // 3. Search for Message by ID
    // ------------------------------------------------------------
    @Test
    void testSearchMessageByID() {

        String idToSearch = "4";

        JSONObject found = testMessages.stream()
                .filter(m -> m.get("MessageID").equals(idToSearch))
                .findFirst()
                .orElse(null);

        assertNotNull(found);
        assertEquals("It is dinner time!", found.get("Message"));
    }

    // ------------------------------------------------------------
    // 4. Search all messages for a particular recipient
    // ------------------------------------------------------------
    @Test
    void testSearchByRecipient() {

        String targetRecipient = "+27838884567";

        List<String> messages = new ArrayList<>();

        for (JSONObject msg : testMessages) {
            if (msg.get("Recipient").equals(targetRecipient)) {
                messages.add(msg.get("Message").toString());
            }
        }

        assertEquals(3, messages.size());
        assertTrue(messages.contains("Where are you? You are late! I have asked you to be on time."));
        assertTrue(messages.contains("Ok, I am leaving without you.") == false); // not same recipient
        assertTrue(messages.contains("It is dinner time!"));
    }

    // ------------------------------------------------------------
    // 5. Delete a message using hash
    // ------------------------------------------------------------
    @Test
    void testDeleteMessageByHash() {

        String hashToDelete = "H2";  // message 2

        boolean removed = testMessages.removeIf(m -> m.get("MessageHash").equals(hashToDelete));

        assertTrue(removed);
        assertEquals(3, testMessages.size());
    }

    // ------------------------------------------------------------
    // 6. Display Full Report
    // ------------------------------------------------------------
    @Test
    void testDisplayReport() {

        StringBuilder report = new StringBuilder();

        for (JSONObject msg : testMessages) {
            report.append(msg.get("MessageHash")).append(" - ")
                    .append(msg.get("Recipient")).append(" - ")
                    .append(msg.get("Message")).append("\n");
        }

        assertTrue(report.toString().contains("Did you get the cake?"));
        assertTrue(report.toString().contains("It is dinner time!"));
        assertTrue(report.toString().contains("+27835556677"));
    }
}
