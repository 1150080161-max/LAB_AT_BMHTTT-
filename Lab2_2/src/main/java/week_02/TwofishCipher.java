package week_02;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import org.bouncycastle.crypto.DataLengthException;
import org.bouncycastle.crypto.InvalidCipherTextException;
import org.bouncycastle.crypto.engines.TwofishEngine;
import org.bouncycastle.crypto.modes.CBCBlockCipher;
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;

public class TwofishCipher {
    private TwofishCipher() {
    }

    public static String newIV() {
        return CipherUtil.hex(CipherUtil.randomBytes(16));
    }

    private static byte[] crypt(
            boolean encrypt, byte[] input, String key, String ivHex)
            throws NoSuchAlgorithmException {
        CipherUtil.requireKey(key);
        byte[] iv = CipherUtil.fromHex(ivHex);
        if (iv.length != 16) {
            throw new IllegalArgumentException(
                    "IV phải đúng 16 byte (32 ký tự HEX)!");
        }

        byte[] derivedKey = MessageDigest.getInstance("SHA-256")
                .digest(CipherUtil.utf8(key));
        PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(
                CBCBlockCipher.newInstance(new TwofishEngine()));
        try {
            cipher.init(
                    encrypt,
                    new ParametersWithIV(new KeyParameter(derivedKey), iv));
            byte[] output = new byte[cipher.getOutputSize(input.length)];
            int length = cipher.processBytes(
                    input, 0, input.length, output, 0);
            length += cipher.doFinal(output, length);
            return Arrays.copyOf(output, length);
        } catch (InvalidCipherTextException | DataLengthException e) {
            throw new IllegalArgumentException(
                    encrypt
                            ? "Không thể mã hóa dữ liệu Twofish."
                            : "Bản mã hoặc IV Twofish không hợp lệ.",
                    e);
        } finally {
            Arrays.fill(derivedKey, (byte) 0);
        }
    }

    public static String encrypt(String plaintext, String key, String iv)
            throws NoSuchAlgorithmException {
        return CipherUtil.b64(
                crypt(true, CipherUtil.utf8(plaintext), key, iv));
    }

    public static String decrypt(String ciphertext, String key, String iv)
            throws NoSuchAlgorithmException {
        return CipherUtil.text(
                crypt(false, CipherUtil.fromB64(ciphertext), key, iv));
    }

    public static String toFile(String iv, String ciphertext) {
        return "IV=" + iv.trim() + "\n" + ciphertext.trim();
    }

    public static String[] fromFile(String content) {
        if (content == null) {
            throw new IllegalArgumentException("Tệp không hợp lệ!");
        }
        String[] lines = content.trim().split("\\R", 2);
        if (lines.length != 2 || !lines[0].startsWith("IV=")) {
            throw new IllegalArgumentException("Tệp không hợp lệ!");
        }
        return new String[] {lines[0].substring(3).trim(), lines[1].trim()};
    }
}
