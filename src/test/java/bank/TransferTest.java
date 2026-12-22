package bank;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransferTest {

    private IncomingTransfer in1;
    private OutgoingTransfer out1;
    private IncomingTransfer in2;
    private OutgoingTransfer out2;

    @BeforeEach
    void init() {
        in1 = new IncomingTransfer("2024-01-01", 200.0, "Incoming Test", "Alice", "Bob");
        in2 = new IncomingTransfer(in1);

        out1 = new OutgoingTransfer("2024-01-01", 200.0, "Outgoing Test", "Alice", "Bob");
        out2 = new OutgoingTransfer(out1);
    }

    @AfterEach
    void cleanup() {
    }

    @Test
    void testConstructorIncoming() {
        assertEquals("2024-01-01", in1.getDate());
        assertEquals(200.0, in1.getAmount());
        assertEquals("Incoming Test", in1.getDescription());
        assertEquals("Alice", in1.getSender());
        assertEquals("Bob", in1.getRecipient());
    }

    @Test
    void testConstructorOutgoing() {
        assertEquals("2024-01-01", out1.getDate());
        assertEquals(200.0, out1.getAmount());
        assertEquals("Outgoing Test", out1.getDescription());
        assertEquals("Alice", out1.getSender());
        assertEquals("Bob", out1.getRecipient());
    }

    @Test
    void testCopyConstructorIncoming() {
        assertEquals(in1.getDate(), in2.getDate());
        assertEquals(in1.getAmount(), in2.getAmount());
        assertEquals(in1.getDescription(), in2.getDescription());
        assertEquals(in1.getSender(), in2.getSender());
        assertEquals(in1.getRecipient(), in2.getRecipient());
        assertNotSame(in1, in2);
    }

    @Test
    void testCopyConstructorOutgoing() {
        assertEquals(out1.getDate(), out2.getDate());
        assertEquals(out1.getAmount(), out2.getAmount());
        assertEquals(out1.getDescription(), out2.getDescription());
        assertEquals(out1.getSender(), out2.getSender());
        assertEquals(out1.getRecipient(), out2.getRecipient());
        assertNotSame(out1, out2);
    }


    @Test
    void testCalculateIncoming() {
        // IncomingTransfer → immer positiv
        assertEquals(200.0, in1.calculate());
    }

    @Test
    void testCalculateOutgoing() {
        // OutgoingTransfer → immer negativ
        assertEquals(-200.0, out1.calculate());
    }

    @Test
    void testEquals() {
        IncomingTransfer in3 = new IncomingTransfer("2024-01-01", 200.0, "Incoming Test", "Alice", "Bob");

        assertTrue(in1.equals(in3));
        assertTrue(in1.equals(in2));
        assertFalse(in1.equals(null));
        assertFalse(in1.equals("Test"));

        OutgoingTransfer out3 = new OutgoingTransfer("2024-01-01", 200.0, "Outgoing Test", "Alice", "Bob");

        assertTrue(out1.equals(out3));
        assertTrue(out1.equals(out2));
        assertFalse(out1.equals(null));
        assertFalse(out1.equals("Hello"));

    }

    @Test
    void testToString() {
        String text = in1.toString();

        assertTrue(text.contains("2024-01-01"));
        assertTrue(text.contains("200.0"));
        assertTrue(text.contains("Incoming Test"));
        assertTrue(text.contains("Alice"));
        assertTrue(text.contains("Bob"));
    }
}
