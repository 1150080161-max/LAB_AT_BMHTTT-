package week_02;

import javax.swing.SwingUtilities;

public class frm_Twofish extends CryptoForm {
    public frm_Twofish() {
        super("Twofish");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new frm_Twofish().setVisible(true));
    }
}
