package bank.model;

public class InvestmentAccount extends Account implements InterestBearing {
    public static final double MONTHLY_RATE = 0.05; // 5%
    public static final double MIN_OPENING_DEPOSIT = 500.00;

    public InvestmentAccount(Customer owner, String branch, double openingBalance) {
        super(validate(openingBalance, owner), branch, openingBalance);
    }

    private InvestmentAccount(Customer owner, String accountNumber, String branch, double balance) {
        super(owner, accountNumber, branch, balance);
    }

    /** Rebuilds a saved account (used by the DAO layer). */
    public static InvestmentAccount restore(Customer owner, String accountNumber, String branch, double balance) {
        return new InvestmentAccount(owner, accountNumber, branch, balance);
    }

    private static Customer validate(double openingBalance, Customer owner) {
        if (openingBalance < MIN_OPENING_DEPOSIT)
            throw new IllegalArgumentException("Investment account requires an initial deposit of at least BWP500.00.");
        return owner;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        double amt = round2(amount);
        if (amt <= 0) throw new IllegalArgumentException("Withdrawal must be positive.");
        if (amt > balance) throw new InsufficientFundsException("Insufficient funds.");
        balance = round2(balance - amt);
        record(Transaction.Type.WITHDRAWAL, amt, "Withdrawal");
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

    @Override public String getAccountType() { return "Investment"; }
}
