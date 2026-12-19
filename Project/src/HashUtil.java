import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class HashUtil {
    private HashUtil() {}
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERASI = 600000;

    private static byte[] hitung(String input, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(input.toCharArray(), salt, ITERASI, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 tidak tersedia.", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static String hash(String input) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        var encoder = Base64.getEncoder();
        return "pbkdf2-sha256:" + ITERASI + ":" + encoder.encodeToString(salt)
                + ":" + encoder.encodeToString(hitung(input, salt));
    }

    public static boolean cocok(String input, String hash) {
        if (input == null || hash == null) return false;
        String[] bagian = hash.split(":");
        if (bagian.length != 4 || !bagian[0].equals("pbkdf2-sha256")
                || !bagian[1].equals(String.valueOf(ITERASI))) return false;
        try {
            var decoder = Base64.getDecoder();
            return MessageDigest.isEqual(decoder.decode(bagian[3]), hitung(input, decoder.decode(bagian[2])));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
