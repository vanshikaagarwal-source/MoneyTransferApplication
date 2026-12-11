
package moneytransfer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MoneyTransferGUI extends JFrame {

    private final Bank bank = new Bank();

    private JComboBox<String> senderBox;
    private JComboBox<String> receiverBox;
    private JTextField amountField;
    private JPasswordField pinField;

    private JLabel balance1;
    private JLabel balance2;

    private JLabel totalTransactionsLabel;
    private JLabel totalAmountLabel;

    private JTable historyTable;
    private DefaultTableModel tableModel;

    private int totalTransactions = 0;
    private BigDecimal totalTransferred = BigDecimal.ZERO;

    public MoneyTransferGUI() {

        setTitle("Secure Money Transfer System");
        setSize(950, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
                "SECURE MONEY TRANSFER SYSTEM",
                SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        add(heading, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 20, 20, 20)
        );

        // ACCOUNT BALANCE SECTION
        JPanel accountPanel = new JPanel(new GridLayout(1, 2, 15, 10));
        accountPanel.setBorder(
                BorderFactory.createTitledBorder("Account Balances")
        );
        accountPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 100)
        );

        balance1 = new JLabel("", SwingConstants.CENTER);
        balance2 = new JLabel("", SwingConstants.CENTER);

        balance1.setFont(new Font("Arial", Font.BOLD, 16));
        balance2.setFont(new Font("Arial", Font.BOLD, 16));

        accountPanel.add(balance1);
        accountPanel.add(balance2);

        mainPanel.add(accountPanel);
        mainPanel.add(Box.createVerticalStrut(10));

        // DASHBOARD STATISTICS SECTION
        JPanel statsPanel = new JPanel(new GridLayout(1, 2, 15, 10));
        statsPanel.setBorder(
                BorderFactory.createTitledBorder("Dashboard Statistics")
        );
        statsPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 85)
        );

        totalTransactionsLabel = new JLabel(
                "Total Transactions: 0",
                SwingConstants.CENTER
        );
        totalAmountLabel = new JLabel(
                "Total Money Transferred: Rs. 0",
                SwingConstants.CENTER
        );

        totalTransactionsLabel.setFont(
                new Font("Arial", Font.BOLD, 15)
        );
        totalAmountLabel.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        statsPanel.add(totalTransactionsLabel);
        statsPanel.add(totalAmountLabel);

        mainPanel.add(statsPanel);
        mainPanel.add(Box.createVerticalStrut(10));

        // TRANSFER FORM
        JPanel transferPanel = new JPanel(new GridLayout(5, 2, 12, 12));
        transferPanel.setBorder(
                BorderFactory.createTitledBorder("Transfer Money")
        );
        transferPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 240)
        );

        String[] accounts = {
            "4587219630 - Vanshika",
            "7291845630 - Rahul"
        };

        senderBox = new JComboBox<>(accounts);
        receiverBox = new JComboBox<>(accounts);
        receiverBox.setSelectedIndex(1);

        amountField = new JTextField();
        pinField = new JPasswordField();

        JButton transferButton = new JButton("TRANSFER MONEY");
        transferButton.setBackground(new Color(30, 120, 210));
        transferButton.setForeground(Color.WHITE);
        transferButton.setFont(new Font("Arial", Font.BOLD, 14));

        transferPanel.add(new JLabel("Sender Account:"));
        transferPanel.add(senderBox);

        transferPanel.add(new JLabel("Receiver Account:"));
        transferPanel.add(receiverBox);

        transferPanel.add(new JLabel("Amount (Rs.):"));
        transferPanel.add(amountField);

        transferPanel.add(new JLabel("Enter PIN:"));
        transferPanel.add(pinField);

        transferPanel.add(new JLabel("Demo PIN: 1234"));
        transferPanel.add(transferButton);

        mainPanel.add(transferPanel);
        mainPanel.add(Box.createVerticalStrut(10));

        // TRANSACTION HISTORY SECTION
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(
                BorderFactory.createTitledBorder("Transaction History")
        );

        String[] columns = {
            "Date & Time",
            "Sender",
            "Receiver",
            "Amount",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(tableModel);
        historyTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        historyPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(historyPanel);

        add(mainPanel, BorderLayout.CENTER);

        // BUTTON ACTION
        transferButton.addActionListener(e -> transferMoney());

        // LOAD SAVED TRANSACTIONS
        loadHistory();

        // UPDATE BALANCES AND STATS
        updateBalances();
        updateStatistics();
    }

    private void transferMoney() {

        String from = senderBox.getSelectedItem()
                .toString().substring(0, 10);

        String to = receiverBox.getSelectedItem()
                .toString().substring(0, 10);

        String amountText = amountField.getText().trim();
        String enteredPin = new String(pinField.getPassword());

        // CHECK AMOUNT
        BigDecimal value;

        try {
            value = new BigDecimal(amountText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid amount!"
            );
            return;
        }

        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Amount must be greater than zero!"
            );
            return;
        }

        // CHECK PIN
        if (!enteredPin.equals("1234")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Incorrect PIN!"
            );
            return;
        }

        // FEATURE 1: TRANSFER CONFIRMATION
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to transfer Rs. "
                        + value
                        + "\n\nFrom Account: " + from
                        + "\nTo Account: " + to,
                "Confirm Transaction",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // PERFORM TRANSFER
        String result = bank.transferMoney(from, to, value);

        if (result.toLowerCase().contains("success")) {

            String date = new SimpleDateFormat(
                    "dd-MM-yyyy HH:mm:ss"
            ).format(new Date());

            // ADD TO TRANSACTION HISTORY
            tableModel.addRow(new Object[]{
                date,
                from,
                to,
                value,
                "SUCCESS"
            });

            // SAVE TO FILE
            saveTransaction(date, from, to, value);

            // UPDATE BALANCES
            updateBalances();

            // UPDATE DASHBOARD STATISTICS
            totalTransactions++;
            totalTransferred = totalTransferred.add(value);
            updateStatistics();

            // FEATURE 2: DIGITAL RECEIPT
            showReceipt(date, from, to, value);

            amountField.setText("");
            pinField.setText("");

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    result,
                    "Transfer Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // FEATURE 2: SHOW DIGITAL RECEIPT
    private void showReceipt(
            String date,
            String from,
            String to,
            BigDecimal amount
    ) {

        String receipt =
                "====================================\n"
                + "        MONEY TRANSFER RECEIPT\n"
                + "====================================\n\n"
                + "Date & Time : " + date + "\n"
                + "Sender      : " + from + "\n"
                + "Receiver    : " + to + "\n"
                + "Amount      : Rs. " + amount + "\n"
                + "Status      : SUCCESS\n\n"
                + "====================================\n"
                + "      Thank you for using our app!\n"
                + "====================================";

        JTextArea receiptArea = new JTextArea(receipt);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setBackground(new Color(245, 245, 245));

        Object[] options = {
            "Save Receipt",
            "Close"
        };

        int choice = JOptionPane.showOptionDialog(
                this,
                new JScrollPane(receiptArea),
                "Transaction Successful - Receipt",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[1]
        );

        if (choice == 0) {
            saveReceipt(receipt);
        }
    }

    // SAVE RECEIPT AS A TEXT FILE
    private void saveReceipt(String receipt) {

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Transaction Receipt");
        fileChooser.setSelectedFile(
                new File("MoneyTransferReceipt.txt")
        );

        int choice = fileChooser.showSaveDialog(this);

        if (choice == JFileChooser.APPROVE_OPTION) {

            File file = fileChooser.getSelectedFile();

            if (file.exists()) {
                int overwrite = JOptionPane.showConfirmDialog(
                        this,
                        "This file already exists. Replace it?",
                        "Confirm Save",
                        JOptionPane.YES_NO_OPTION
                );

                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            try (FileWriter writer = new FileWriter(file)) {

                writer.write(receipt);

                JOptionPane.showMessageDialog(
                        this,
                        "Receipt saved successfully!"
                );

            } catch (IOException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Error saving receipt: " + e.getMessage()
                );
            }
        }
    }

    // FEATURE 3: UPDATE DASHBOARD STATISTICS
    private void updateStatistics() {

        totalTransactionsLabel.setText(
                "Total Transactions: " + totalTransactions
        );

        totalAmountLabel.setText(
                "Total Money Transferred: Rs. "
                        + totalTransferred
        );
    }

    // UPDATE ACCOUNT BALANCES
    private void updateBalances() {

        Account account1 = bank.getAccount("4587219630");
        Account account2 = bank.getAccount("7291845630");

        balance1.setText(
                "Vanshika: Rs. " + account1.getBalance()
        );

        balance2.setText(
                "Rahul: Rs. " + account2.getBalance()
        );
    }

    // SAVE TRANSACTION HISTORY
    private void saveTransaction(
            String date,
            String from,
            String to,
            BigDecimal amount
    ) {

        try (FileWriter writer = new FileWriter(
                "transactions.txt", true
        )) {

            writer.write(
                    date + ","
                    + from + ","
                    + to + ","
                    + amount + ",SUCCESS\n"
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error saving transaction: " + e.getMessage()
            );
        }
    }

    // LOAD OLD TRANSACTIONS
    private void loadHistory() {

        File file = new File("transactions.txt");

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file)
        )) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length == 5) {

                    tableModel.addRow(data);

                    if (data[4].trim().equalsIgnoreCase("SUCCESS")) {

                        try {
                            BigDecimal amount =
                                    new BigDecimal(data[3].trim());

                            totalTransactions++;
                            totalTransferred =
                                    totalTransferred.add(amount);

                        } catch (NumberFormatException e) {
                            // Skip invalid saved amount
                        }
                    }
                }
            }

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading history: " + e.getMessage()
            );
        }
    }
}
