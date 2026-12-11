
package moneytransfer;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            MoneyTransferGUI app = new MoneyTransferGUI();
            app.setVisible(true);
        });

    }
}
