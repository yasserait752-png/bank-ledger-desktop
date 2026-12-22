package bank;

import java.util.Objects;

public abstract class Transaction implements CalculateBill {
    protected String date;
    protected double amount;
    protected String description;

    public Transaction(String date, double amount, String description) {
        this.date = date;
        this.amount = amount;
        this.description = description;
    }

    public Transaction(Transaction copied) {
        this(copied.date, copied.amount, copied.description);
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return date + " | " + calculate() + " | " + description;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Transaction transaction = (Transaction) other;
        return Objects.equals(date, transaction.date) && Objects.equals(description, transaction.description)
                && Double.compare(amount, transaction.amount) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, amount, description);
    }
}
