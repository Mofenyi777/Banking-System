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

    private ChequeAccount(Customer owner, String accountNumber, String branch, double balance,
                          String companyName, String companyAddress) {
        super(owner, accountNumber, branch, balance);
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

    /** Rebuilds a saved account (used by the DAO layer). */
    public static ChequeAccount restore(Customer owner, String accountNumber, String branch, double balance,
                                        String companyName, String companyAddress) {
        return new ChequeAccount(owner, accountNumber, branch, balance, companyName, companyAddress);
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        double amt = round2(amount);
        if (amt <= 0) throw new IllegalArgumentException("Withdrawal must be positive.");
        if (amt > balance) throw new InsufficientFundsException("Insufficient funds.");
        balance = round2(balance - amt);
        record(Transaction.Type.WITHDRAWAL, amt, "Withdrawal");
    }

    public String getCompanyName() { return companyName; }
    public String getCompanyAddress() { return companyAddress; }

    @Override public String getAccountType() { return "Cheque"; }
}
