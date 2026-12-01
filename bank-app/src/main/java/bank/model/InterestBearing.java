package bank.model;

/** Interface for accounts that earn monthly interest. */
public interface InterestBearing {
    double getMonthlyInterestRate();
    double calculateMonthlyInterest();
    void payInterest();
}
