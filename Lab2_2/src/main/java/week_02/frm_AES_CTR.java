package week_02;

import javax.swing.SwingUtilities;

public class frm_AES_CTR extends CryptoForm {
    public frm_AES_CTR() {
        super("AES-CTR");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new frm_AES_CTR().setVisible(true));
    }
}
