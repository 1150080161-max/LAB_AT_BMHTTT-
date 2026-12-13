package week_02;

import javax.swing.SwingUtilities;

public class frm_TripleDES extends CryptoForm {
    public frm_TripleDES() {
        super("TripleDES");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new frm_TripleDES().setVisible(true));
    }
}
