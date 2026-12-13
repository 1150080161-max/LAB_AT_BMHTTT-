package week_02;

import javax.swing.SwingUtilities;

public class frm_RC4 extends CryptoForm {
    public frm_RC4() {
        super("RC4");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new frm_RC4().setVisible(true));
    }
}
