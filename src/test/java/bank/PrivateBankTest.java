package bank;

import bank.exceptions.AccountAlreadyExistsException;
import bank.exceptions.AccountDoesNotExistException;
import bank.exceptions.TransactionAlreadyExistException;
import bank.exceptions.TransactionDoesNotExistException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PrivateBankTest {

    private PrivateBank bank;

    @TempDir Path testDirectory;

    @BeforeEach
    void init() throws IOException {
        bank = new PrivateBank("Demo Bank", 0.1, 0.2, testDirectory.toString());
    }

    @Test
    void testConstructor() {
        assertEquals("Demo Bank", bank.getName());
        assertEquals(0.1, bank.getIncomingInterest());
        assertEquals(0.2, bank.getOutgoingInterest());
    }

    @Test
    void testCreateAccount() throws Exception {
        bank.createAccount("Everyday");
        assertTrue(bank.getTransactions("Everyday").isEmpty());
    }

    @Test
    void testCreateAccountAlreadyExists() throws Exception {
        bank.createAccount("Everyday");
        assertThrows(AccountAlreadyExistsException.class,
                () -> bank.createAccount("Everyday"));
    }

    @Test
    void testAddTransaction() throws Exception {
        bank.createAccount("Everyday");
        Payment p = new Payment("2024", 100, "Test");

        bank.addTransaction("Everyday", p);

        assertEquals(1, bank.getTransactions("Everyday").size());
        assertTrue(bank.getTransactions("Everyday").contains(p));
    }

    @Test
    void testAddTransactionDuplicate() throws Exception {
        bank.createAccount("Everyday");
        Payment p = new Payment("2024", 100, "Test");

        bank.addTransaction("Everyday", p);

        assertThrows(TransactionAlreadyExistException.class,
                () -> bank.addTransaction("Everyday", p));
    }

    @Test
    void testAddTransactionAccountDoesNotExist() {
        Payment p = new Payment("2024", 100, "Test");

        assertThrows(AccountDoesNotExistException.class,
                () -> bank.addTransaction("Bob", p));
    }

    @Test
    void testRemoveTransaction() throws Exception {
        bank.createAccount("Everyday");
        Payment p = new Payment("2024", 100, "Test");
        bank.addTransaction("Everyday", p);

        bank.removeTransaction("Everyday", p);

        assertFalse(bank.containsTransaction("Everyday", p));
    }

    @Test
    void testRemoveTransactionDoesNotExist() throws Exception {
        bank.createAccount("Everyday");
        Payment p = new Payment("2024", 100, "Test");

        assertThrows(TransactionDoesNotExistException.class,
                () -> bank.removeTransaction("Everyday", p));
    }

    @Test
    void testContainsTransaction() throws Exception {
        bank.createAccount("Everyday");
        Payment p = new Payment("2024", 100, "Test");

        bank.addTransaction("Everyday", p);
        assertTrue(bank.containsTransaction("Everyday", p));
    }


    @Test
    void testAccountBalance() throws Exception {
        bank.createAccount("Everyday");

        Payment in = new Payment("2024", 100, "In");
        Payment out = new Payment("2024", -50, "Out");

        bank.addTransaction("Everyday", in);
        bank.addTransaction("Everyday", out);

        double balance = in.calculate() + out.calculate();

        assertEquals(balance, bank.getAccountBalance("Everyday"));
    }


    @Test
    void testGetTransactions() throws Exception {
        bank.createAccount("Everyday");

        Payment p1 = new Payment("2024", 100, "A");
        Payment p2 = new Payment("2024", 200, "B");

        bank.addTransaction("Everyday", p1);
        bank.addTransaction("Everyday", p2);

        List<Transaction> list = bank.getTransactions("Everyday");
        assertEquals(2, list.size());
    }


    @Test
    void testGetTransactionsSorted() throws Exception {
        bank.createAccount("Everyday");

        Payment p1 = new Payment("2024", 300, "A");
        Payment p2 = new Payment("2024", 100, "B");

        bank.addTransaction("Everyday", p1);
        bank.addTransaction("Everyday", p2);

        List<Transaction> sorted = bank.getTransactionsSorted("Everyday", true);

        assertEquals(100, sorted.get(0).getAmount());
        assertEquals(300, sorted.get(1).getAmount());
    }

    @Test
    void testGetTransactionsByTypePositive() throws Exception {
        bank.createAccount("Everyday");

        Payment p1 = new Payment("2024", 200, "Pos");
        Payment p2 = new Payment("2024", -100, "Neg");

        bank.addTransaction("Everyday", p1);
        bank.addTransaction("Everyday", p2);

        List<Transaction> positive = bank.getTransactionsByType("Everyday", true);

        assertEquals(1, positive.size());
        assertTrue(positive.contains(p1));
    }

    @Test
    void testGetTransactionsByTypeNegative() throws Exception {
        bank.createAccount("Everyday");

        Payment p1 = new Payment("2024", 200, "Pos");
        Payment p2 = new Payment("2024", -100, "Neg");

        bank.addTransaction("Everyday", p1);
        bank.addTransaction("Everyday", p2);

        List<Transaction> negative = bank.getTransactionsByType("Everyday", false);

        assertEquals(1, negative.size());
        assertTrue(negative.contains(p2));
    }

    @Test
    void restoresTransactionTypesAndBalance() throws Exception {
        bank.createAccount("Savings");
        bank.addTransaction("Savings", new IncomingTransfer("2026-01-01", 500, "Deposit", "Demo", "Savings"));
        bank.addTransaction("Savings", new OutgoingTransfer("2026-01-02", 100, "Transfer", "Savings", "Demo"));
        PrivateBank reloaded = new PrivateBank("Demo Bank", 0.1, 0.2, testDirectory.toString());
        assertInstanceOf(IncomingTransfer.class, reloaded.getTransactions("Savings").get(0));
        assertInstanceOf(OutgoingTransfer.class, reloaded.getTransactions("Savings").get(1));
        assertEquals(400, reloaded.getAccountBalance("Savings"));
    }

    @Test
    void deletedAccountCanBeRecreated() throws Exception {
        bank.createAccount("Savings");
        bank.deleteAccount("Savings");
        assertFalse(bank.getAllAccounts().contains("Savings"));
        bank.createAccount("Savings");
        assertTrue(bank.getAllAccounts().contains("Savings"));
    }

    @Test
    void rejectsPathTraversalInAccountName() {
        assertThrows(IllegalArgumentException.class, () -> bank.createAccount("../outside"));
    }

    @Test
    void rejectsDuplicatePaymentsAfterRateNormalization() throws Exception {
        bank.createAccount("Everyday");
        bank.addTransaction("Everyday", new Payment("2026-01-01", 100, "Deposit"));
        assertThrows(TransactionAlreadyExistException.class,
                () -> bank.addTransaction("Everyday", new Payment("2026-01-01", 100, "Deposit")));
        assertEquals(1, bank.getTransactions("Everyday").size());
    }

    @Test
    void rejectedInitialTransactionsDoNotCreatePartialAccount() {
        var payment = new Payment("2026-01-01", 100, "Deposit");
        assertThrows(TransactionAlreadyExistException.class,
                () -> bank.createAccount("Everyday", List.of(payment, new Payment(payment))));
        assertFalse(bank.getAllAccounts().contains("Everyday"));
    }
}
