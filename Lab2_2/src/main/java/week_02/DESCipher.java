package week_02;

import java.security.GeneralSecurityException;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class DESCipher {
    private DESCipher() {
    }

    private static SecretKeySpec makeKey(String key) {
        CipherUtil.requireKey(key);
        if (key.length() != 8 || key.chars().anyMatch(character -> character > 0x7F)) {
            throw new IllegalArgumentException("Key DES phải có đúng 8 ký tự ASCII!");
        }
        return new SecretKeySpec(CipherUtil.utf8(key), "DES");
    }

    public static String encrypt(String plaintext, String key)
            throws GeneralSecurityException {
        byte[] iv = CipherUtil.randomBytes(8);
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, makeKey(key), new IvParameterSpec(iv));
        byte[] encrypted = cipher.doFinal(CipherUtil.utf8(plaintext));
        return CipherUtil.b64(CipherUtil.concat(iv, encrypted));
    }

    public static String decrypt(String ciphertext, String key)
            throws GeneralSecurityException {
        byte[] data = CipherUtil.fromB64(ciphertext);
        if (data.length < 16 || data.length % 8 != 0) {
            throw new IllegalArgumentException("Bản mã DES không hợp lệ!");
        }

        byte[] iv = Arrays.copyOfRange(data, 0, 8);
        byte[] encrypted = Arrays.copyOfRange(data, 8, data.length);
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, makeKey(key), new IvParameterSpec(iv));
        return CipherUtil.text(cipher.doFinal(encrypted));
    }
}
