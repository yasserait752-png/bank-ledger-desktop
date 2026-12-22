package bank;

public class OutgoingTransfer extends Transfer {
    public OutgoingTransfer(String date, double amount, String description, String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    public OutgoingTransfer(OutgoingTransfer copied) {
        super(copied);
    }

    @Override
    public double calculate() {
        return -amount;
    }
}
