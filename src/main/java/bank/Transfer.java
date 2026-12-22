package bank;

import java.util.Objects;

public abstract class Transfer extends Transaction {
    protected String sender;
    protected String recipient;

    protected Transfer(String date, double amount, String description, String sender, String recipient) {
        super(date, amount, description);
        this.sender = sender;
        this.recipient = recipient;
    }

    protected Transfer(Transfer copied) {
        this(copied.date, copied.amount, copied.description, copied.sender, copied.recipient);
    }

    public String getSender() { return sender; }
    public String getRecipient() { return recipient; }

    @Override
    public String toString() {
        return super.toString() + " | " + sender + " → " + recipient;
    }

    @Override
    public boolean equals(Object other) {
        if (!super.equals(other)) return false;
        Transfer transfer = (Transfer) other;
        return Objects.equals(sender, transfer.sender) && Objects.equals(recipient, transfer.recipient);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), sender, recipient);
    }
}
