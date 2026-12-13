package week_02;

import javax.swing.SwingUtilities;

public class frm_AES extends CryptoForm {
    public frm_AES() {
        super("AES");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new frm_AES().setVisible(true));
    }
}
