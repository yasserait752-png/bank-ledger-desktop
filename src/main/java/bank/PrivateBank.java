package bank;

import bank.exceptions.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** In-memory account ledger with one JSON file per account. */
public class PrivateBank implements Bank {
    private static final Type TRANSACTION_LIST = new TypeToken<List<Transaction>>() {}.getType();
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(Transaction.class, new TransactionAdapter())
            .setPrettyPrinting()
            .create();
    private final Map<String, List<Transaction>> accounts = new HashMap<>();
    private final Path directory;
    private String name;
    private double incomingInterest;
    private double outgoingInterest;

    public PrivateBank(String name, double incomingInterest, double outgoingInterest, String directoryName) throws IOException {
        this.name = name;
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
        directory = Path.of(directoryName).toAbsolutePath().normalize();
        Files.createDirectories(directory);
        readAccounts();
    }

    public PrivateBank(String name, double incomingInterest, double outgoingInterest) {
        this.name = name;
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
        directory = Path.of("bankdata").toAbsolutePath().normalize();
        try {
            Files.createDirectories(directory);
            readAccounts();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Copies bank settings without copying the account list. */
    public PrivateBank(PrivateBank copied) {
        name = copied.name;
        incomingInterest = copied.incomingInterest;
        outgoingInterest = copied.outgoingInterest;
        directory = copied.directory;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getIncomingInterest() { return incomingInterest; }
    public double getOutgoingInterest() { return outgoingInterest; }

    public void setIncomingInterest(double incomingInterest) {
        if (Double.isFinite(incomingInterest) && incomingInterest >= 0 && incomingInterest <= 1) {
            this.incomingInterest = incomingInterest;
        }
    }

    public void setOutgoingInterest(double outgoingInterest) {
        if (Double.isFinite(outgoingInterest) && outgoingInterest >= 0 && outgoingInterest <= 1) {
            this.outgoingInterest = outgoingInterest;
        }
    }

    @Override
    public void createAccount(String account) throws AccountAlreadyExistsException, IOException {
        requireAvailableAccount(account);
        writeAccount(account, List.of());
        accounts.put(account, new ArrayList<>());
    }

    @Override
    public void createAccount(String account, List<Transaction> transactions)
            throws AccountAlreadyExistsException, TransactionAlreadyExistException, TransactionAttributeException, IOException {
        requireAvailableAccount(account);
        List<Transaction> prepared = new ArrayList<>();
        for (Transaction transaction : transactions) {
            Transaction normalized = normalize(transaction);
            if (prepared.contains(normalized)) {
                throw new TransactionAlreadyExistException("Transaction already exists");
            }
            prepared.add(normalized);
        }
        writeAccount(account, prepared);
        accounts.put(account, prepared);
        transactions.forEach(this::applyRates);
    }

    @Override
    public void addTransaction(String account, Transaction transaction)
            throws AccountDoesNotExistException, TransactionAlreadyExistException, TransactionAttributeException, IOException {
        List<Transaction> updated = new ArrayList<>(requireAccount(account));
        Transaction normalized = normalize(transaction);
        if (updated.contains(normalized)) {
            throw new TransactionAlreadyExistException("Transaction already exists");
        }
        updated.add(normalized);
        writeAccount(account, updated);
        accounts.put(account, updated);
        applyRates(transaction);
    }

    @Override
    public void removeTransaction(String account, Transaction transaction)
            throws AccountDoesNotExistException, TransactionDoesNotExistException, IOException {
        List<Transaction> updated = new ArrayList<>(requireAccount(account));
        if (!updated.remove(transaction)) {
            throw new TransactionDoesNotExistException("Transaction does not exist");
        }
        writeAccount(account, updated);
        accounts.put(account, updated);
    }

    @Override
    public void deleteAccount(String account) throws AccountDoesNotExistException, IOException {
        requireAccount(account);
        Files.delete(accountFile(account));
        accounts.remove(account);
    }

    @Override
    public boolean containsTransaction(String account, Transaction transaction) {
        return accounts.getOrDefault(account, List.of()).contains(transaction);
    }

    @Override
    public double getAccountBalance(String account) {
        return getTransactions(account).stream().mapToDouble(Transaction::calculate).sum();
    }

    @Override
    public List<Transaction> getTransactions(String account) {
        return new ArrayList<>(accounts.getOrDefault(account, List.of()));
    }

    @Override
    public List<Transaction> getTransactionsSorted(String account, boolean ascending) {
        List<Transaction> transactions = getTransactions(account);
        Comparator<Transaction> byAmount = Comparator.comparingDouble(Transaction::calculate);
        transactions.sort(ascending ? byAmount : byAmount.reversed());
        return transactions;
    }

    @Override
    public List<Transaction> getTransactionsByType(String account, boolean positive) {
        List<Transaction> result = new ArrayList<>();
        for (Transaction transaction : getTransactions(account)) {
            if (positive ? transaction.calculate() >= 0 : transaction.calculate() < 0) {
                result.add(transaction);
            }
        }
        return result;
    }

    @Override
    public List<String> getAllAccounts() {
        return accounts.keySet().stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }

    private void requireAvailableAccount(String account) throws AccountAlreadyExistsException {
        Path file = accountFile(account);
        if (accounts.containsKey(account) || Files.exists(file)) {
            throw new AccountAlreadyExistsException("Account already exists: " + account);
        }
    }

    private List<Transaction> requireAccount(String account) throws AccountDoesNotExistException {
        List<Transaction> transactions = accounts.get(account);
        if (transactions == null) {
            throw new AccountDoesNotExistException("Account does not exist: " + account);
        }
        return transactions;
    }

    private Transaction normalize(Transaction transaction) throws TransactionAttributeException {
        if (transaction == null || !Double.isFinite(transaction.getAmount())) {
            throw new TransactionAttributeException("Amount must be a finite number");
        }
        if (transaction instanceof Transfer && transaction.getAmount() < 0) {
            throw new TransactionAttributeException("Transfer amount must not be negative");
        }
        if (transaction instanceof Payment payment) {
            Payment normalized = new Payment(payment);
            applyRates(normalized);
            return normalized;
        }
        return transaction;
    }

    private void applyRates(Transaction transaction) {
        if (transaction instanceof Payment payment) {
            payment.setIncomingInterest(incomingInterest);
            payment.setOutgoingInterest(outgoingInterest);
        }
    }

    private Path accountFile(String account) {
        if (account == null || account.isBlank() || account.equals(".") || account.equals("..")
                || account.contains("/") || account.contains("\\") || account.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Enter a valid account name without path separators");
        }
        return directory.resolve(account + ".json");
    }

    private void writeAccount(String account, List<Transaction> transactions) throws IOException {
        Path target = accountFile(account);
        Path temporary = Files.createTempFile(directory, "ledger-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temporary)) {
                gson.toJson(transactions, TRANSACTION_LIST, writer);
            }
            try {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void readAccounts() throws IOException {
        try (var files = Files.list(directory)) {
            for (Path file : files.filter(Files::isRegularFile).filter(p -> p.getFileName().toString().endsWith(".json")).toList()) {
                String filename = file.getFileName().toString();
                String account = filename.substring(0, filename.length() - 5);
                try (Reader reader = Files.newBufferedReader(file)) {
                    List<Transaction> transactions = gson.fromJson(reader, TRANSACTION_LIST);
                    if (transactions == null || transactions.stream().anyMatch(Objects::isNull)) {
                        throw new IOException("Invalid account data: " + filename);
                    }
                    accounts.put(account, new ArrayList<>(transactions));
                } catch (JsonParseException | IllegalArgumentException e) {
                    throw new IOException("Cannot load account file: " + filename, e);
                }
            }
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof PrivateBank bank)) return false;
        return Objects.equals(name, bank.name) && Double.compare(incomingInterest, bank.incomingInterest) == 0
                && Double.compare(outgoingInterest, bank.outgoingInterest) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, incomingInterest, outgoingInterest);
    }

    @Override
    public String toString() {
        return "PrivateBank{name='" + name + "', accounts=" + accounts.size() + "}";
    }
}
