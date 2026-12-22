package bank;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    private Payment p1;
    private Payment p2;

    @BeforeEach
    void init() {
        p1 = new Payment("2024-01-01", 100.0, "Test Payment");
        p2 = new Payment(p1);
    }

    @Test
    void testConstructor() {
        assertEquals("2024-01-01", p1.getDate());
        assertEquals(100.0, p1.getAmount());
        assertEquals("Test Payment", p1.getDescription());
    }

    @Test
    void testCopyConstructor() {
        assertEquals(p1.getDate(), p2.getDate());
        assertEquals(p1.getAmount(), p2.getAmount());
        assertEquals(p1.getDescription(), p2.getDescription());

        // Wichtig: Kopie ≠ Original
        assertNotSame(p1, p2);
    }

    @ParameterizedTest
    @ValueSource(doubles = {50.0, 100.0, 200.0})
    void testCalculateIncoming(double amount) {
        Payment p = new Payment("2024", amount, "Test");
        p.setIncomingInterest(0.1);  // 10%

        double expected = amount * 0.9;   // incoming: amount * (1 - 0.1)
        assertEquals(expected, p.calculate());
    }

    @ParameterizedTest
    @ValueSource(doubles = {50.0, 120.0})
    void testCalculateOutgoing(double amount) {
        Payment p = new Payment("2024", -amount, "Test"); // outgoing = negativ
        p.setOutgoingInterest(0.2); // 20%

        double expected = -amount * 1.2;  // outgoing: amount * (1 + 0.2)
        assertEquals(expected, p.calculate());
    }

    @Test
    void testEquals() {
        Payment p3 = new Payment("2024-01-01", 100.0, "Test Payment");


        assertTrue(p1.equals(p3));
        assertTrue(p1.equals(p2));

        assertFalse(p1.equals(null));
        assertFalse(p1.equals("Hello"));

    }

    @Test
    void testToString() {
        String text = p1.toString();

        assertTrue(text.contains("2024-01-01"));
        assertTrue(text.contains("100.0"));
        assertTrue(text.contains("Test Payment"));
    }

    @AfterEach
    void cleanup() {
    }
}
