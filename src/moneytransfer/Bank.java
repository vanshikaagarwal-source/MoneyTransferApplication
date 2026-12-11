
package moneytransfer;

import java.math.BigDecimal;
import java.util.HashMap;

public class Bank {

    private HashMap<String, Account> accounts;

    // Constructor
    public Bank() {

        accounts = new HashMap<>();

        // Creating predefined accounts
        accounts.put("4587219630",
                new Account("4587219630", "Vanshika",
                        new BigDecimal("10000.00")));

        accounts.put("7291845630",
                new Account("7291845630", "Rahul",
                        new BigDecimal("5000.00")));
    }

    // Get account details
    public Account getAccount(String accountNumber) {
        return accounts.get(accountNumber);
    }

    // Transfer money
    public synchronized String transferMoney(
            String senderNumber,
            String receiverNumber,
            BigDecimal amount) {

        // Check whether amount is valid
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return "Enter a valid amount!";
        }

        // Check sender account
        Account sender = accounts.get(senderNumber);

        if (sender == null) {
            return "Sender account not found!";
        }

        // Check receiver account
        Account receiver = accounts.get(receiverNumber);

        if (receiver == null) {
            return "Receiver account not found!";
        }

        // Prevent self transfer
        if (senderNumber.equals(receiverNumber)) {
            return "Cannot transfer to the same account!";
        }

        // Check sufficient balance
        if (sender.getBalance().compareTo(amount) < 0) {
            return "Insufficient balance!";
        }

        // Perform transfer
        sender.debit(amount);
        receiver.credit(amount);

        return "Money transferred successfully!";
    }
}
