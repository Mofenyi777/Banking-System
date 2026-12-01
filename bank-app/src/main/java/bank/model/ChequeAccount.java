package bank.model;

public class ChequeAccount extends Account {
    private final String companyName;
    private final String companyAddress;

    private ChequeAccount(Customer owner, String branch, double openingBalance,
                         String companyName, String companyAddress) {
        super(owner, branch, openingBalance);
        this.companyName = companyName;
        this.companyAddress = companyAddress;
    }

    /** Validates employment before constructing (account only for working persons). */
    public static ChequeAccount open(Customer owner, String branch, double openingBalance,
                                     String companyName, String companyAddress) {
        if (companyName == null || companyName.isBlank() ||
            companyAddress == null || companyAddress.isBlank())
            throw new IllegalArgumentException("Cheque account requires employer name and address.");
        return new ChequeAccount(owner, branch, openingBalance, companyName, companyAddress);
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive.");
        if (amount > balance) throw new InsufficientFundsException("Insufficient funds.");
        balance -= amount;
        record(Transaction.Type.WITHDRAWAL, amount, "Withdrawal");
    }

    public String getCompanyName() { return companyName; }
    public String getCompanyAddress() { return companyAddress; }

    @Override public String getAccountType() { return "Cheque"; }
}
