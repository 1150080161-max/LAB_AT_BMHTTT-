package week_02;

import java.security.GeneralSecurityException;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESCTRCipher {
    private AESCTRCipher() {
    }

    public static String newKey() {
        return CipherUtil.b64(CipherUtil.randomBytes(32));
    }

    public static String newNonce() {
        return CipherUtil.b64(CipherUtil.randomBytes(12));
    }

    private static byte[] crypt(
            int mode, byte[] input, String keyB64, String nonceB64)
            throws GeneralSecurityException {
        byte[] key = CipherUtil.fromB64(keyB64);
        byte[] nonce = CipherUtil.fromB64(nonceB64);
        if (key.length != 32 || nonce.length != 12) {
            throw new IllegalArgumentException(
                    "Cần Key 32 byte và Nonce 12 byte!");
        }

        byte[] counter = Arrays.copyOf(nonce, 16);
        counter[15] = 1;
        try {
            Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");
            cipher.init(
                    mode,
                    new SecretKeySpec(key, "AES"),
                    new IvParameterSpec(counter));
            return cipher.doFinal(input);
        } finally {
            Arrays.fill(key, (byte) 0);
        }
    }

    public static String encrypt(String plaintext, String key, String nonce)
            throws GeneralSecurityException {
        return CipherUtil.b64(
                crypt(
                        Cipher.ENCRYPT_MODE,
                        CipherUtil.utf8(plaintext),
                        key,
                        nonce));
    }

    public static String decrypt(String ciphertext, String key, String nonce)
            throws GeneralSecurityException {
        return CipherUtil.text(
                crypt(
                        Cipher.DECRYPT_MODE,
                        CipherUtil.fromB64(ciphertext),
                        key,
                        nonce));
    }

    public static String toFile(String nonce, String ciphertext) {
        return "NONCE=" + nonce.trim() + "\n" + ciphertext.trim();
    }

    public static String[] fromFile(String content) {
        if (content == null) {
            throw new IllegalArgumentException("Tệp không hợp lệ!");
        }
        String[] lines = content.trim().split("\\R", 2);
        if (lines.length != 2 || !lines[0].startsWith("NONCE=")) {
            throw new IllegalArgumentException("Tệp không hợp lệ!");
        }
        return new String[] {lines[0].substring(6).trim(), lines[1].trim()};
    }
}
