package bank;

public class IncomingTransfer extends Transfer {
    public IncomingTransfer(String date, double amount, String description, String sender, String recipient) {
        super(date, amount, description, sender, recipient);
    }

    public IncomingTransfer(IncomingTransfer copied) {
        super(copied);
    }

    @Override
    public double calculate() {
        return amount;
    }
}
