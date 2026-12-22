package ui;

import bank.IncomingTransfer;
import bank.OutgoingTransfer;
import bank.Payment;
import bank.PrivateBank;
import java.util.List;

/** Fictional examples created only when the default data directory is first initialized. */
public final class DemoData {
    private DemoData() {}

    public static void seed(PrivateBank bank) throws Exception {
        bank.createAccount("Everyday Account", List.of(
                new IncomingTransfer("2026-01-03", 1500, "Monthly allowance", "Demo Funding", "Everyday Account"),
                new OutgoingTransfer("2026-01-05", 420, "Rent", "Everyday Account", "Demo Housing"),
                new Payment("2026-01-08", -38.50, "Groceries"),
                new Payment("2026-01-10", 120, "Refund"),
                new OutgoingTransfer("2026-01-12", 65, "Travel pass", "Everyday Account", "Demo Transit")));
        bank.createAccount("Savings", List.of(
                new IncomingTransfer("2026-01-01", 2500, "Opening deposit", "Demo Funding", "Savings"),
                new Payment("2026-01-15", 45, "Savings contribution")));
        bank.createAccount("Travel Budget", List.of(
                new IncomingTransfer("2026-01-06", 600, "Trip budget", "Demo Funding", "Travel Budget"),
                new Payment("2026-01-12", -95, "Train ticket")));
    }
}
