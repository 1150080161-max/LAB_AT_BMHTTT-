package week_02;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class CipherUtil {
    private static final SecureRandom RNG = new SecureRandom();

    private CipherUtil() {
    }

    public static byte[] utf8(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }

    public static String text(byte[] value) {
        return new String(value, StandardCharsets.UTF_8);
    }

    public static String b64(byte[] value) {
        return Base64.getEncoder().encodeToString(value);
    }

    public static byte[] fromB64(String value) {
        return Base64.getDecoder().decode(value.trim());
    }

    public static String hex(byte[] value) {
        return HexFormat.of().withUpperCase().formatHex(value);
    }

    public static byte[] fromHex(String value) {
        return HexFormat.of().parseHex(value.trim());
    }

    public static byte[] randomBytes(int size) {
        if (size < 0) {
            throw new IllegalArgumentException("Kích thước phải không âm.");
        }
        byte[] result = new byte[size];
        RNG.nextBytes(result);
        return result;
    }

    public static void requireKey(String key) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Hãy nhập Key!");
        }
    }

    public static byte[] concat(byte[] a, byte[] b) {
        byte[] result = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }

    public static byte[] pbkdf2(
            char[] password, byte[] salt, int iterations, int bits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, bits);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Lỗi PBKDF2", e);
        } finally {
            spec.clearPassword();
        }
    }
}
