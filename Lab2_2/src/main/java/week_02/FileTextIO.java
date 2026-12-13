package week_02;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;

public final class FileTextIO {
    private FileTextIO() {
    }

    public static String openString(JFrame parent) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File file = chooser.getSelectedFile();
        try {
            return Files.readString(file.toPath(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            showFileError(parent, "đọc", file, e);
            return null;
        }
    }

    public static String saveString(
            JFrame parent, String content, String defaultName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File file = withTxtExtension(chooser.getSelectedFile());
        if (file.exists()) {
            int confirm = JOptionPane.showConfirmDialog(
                    parent,
                    "Ghi đè file hiện tại?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return null;
            }
        }

        try {
            Files.writeString(file.toPath(), content, StandardCharsets.UTF_8);
            return file.getAbsolutePath();
        } catch (IOException e) {
            showFileError(parent, "ghi", file, e);
            return null;
        }
    }

    public static String openText(JFrame parent, JTextArea target) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File file = chooser.getSelectedFile();
        try {
            target.setText(Files.readString(file.toPath(), StandardCharsets.UTF_8));
            return file.getAbsolutePath();
        } catch (IOException e) {
            showFileError(parent, "đọc", file, e);
            return null;
        }
    }

    public static String saveText(
            JFrame parent, JTextArea source, String defaultName) {
        return saveString(parent, source.getText(), defaultName);
    }

    private static File withTxtExtension(File file) {
        if (file.getName().toLowerCase().endsWith(".txt")) {
            return file;
        }
        return new File(file.getAbsolutePath() + ".txt");
    }

    private static void showFileError(
            JFrame parent, String operation, File file, IOException error) {
        JOptionPane.showMessageDialog(
                parent,
                "Không thể " + operation + " file " + file.getAbsolutePath()
                        + ":\n" + error.getMessage(),
                "Lỗi tệp",
                JOptionPane.ERROR_MESSAGE);
    }
}
