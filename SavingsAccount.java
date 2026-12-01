package bank.model;

public class SavingsAccount extends Account implements InterestBearing {
    public static final double MONTHLY_RATE = 0.0005; // 0.05%

    public SavingsAccount(Customer owner, String branch, double openingBalance) {
        super(owner, branch, openingBalance);
    }

    private SavingsAccount(Customer owner, String accountNumber, String branch, double balance) {
        super(owner, accountNumber, branch, balance);
    }

    /** Rebuilds a saved account (used by the DAO layer). */
    public static SavingsAccount restore(Customer owner, String accountNumber, String branch, double balance) {
        return new SavingsAccount(owner, accountNumber, branch, balance);
    }

    /** Savings accounts do not allow withdrawals. */
    @Override
    public void withdraw(double amount) {
        throw new UnsupportedOperationException("Withdrawals are not allowed on a Savings account.");
    }

    @Override public double getMonthlyInterestRate() { return MONTHLY_RATE; }

    @Override public double calculateMonthlyInterest() { return round2(balance * MONTHLY_RATE); }

    @Override
    public void payInterest() {
        double interest = calculateMonthlyInterest();
        if (interest > 0) {
            balance = round2(balance + interest);
            record(Transaction.Type.INTEREST, interest, "Monthly interest");
        }
    }

    @Override public String getAccountType() { return "Savings"; }
}
