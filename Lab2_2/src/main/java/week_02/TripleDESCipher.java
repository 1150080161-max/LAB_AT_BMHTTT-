package week_02;

import java.security.GeneralSecurityException;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class TripleDESCipher {
    private TripleDESCipher() {
    }

    private static SecretKeySpec makeKey(String key) {
        CipherUtil.requireKey(key);
        if (key.length() != 24 || key.chars().anyMatch(value -> value > 0x7F)) {
            throw new IllegalArgumentException(
                    "Key TripleDES phải đúng 24 ký tự ASCII!");
        }
        return new SecretKeySpec(CipherUtil.utf8(key), "DESede");
    }

    public static String encrypt(String plaintext, String key)
            throws GeneralSecurityException {
        byte[] iv = CipherUtil.randomBytes(8);
        Cipher cipher = Cipher.getInstance("DESede/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, makeKey(key), new IvParameterSpec(iv));
        byte[] encrypted = cipher.doFinal(CipherUtil.utf8(plaintext));
        return CipherUtil.b64(CipherUtil.concat(iv, encrypted));
    }

    public static String decrypt(String ciphertext, String key)
            throws GeneralSecurityException {
        byte[] all = CipherUtil.fromB64(ciphertext);
        if (all.length < 16 || all.length % 8 != 0) {
            throw new IllegalArgumentException("Bản mã TripleDES không hợp lệ!");
        }

        byte[] iv = Arrays.copyOfRange(all, 0, 8);
        byte[] encrypted = Arrays.copyOfRange(all, 8, all.length);
        Cipher cipher = Cipher.getInstance("DESede/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, makeKey(key), new IvParameterSpec(iv));
        return CipherUtil.text(cipher.doFinal(encrypted));
    }
}
