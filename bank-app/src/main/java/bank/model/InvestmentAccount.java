package bank.model;

public class InvestmentAccount extends Account implements InterestBearing {
    public static final double MONTHLY_RATE = 0.05; // 5%
    public static final double MIN_OPENING_DEPOSIT = 500.00;

    public InvestmentAccount(Customer owner, String branch, double openingBalance) {
        super(validate(openingBalance, owner), branch, openingBalance);
    }

    private static Customer validate(double openingBalance, Customer owner) {
        if (openingBalance < MIN_OPENING_DEPOSIT)
            throw new IllegalArgumentException("Investment account requires an initial deposit of at least BWP500.00.");
        return owner;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive.");
        if (amount > balance) throw new InsufficientFundsException("Insufficient funds.");
        balance -= amount;
        record(Transaction.Type.WITHDRAWAL, amount, "Withdrawal");
    }

    @Override public double getMonthlyInterestRate() { return MONTHLY_RATE; }

    @Override public double calculateMonthlyInterest() { return balance * MONTHLY_RATE; }

    @Override
    public void payInterest() {
        double interest = calculateMonthlyInterest();
        if (interest > 0) {
            balance += interest;
            record(Transaction.Type.INTEREST, interest, "Monthly interest");
        }
    }

    @Override public String getAccountType() { return "Investment"; }
}
