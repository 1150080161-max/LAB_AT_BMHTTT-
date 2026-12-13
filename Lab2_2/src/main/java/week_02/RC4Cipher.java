package week_02;

public class RC4Cipher {
    private RC4Cipher() {
    }

    private static byte[] crypt(byte[] input, byte[] key) {
        if (key.length < 1 || key.length > 256) {
            throw new IllegalArgumentException(
                    "Key RC4 phải từ 1 đến 256 byte!");
        }

        int[] state = new int[256];
        for (int index = 0; index < state.length; index++) {
            state[index] = index;
        }

        int j = 0;
        for (int i = 0; i < state.length; i++) {
            j = (j + state[i] + (key[i % key.length] & 0xFF)) % 256;
            int temp = state[i];
            state[i] = state[j];
            state[j] = temp;
        }

        byte[] output = new byte[input.length];
        int i = 0;
        j = 0;
        for (int offset = 0; offset < input.length; offset++) {
            i = (i + 1) % 256;
            j = (j + state[i]) % 256;
            int temp = state[i];
            state[i] = state[j];
            state[j] = temp;
            int streamByte = state[(state[i] + state[j]) % 256];
            output[offset] = (byte) (input[offset] ^ streamByte);
        }
        return output;
    }

    public static String encrypt(String plaintext, String key) {
        CipherUtil.requireKey(key);
        return CipherUtil.hex(
                crypt(CipherUtil.utf8(plaintext), CipherUtil.utf8(key)));
    }

    public static String decrypt(String ciphertext, String key) {
        CipherUtil.requireKey(key);
        return CipherUtil.text(
                crypt(CipherUtil.fromHex(ciphertext), CipherUtil.utf8(key)));
    }
}
