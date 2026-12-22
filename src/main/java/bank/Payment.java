package bank;

import java.util.Objects;

public class Payment extends Transaction {
    private double incomingInterest;
    private double outgoingInterest;

    public Payment(String date, double amount, String description) {
        super(date, amount, description);
    }

    public Payment(String date, double amount, String description, double incomingInterest, double outgoingInterest) {
        this(date, amount, description);
        setIncomingInterest(incomingInterest);
        setOutgoingInterest(outgoingInterest);
    }

    public Payment(Payment copied) {
        this(copied.date, copied.amount, copied.description, copied.incomingInterest, copied.outgoingInterest);
    }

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

    public double getIncomingInterest() { return incomingInterest; }
    public double getOutgoingInterest() { return outgoingInterest; }

    @Override
    public double calculate() {
        return amount > 0 ? amount * (1 - incomingInterest) : amount * (1 + outgoingInterest);
    }

    @Override
    public boolean equals(Object other) {
        if (!super.equals(other)) return false;
        Payment payment = (Payment) other;
        return Double.compare(incomingInterest, payment.incomingInterest) == 0
                && Double.compare(outgoingInterest, payment.outgoingInterest) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), incomingInterest, outgoingInterest);
    }
}
