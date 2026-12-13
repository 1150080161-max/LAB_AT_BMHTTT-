package week_02;

import java.security.GeneralSecurityException;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESCipher {
    private static final int ITERATIONS = 120_000;

    private AESCipher() {
    }

    public static String encrypt(String plaintext, String password)
            throws GeneralSecurityException {
        CipherUtil.requireKey(password);
        byte[] salt = CipherUtil.randomBytes(16);
        byte[] nonce = CipherUtil.randomBytes(12);
        byte[] key = deriveKey(password, salt);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(128, nonce));
            byte[] encrypted = cipher.doFinal(CipherUtil.utf8(plaintext));
            return CipherUtil.b64(
                    CipherUtil.concat(
                            CipherUtil.concat(salt, nonce), encrypted));
        } finally {
            Arrays.fill(key, (byte) 0);
        }
    }

    public static String decrypt(String ciphertext, String password)
            throws GeneralSecurityException {
        CipherUtil.requireKey(password);
        byte[] all = CipherUtil.fromB64(ciphertext);
        if (all.length < 44) {
            throw new IllegalArgumentException("Bản mã AES không hợp lệ!");
        }

        byte[] salt = Arrays.copyOfRange(all, 0, 16);
        byte[] nonce = Arrays.copyOfRange(all, 16, 28);
        byte[] encrypted = Arrays.copyOfRange(all, 28, all.length);
        byte[] key = deriveKey(password, salt);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(
                    Cipher.DECRYPT_MODE,
                    new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(128, nonce));
            return CipherUtil.text(cipher.doFinal(encrypted));
        } finally {
            Arrays.fill(key, (byte) 0);
        }
    }

    private static byte[] deriveKey(String password, byte[] salt) {
        char[] chars = password.toCharArray();
        try {
            return CipherUtil.pbkdf2(chars, salt, ITERATIONS, 256);
        } finally {
            Arrays.fill(chars, '\0');
        }
    }
}
