
package moneytransfer;

import java.math.BigDecimal;

public class Account {

    private String accountNumber;
    private String accountHolder;
    private BigDecimal balance;

    // Constructor
    public Account(String accountNumber, String accountHolder,
                   BigDecimal balance) {

        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = balance;
    }

    // Get account number
    public String getAccountNumber() {
        return accountNumber;
    }

    // Get account holder name
    public String getAccountHolder() {
        return accountHolder;
    }

    // Get balance
    public BigDecimal getBalance() {
        return balance;
    }

    // Deduct money
    void debit(BigDecimal amount) {
        balance = balance.subtract(amount);
    }

    // Add money
    void credit(BigDecimal amount) {
        balance = balance.add(amount);
    }
}
